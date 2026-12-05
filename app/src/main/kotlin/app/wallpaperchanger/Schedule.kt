package app.wallpaperchanger

private const val DAY = 24 * 60

/**
 * From [minute] of the day until [end] (exclusive, wrapping past midnight), show [image] (a file name in
 * filesDir) on [target]: WallpaperManager.FLAG_SYSTEM (1, home), FLAG_LOCK (2) or both (3).
 * [end] == [minute] means all day.
 */
data class Rule(val minute: Int, val target: Int, val image: String, val end: Int = minute) {
    fun covers(now: Int) = end == minute || (now - minute).mod(DAY) < (end - minute).mod(DAY)
}

/**
 * The rule in force on screen [which] at minute-of-day [now]: of the rules whose range covers [now], the one
 * that started most recently. Null when none covers it; the screen then keeps whatever it shows.
 */
fun activeRule(rules: List<Rule>, which: Int, now: Int): Rule? =
    rules.filter { it.target and which != 0 && it.covers(now) }.minByOrNull { (now - it.minute).mod(DAY) }

/** Minute-of-day of the next rule start or end strictly after [now], wrapping past midnight. */
fun nextChange(rules: List<Rule>, now: Int): Int? =
    rules.flatMap { listOf(it.minute, it.end) }.minByOrNull { (it - now - 1).mod(DAY) }
