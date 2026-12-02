package app.levitx.phone.today

import app.levitx.core.coach.Recommendation

/** Weeks shown on Today's progress card. Progress itself shows twelve. */
internal const val TODAY_WEEKS = 6

/** What the Today tab shows. */
sealed interface TodayUiState {
    /** The coach's state hasn't loaded yet. */
    data object Loading : TodayUiState

    /** The data couldn't be read on this device. Nothing was changed. */
    data object Unavailable : TodayUiState

    /**
     * The coach's plan for the next session.
     *
     * @property nowEpochMillis When the plan was worked out, for the date heading.
     * @property recommendation The session, why, and any offer to ease off.
     * @property hasWorkoutInProgress True when a workout was started and not finished.
     * @property sessionsLastWeek Sessions finished in the last seven days.
     * @property sessionsPerWeek Sessions a week the person said they'd train.
     * @property weighIn Set when the quick weigh-in should show before the next start, null otherwise.
     * @property weekReviewDue True when last week's review is ready and hasn't been opened.
     * @property weeks Workouts finished in each of the last [TODAY_WEEKS] weeks, oldest first,
     *   for the progress card. Empty until there's a first workout.
     */
    data class Ready(
        val nowEpochMillis: Long,
        val recommendation: Recommendation,
        val hasWorkoutInProgress: Boolean,
        val sessionsLastWeek: Int = 0,
        val sessionsPerWeek: Int = 0,
        val weighIn: WeighInAsk? = null,
        val weekReviewDue: Boolean = false,
        val weeks: List<Int> = emptyList(),
    ) : TodayUiState
}

/**
 * What the quick weigh-in is prefilled with. Bodyweight is health data: it
 * comes from the encrypted database and goes straight back into it.
 *
 * @property lastKg The latest reading, or null if there has never been one.
 * @property lastAtEpochMillis When it was taken, or null.
 */
data class WeighInAsk(val lastKg: Double?, val lastAtEpochMillis: Long?)
