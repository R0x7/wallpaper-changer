package app.wallpaperchanger

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.io.File
import java.util.Calendar
import kotlin.concurrent.thread

private fun prefs(c: Context) = c.getSharedPreferences("rules", Context.MODE_PRIVATE)

fun loadRules(c: Context): List<Rule> = prefs(c).getStringSet("rules", emptySet())!!
    .map { s -> s.split(",").let { Rule(it[0].toInt(), it[1].toInt(), it[2], it.getOrNull(3)?.toInt() ?: it[0].toInt()) } }
    .sortedBy { it.minute }

fun saveRules(c: Context, rules: List<Rule>) = prefs(c).edit()
    .putStringSet("rules", rules.map { "${it.minute},${it.target},${it.image},${it.end}" }.toSet()).apply()

/** Arms an alarm for the next rule start or end, then puts up whatever wallpaper each screen should have right now. */
@Synchronized
fun sync(c: Context) {
    val rules = loadRules(c)
    val cal = Calendar.getInstance()
    val now = cal[Calendar.HOUR_OF_DAY] * 60 + cal[Calendar.MINUTE]

    val alarms = c.getSystemService(AlarmManager::class.java)
    val wake = PendingIntent.getBroadcast(c, 0, Intent(c, WallpaperReceiver::class.java), PendingIntent.FLAG_IMMUTABLE)
    val next = nextChange(rules, now)
    if (next == null) alarms.cancel(wake) else {
        cal.set(Calendar.HOUR_OF_DAY, next / 60)
        cal.set(Calendar.MINUTE, next % 60)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (next <= now) cal.add(Calendar.DAY_OF_YEAR, 1)
        // On Android 12 the user can revoke exact alarms; a late change beats a crash.
        if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms())
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, wake)
        else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, wake)
    }

    val wallpaper = WallpaperManager.getInstance(c)
    for (which in intArrayOf(WallpaperManager.FLAG_SYSTEM, WallpaperManager.FLAG_LOCK)) {
        val image = activeRule(rules, which, now)?.image ?: continue
        if (prefs(c).getString("applied$which", null) == image) continue // already up; don't redo it on every boot or alarm
        try {
            File(c.filesDir, image).inputStream().use { wallpaper.setStream(it, null, true, which) }
            prefs(c).edit().putString("applied$which", image).apply()
        } catch (e: Exception) {
            Log.e("WallpaperChanger", "Could not set wallpaper $image", e) // left unmarked, so the next sync retries
        }
    }
}

class WallpaperReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, intent: Intent) {
        val pending = goAsync() // decoding a full-size image is too slow for the main thread
        thread { try { sync(c.applicationContext) } finally { pending.finish() } }
    }
}
