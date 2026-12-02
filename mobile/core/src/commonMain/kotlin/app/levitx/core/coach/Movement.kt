package app.levitx.core.coach

/** A part of the body a pain check-in can be about. */
public enum class BodyArea {
    /** Wrist and hand. */
    WRIST,

    /** Elbow and forearm. */
    ELBOW,

    /** Shoulder. */
    SHOULDER,

    /** Lower back. */
    LOWER_BACK,

    /** Hip. */
    HIP,

    /** Knee. */
    KNEE,

    /** Ankle and foot. */
    ANKLE,
}

/**
 * The basic movements the coach balances a plan across.
 *
 * Capability, weekly volume and recovery are all tracked per pattern, because
 * two exercises of the same pattern tire and train the same things.
 *
 * @property loads The body areas this pattern puts under load. A sore area
 *   eases off or stops every pattern that loads it.
 * @property isStrength True for the patterns trained in sets with targets
 *   that progress up a ladder: the seven main ones and the accessories.
 *   Cardio and mobility moves have a pattern so history can name them, but
 *   the coach never counts or plans them.
 * @property isAccessory True for the smaller patterns (arms, calves, side core,
 *   lateral hips, shoulder care). They progress like any ladder, but weekly
 *   targets, scoring and blocks are worked out over the seven main patterns
 *   only. The coach adds accessories to a session after choosing it, when
 *   there is time left, and focus workouts list them after the main lifts.
 *   See docs/app/COACH-ENGINE.md, "Accessories".
 */
public enum class MovementPattern(
    public val loads: Set<BodyArea>,
    public val isStrength: Boolean = true,
    public val isAccessory: Boolean = false,
) {
    /** Pulling yourself up: hangs, pull-ups. */
    VERTICAL_PULL(setOf(BodyArea.ELBOW, BodyArea.SHOULDER)),

    /** Pulling toward your chest: rows. */
    HORIZONTAL_PULL(setOf(BodyArea.ELBOW, BodyArea.SHOULDER)),

    /** Pressing overhead or down: pike push-ups, dips. */
    VERTICAL_PUSH(setOf(BodyArea.WRIST, BodyArea.ELBOW, BodyArea.SHOULDER)),

    /** Pressing away from your chest: push-ups. */
    HORIZONTAL_PUSH(setOf(BodyArea.WRIST, BodyArea.ELBOW, BodyArea.SHOULDER)),

    /** Bending the knees under load: squats, lunges. */
    SQUAT(setOf(BodyArea.KNEE, BodyArea.HIP, BodyArea.ANKLE)),

    /** Bending at the hips: bridges, single-leg deadlifts. */
    HINGE(setOf(BodyArea.LOWER_BACK, BodyArea.HIP)),

    /** Holding the trunk still or curling it: planks, hollow holds, leg raises. */
    CORE(setOf(BodyArea.LOWER_BACK)),

    /** Bending the elbow against bodyweight: curls on rings or a low bar, flexed-arm hangs. */
    BICEPS(setOf(BodyArea.ELBOW, BodyArea.SHOULDER), isAccessory = true),

    /** Straightening the elbow against bodyweight: bench dips, triceps extensions, diamond push-ups. */
    TRICEPS(setOf(BodyArea.WRIST, BodyArea.ELBOW, BodyArea.SHOULDER), isAccessory = true),

    /** Rising onto the toes: calf raises, two legs then one. */
    CALVES(setOf(BodyArea.ANKLE), isAccessory = true),

    /** Holding the trunk up sideways: side planks, Copenhagen planks. */
    SIDE_CORE(setOf(BodyArea.SHOULDER, BodyArea.HIP), isAccessory = true),

    /** Moving the legs out to the side: hip abduction, lateral lunges, Cossack squats. */
    LATERAL_HIPS(setOf(BodyArea.HIP, BodyArea.KNEE), isAccessory = true),

    /** Moving the shoulder blades well: wall slides, scapular push-ups, Y-T raises, face pulls. */
    SHOULDER_CARE(setOf(BodyArea.SHOULDER), isAccessory = true),

    /** Getting out of breath: jumping, skipping, burpees. Run as intervals, never planned by the coach. */
    CARDIO(setOf(BodyArea.KNEE, BodyArea.ANKLE), isStrength = false),

    /** Stretching and moving through range. Run as timed holds, never planned by the coach. */
    MOBILITY(emptySet(), isStrength = false),
    ;

    /** The patterns lists can walk without meeting cardio or mobility. */
    public companion object {
        /** Every pattern trained in sets on a ladder, main and accessory, in order. */
        public val strength: List<MovementPattern> = entries.filter { it.isStrength }

        /** The seven main patterns. Weekly volume, scoring and blocks are worked out over these. */
        public val main: List<MovementPattern> = strength.filterNot { it.isAccessory }

        /** The accessory patterns, in order. */
        public val accessories: List<MovementPattern> = strength.filter { it.isAccessory }
    }
}

/**
 * Kit an exercise can need. A floor and something stable to step or lean on
 * (a chair, a step, a counter) are assumed, so they aren't listed.
 */
public enum class Equipment {
    /** A bar high enough to hang from. */
    PULL_UP_BAR,

    /** A bar around waist height, for rows. */
    LOW_BAR,

    /** Parallel bars for dips. */
    DIP_BARS,

    /** Gymnastic rings. */
    RINGS,

    /** A resistance band. */
    BAND,

    /**
     * A sturdy box, step or bench of a set height, to raise the hands or feet.
     * A chair or a wall isn't kit: everyone has one.
     */
    BOX,

    /** A skipping rope. */
    JUMP_ROPE,
}
