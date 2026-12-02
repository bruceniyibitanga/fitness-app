package app.levitx.phone.today

import app.levitx.core.history.WorkoutRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentWeeksTest {
    private val now = 1_700_000_000_000
    private val day = 24L * 60 * 60 * 1_000

    private fun finishedDaysAgo(id: String, days: Int) =
        WorkoutRecord(id, now - days * day - 60_000, now - days * day, emptyList())

    @Test
    fun nothingToShowBeforeAFirstWorkout() {
        assertTrue(recentWeeks(emptyList(), now).isEmpty())
    }

    @Test
    fun countsWorkoutsPerWeekOldestFirst() {
        val workouts = listOf(finishedDaysAgo("a", 1), finishedDaysAgo("b", 2), finishedDaysAgo("c", 9))
        assertEquals(listOf(0, 0, 0, 0, 1, 2), recentWeeks(workouts, now))
    }

    @Test
    fun workoutsOlderThanSixWeeksDontCount() {
        assertTrue(recentWeeks(listOf(finishedDaysAgo("old", 60)), now).isEmpty())
    }
}
