package app.levitx.phone.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.levitx.core.coach.Coach
import app.levitx.core.coach.SuggestionChoice
import app.levitx.core.coach.WeighInPrompt
import app.levitx.core.history.Progress
import app.levitx.core.history.WeekReviews
import app.levitx.core.history.WorkoutRecord
import app.levitx.core.load.LoadLimits
import app.levitx.data.DefaultDispatcher
import app.levitx.data.coach.CoachPrompt
import app.levitx.data.coach.CoachRepository
import app.levitx.data.equipment.EquipmentRepository
import app.levitx.data.history.HistoryRepository
import app.levitx.data.time.TrainingClock
import app.levitx.phone.handlingDataFailures
import app.levitx.phone.isExpectedDataFailure
import app.levitx.phone.ui.weekBounds
import app.levitx.phone.workout.WorkoutStarter
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Keep collecting for this long after the screen stops listening, so a
 * rotation doesn't restart the flow. Coming back from the background after
 * longer restarts it, which works the plan out again for the new time.
 */
private const val STOP_TIMEOUT_MILLIS = 5_000L

/** Seven days, for "sessions in the last week". */
private const val WEEK_MILLIS = 7L * 24 * 60 * 60 * 1_000

/**
 * Today: asks the coach for the next session and starts it.
 *
 * Starting goes through [WorkoutStarter], which saves the workout as the
 * draft before the workout screen opens. Stored workouts feed the small
 * progress card at the bottom; Progress itself has the full picture.
 */
@HiltViewModel
class TodayViewModel @Inject constructor(
    private val coachRepository: CoachRepository,
    private val coach: Coach,
    private val clock: TrainingClock,
    private val starter: WorkoutStarter,
    private val equipment: EquipmentRepository,
    history: HistoryRepository,
    @DefaultDispatcher defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {
    /** The current screen state. */
    val uiState: StateFlow<TodayUiState> =
        combine(
            coachRepository.observeState(),
            starter.observeInProgress(),
            history.observeWorkouts(),
        ) { state, inProgress, workouts ->
            if (state == null) {
                TodayUiState.Loading
            } else {
                val now = clock.currentTimeMillis()
                TodayUiState.Ready(
                    nowEpochMillis = now,
                    recommendation = coach.recommend(state.model, now),
                    hasWorkoutInProgress = inProgress,
                    sessionsLastWeek = state.model.history.count { it.finishedAtEpochMillis > now - WEEK_MILLIS },
                    sessionsPerWeek = state.model.profile.sessionsPerWeek,
                    weekReviewDue = weekBounds(now, ZoneId.systemDefault()).let { week ->
                        WeekReviews.isDue(state.model, week.lastWeekFromEpochMillis, week.thisWeekFromEpochMillis)
                    },
                    weeks = recentWeeks(workouts, now),
                    weighIn = state.model.weighIns.lastOrNull()
                        .let { last -> WeighInAsk(last?.kg, last?.atEpochMillis) }
                        .takeIf {
                            !inProgress &&
                                WeighInPrompt.isDue(state.model.weighIns, state.model.weighInAskedAtEpochMillis, now)
                        },
                )
            }
        }
            // The coach weighs every session it could offer, which is too much work for the main thread.
            .flowOn(defaultDispatcher)
            .catch { error -> if (error.isExpectedDataFailure()) emit(TodayUiState.Unavailable) else throw error }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), TodayUiState.Loading)

    /**
     * Starts the session, the lighter version when [choice] is
     * [SuggestionChoice.LIGHTER], unless a workout is already in progress, which
     * is resumed instead. [choice] is null when the coach offered nothing.
     *
     * @return True when there is a workout to open.
     */
    suspend fun start(choice: SuggestionChoice? = null): Boolean {
        val ready = uiState.value as? TodayUiState.Ready
        val session = ready?.recommendation?.let { recommendation ->
            if (choice == SuggestionChoice.LIGHTER) recommendation.suggestion?.lighter else recommendation.session
        }
        return when {
            ready == null -> false

            ready.hasWorkoutInProgress -> true

            session == null -> false

            else -> handlingDataFailures(onFailure = { false }) {
                starter.start(session, choice)
                true
            }
        }
    }

    /**
     * Answers the quick weigh-in, then starts like [start]. [kg] null means
     * skipped. Either way it's noted as asked, so it won't come back for a week.
     *
     * @return True when there is a workout to open.
     */
    suspend fun answerWeighIn(kg: Double?, choice: SuggestionChoice? = null): Boolean {
        val answered = handlingDataFailures(onFailure = { false }) {
            if (kg != null && kg.isFinite() && kg in LoadLimits.MIN_BODYWEIGHT_KG..LoadLimits.MAX_BODYWEIGHT_KG) {
                equipment.recordBodyweight(kg)
            }
            coachRepository.markShown(CoachPrompt.WEIGH_IN, clock.currentTimeMillis())
            true
        }
        return answered && start(choice)
    }

    /** Takes the rest day the coach offered. The session waits for next time. */
    fun rest() {
        viewModelScope.launch {
            handlingDataFailures(onFailure = {}) { coachRepository.recordRest(clock.currentTimeMillis()) }
        }
    }

    /** Marks the fast weight loss notice as read, so it isn't shown again this spell. */
    fun acknowledgeWeightNotice() {
        viewModelScope.launch {
            handlingDataFailures(onFailure = {
            }) { coachRepository.markShown(CoachPrompt.WEIGHT_NOTICE, clock.currentTimeMillis()) }
        }
    }
}

/** Workouts in each of the last [TODAY_WEEKS] weeks, oldest first, or empty when there were none. */
private fun recentWeeks(workouts: List<WorkoutRecord>, nowEpochMillis: Long): List<Int> =
    Progress.workoutsPerWeek(workouts, TODAY_WEEKS, nowEpochMillis).takeIf { weeks -> weeks.any { it > 0 } }.orEmpty()
