package app.levitx.core.coach

import app.levitx.core.coach.Equipment.BAND
import app.levitx.core.coach.Equipment.BOX
import app.levitx.core.coach.Equipment.LOW_BAR
import app.levitx.core.coach.Equipment.PULL_UP_BAR
import app.levitx.core.coach.Equipment.RINGS
import app.levitx.core.coach.MovementPattern.BICEPS
import app.levitx.core.coach.MovementPattern.CALVES
import app.levitx.core.coach.MovementPattern.HORIZONTAL_PUSH
import app.levitx.core.coach.MovementPattern.LATERAL_HIPS
import app.levitx.core.coach.MovementPattern.SHOULDER_CARE
import app.levitx.core.coach.MovementPattern.SIDE_CORE
import app.levitx.core.coach.MovementPattern.TRICEPS
import app.levitx.core.coach.MovementPattern.VERTICAL_PULL
import app.levitx.core.coach.MovementPattern.VERTICAL_PUSH

/**
 * The accessory ladders: arms, calves, side core, lateral hips and shoulder
 * care. They fill out sessions after the main lifts (see
 * [MovementPattern.isAccessory]).
 *
 * The same rules as the main ladders apply:
 * - The first rung of every ladder needs no kit, so an accessory never adds
 *   a kit question at setup.
 * - Options on one rung are alternatives at the same level, usually the same
 *   movement on different kit.
 * - For curls and triceps extensions a steeper body is easier and a flatter
 *   one harder, the same principle as the row ladder.
 * - Rungs are only ever added at the top of a ladder or as another option on
 *   a rung, so a rung someone has stored keeps its meaning.
 *
 * docs/app/COACH-ENGINE.md lists what each exercise was checked against.
 * Like the rest of the catalogue, it needs a qualified coach's review before
 * release.
 */
internal object AccessoryLadders {
    private val biceps = Ladder(
        BICEPS,
        listOf(
            Rung(listOf(reps("biceps.doorway_curl", "Doorway curl", BICEPS, 8..15))),
            Rung(
                listOf(
                    curl("biceps.bar_curl_upright", "Low-bar curl, standing tall", 8..12, LOW_BAR),
                    curl("biceps.ring_curl_upright", "Ring curl, standing tall", 8..12, RINGS),
                    hold("biceps.flexed_arm_hang", "Flexed-arm hang", BICEPS, 10..30, setOf(PULL_UP_BAR))
                        .alsoTraining(VERTICAL_PULL),
                ),
            ),
            Rung(
                listOf(
                    curl("biceps.bar_curl", "Low-bar curl", 6..12, LOW_BAR),
                    curl("biceps.ring_curl", "Ring curl", 6..12, RINGS),
                ),
            ),
            Rung(
                listOf(
                    curl("biceps.bar_curl_level", "Low-bar curl, nearly level", 5..10, LOW_BAR),
                    curl("biceps.ring_curl_level", "Ring curl, nearly level", 5..10, RINGS),
                ),
            ),
        ),
    )

    private val triceps = Ladder(
        TRICEPS,
        listOf(
            Rung(
                listOf(
                    reps("triceps.bench_dip_bent", "Bench dip, knees bent", TRICEPS, 8..15)
                        .alsoTraining(VERTICAL_PUSH),
                    reps("triceps.counter_extension", "Triceps extension on a counter", TRICEPS, 8..15),
                ),
            ),
            Rung(
                listOf(
                    reps("triceps.bench_dip", "Bench dip, legs straight", TRICEPS, 8..15)
                        .alsoTraining(VERTICAL_PUSH),
                    extension("triceps.bar_extension_high", "Low-bar triceps extension, hip-high bar", 8..12, LOW_BAR),
                    extension("triceps.ring_extension_high", "Ring triceps extension, standing tall", 8..12, RINGS),
                ),
            ),
            Rung(
                listOf(
                    reps("triceps.diamond", "Diamond push-up", TRICEPS, 6..12).alsoTraining(HORIZONTAL_PUSH),
                    extension("triceps.bar_extension", "Low-bar triceps extension", 6..12, LOW_BAR),
                    extension("triceps.ring_extension", "Ring triceps extension", 6..12, RINGS),
                ),
            ),
            Rung(
                listOf(
                    reps("triceps.diamond_feet_raised", "Diamond push-up, feet raised", TRICEPS, 6..12, setOf(BOX))
                        .alsoTraining(HORIZONTAL_PUSH),
                    extension("triceps.ring_extension_level", "Ring triceps extension, nearly level", 5..10, RINGS),
                ),
            ),
        ),
    )

    private val calves = Ladder(
        CALVES,
        listOf(
            Rung(listOf(reps("calves.raise", "Calf raise", CALVES, 12..20).wearing())),
            Rung(listOf(reps("calves.raise_step", "Calf raise on a step", CALVES, 12..20).wearing())),
            Rung(listOf(reps("calves.single_leg", "Single-leg calf raise", CALVES, 8..15).perSide().wearing())),
            Rung(
                listOf(
                    reps("calves.single_leg_step", "Single-leg calf raise on a step", CALVES, 8..15)
                        .perSide()
                        .wearing(),
                ),
            ),
        ),
    )

    private val sideCore = Ladder(
        SIDE_CORE,
        listOf(
            Rung(listOf(sideHold("side_core.side_plank_knees", "Side plank on your knees", 15..30))),
            Rung(listOf(sideHold("side_core.side_plank", "Side plank", 20..45))),
            Rung(listOf(sideHold("side_core.side_plank_leg_raised", "Side plank, top leg raised", 15..30))),
            Rung(listOf(sideHold("side_core.copenhagen_short", "Copenhagen plank, knee on a chair", 10..30))),
            Rung(listOf(sideHold("side_core.copenhagen", "Copenhagen plank, foot on a chair", 10..30))),
        ),
    )

    private val lateralHips = Ladder(
        LATERAL_HIPS,
        listOf(
            Rung(
                listOf(
                    reps("lateral_hips.side_lying_abduction", "Side-lying leg raise", LATERAL_HIPS, 12..20).perSide(),
                    reps("lateral_hips.clamshell", "Clamshell", LATERAL_HIPS, 12..20).perSide(),
                ),
            ),
            Rung(listOf(reps("lateral_hips.lateral_lunge", "Lateral lunge", LATERAL_HIPS, 8..12).perSide().wearing())),
            Rung(
                listOf(
                    reps("lateral_hips.cossack_supported", "Cossack squat, holding a support", LATERAL_HIPS, 6..10)
                        .perSide(),
                ),
            ),
            Rung(listOf(reps("lateral_hips.cossack", "Cossack squat", LATERAL_HIPS, 6..10).perSide())),
        ),
    )

    private val shoulderCare = Ladder(
        SHOULDER_CARE,
        listOf(
            Rung(listOf(reps("shoulder_care.wall_slide", "Wall slide", SHOULDER_CARE, 8..15))),
            Rung(
                listOf(
                    reps("shoulder_care.scapular_push_up", "Scapular push-up", SHOULDER_CARE, 8..15),
                    reps("shoulder_care.band_pull_apart", "Band pull-apart", SHOULDER_CARE, 12..20, setOf(BAND)),
                ),
            ),
            Rung(
                listOf(
                    reps("shoulder_care.prone_y_t", "Prone Y-T raise", SHOULDER_CARE, 8..12),
                    reps("shoulder_care.ring_face_pull", "Ring face pull", SHOULDER_CARE, 10..15, setOf(RINGS)),
                    reps("shoulder_care.band_face_pull", "Band face pull", SHOULDER_CARE, 10..15, setOf(BAND)),
                ),
            ),
        ),
    )

    /** Every accessory ladder, in [MovementPattern] order. */
    val all: List<Ladder> = listOf(biceps, triceps, calves, sideCore, lateralHips, shoulderCare)
}

/** A bodyweight curl on [kit]: rings or a low bar, with the body steeper or flatter. */
private fun curl(id: String, name: String, range: IntRange, kit: Equipment): Exercise =
    reps(id, name, BICEPS, range, setOf(kit))

/** A bodyweight triceps extension on [kit]: rings or a low bar, with the body steeper or flatter. */
private fun extension(id: String, name: String, range: IntRange, kit: Equipment): Exercise =
    reps(id, name, TRICEPS, range, setOf(kit))

/** A side-core hold, done once on each side. */
private fun sideHold(id: String, name: String, range: IntRange): Exercise = hold(id, name, SIDE_CORE, range).perSide()
