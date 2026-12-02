package app.levitx.phone.live

/*
 * What the voice says, kept apart from how it's said so the cue player can be
 * tested without a speech engine. The words themselves live in strings.xml.
 *
 * Nothing spoken is personal: no reps, loads or bodyweight, only what the
 * workout notification already shows.
 */

/** A phrase for the voice to say. */
internal sealed interface Spoken {
    /**
     * The exercise up next, said near the end of rest.
     *
     * @property exercise The exercise's name.
     * @property set Which set of it is next, from 1.
     * @property sets Sets planned for it.
     */
    data class NextUp(val exercise: String, val set: Int, val sets: Int) : Spoken {
        /** How the phrase is put, which depends only on the set numbers. */
        val wording: NextUpWording
            get() = when {
                set <= 1 -> NextUpWording.NEW_EXERCISE
                set >= sets -> NextUpWording.LAST_SET
                else -> NextUpWording.SET_OF
            }
    }

    /** Halfway through a long hold. */
    data object Halfway : Spoken

    /** A hold reached its target. */
    data object Target : Spoken

    /** A gate was just passed. */
    data object GatePassed : Spoken
}

/** The three ways of saying what's next. */
internal enum class NextUpWording {
    /** "Ten seconds. Next up, dips." The first set of an exercise. */
    NEW_EXERCISE,

    /** "Ten seconds. Pull-up, set 2 of 3." */
    SET_OF,

    /** "Ten seconds. Pull-up, last set." */
    LAST_SET,
}

/** Says phrases out loud. */
internal interface Voice {
    /** Starts the speech engine ahead of the first phrase, so that phrase isn't lost. Safe to call often. */
    fun prepare()

    /**
     * Says [phrase], cutting off anything still being said, since an older
     * phrase is out of date. Returns straight away. Says nothing if the
     * phone has no offline voice for the app's language.
     */
    fun say(phrase: Spoken)

    /** Frees the speech engine once the workout is over. Saying again starts it again. */
    fun release()
}
