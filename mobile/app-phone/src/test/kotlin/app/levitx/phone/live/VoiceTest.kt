package app.levitx.phone.live

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceTest {
    @Test
    fun theFirstSetOfAnExerciseIsSaidAsNextUp() {
        assertEquals(NextUpWording.NEW_EXERCISE, Spoken.NextUp("Dips", set = 1, sets = 3).wording)
        assertEquals(NextUpWording.NEW_EXERCISE, Spoken.NextUp("Dips", set = 1, sets = 1).wording)
    }

    @Test
    fun aMiddleSetIsSaidWithItsNumber() {
        assertEquals(NextUpWording.SET_OF, Spoken.NextUp("Dips", set = 2, sets = 3).wording)
    }

    @Test
    fun theLastSetIsSaidAsTheLast() {
        assertEquals(NextUpWording.LAST_SET, Spoken.NextUp("Dips", set = 3, sets = 3).wording)
        // A set past the plan (an extra one) is still the last.
        assertEquals(NextUpWording.LAST_SET, Spoken.NextUp("Dips", set = 4, sets = 3).wording)
    }

    @Test
    fun onlyAnInstalledOfflineVoiceInTheLanguageIsPicked() {
        val options = listOf(
            voice("online", quality = 500).copy(offline = false),
            voice("not-installed", quality = 500).copy(installed = false),
            voice("french", quality = 500).copy(language = "fr"),
            voice("offline", quality = 100),
        )
        assertEquals("offline", pickVoice(options, language = "en", country = "AU")?.name)
    }

    @Test
    fun theCountrysVoiceComesBeforeABetterOneFromElsewhere() {
        val options = listOf(voice("us", country = "US", quality = 400), voice("au", country = "AU", quality = 300))
        assertEquals("au", pickVoice(options, language = "en", country = "AU")?.name)
    }

    @Test
    fun theBestQualityWinsWithinACountry() {
        val options = listOf(voice("low", quality = 100), voice("high", quality = 400))
        assertEquals("high", pickVoice(options, language = "en", country = "AU")?.name)
    }

    @Test
    fun noUsableVoiceMeansNone() {
        assertNull(pickVoice(emptyList(), language = "en", country = "AU"))
        assertNull(pickVoice(listOf(voice("online").copy(offline = false)), language = "en", country = "AU"))
    }

    /** An installed offline English voice. */
    private fun voice(name: String, country: String = "AU", quality: Int = 300) =
        VoiceOption(name, language = "en", country = country, offline = true, installed = true, quality = quality)
}
