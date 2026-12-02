package app.levitx.core.demo

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/*
 * The frames between two poses.
 *
 * An in-between frame takes the torso and head angles straight from the two
 * poses either side. The hip swings round whatever stays put (the shoulders,
 * a foot, a knee or the hands), and each limb either keeps its hand or foot
 * where it is or swings through the angles in between. Either way every limb
 * is its true length in every frame.
 */

/** The frame [t] of the way (0 to 1) from [a] to [b], with every limb its true length. */
internal fun between(a: Pose, b: Pose, t: Float): Pose = when {
    t <= 0f -> a
    t >= 1f -> b
    else -> tween(a, b, t)
}

/** A frame strictly between [a] and [b]. */
private fun tween(a: Pose, b: Pose, t: Float): Pose {
    val torso = lerp(a.torso, b.torso, t)
    val hip = hipBetween(a, b, t, torso)
    val head = lerp(a.head, b.head, t)
    val shoulder = hip + up(torso) * Bones.TORSO
    // The limb roots, before the elbows and knees are known.
    val frame = Pose(
        hip, shoulder, shoulder + up(head) * Bones.NECK, shoulder, shoulder, shoulder, shoulder,
        hip, hip, hip, hip, torso, head, if (t < HALF) a.feet else b.feet, a.front,
    )
    val sn = frame.shoulderNear
    val sf = frame.shoulderFar
    val hn = frame.hipNear
    val hf = frame.hipFar
    val armNear = limbBetween(a, b, t, sn, NEAR_ARM)
    val armFar = limbBetween(a, b, t, sf, FAR_ARM)
    val legNear = limbBetween(a, b, t, hn, NEAR_LEG)
    val legFar = limbBetween(a, b, t, hf, FAR_LEG)
    return frame.copy(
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

/**
 * One limb's middle joint and end in a frame between [a] and [b], from
 * [root]. A hand or foot that stays put in both poses (on a bar, on the
 * floor) stays put, and the limb is solved to reach it. A limb moving freely
 * swings through the angles in between instead, so an arm raised from the
 * side to the front sweeps round rather than folding up on the way.
 */
private fun limbBetween(a: Pose, b: Pose, t: Float, root: Vec, limb: LimbOf): Pair<Vec, Vec> {
    val part = limb.part
    val (first, second) = limb.bones
    val (rootA, middleA, endA) = part(a)
    val (rootB, middleB, endB) = part(b)
    if (same(endA, endB)) {
        // A contact: hold the end where it is.
        return joint(root, endA, first, second, side(a, b, part)) to reach(root, endA, first + second)
    }
    val upper = turn(heading(middleA - rootA), heading(middleB - rootB), t)
    val lower = turn(heading(endA - middleA), heading(endB - middleB), t)
    val middle = root + Vec(cos(upper), sin(upper)) * first
    return middle to middle + Vec(cos(lower), sin(lower)) * second
}

private fun heading(v: Vec): Float = atan2(v.y, v.x)

/** The angle [t] of the way from [from] to [to], the short way round. */
private fun turn(from: Float, to: Float, t: Float): Float {
    var d = to - from
    if (d > PI_F) d -= 2f * PI_F
    if (d < -PI_F) d += 2f * PI_F
    return from + d * t
}

private const val HALF = 0.5f

/** Two points closer than this are the same contact: a hand or foot that stays put. */
private const val SAME_SPOT = 0.02f

/**
 * Where the hip is in a frame between [a] and [b]. When the shoulders, a
 * foot, a knee or a hand stays put, the body swings around it, so the hip (or the shoulder) moves on
 * an arc around that contact rather than straight across. Straight across
 * would sag a push-up or pike a row in the middle of the rep.
 */
private fun hipBetween(a: Pose, b: Pose, t: Float, torso: Float): Vec = when {
    // Shoulders resting on the floor or a bench: the body hinges about them.
    same(a.shoulder, b.shoulder) -> a.shoulder - up(torso) * Bones.TORSO

    same(a.ankleNear, b.ankleNear) && same(a.ankleFar, b.ankleFar) -> around(a.ankleNear, a.hip, b.hip, t)

    same(a.kneeNear, b.kneeNear) -> around(a.kneeNear, a.hip, b.hip, t)

    same(a.handNear, b.handNear) && same(a.handFar, b.handFar) ->
        around(a.handNear, a.shoulder, b.shoulder, t) - up(torso) * Bones.TORSO

    else -> lerp(a.hip, b.hip, t)
}

private fun same(p: Vec, q: Vec): Boolean = (p - q).length < SAME_SPOT

/** The point [t] of the way from [from] to [to] on an arc around [centre]. */
private fun around(centre: Vec, from: Vec, to: Vec, t: Float): Vec {
    val u = from - centre
    val v = to - centre
    val start = atan2(u.y, u.x)
    var turn = atan2(v.y, v.x) - start
    if (turn > PI_F) turn -= 2f * PI_F
    if (turn < -PI_F) turn += 2f * PI_F
    val angle = start + turn * t
    val radius = lerp(u.length, v.length, t)
    return centre + Vec(cos(angle), sin(angle)) * radius
}

private const val PI_F = kotlin.math.PI.toFloat()

/**
 * Which side the middle joint (elbow or knee) of a limb bends to in this
 * frame, as +1 or -1 relative to the line from root to end. It comes from
 * whichever of the two poses has that limb more bent: a straight limb says
 * nothing about which way it will bend next.
 */
private fun side(a: Pose, b: Pose, part: (Pose) -> Triple<Vec, Vec, Vec>): Float {
    val bendA = offset(part(a))
    val bendB = offset(part(b))
    val bend = if (abs(bendA) >= abs(bendB)) bendA else bendB
    return if (bend >= 0f) 1f else -1f
}

/** How far the middle of a (root, middle, end) limb sits off the straight line, signed by side. */
private fun offset(limb: Triple<Vec, Vec, Vec>): Float {
    val (root, middle, end) = limb
    val d = end - root
    val length = d.length
    return if (length == 0f) 0f else cross(d * (1f / length), middle - root)
}

private val nearArm: (Pose) -> Triple<Vec, Vec, Vec> = { Triple(it.shoulderNear, it.elbowNear, it.handNear) }
private val farArm: (Pose) -> Triple<Vec, Vec, Vec> = { Triple(it.shoulderFar, it.elbowFar, it.handFar) }
private val nearLeg: (Pose) -> Triple<Vec, Vec, Vec> = { Triple(it.hipNear, it.kneeNear, it.ankleNear) }
private val farLeg: (Pose) -> Triple<Vec, Vec, Vec> = { Triple(it.hipFar, it.kneeFar, it.ankleFar) }

/** Which limb of a pose, and its two segment lengths. */
private class LimbOf(val part: (Pose) -> Triple<Vec, Vec, Vec>, val bones: Bones2)

/** A limb's two segment lengths. */
private typealias Bones2 = Pair<Float, Float>

private val ARM_BONES: Bones2 = Bones.UPPER_ARM to Bones.FOREARM
private val LEG_BONES: Bones2 = Bones.THIGH to Bones.SHIN

private val NEAR_ARM = LimbOf(nearArm, ARM_BONES)
private val FAR_ARM = LimbOf(farArm, ARM_BONES)
private val NEAR_LEG = LimbOf(nearLeg, LEG_BONES)
private val FAR_LEG = LimbOf(farLeg, LEG_BONES)
