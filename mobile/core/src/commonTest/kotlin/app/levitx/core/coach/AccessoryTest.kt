package app.levitx.core.coach

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** The accessory ladders and how sessions use them. */
class AccessoryTest {
    private val coach = Coach()

    @Test
    fun everyAccessoryHasALadderThatStartsWithoutKit() {
        MovementPattern.accessories.forEach { pattern ->
            val ladder = ExerciseCatalogue.ladder(pattern)
            assertTrue(ladder.rungs.size >= 3, "$pattern needs somewhere to go")
            assertNotNull(ladder.exerciseAt(0, emptySet()), "$pattern should start with no kit")
        }
        assertEquals(MovementPattern.strength, MovementPattern.main + MovementPattern.accessories)
        assertEquals(7, MovementPattern.main.size)
    }

    @Test
    fun accessoriesNeverAddAKitQuestion() {
        // Kit is only asked about when it opens up a pattern that has nothing to train without it.
        MovementPattern.accessories.forEach { pattern ->
            val ladder = ExerciseCatalogue.ladder(pattern)
            assertNotNull(ladder.usableRungAtOrBelow(ladder.rungs.lastIndex, emptySet()), "$pattern needs kit")
        }
    }

    @Test
    fun pullPushAndLegWorkoutsHaveAtLeastFiveExercises() {
        val model = newcomer(pullUpProfile(sessionMinutes = 60))
        listOf(WorkoutFocus.PULL, WorkoutFocus.PUSH, WorkoutFocus.LEGS).forEach { focus ->
            val session = assertNotNull(coach.workout(model, focus, atDay(0)))
            val ids = session.plans.map { it.exercise.id }
            assertTrue(ids.size >= 5, "$focus had ${ids.size}: $ids")
        }
    }

    @Test
    fun focusWorkoutsPutTheMainLiftsBeforeTheAccessories() {
        WorkoutFocus.entries.filter { focus -> focus.patterns.any { !it.isAccessory } }.forEach { focus ->
            val firstAccessory = focus.patterns.indexOfFirst { it.isAccessory }.takeIf { it >= 0 } ?: return@forEach
            val lastMainBeforeCore = focus.patterns.indexOfLast { !it.isAccessory && it != MovementPattern.CORE }
            assertTrue(lastMainBeforeCore < firstAccessory, "$focus puts an accessory before a main lift")
        }
    }

    @Test
    fun anArmsWorkoutTrainsBicepsAndTriceps() {
        val session = assertNotNull(coach.workout(newcomer(), WorkoutFocus.ARMS, atDay(0)))
        val trained = session.plans.map { it.exercise.pattern }.toSet()
        assertTrue(MovementPattern.BICEPS in trained && MovementPattern.TRICEPS in trained)
    }

    @Test
    fun theCoachAddsAccessoriesWhenThereIsTime() {
        val roomy = assertNotNull(coach.recommend(newcomer(pullUpProfile(sessionMinutes = 90)), atDay(0)).session)
        assertTrue(roomy.plans.any { it.exercise.pattern.isAccessory }, "a 90-minute session has room for extras")
        assertTrue(roomy.estimatedMinutes <= 90)
        // Extras come after everything the coach chose.
        val firstExtra = roomy.plans.indexOfFirst { it.exercise.pattern.isAccessory }
        assertTrue(roomy.plans.drop(firstExtra).all { it.exercise.pattern.isAccessory })
        assertTrue(roomy.plans.drop(firstExtra).all { it.sets.size == CoachTuning.EXTRA_SETS })
    }

    @Test
    fun extrasGoWithWhatTheSessionTrainsAndTakeTurnsLeading() {
        val pullOnly = sessionOf(hardPlan(exercise("horizontal_pull.row"), 8))
        val first = Extras.after(pullOnly, turn = 0)
        assertEquals(setOf(MovementPattern.SHOULDER_CARE, MovementPattern.BICEPS), first.toSet())
        assertNotEquals(first.first(), Extras.after(pullOnly, turn = 1).first())
        val legsOnly = sessionOf(hardPlan(exercise("squat.bodyweight"), 12))
        assertEquals(setOf(MovementPattern.CALVES, MovementPattern.LATERAL_HIPS), Extras.after(legsOnly, 0).toSet())
    }

    @Test
    fun anAccessoryTrainedYesterdayIsLeftOut() {
        val curl = exercise("biceps.doorway_curl")
        val model = coach.record(newcomer(), finished(day = 0, done(hardPlan(curl, 10), 10)))
        val session = sessionOf(hardPlan(exercise("horizontal_pull.row"), 8))
        val extended = SessionBuilder().withExtras(session, contextOn(1, model), HardRules.all)
        assertFalse(extended.plans.any { it.exercise.pattern == MovementPattern.BICEPS })
        assertTrue(extended.plans.any { it.exercise.pattern == MovementPattern.SHOULDER_CARE }, "the rest still go on")
    }

    @Test
    fun aLightSessionGetsNoExtras() {
        val light = sessionOf(hardPlan(exercise("horizontal_pull.row"), 8)).lightened()
        assertEquals(light, SessionBuilder().withExtras(light, contextOn(0, newcomer()), HardRules.all))
    }

    @Test
    fun accessoriesProgressUpTheirLadder() {
        val raise = exercise("calves.raise")
        val model = coach.record(newcomer(), finished(day = 0, done(hardPlan(raise, 20), 20)))
        val after = coach.record(model, finished(day = 3, done(hardPlan(raise, 20), 20)))
        val target = after.exercises[raise.id]?.target ?: 0
        assertTrue(after.rung(MovementPattern.CALVES) > 0 || target > raise.range.first, "topping out moves calves on")
    }
}
