package app.wallpaperchanger

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.ThumbnailUtils
import android.net.Uri
import android.os.Bundle
import android.text.format.DateFormat
import android.util.Size
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.concurrent.thread

class MainActivity : Activity() {
    // Index + 1 is the WallpaperManager flag set: FLAG_SYSTEM = 1, FLAG_LOCK = 2, both = 3.
    private val screens = arrayOf("Home screen", "Lock screen", "Home and lock screen")
    private lateinit var list: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        list = ListView(this)
        list.setOnItemClickListener { _, _, position, _ ->
            val rule = list.adapter.getItem(position) as Rule
            AlertDialog.Builder(this).setMessage("Delete this wallpaper?")
                .setPositiveButton("Delete") { _, _ -> change { File(filesDir, rule.image).delete(); it - rule } }
                .setNegativeButton("Cancel", null).show()
        }
        val add = Button(this)
        add.text = "Add wallpaper"
        add.setOnClickListener { startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 0) }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(add)
        })
        show(loadRules(this))
    }

    /** Image picked: ask when it starts and on which screen, then save the rule. */
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val picked = data?.data ?: return
        TimePickerDialog(this, { _, hour, minute ->
            AlertDialog.Builder(this).setTitle("Show on").setItems(screens) { _, screen ->
                change { it + Rule(hour * 60 + minute, screen + 1, copyIn(picked)) }
            }.show()
        }, 8, 0, DateFormat.is24HourFormat(this)).apply { setTitle("Show from") }.show()
    }

    /** Edits the rule list off the main thread (copying and setting images is slow), then re-syncs and redraws. */
    private fun change(edit: (List<Rule>) -> List<Rule>) = thread {
        try {
            saveRules(this, edit(loadRules(this)))
            sync(applicationContext)
        } catch (e: Exception) {
            runOnUiThread { Toast.makeText(this, "Couldn't use that image", Toast.LENGTH_LONG).show() }
        }
        runOnUiThread { show(loadRules(this)) }
    }

    /** Copies the picked image into app storage, so the rule survives the original being moved or deleted. */
    private fun copyIn(source: Uri): String {
        val file = File(filesDir, "${System.currentTimeMillis()}")
        try {
            contentResolver.openInputStream(source)!!.use { input -> file.outputStream().use { input.copyTo(it) } }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            check(bounds.outWidth > 0) { "not an image" }
        } catch (e: Exception) {
            file.delete()
            throw e
        }
        return file.name
    }

    private fun show(rules: List<Rule>) {
        // shortcut: thumbnails decode on the main thread, fine for a handful of rules; move off-thread if lists get long.
        val thumbs = rules.map {
            runCatching { ThumbnailUtils.createImageThumbnail(File(filesDir, it.image), Size(256, 256), null) }.getOrNull()
        }
        list.adapter = object : ArrayAdapter<Rule>(this, R.layout.rule, android.R.id.text1, rules) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = super.getView(position, convertView, parent)
                val rule = rules[position]
                val from = LocalTime.of(rule.minute / 60, rule.minute % 60)
                    .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
                row.findViewById<TextView>(android.R.id.text1).text = "From $from\n${screens[rule.target - 1]}"
                row.findViewById<ImageView>(android.R.id.icon).setImageBitmap(thumbs[position])
                return row
            }
        }
    }
}
