package app.levitx.core.demo

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/*
 * The figure in an exercise demo, seen from the side.
 *
 * Units are metres for an average adult, y up, the floor at y = 0, and the
 * figure facing +x. Every pose is built from segment angles (forward
 * kinematics), so limbs are always their true length in a pose; frames in
 * between are solved back to those lengths (see Motion.kt), so a hand on a
 * bar stays on the bar while the body moves.
 *
 * Angles are in degrees and absolute, not relative to the parent segment,
 * which keeps poses easy to read: 0 is straight down for a limb, 90 points
 * the way the figure faces, 180 is straight up. The torso is the other way
 * round, since it's usually upright: 0 is straight up, 90 is lying face
 * forward.
 */

/**
 * A point or a direction, in metres.
 *
 * @property x Across, positive the way the figure faces.
 * @property y Up from the floor.
 */
public data class Vec(val x: Float, val y: Float) {
    /** The sum. */
    public operator fun plus(other: Vec): Vec = Vec(x + other.x, y + other.y)

    /** The difference. */
    public operator fun minus(other: Vec): Vec = Vec(x - other.x, y - other.y)

    /** Scaled by [k]. */
    public operator fun times(k: Float): Vec = Vec(x * k, y * k)

    /** Length. */
    public val length: Float
        get() = hypot(x, y)

    /** Shared values. */
    public companion object {
        /** The origin. */
        public val ZERO: Vec = Vec(0f, 0f)
    }
}

/** The figure's segment lengths, in metres, for an adult about 1.75 m tall. */
public object Bones {
    /** Hip to shoulder. */
    public const val TORSO: Float = 0.52f

    /** Shoulder to the middle of the head. */
    public const val NECK: Float = 0.19f

    /** Radius of the head. */
    public const val HEAD: Float = 0.105f

    /** Shoulder to elbow. */
    public const val UPPER_ARM: Float = 0.30f

    /** Elbow to the hand. */
    public const val FOREARM: Float = 0.29f

    /** Hip to knee. */
    public const val THIGH: Float = 0.44f

    /** Knee to ankle. */
    public const val SHIN: Float = 0.43f

    /** Ankle to toes. */
    public const val FOOT: Float = 0.15f

    /** Half the width of the shoulders, for a figure seen from the front. */
    public const val HALF_SHOULDERS: Float = 0.17f

    /** Half the width of the hips, for a figure seen from the front. */
    public const val HALF_HIPS: Float = 0.1f

    /** The whole arm, straight. */
    public const val ARM: Float = UPPER_ARM + FOREARM

    /** The whole leg, straight. */
    public const val LEG: Float = THIGH + SHIN
}

/**
 * Where one limb's two segments point, as absolute angles (0 down, 90
 * forward, 180 up).
 *
 * @property upper The upper arm or thigh.
 * @property lower The forearm or shin.
 */
public data class Limb(val upper: Float, val lower: Float = upper)

/** Which joint a pose is placed by, and where it goes. */
public sealed interface Pin {
    /** The point the joint is placed on. */
    public val at: Vec

    /** The near foot's ankle. */
    public data class Foot(override val at: Vec) : Pin

    /** The far foot's ankle. */
    public data class FarFoot(override val at: Vec) : Pin

    /** The near hand. */
    public data class Hand(override val at: Vec) : Pin

    /** The hip. */
    public data class Hip(override val at: Vec) : Pin

    /** The shoulder. */
    public data class Shoulder(override val at: Vec) : Pin

    /** The near knee. */
    public data class Knee(override val at: Vec) : Pin
}

/** How the feet sit. */
public enum class Feet {
    /** Flat on the floor, toes forward: standing, squatting, lunging. */
    FLAT,

    /** Pointed along the shins: hanging, on tiptoe, kicking. */
    POINTED,

    /** At a right angle to the shins: toes tucked under in a plank or push-up. */
    FLEXED,
}

/**
 * Which way an elbow or knee bends when a hand or foot is placed by its
 * position rather than by angles.
 */
public enum class Bend {
    /** Toward the figure's back (-x): elbows in a push-up, knees in a kneel. */
    BACK,

    /** Toward the way it faces (+x): knees in a squat. */
    FORWARD,

    /** Up: elbows in a row or a curl seen side-on from below. */
    UP,

    /** Down: elbows in a pull-up, knees when hanging. */
    DOWN,
}

/**
 * One drawn pose: every joint's position, and the angles the in-between
 * frames are worked out from.
 *
 * "Near" limbs are on the viewer's side and drawn on top; "far" ones are
 * behind the body and drawn fainter.
 *
 * @property hip The middle of the hips.
 * @property shoulder The middle of the shoulders.
 * @property headCentre The middle of the head.
 * @property elbowNear The near elbow.
 * @property handNear The near hand.
 * @property elbowFar The far elbow.
 * @property handFar The far hand.
 * @property kneeNear The near knee.
 * @property ankleNear The near ankle.
 * @property kneeFar The far knee.
 * @property ankleFar The far ankle.
 * @property torso The torso's angle (0 up, 90 face forward), kept as authored
 *   so a turn past upside down interpolates the way it was meant to.
 * @property head The head's angle, the same way.
 * @property feet How the feet sit.
 * @property front True for a figure seen from the front, whose arms and legs
 *   start a shoulder's and a hip's width either side of the middle.
 */
public data class Pose(
    val hip: Vec,
    val shoulder: Vec,
    val headCentre: Vec,
    val elbowNear: Vec,
    val handNear: Vec,
    val elbowFar: Vec,
    val handFar: Vec,
    val kneeNear: Vec,
    val ankleNear: Vec,
    val kneeFar: Vec,
    val ankleFar: Vec,
    val torso: Float,
    val head: Float,
    val feet: Feet,
    val front: Boolean = false,
) {
    /** Where the near arm starts. */
    val shoulderNear: Vec
        get() = shoulder + across(torso) * if (front) Bones.HALF_SHOULDERS else 0f

    /** Where the far arm starts. */
    val shoulderFar: Vec
        get() = shoulder - across(torso) * if (front) Bones.HALF_SHOULDERS else 0f

    /** Where the near leg starts. */
    val hipNear: Vec
        get() = hip + across(torso) * if (front) Bones.HALF_HIPS else 0f

    /** Where the far leg starts. */
    val hipFar: Vec
        get() = hip - across(torso) * if (front) Bones.HALF_HIPS else 0f

    /** The near foot's toes. Seen from the front, flat feet turn out a little, each to its own side. */
    val toesNear: Vec
        get() = if (front && feet == Feet.FLAT) ankleNear + Vec(FRONT_FOOT, 0f) else toes(kneeNear, ankleNear, feet)

    /** The far foot's toes. */
    val toesFar: Vec
        get() = if (front && feet == Feet.FLAT) ankleFar - Vec(FRONT_FOOT, 0f) else toes(kneeFar, ankleFar, feet)

    /** Every point drawn, for fitting the picture to the screen. */
    val points: List<Vec>
        get() = listOf(
            hip, shoulder, elbowNear, handNear, elbowFar, handFar,
            kneeNear, ankleNear, kneeFar, ankleFar, toesNear, toesFar,
            headCentre + Vec(Bones.HEAD, Bones.HEAD), headCentre - Vec(Bones.HEAD, Bones.HEAD),
        )

    /** This pose moved by [by]. */
    public fun shifted(by: Vec): Pose = copy(
        hip = hip + by,
        shoulder = shoulder + by,
        headCentre = headCentre + by,
        elbowNear = elbowNear + by,
        handNear = handNear + by,
        elbowFar = elbowFar + by,
        handFar = handFar + by,
        kneeNear = kneeNear + by,
        ankleNear = ankleNear + by,
        kneeFar = kneeFar + by,
        ankleFar = ankleFar + by,
    )
}

/**
 * Builds a pose from segment angles, then places it so the [pin]ned joint
 * lands where the pin says.
 *
 * @param torso Torso angle: 0 upright, 90 lying face forward, negative leaning back.
 * @param neck Head angle relative to the torso. Positive tips the chin forward.
 * @param arm Both arms, unless [farArm] says otherwise.
 * @param farArm The far arm, when it differs.
 * @param leg Both legs, unless [farLeg] says otherwise.
 * @param farLeg The far leg, when it differs.
 * @param hands Where to put both hands, overriding the arm angles, with the
 *   elbows bent toward [elbows]. For a hand that has to be on a bar or the
 *   floor whatever the body does.
 * @param farHand Where to put the far hand, when it differs from [hands].
 * @param feet2 Where to put both ankles, overriding the leg angles, with the knees bent toward [knees].
 * @param farFoot Where to put the far ankle, when it differs from [feet2].
 * @param front True to build the figure as seen from the front (see [View.FRONT]).
 */
// Named arguments with defaults are what keep a pose readable in the demo files;
// most calls set three or four of these.
@Suppress("LongParameterList")
public fun pose(
    pin: Pin,
    torso: Float = 0f,
    neck: Float = 0f,
    arm: Limb = Limb(0f),
    farArm: Limb = arm,
    leg: Limb = Limb(0f),
    farLeg: Limb = leg,
    feet: Feet = Feet.FLAT,
    hands: Vec? = null,
    farHand: Vec? = hands,
    elbows: Bend = Bend.BACK,
    feet2: Vec? = null,
    farFoot: Vec? = feet2,
    knees: Bend = Bend.FORWARD,
    front: Boolean = false,
): Pose {
    val hip = Vec.ZERO
    val shoulder = hip + up(torso) * Bones.TORSO
    val head = torso + neck
    val spreadArms = across(torso) * if (front) Bones.HALF_SHOULDERS else 0f
    val spreadLegs = across(torso) * if (front) Bones.HALF_HIPS else 0f
    val elbowNear = shoulder + spreadArms + limb(arm.upper) * Bones.UPPER_ARM
    val elbowFar = shoulder - spreadArms + limb(farArm.upper) * Bones.UPPER_ARM
    val kneeNear = hip + spreadLegs + limb(leg.upper) * Bones.THIGH
    val kneeFar = hip - spreadLegs + limb(farLeg.upper) * Bones.THIGH
    val built = Pose(
        hip = hip,
        shoulder = shoulder,
        headCentre = shoulder + up(head) * Bones.NECK,
        elbowNear = elbowNear,
        handNear = elbowNear + limb(arm.lower) * Bones.FOREARM,
        elbowFar = elbowFar,
        handFar = elbowFar + limb(farArm.lower) * Bones.FOREARM,
        kneeNear = kneeNear,
        ankleNear = kneeNear + limb(leg.lower) * Bones.SHIN,
        kneeFar = kneeFar,
        ankleFar = kneeFar + limb(farLeg.lower) * Bones.SHIN,
        torso = torso,
        head = head,
        feet = feet,
        front = front,
    )
    val pinned = when (pin) {
        is Pin.Foot -> built.ankleNear
        is Pin.FarFoot -> built.ankleFar
        is Pin.Hand -> built.handNear
        is Pin.Hip -> built.hip
        is Pin.Shoulder -> built.shoulder
        is Pin.Knee -> built.kneeNear
    }
    return built.shifted(pin.at - pinned).placing(Reach(hands, farHand, elbows), Reach(feet2, farFoot, knees))
}

/** Where a pair of hands or feet are placed, if they are, and which way their elbows or knees bend. */
private data class Reach(val near: Vec?, val far: Vec?, val bend: Bend)

/** This pose with hands and feet moved to the points [arms] and [legs] give, the limbs solved to reach them. */
private fun Pose.placing(arms: Reach, legs: Reach): Pose {
    val armNear =
        solveLimb(shoulderNear, arms.near, arms.bend, Bones.UPPER_ARM, Bones.FOREARM) ?: (elbowNear to handNear)
    val armFar = solveLimb(shoulderFar, arms.far, arms.bend, Bones.UPPER_ARM, Bones.FOREARM) ?: (elbowFar to handFar)
    val legNear = solveLimb(hipNear, legs.near, legs.bend, Bones.THIGH, Bones.SHIN) ?: (kneeNear to ankleNear)
    val legFar = solveLimb(hipFar, legs.far, legs.bend, Bones.THIGH, Bones.SHIN) ?: (kneeFar to ankleFar)
    return copy(
        elbowNear = armNear.first,
        handNear = armNear.second,
        elbowFar = armFar.first,
        handFar = armFar.second,
        kneeNear = legNear.first,
        ankleNear = legNear.second,
        kneeFar = legFar.first,
        ankleFar = legFar.second,
    )
}

/** The middle joint and end of a limb from [root] reaching for [target], or null when there's no target. */
private fun solveLimb(root: Vec, target: Vec?, bend: Bend, first: Float, second: Float): Pair<Vec, Vec>? =
    target?.let { joint(root, it, first, second, sideOf(root, it, bend)) to reach(root, it, first + second) }

/** The side of the line from [root] to [end] that a joint bending toward [bend] is on: +1 left, -1 right. */
private fun sideOf(root: Vec, end: Vec, bend: Bend): Float = if (cross(end - root, bend.direction) >= 0f) 1f else -1f

/** The way a joint bending toward this points. */
private val Bend.direction: Vec
    get() = when (this) {
        Bend.BACK -> Vec(-1f, 0f)
        Bend.FORWARD -> Vec(1f, 0f)
        Bend.UP -> Vec(0f, 1f)
        Bend.DOWN -> Vec(0f, -1f)
    }

/** How far a flat foot shows past the ankle from the front. */
private const val FRONT_FOOT = 0.07f

private const val DEGREES_TO_RADIANS = PI.toFloat() / 180f

/** The direction a limb segment at [degrees] points: 0 down, 90 forward, 180 up. */
internal fun limb(degrees: Float): Vec {
    val r = degrees * DEGREES_TO_RADIANS
    return Vec(sin(r), -cos(r))
}

/** Square to a torso at [degrees], pointing the way the figure faces when upright. */
internal fun across(degrees: Float): Vec {
    val r = degrees * DEGREES_TO_RADIANS
    return Vec(cos(r), -sin(r))
}

/** The direction a torso or head at [degrees] points: 0 up, 90 forward. */
internal fun up(degrees: Float): Vec {
    val r = degrees * DEGREES_TO_RADIANS
    return Vec(sin(r), cos(r))
}

/** Where the toes are, for feet that sit as [feet] says. */
private fun toes(knee: Vec, ankle: Vec, feet: Feet): Vec {
    val shin = ankle - knee
    val length = shin.length
    if (feet == Feet.FLAT || length == 0f) return ankle + Vec(Bones.FOOT, 0f)
    val along = shin * (1f / length)
    // A right angle to the shin, on the side the figure faces when standing.
    val across = Vec(-along.y, along.x)
    return ankle + (if (feet == Feet.POINTED) along else across) * Bones.FOOT
}
