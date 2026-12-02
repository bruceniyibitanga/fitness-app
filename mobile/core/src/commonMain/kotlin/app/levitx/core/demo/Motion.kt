package app.levitx.core.demo

/*
 * How a demo moves: a loop of poses, each reached over some time and then
 * held. The frames in between are worked out in Tween.kt.
 */

/**
 * One pose in a demo's loop.
 *
 * @property pose The pose.
 * @property moveMillis Time to move here from the pose before. The first key's
 *   is the time to get back to it from the last one, closing the loop.
 * @property holdMillis Time spent still in this pose.
 */
public data class Key(val pose: Pose, val moveMillis: Int, val holdMillis: Int = 0) {
    init {
        require(moveMillis >= 0 && holdMillis >= 0) { "times can't be negative" }
    }
}

/** Something drawn around the figure: kit, a wall, the floor it stands on. */
public sealed interface Prop {
    /** Every point it covers, for fitting the picture to the screen. */
    public val points: List<Vec>

    /**
     * A bar seen end-on: a pull-up bar, one bar of a set of dip bars, parallettes.
     *
     * @property at Where the hands hold it.
     * @property stand True when it stands on the floor, so its upright is drawn.
     */
    public data class Bar(val at: Vec, val stand: Boolean = false) : Prop {
        override val points: List<Vec>
            get() = listOf(at, if (stand) Vec(at.x, 0f) else at)
    }

    /** A gymnastics ring at [at], hanging on a strap from [strapTop]. */
    public data class Ring(val at: Vec, val strapTop: Float) : Prop {
        override val points: List<Vec>
            get() = listOf(at, Vec(at.x, at.y + RING_RADIUS))
    }

    /** A box, bench, chair or step from [left] to [right], [height] tall. */
    public data class Box(val left: Float, val right: Float, val height: Float) : Prop {
        override val points: List<Vec>
            get() = listOf(Vec(left, 0f), Vec(right, height))
    }

    /** A wall at [x], [height] tall. */
    public data class Wall(val x: Float, val height: Float = WALL_HEIGHT) : Prop {
        override val points: List<Vec>
            get() = listOf(Vec(x, 0f), Vec(x, height))
    }

    /** A band from [anchor] to the near hand, or to the near foot when [toFoot]. */
    public data class Band(val anchor: Vec, val toFoot: Boolean = false) : Prop {
        override val points: List<Vec>
            get() = listOf(anchor)
    }

    /** A sliding cloth or towel under the heels, shown as a short line on the floor at [x]. */
    public data class Slider(val x: Float) : Prop {
        override val points: List<Vec>
            get() = listOf(Vec(x, 0f))
    }

    /** Sizes of the drawn kit. */
    public companion object {
        /** A ring's radius as drawn. */
        public const val RING_RADIUS: Float = 0.08f

        /** A wall's drawn height. */
        public const val WALL_HEIGHT: Float = 2.3f
    }
}

/** Which way the figure is seen. */
public enum class View {
    /**
     * From the side, facing right. Limbs on the far side are drawn fainter.
     */
    SIDE,

    /**
     * From the front, for moves that happen out to the sides (a lateral
     * lunge, jumping jacks, an archer pull-up). "Forward" in the pose is the
     * figure's left, and both sides are drawn the same.
     */
    FRONT,
}

/**
 * A demo: poses on a loop, with the kit around them.
 *
 * @property keys The poses, in order. One key is a still pose, for holds.
 * @property props The kit and surroundings, still while the figure moves.
 * @property view Which way the figure is seen.
 */
public data class Demo(val keys: List<Key>, val props: List<Prop> = emptyList(), val view: View = View.SIDE) {
    init {
        require(keys.isNotEmpty()) { "a demo needs a pose" }
    }

    /** One time round the loop, in milliseconds. At least 1, so a still demo still has a loop. */
    public val cycleMillis: Int =
        if (keys.size == 1) 1 else keys.sumOf { it.moveMillis + it.holdMillis }.coerceAtLeast(1)

    /** True for a still pose, a hold. */
    public val isStill: Boolean
        get() = keys.size == 1

    /** The pose to show when motion is turned off: the one held longest, the hardest point of the move. */
    public val stillPose: Pose
        get() = keys.maxBy { it.holdMillis }.pose

    /**
     * The figure at [millis] into the loop (any value; it wraps).
     */
    public fun frameAt(millis: Long): Pose = if (isStill) keys.first().pose else moving(millis)

    /** How long the step from key [i] to the next takes: the move, then the hold there. */
    private fun stepMillis(i: Int): Long = keys[(i + 1) % keys.size].let { (it.moveMillis + it.holdMillis).toLong() }

    /** The frame at [millis] of a demo with more than one pose. */
    private fun moving(millis: Long): Pose {
        // The loop runs: move to key 1, hold, move to key 2, hold, ..., move back to key 0, hold.
        // Skip whole steps until [t] falls inside one.
        var t = (millis % cycleMillis + cycleMillis) % cycleMillis
        var i = 0
        while (i < keys.size - 1 && t >= stepMillis(i)) {
            t -= stepMillis(i)
            i++
        }
        val target = keys[(i + 1) % keys.size]
        return if (t < target.moveMillis) {
            between(keys[i].pose, target.pose, ease(t.toFloat() / target.moveMillis))
        } else {
            target.pose
        }
    }
}

/** Starts and ends a move gently, the way a controlled rep looks. */
internal fun ease(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    // Smoothstep, 3c² - 2c³.
    return c * c * (1f + 2f * (1f - c))
}

internal fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

internal fun lerp(a: Vec, b: Vec, t: Float): Vec = Vec(lerp(a.x, b.x, t), lerp(a.y, b.y, t))
