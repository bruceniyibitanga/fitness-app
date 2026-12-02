package app.levitx.phone.ui

import app.levitx.core.coach.MovementPattern
import org.junit.Assert.assertEquals
import org.junit.Test

class PatternNamesTest {
    @Test
    fun everyPatternHasItsOwnName() {
        assertEquals(MovementPattern.entries.toSet(), PatternNames.keys)
        assertEquals("two patterns share a name", PatternNames.size, PatternNames.values.toSet().size)
    }
}
