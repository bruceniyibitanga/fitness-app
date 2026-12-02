package app.levitx.core.demo

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/*
 * Two-segment limbs: placing an elbow or knee so the hand or foot lands on a
 * point, with both segments their true length.
 */

/** [target], or the nearest point to it [length] from [root]. */
internal fun reach(root: Vec, target: Vec, length: Float): Vec {
    val d = target - root
    val distance = d.length
    return if (distance <= length || distance == 0f) target else root + d * (length / distance)
}

/**
 * The middle joint (elbow or knee) of a two-segment limb from [root] to
 * [end], with segments [first] and [second] long, bent to [side]: +1 to the
 * left of the line from root to end, -1 to the right.
 */
internal fun joint(root: Vec, end: Vec, first: Float, second: Float, side: Float): Vec {
    val d = end - root
    val distance = min(d.length, first + second - REACH_SLACK).coerceAtLeast(abs(first - second) + REACH_SLACK)
    val dirLength = d.length
    val dir = if (dirLength == 0f) Vec(0f, -1f) else d * (1f / dirLength)
    // Law of cosines: how far along root-to-end the joint sits, and how far off the line.
    val along = (first * first - second * second + distance * distance) / (2f * distance)
    val off = sqrt(max(0f, first * first - along * along))
    val normal = Vec(-dir.y, dir.x)
    return root + dir * along + normal * (off * side)
}

/** Keeps the solved limb from being exactly straight or folded flat, where the maths has no clear answer. */
private const val REACH_SLACK = 0.0005f

internal fun cross(a: Vec, b: Vec): Float = a.x * b.y - a.y * b.x
