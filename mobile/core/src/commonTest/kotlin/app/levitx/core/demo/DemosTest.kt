package app.levitx.core.demo

import app.levitx.core.coach.ExerciseCatalogue
import app.levitx.core.intervals.IntervalCatalogue
import app.levitx.core.skills.SkillCatalogue
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Every exercise has a demo, and every demo is physically sound: limbs keep
 * their length, hands and feet that should stay put do, and nothing sinks
 * through the floor. These stand in for looking at 200 animations by eye.
 */
class DemosTest {
    /** Frames checked per loop. */
    private val samples = 48

    private val allDemos: List<Pair<String, Demo>> = Demos.ids.map { it to assertNotNull(Demos.forExercise(it), it) }

    private fun Demo.frames(): List<Pose> = (0..samples).map { frameAt(cycleMillis.toLong() * it / samples) }

    @Test
    fun everyLadderExerciseGateAndMoveHasADemo() {
        val wanted = ExerciseCatalogue.all.map { it.id } +
            SkillCatalogue.all.flatMap { path -> path.gates.map { it.id } } +
            IntervalCatalogue.moves.map { it.id }
        val missing = wanted.filter { Demos.forExercise(it) == null }
        assertTrue(missing.isEmpty(), "no demo for $missing")
        // And no demo for an exercise that doesn't exist, which would mean a typo in an id.
        val unknown = Demos.ids - wanted.toSet()
        assertTrue(unknown.isEmpty(), "demos for unknown ids $unknown")
    }

    @Test
    fun anUnknownExerciseHasNoDemo() {
        assertNull(Demos.forExercise("nothing.like_this"))
    }

    @Test
    fun limbsKeepTheirLengthInEveryFrame() {
        allDemos.forEach { (id, demo) ->
            demo.frames().forEach { f ->
                fun check(a: Vec, b: Vec, length: Float, part: String) =
                    assertEquals(length, (a - b).length, LENGTH_SLACK, "$id: $part")
                check(f.hip, f.shoulder, Bones.TORSO, "torso")
                check(f.shoulderNear, f.elbowNear, Bones.UPPER_ARM, "upper arm")
                check(f.elbowNear, f.handNear, Bones.FOREARM, "forearm")
                check(f.shoulderFar, f.elbowFar, Bones.UPPER_ARM, "far upper arm")
                check(f.elbowFar, f.handFar, Bones.FOREARM, "far forearm")
                check(f.hipNear, f.kneeNear, Bones.THIGH, "thigh")
                check(f.kneeNear, f.ankleNear, Bones.SHIN, "shin")
                check(f.hipFar, f.kneeFar, Bones.THIGH, "far thigh")
                check(f.kneeFar, f.ankleFar, Bones.SHIN, "far shin")
            }
        }
    }

    @Test
    fun aHandOrFootThatStaysPutDoesSoThroughTheMove() {
        allDemos.filter { !it.second.isStill }.forEach { (id, demo) ->
            val keys = demo.keys.map { it.pose }
            fun holds(part: (Pose) -> Vec, what: String) {
                val first = part(keys.first())
                if (keys.all { (part(it) - first).length < CONTACT }) {
                    demo.frames().forEach { assertTrue((part(it) - first).length < CONTACT, "$id: $what slips") }
                }
            }
            holds({ it.handNear }, "hand")
            holds({ it.ankleNear }, "foot")
        }
    }

    @Test
    fun nothingSinksThroughTheFloor() {
        allDemos.forEach { (id, demo) ->
            demo.keys.forEach { key ->
                assertTrue(key.pose.points.minOf { it.y } > -KEY_FLOOR, "$id: a pose goes through the floor")
            }
            demo.frames().forEach { f ->
                assertTrue(f.points.minOf { it.y } > -MOVING_FLOOR, "$id: a frame goes through the floor")
            }
        }
    }

    @Test
    fun theLoopPassesThroughEveryPoseAndWraps() {
        allDemos.filter { !it.second.isStill }.forEach { (id, demo) ->
            var t = 0L
            demo.keys.indices.forEach { i ->
                val next = demo.keys[(i + 1) % demo.keys.size]
                t += next.moveMillis
                assertEquals(next.pose.hip, demo.frameAt(t).hip, "$id: key ${(i + 1) % demo.keys.size}")
                t += next.holdMillis
            }
            assertEquals(t, demo.cycleMillis.toLong(), id)
            assertEquals(demo.frameAt(250), demo.frameAt(250L + demo.cycleMillis * 3L), "$id wraps")
            assertEquals(demo.frameAt(250), demo.frameAt(250L - demo.cycleMillis), "$id wraps backwards")
        }
    }

    @Test
    fun aStillDemoNeverMoves() {
        val still = Demos.forExercise("core.plank")!!
        assertTrue(still.isStill)
        assertEquals(still.stillPose, still.frameAt(0))
        assertEquals(still.stillPose, still.frameAt(12_345))
    }

    @Test
    fun theStillPoseIsTheOneHeldLongest() {
        val pullUp = Demos.forExercise("vertical_pull.pull_up")!!
        assertEquals(pullUp.keys.maxBy { it.holdMillis }.pose, pullUp.stillPose)
    }

    @Test
    fun theLimbSolverMeetsAReachableTargetWithTrueLengths() {
        val root = Vec(0f, 0f)
        val end = Vec(0.3f, -0.4f)
        listOf(1f, -1f).forEach { side ->
            val middle = joint(root, end, 0.3f, 0.29f, side)
            assertEquals(0.3f, (middle - root).length, 1e-3f)
            assertEquals(0.29f, (end - middle).length, 1e-3f)
        }
        // The two sides are mirror images across the line.
        assertTrue(cross(end - root, joint(root, end, 0.3f, 0.29f, 1f) - root) > 0f)
        assertTrue(cross(end - root, joint(root, end, 0.3f, 0.29f, -1f) - root) < 0f)
    }

    @Test
    fun anOutOfReachTargetIsMetAsCloseAsAStraightLimbAllows() {
        val reached = reach(Vec(0f, 0f), Vec(0f, 2f), 0.59f)
        assertEquals(0.59f, reached.y, 1e-4f)
        assertEquals(0f, reached.x, 1e-4f)
    }

    @Test
    fun aPinnedPosePutsTheJointWhereThePinSays() {
        val at = Vec(0.4f, 1.1f)
        assertEquals(at, pose(Pin.Hand(at), arm = Limb(160f)).handNear)
        assertEquals(at, pose(Pin.Foot(at)).ankleNear)
        val placed = pose(Pin.Hip(Vec(0f, 0.9f)), hands = Vec(0.3f, 1.2f), elbows = Bend.DOWN)
        assertTrue((placed.handNear - Vec(0.3f, 1.2f)).length < 1e-3f)
    }

    @Test
    fun negativeTimesAreRejected() {
        val ok = runCatching { Key(pose(Pin.Foot(Vec.ZERO)), -1) }
        assertTrue(ok.isFailure)
        assertTrue(runCatching { Demo(emptyList()) }.isFailure)
    }

    private companion object {
        const val LENGTH_SLACK = 0.01f
        const val CONTACT = 0.02f

        /** A pose may tuck the toes a little under the floor line, no more. */
        const val KEY_FLOOR = 0.1f

        /** In between poses a swinging foot can brush lower for a frame or two. */
        const val MOVING_FLOOR = 0.2f
    }
}
