package app.levitx.core.demo

/*
 * Shorthand for writing demos, and the measurements of the kit they share.
 */

/** Height of a pull-up bar: a tall person hangs with straight arms, feet off the floor. */
internal const val BAR_HEIGHT: Float = 2.3f

/** Height of a set of dip bars. */
internal const val DIP_HEIGHT: Float = 1.15f

/** Height of a hip-high low bar or ring, for rows. */
internal const val LOW_BAR_HEIGHT: Float = 0.95f

/** A box or chair for sitting, stepping and propping hands or feet. */
internal const val CHAIR_HEIGHT: Float = 0.45f

/** A low box or step. */
internal const val STEP_HEIGHT: Float = 0.2f

/** Where rings hang from, above the top of the picture. */
internal const val STRAP_TOP: Float = 2.9f

/** The usual time for one direction of a controlled rep. */
internal const val MOVE: Int = 1_000

/** A short pause at the end of a rep. */
internal const val PAUSE: Int = 400

/** The pause at the hardest point, held a moment longer so it reads. */
internal const val TOP_PAUSE: Int = 700

/** Seconds of a slow negative: the lowering takes this long. */
internal const val SLOW: Int = 3_000

/** A pose to hold still. */
internal fun still(pose: Pose, vararg props: Prop, view: View = View.SIDE): Demo =
    Demo(listOf(Key(pose, 0)), props.toList(), view)

/**
 * A rep from [start] to [end] and back: [up] to get to [end], held for
 * [endHold], then [down] back to [start], held for [startHold].
 */
// Named arguments with defaults keep a demo readable; most calls set none of the times.
@Suppress("LongParameterList")
internal fun rep(
    start: Pose,
    end: Pose,
    vararg props: Prop,
    up: Int = MOVE,
    down: Int = MOVE,
    endHold: Int = TOP_PAUSE,
    startHold: Int = PAUSE,
    view: View = View.SIDE,
): Demo = Demo(listOf(Key(start, down, startHold), Key(end, up, endHold)), props.toList(), view)

/**
 * This two-pose rep as a slow negative: the move into the second pose takes
 * [SLOW], and getting back to the first is quick.
 */
internal fun Demo.slowDown(): Demo {
    require(keys.size == 2) { "only a two-pose rep can be slowed" }
    val (start, end) = keys
    return copy(keys = listOf(start.copy(moveMillis = 700), end.copy(moveMillis = SLOW, holdMillis = PAUSE)))
}

/** A loop through [keys] in order and back to the first. */
internal fun loop(vararg keys: Key, props: List<Prop> = emptyList(), view: View = View.SIDE): Demo =
    Demo(keys.toList(), props, view)

/** A pull-up bar overhead, at [x]. */
internal fun bar(x: Float = 0f): Prop = Prop.Bar(Vec(x, BAR_HEIGHT))

/** A ring hanging with its hand hold at [at]. */
internal fun ring(at: Vec): Prop = Prop.Ring(at, STRAP_TOP)

/** A box from [left] to [right], [height] tall. */
internal fun box(left: Float, right: Float, height: Float = CHAIR_HEIGHT): Prop = Prop.Box(left, right, height)

/** A point on the floor at [x]. */
internal fun floor(x: Float = 0f): Vec = Vec(x, 0f)

/** The pull-up bar's hand hold. */
internal val BAR_GRIP: Vec = Vec(0f, BAR_HEIGHT)

/** Steps tried when [solve] searches for an angle, in degrees. */
private const val SOLVE_STEP = 0.5f

/**
 * The pose [build] makes for the angle between [from] and [to] that [miss]
 * scores lowest. For poses fixed by where something touches (hands on the
 * floor and toes too, chest to a bar) rather than by an angle that's easy to
 * know up front. Runs once, when a demo is first asked for.
 */
internal fun solve(from: Float, to: Float, build: (Float) -> Pose, miss: (Pose) -> Float): Pose {
    var best = build(from)
    var bestMiss = miss(best)
    var angle = from
    while (angle <= to) {
        val candidate = build(angle)
        val m = miss(candidate)
        if (m < bestMiss) {
            best = candidate
            bestMiss = m
        }
        angle += SOLVE_STEP
    }
    return best
}

/** How far [a] is from [b]. */
internal fun gap(a: Vec, b: Vec): Float = (a - b).length
