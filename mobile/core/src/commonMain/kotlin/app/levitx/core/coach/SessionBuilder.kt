package app.levitx.core.coach

import app.levitx.core.coach.MovementPattern.BICEPS
import app.levitx.core.coach.MovementPattern.CALVES
import app.levitx.core.coach.MovementPattern.CORE
import app.levitx.core.coach.MovementPattern.HINGE
import app.levitx.core.coach.MovementPattern.HORIZONTAL_PULL
import app.levitx.core.coach.MovementPattern.HORIZONTAL_PUSH
import app.levitx.core.coach.MovementPattern.LATERAL_HIPS
import app.levitx.core.coach.MovementPattern.SHOULDER_CARE
import app.levitx.core.coach.MovementPattern.SIDE_CORE
import app.levitx.core.coach.MovementPattern.SQUAT
import app.levitx.core.coach.MovementPattern.TRICEPS
import app.levitx.core.coach.MovementPattern.VERTICAL_PULL
import app.levitx.core.coach.MovementPattern.VERTICAL_PUSH
import app.levitx.core.session.PlannedSet
import app.levitx.core.session.SessionPlanner
import app.levitx.core.skills.GateMeasure

private const val SECONDS_PER_MINUTE = 60

/**
 * The session shapes the coach chooses between, as the order patterns are
 * trained in. The skill work, when there is any, always goes first, and a
 * session is cut from the end when time is short, so order is priority.
 */
internal object SessionTemplates {
    val all: List<List<MovementPattern>> = listOf(
        listOf(VERTICAL_PULL, HORIZONTAL_PUSH, SQUAT, HORIZONTAL_PULL, VERTICAL_PUSH, HINGE, CORE),
        listOf(SQUAT, VERTICAL_PULL, HORIZONTAL_PUSH, HINGE, HORIZONTAL_PULL, VERTICAL_PUSH, CORE),
        listOf(HORIZONTAL_PUSH, VERTICAL_PULL, SQUAT, VERTICAL_PUSH, HORIZONTAL_PULL, HINGE, CORE),
        listOf(VERTICAL_PULL, HORIZONTAL_PUSH, HORIZONTAL_PULL, VERTICAL_PUSH, CORE),
        listOf(VERTICAL_PULL, HORIZONTAL_PULL, SQUAT, HINGE, CORE),
        listOf(HORIZONTAL_PUSH, VERTICAL_PUSH, SQUAT, HINGE, CORE),
        listOf(SQUAT, HINGE, CORE),
    )
}

/**
 * The accessories the coach can add after a session it chose, and what each
 * goes with: arms after pulling or pushing, calves and lateral hips after
 * legs, side core after core, shoulder care after any upper-body work.
 */
internal object Extras {
    private val goesWith: List<Pair<MovementPattern, Set<MovementPattern>>> = listOf(
        SHOULDER_CARE to setOf(VERTICAL_PULL, HORIZONTAL_PULL, VERTICAL_PUSH, HORIZONTAL_PUSH),
        BICEPS to setOf(VERTICAL_PULL, HORIZONTAL_PULL),
        TRICEPS to setOf(VERTICAL_PUSH, HORIZONTAL_PUSH),
        CALVES to setOf(SQUAT, HINGE),
        LATERAL_HIPS to setOf(SQUAT),
        SIDE_CORE to setOf(CORE),
    )

    /**
     * The accessories that go with what [session] trains, in priority order.
     * The order turns by one each [turn] (sessions done so far), so when there
     * is only time for one or two, a different one leads each session.
     */
    fun after(session: PlannedSession, turn: Int): List<MovementPattern> {
        val trained = session.plans.map { it.exercise.pattern }.toSet()
        val wanted = goesWith.filter { (_, with) -> with.any(trained::contains) }.map { it.first }
        if (wanted.isEmpty()) return wanted
        val shift = turn.mod(wanted.size)
        return wanted.drop(shift) + wanted.take(shift)
    }
}

/**
 * Builds the sessions the coach chooses between: each template with the
 * current skill work in front and without it, all as hard work and fitted to
 * the person's time. It knows nothing about safety. The hard rules decide
 * which of these may be done, and what has to be eased or dropped first.
 */
internal class SessionBuilder(private val templates: List<List<MovementPattern>> = SessionTemplates.all) {
    /** Every candidate session for [context], without duplicates. */
    fun candidates(context: CoachContext): List<PlannedSession> {
        val skill = skillPlan(context)
        return templates
            .flatMap { listOfNotNull(build(it, skill, context), skill?.let { _ -> build(it, null, context) }) }
            .distinct()
    }

    /**
     * The workout for [focus], before the safety rules: the current gate's
     * skill work first when the focus trains its movement, then the person's
     * exercises for each movement, fitted to their time.
     */
    fun focused(focus: WorkoutFocus, context: CoachContext): PlannedSession? {
        val skill = skillPlan(context)?.takeIf { context.currentGatePattern in focus.patterns }
        val ladder = focus.patterns.flatMap { pattern ->
            if (focus.everyOption) everyOptionPlans(pattern, context) else listOfNotNull(ladderPlan(pattern, context))
        }
        return fitted(listOfNotNull(skill) + ladder, context)
    }

    /**
     * [session] with accessories added at the end while there is time left
     * (see [Extras]). The coach calls this after choosing a session, so
     * accessories never change which session wins.
     *
     * Each accessory is hard work at [CoachTuning.EXTRA_SETS] sets, and is
     * only added when the session still passes every one of [rules] with it.
     * One that doesn't is left out rather than eased: it is extra. A session
     * that is all light work gets none.
     */
    fun withExtras(session: PlannedSession, context: CoachContext, rules: List<HardRule>): PlannedSession {
        if (session.isLight) return session
        var left = budgetSeconds(context) - session.plans.sumOf { it.estimatedSeconds }
        var current = session
        for (pattern in Extras.after(session, context.model.history.size)) {
            val plan = context.exerciseFor(pattern)?.let { hardPlan(it, context, CoachTuning.EXTRA_SETS) } ?: continue
            val next = PlannedSession(current.plans + plan)
            if (plan.estimatedSeconds <= left && HardRules.firstBlock(next, context, rules) == null) {
                current = next
                left -= plan.estimatedSeconds
            }
        }
        return current
    }

    private fun build(template: List<MovementPattern>, skill: ExercisePlan?, context: CoachContext): PlannedSession? =
        fitted(listOfNotNull(skill) + template.mapNotNull { ladderPlan(it, context) }, context)

    private fun fitted(wanted: List<ExercisePlan>, context: CoachContext): PlannedSession? =
        fit(wanted, budgetSeconds(context)).takeIf { it.isNotEmpty() }?.let(::PlannedSession)

    /** The seconds of training the person's session length leaves after the warm-up. */
    private fun budgetSeconds(context: CoachContext): Int =
        (context.model.profile.sessionMinutes - CoachTuning.WARM_UP_MINUTES) * SECONDS_PER_MINUTE

    /** The session's skill work: the current gate, planned the way gate sessions always are. */
    private fun skillPlan(context: CoachContext): ExercisePlan? {
        val gate = context.currentGate
        val exercise = gate?.let(SkillTraining::exerciseFor)?.takeIf { it.fits(context.model.profile.equipment) }
        return exercise?.let {
            val plan = SessionPlanner.planFor(gate, context.model.gateBests[gate.id] ?: 0)
            // A focused plan does more of the skill each session.
            val isFocused = context.model.profile.style == PlanStyle.FOCUSED
            val extra = plan.sets.filterNot { set -> set.isBestEffort }
                .take(if (isFocused) CoachTuning.FOCUSED_EXTRA_SKILL_SETS else 0)
            // An attempt stays first, while the person is fresh.
            val sets = if (plan.isAttempt) plan.sets.take(1) + extra + plan.sets.drop(1) else extra + plan.sets
            ExercisePlan(
                exercise = it,
                sets = sets,
                restSeconds = plan.restSeconds,
                repsInReserve = plan.repsInReserve,
                intensity = Intensity.HARD,
                gateId = gate.id,
                isGateAttempt = plan.isAttempt,
            )
        }
    }

    /**
     * Hard work on the person's current exercise for [pattern]: work sets at
     * their target, with the last set swapped for a best-effort set while the
     * coach is still finding their level.
     *
     * The pattern of the gate being worked on gets nothing from its ladder. The
     * gate is that pattern's training until it is passed, with or without
     * today's skill work, so the two never compete.
     */
    private fun ladderPlan(pattern: MovementPattern, context: CoachContext): ExercisePlan? =
        context.exerciseFor(pattern)?.takeIf { pattern != context.currentGatePattern }?.let { hardPlan(it, context) }

    /**
     * Hard work on every exercise on the person's rung of [pattern] they have
     * the kit for. Like [ladderPlan], nothing for the pattern of the gate being
     * worked on.
     */
    private fun everyOptionPlans(pattern: MovementPattern, context: CoachContext): List<ExercisePlan> {
        val owned = context.model.profile.equipment
        val ladder = ExerciseCatalogue.ladder(pattern)
        val rung = ladder.usableRungAtOrBelow(context.model.rung(pattern), owned)
            ?.takeIf { pattern != context.currentGatePattern }
        return rung?.let { ladder.rungs[it].options.filter { option -> option.fits(owned) } }.orEmpty()
            .map { hardPlan(it, context) }
    }

    private fun hardPlan(
        exercise: Exercise,
        context: CoachContext,
        count: Int = setsFor(exercise.pattern, context.model.profile),
    ): ExercisePlan {
        val state = context.model.exercises[exercise.id] ?: ExerciseState(target = exercise.range.first)
        val work = PlannedSet(state.target, isBestEffort = false)
        val sets = if (state.isCalibrating) {
            List(count - 1) { work } + PlannedSet(exercise.range.last, isBestEffort = true)
        } else {
            List(count) { work }
        }
        val aim = context.model.profile.aim
        return ExercisePlan(
            exercise = exercise,
            sets = sets,
            restSeconds = aim.restFor(exercise),
            repsInReserve = aim.repsInReserve,
            intensity = Intensity.HARD,
            // What the kit can make now: weight that has gone since (a vest sold) is dropped, never made up.
            addedKg = LoadProgression.available(exercise, state.addedKg, context.model.profile.loadKit),
            slowLowerSeconds = CoachTuning.SLOW_LOWER_SECONDS.takeIf {
                state.slowLowering && exercise.allowsSlowLowering
            },
        )
    }

    /** A focused plan gives patterns that have nothing to do with the goal the fewest sets. */
    private fun setsFor(pattern: MovementPattern, profile: CoachProfile): Int {
        val holdSteady = profile.style == PlanStyle.FOCUSED &&
            profile.goalPath != null &&
            VolumeTargets.roleOf(pattern, profile) == PatternRole.OTHER
        return if (holdSteady) CoachTuning.MIN_SETS_PER_EXERCISE else CoachTuning.SETS_PER_EXERCISE
    }

    /**
     * Takes exercises from the front of [wanted] until [budgetSeconds] runs out,
     * cutting one to fewer sets if that makes it fit. A session always gets its
     * first exercise, even when the person's time is shorter than that.
     */
    private fun fit(wanted: List<ExercisePlan>, budgetSeconds: Int): List<ExercisePlan> {
        val chosen = mutableListOf<ExercisePlan>()
        var left = budgetSeconds
        for (plan in wanted) {
            val short = plan.trimmedTo(CoachTuning.MIN_SETS_PER_EXERCISE)
            val fitted = listOf(plan, short).firstOrNull { it.estimatedSeconds <= left } ?: break
            chosen += fitted
            left -= fitted.estimatedSeconds
        }
        return chosen.ifEmpty { wanted.take(1).map { it.trimmedTo(CoachTuning.MIN_SETS_PER_EXERCISE) } }
    }
}
