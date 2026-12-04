package app.wallpaperchanger

/**
 * From [minute] of the day onward, show [image] (a file name in filesDir) on [target]:
 * WallpaperManager.FLAG_SYSTEM (1, home), FLAG_LOCK (2) or both (3).
 */
data class Rule(val minute: Int, val target: Int, val image: String)

/** The rule in force on screen [which] at minute-of-day [now]: the latest one started today, else yesterday's last. */
fun activeRule(rules: List<Rule>, which: Int, now: Int): Rule? {
    val sorted = rules.filter { it.target and which != 0 }.sortedBy { it.minute }
    return sorted.lastOrNull { it.minute <= now } ?: sorted.lastOrNull()
}

/** Minute-of-day of the next rule to start strictly after [now], wrapping past midnight. */
fun nextStart(rules: List<Rule>, now: Int): Int? =
    rules.minByOrNull { (it.minute - now - 1).mod(24 * 60) }?.minute
