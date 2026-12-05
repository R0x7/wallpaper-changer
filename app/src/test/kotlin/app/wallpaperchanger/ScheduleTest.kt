package app.wallpaperchanger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduleTest {
    private val day = Rule(7 * 60, 3, "day")      // both screens, all day (fallback)
    private val night = Rule(21 * 60, 1, "night") // home only, all day from 21:00
    private val work = Rule(9 * 60, 2, "work", 17 * 60)       // lock only, 09:00–17:00
    private val late = Rule(22 * 60, 2, "late", 2 * 60)       // lock only, 22:00–02:00, wraps midnight
    private val rules = listOf(night, day)

    @Test fun activeRuleIsTheLatestStartedForThatScreen() {
        assertEquals(day, activeRule(rules, 1, 12 * 60))
        assertEquals(night, activeRule(rules, 1, 21 * 60)) // in force from its own minute
        assertEquals(night, activeRule(rules, 1, 3 * 60))  // before today's first rule: yesterday's last
        assertEquals(day, activeRule(rules, 2, 23 * 60))   // lock screen ignores the home-only rule
        assertNull(activeRule(listOf(night), 2, 0))
    }

    @Test fun rangesEndAndWrap() {
        assertEquals(work, activeRule(listOf(work), 2, 9 * 60))
        assertNull(activeRule(listOf(work), 2, 17 * 60))   // end is exclusive
        assertNull(activeRule(listOf(work), 2, 8 * 60))
        assertEquals(late, activeRule(listOf(late), 2, 1 * 60))
        assertNull(activeRule(listOf(late), 2, 2 * 60))
        assertEquals(work, activeRule(listOf(day, work), 2, 10 * 60)) // range beats the all-day fallback
        assertEquals(day, activeRule(listOf(day, work), 2, 18 * 60))  // fallback once the range ends
    }

    @Test fun nextChangeWrapsPastMidnight() {
        assertEquals(21 * 60, nextChange(rules, 7 * 60))      // a rule starting this minute is not "next"
        assertEquals(7 * 60, nextChange(rules, 22 * 60))
        assertEquals(7 * 60, nextChange(listOf(day), 7 * 60)) // single rule: same time tomorrow
        assertEquals(17 * 60, nextChange(listOf(work), 10 * 60)) // ends count too
        assertEquals(2 * 60, nextChange(listOf(late), 23 * 60))
        assertNull(nextChange(emptyList(), 0))
    }
}
