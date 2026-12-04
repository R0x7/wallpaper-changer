package app.wallpaperchanger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduleTest {
    private val day = Rule(7 * 60, 3, "day")      // both screens from 07:00
    private val night = Rule(21 * 60, 1, "night") // home only from 21:00
    private val rules = listOf(night, day)

    @Test fun activeRuleIsTheLatestStartedForThatScreen() {
        assertEquals(day, activeRule(rules, 1, 12 * 60))
        assertEquals(night, activeRule(rules, 1, 21 * 60)) // in force from its own minute
        assertEquals(night, activeRule(rules, 1, 3 * 60))  // before today's first rule: yesterday's last
        assertEquals(day, activeRule(rules, 2, 23 * 60))   // lock screen ignores the home-only rule
        assertNull(activeRule(listOf(night), 2, 0))
    }

    @Test fun nextStartWrapsPastMidnight() {
        assertEquals(21 * 60, nextStart(rules, 7 * 60))      // a rule starting this minute is not "next"
        assertEquals(7 * 60, nextStart(rules, 22 * 60))
        assertEquals(7 * 60, nextStart(listOf(day), 7 * 60)) // single rule: same time tomorrow
        assertNull(nextStart(emptyList(), 0))
    }
}
