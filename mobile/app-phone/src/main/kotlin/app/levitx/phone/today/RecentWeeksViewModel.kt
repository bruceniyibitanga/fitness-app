package app.levitx.phone.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.levitx.core.history.Progress
import app.levitx.core.history.WorkoutRecord
import app.levitx.data.DefaultDispatcher
import app.levitx.data.history.HistoryRepository
import app.levitx.data.time.TrainingClock
import app.levitx.phone.isExpectedDataFailure
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Weeks shown on Today's progress card. Progress itself shows twelve. */
internal const val TODAY_WEEKS = 6

/** Keep collecting through a rotation. */
private const val STOP_TIMEOUT_MILLIS = 5_000L

/**
 * Workouts per week for the progress card on Today, from the workouts stored
 * in the encrypted database. Its own view model so Today's plan and this
 * count load and fail separately: a card that can't load is just not shown.
 */
@HiltViewModel
class RecentWeeksViewModel @Inject constructor(
    history: HistoryRepository,
    private val clock: TrainingClock,
    @DefaultDispatcher defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {
    /** Workouts in each of the last [TODAY_WEEKS] weeks, oldest first. Empty until there's a workout. */
    val weeks: StateFlow<List<Int>> = history.observeWorkouts()
        .map { recentWeeks(it, clock.currentTimeMillis()) }
        .flowOn(defaultDispatcher)
        .catch { error -> if (error.isExpectedDataFailure()) emit(emptyList()) else throw error }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())
}

/** Workouts in each of the last [TODAY_WEEKS] weeks, oldest first, or empty when there were none. */
internal fun recentWeeks(workouts: List<WorkoutRecord>, nowEpochMillis: Long): List<Int> =
    Progress.workoutsPerWeek(workouts, TODAY_WEEKS, nowEpochMillis).takeIf { weeks -> weeks.any { it > 0 } }.orEmpty()
