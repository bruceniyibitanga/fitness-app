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

/**
 * A workout the person picks themselves from the Train tab, by the part of
 * the body it works.
 *
 * It is built from the same exercises, targets and safety rules as the
 * coach's own sessions, so picking one never means training blind: it uses
 * the person's current rung on each ladder, and anything they trained too
 * recently is eased.
 *
 * Each focus has its main lifts first, then the accessories that go with
 * them (arms on upper-body days, calves and lateral hips on leg days), then
 * core. That gives five to eight exercises, so a focus workout is a full
 * session rather than two lifts and a plank.
 *
 * @property patterns The movements it trains, in order. Order is priority:
 *   when time is short, the end is cut.
 * @property everyOption True when it trains every exercise on the person's
 *   rung of each movement, not only the usual one. Used where one exercise per
 *   movement would make too short a workout.
 */
public enum class WorkoutFocus(
    internal val patterns: List<MovementPattern>,
    internal val everyOption: Boolean = false,
) {
    /** Every main movement, like the coach's full-body sessions. */
    FULL_BODY(listOf(VERTICAL_PULL, HORIZONTAL_PUSH, SQUAT, HORIZONTAL_PULL, VERTICAL_PUSH, HINGE, CORE)),

    /** Pulling and pushing, then arms, shoulder care and core. */
    UPPER(listOf(VERTICAL_PULL, HORIZONTAL_PUSH, HORIZONTAL_PULL, VERTICAL_PUSH, BICEPS, TRICEPS, SHOULDER_CARE, CORE)),

    /** Back and biceps: both pulls, biceps, shoulder care, then core. */
    PULL(listOf(VERTICAL_PULL, HORIZONTAL_PULL, BICEPS, SHOULDER_CARE, CORE)),

    /** Chest, shoulders and triceps: both pushes, triceps, shoulder care, then core. */
    PUSH(listOf(HORIZONTAL_PUSH, VERTICAL_PUSH, TRICEPS, SHOULDER_CARE, CORE)),

    /** Squat and hinge, the side-to-side work and calves, then core. */
    LEGS(listOf(SQUAT, HINGE, LATERAL_HIPS, CALVES, CORE)),

    /** Front and side core, with every exercise on the person's rungs so there is enough to do. */
    CORE_ONLY(listOf(CORE, SIDE_CORE), everyOption = true),

    /** Biceps, triceps and shoulder care, with every exercise on the person's rungs. */
    ARMS(listOf(BICEPS, TRICEPS, SHOULDER_CARE), everyOption = true),
}
