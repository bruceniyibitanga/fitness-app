package app.levitx.phone.live

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.content.ContextCompat
import app.levitx.phone.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.Executor
import javax.inject.Inject

/**
 * Spoken cues through the phone's own text-to-speech engine.
 *
 * Privacy: only voices that work offline are used, so no phrase is ever sent
 * to a speech server. A phone with no offline voice for the app's language
 * stays quiet; the beeps still play.
 *
 * Threading: every call to the engine happens on the main thread, posted
 * there from whichever thread asked, so the engine needs no locking and the
 * cue player is never held up. The engine's own callbacks can arrive on any
 * thread, so they're posted back to the main thread too.
 *
 * While a phrase plays, other audio (music, a podcast) is ducked rather than
 * paused, the way spoken directions in a maps app work. A workout runs a
 * foreground service, which Android 15 and later require for that.
 */
internal class DeviceVoice @Inject constructor(@param:ApplicationContext private val context: Context) : Voice {
    private val main: Executor = ContextCompat.getMainExecutor(context)
    private val audio: AudioManager? by lazy { context.getSystemService(AudioManager::class.java) }

    private val attributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focus: AudioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(attributes)
        .build()

    /* Main thread only. */
    private var engine: TextToSpeech? = null
    private var ready = false
    private var lastUtterance = 0

    override fun prepare() {
        main.execute { if (engine == null) start() }
    }

    override fun say(phrase: Spoken) {
        val text = words(phrase)
        main.execute {
            if (engine == null) start()
            // A phrase asked for before the engine is ready is dropped: said late, it would be wrong.
            val tts = engine?.takeIf { ready } ?: return@execute
            lastUtterance++
            audio?.requestAudioFocus(focus)
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, lastUtterance.toString())
        }
    }

    override fun release() {
        main.execute {
            engine?.stop()
            engine?.shutdown()
            engine = null
            ready = false
            audio?.abandonAudioFocusRequest(focus)
        }
    }

    /** Creates the engine. Its start-up result arrives later, in [onStarted]. */
    private fun start() {
        var created: TextToSpeech? = null
        // The listener can be called before the constructor returns, so the result is
        // posted on, to run once `created` is set.
        created = TextToSpeech(context) { status -> main.execute { onStarted(created, status) } }
        engine = created
    }

    private fun onStarted(tts: TextToSpeech?, status: Int) {
        // An engine released, or replaced, before it finished starting is ignored.
        if (tts == null || tts !== engine) return
        val voice = if (status == TextToSpeech.SUCCESS) offlineVoice(tts) else null
        if (voice == null) {
            // No engine, or no offline voice for this language: stay quiet rather than go online.
            tts.shutdown()
            engine = null
            return
        }
        tts.voice = voice
        tts.setAudioAttributes(attributes)
        tts.setOnUtteranceProgressListener(FocusReleaser())
        ready = true
    }

    /** The best installed offline voice for the language the phrases are written in, or null. */
    private fun offlineVoice(tts: TextToSpeech): android.speech.tts.Voice? {
        val available = tts.voices.orEmpty().toList()
        val country = context.resources.configuration.locales[0].country
        val picked = pickVoice(
            available.map { it.toOption() },
            language = context.getString(R.string.voice_language),
            country = country,
        )
        return available.firstOrNull { it.name == picked?.name }
    }

    private fun words(phrase: Spoken): String = when (phrase) {
        is Spoken.NextUp -> when (phrase.wording) {
            NextUpWording.NEW_EXERCISE -> context.getString(R.string.voice_next_up_new, phrase.exercise)

            NextUpWording.SET_OF ->
                context.getString(R.string.voice_next_up_set, phrase.exercise, phrase.set, phrase.sets)

            NextUpWording.LAST_SET -> context.getString(R.string.voice_next_up_last, phrase.exercise)
        }

        Spoken.Halfway -> context.getString(R.string.voice_halfway)

        Spoken.Target -> context.getString(R.string.voice_target)

        Spoken.GatePassed -> context.getString(R.string.voice_gate_passed)
    }

    /** Gives the music its volume back once the latest phrase has finished, been cut off or failed. */
    private inner class FocusReleaser : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) = Unit

        override fun onDone(utteranceId: String?) = finished(utteranceId)

        @Deprecated("Replaced by onError(String, Int), which calls this by default.")
        override fun onError(utteranceId: String?) = finished(utteranceId)

        override fun onStop(utteranceId: String?, interrupted: Boolean) = finished(utteranceId)

        private fun finished(utteranceId: String?) {
            main.execute {
                // An older phrase cut off by a newer one mustn't unduck the music under the newer one.
                if (utteranceId == lastUtterance.toString()) audio?.abandonAudioFocusRequest(focus)
            }
        }
    }
}

/** The parts of a speech engine's voice that choosing one needs, so the choice can be tested off a phone. */
internal data class VoiceOption(
    val name: String,
    val language: String,
    val country: String,
    val offline: Boolean,
    val installed: Boolean,
    val quality: Int,
)

/**
 * The voice to speak [language] with, or null when there's none to use.
 *
 * Only offline, installed voices count. Among them a voice for the person's
 * [country] comes first (an Australian voice for an Australian phone), then
 * the highest quality.
 */
internal fun pickVoice(options: List<VoiceOption>, language: String, country: String): VoiceOption? = options
    .filter { it.offline && it.installed && it.language.equals(language, ignoreCase = true) }
    .maxWithOrNull(compareBy<VoiceOption> { it.country.equals(country, ignoreCase = true) }.thenBy { it.quality })

private fun android.speech.tts.Voice.toOption(): VoiceOption = VoiceOption(
    name = name,
    language = locale.language,
    country = locale.country,
    offline = !isNetworkConnectionRequired,
    installed = TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in features.orEmpty(),
    quality = quality,
)
