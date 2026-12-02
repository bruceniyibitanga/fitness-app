package app.levitx.core.coach

/*
 * Form cues for the accessory ladders (AccessoryLadders.kt). Same rules as
 * ExerciseGuides: two or three cues, most important first, and a note only
 * for set-up or safety. Standard coaching points; they need a qualified
 * coach's review before release like the rest.
 */

/** The same guide with its first cue replaced, for a variation that differs only in how it's set up. */
private fun ExerciseGuide.setUp(cue: String): ExerciseGuide = copy(cues = listOf(cue) + cues.drop(1))

private val doorwayCurl = ExerciseGuide(
    cues = listOf(
        "Hold both sides of a door frame at chest height, feet close to the frame.",
        "Lean back on straight arms, body in one line, then curl yourself in by bending your elbows.",
        "Elbows stay up and still. Lower back slowly.",
    ),
    note = "Step your feet closer to the frame to make it harder.",
)

private val bodyweightCurl = ExerciseGuide(
    cues = listOf(
        "Underhand grip, arms straight, body in one line from heels to head.",
        "Curl your hands to your forehead by bending only at the elbows. Your elbows stay pointing forward.",
        "Lower slowly until your arms are straight again.",
    ),
    note = "The further your feet walk forward, the flatter your body and the harder it gets.",
)

private val flexedArmHang = ExerciseGuide(
    cues = listOf(
        "Underhand grip, chin over the bar, elbows tucked in.",
        "Shoulders pulled down, away from your ears.",
        "Hold still, then lower slowly when the time is up.",
    ),
    note = "Step up to the top from a box or chair. Don't jump into it.",
)

private val benchDip = ExerciseGuide(
    cues = listOf(
        "Hands on the edge of a sturdy chair, fingers forward, hips close to the edge.",
        "Bend your elbows straight back until your upper arms are level with the floor.",
        "Press back up to straight arms, shoulders down and chest up.",
    ),
    note = "Stop higher if the front of your shoulders hurts. Don't go deeper to get more reps.",
)

private val counterExtension = ExerciseGuide(
    cues = listOf(
        "Hands on a counter or table edge, shoulder width, body in one straight line.",
        "Bend only at the elbows to bring your forehead down towards your hands.",
        "Press back by straightening your arms. Your elbows stay pointing down.",
    ),
)

private val bodyweightExtension = ExerciseGuide(
    cues = listOf(
        "Overhand grip, arms straight in front, body in one straight line.",
        "Bend only at the elbows so your head goes under and past your hands.",
        "Straighten your arms to come back up. Keep your hips from sagging.",
    ),
    note = "The further your feet are from the bar or rings, the harder it gets.",
)

private val diamondPushUp = ExerciseGuide(
    cues = listOf(
        "Hands together under your chest, thumbs and index fingers touching.",
        "Lower with your elbows close to your sides until your chest nearly touches your hands.",
        "Body in one straight line throughout.",
    ),
)

private val calfRaise = ExerciseGuide(
    cues = listOf(
        "Stand tall with a hand on a wall for balance only.",
        "Rise as high onto the balls of your feet as you can and pause at the top.",
        "Lower slowly all the way down.",
    ),
)

private val calfRaiseStep = calfRaise.copy(
    cues = listOf(
        "Balls of your feet on the edge of a step, heels hanging off, a hand on a wall for balance.",
        "Let your heels sink below the step, then rise as high as you can and pause.",
        "Lower slowly. The stretch at the bottom is part of the rep.",
    ),
)

private val sidePlank = ExerciseGuide(
    cues = listOf(
        "Elbow under your shoulder, body in one straight line from head to feet.",
        "Lift your hips and keep them high. Don't let them sag towards the floor.",
        "Breathe steadily and keep your top shoulder stacked over the bottom one.",
    ),
)

private val copenhagen = ExerciseGuide(
    cues = listOf(
        "Side plank with your top leg on a chair and the bottom leg underneath it.",
        "Squeeze your top leg down into the chair to lift your hips into a straight line.",
        "Hold, keeping your hips high and your body facing straight ahead.",
    ),
    note = "It works the inner thigh hard. Start short and stop if your groin hurts.",
)

private val sideLyingRaise = ExerciseGuide(
    cues = listOf(
        "Lie on your side, bottom knee bent, top leg straight and in line with your body.",
        "Lift the top leg with the toes pointing slightly down, leading with the heel.",
        "Lower slowly without rolling your hips back.",
    ),
)

private val clamshell = ExerciseGuide(
    cues = listOf(
        "Lie on your side, knees bent, feet together and in line with your hips.",
        "Keep your feet touching and open your top knee as far as you can without rolling back.",
        "Close slowly.",
    ),
)

private val lateralLunge = ExerciseGuide(
    cues = listOf(
        "Take a wide step to the side and sit back into that hip, the other leg straight.",
        "Keep both feet flat and pointing forward, chest up.",
        "Push off the bent leg to come back to standing.",
    ),
)

private val cossack = ExerciseGuide(
    cues = listOf(
        "Wide stance. Sit all the way down over one foot while the other leg stays straight, toes up.",
        "Heel of the bent leg stays down and the knee follows the toes.",
        "Push back up and over to the other side.",
    ),
    note = "Holding a door frame or post takes some of the weight while the range comes.",
)

private val wallSlide = ExerciseGuide(
    cues = listOf(
        "Back against a wall, forearms and the backs of your hands on the wall, elbows bent.",
        "Slide your arms up as far as you can while they stay in contact with the wall.",
        "Slide back down, pulling your shoulder blades down and together.",
    ),
)

private val scapularPushUp = ExerciseGuide(
    cues = listOf(
        "Push-up position with straight arms. Your elbows don't bend.",
        "Let your chest sink between your shoulders, then push the floor away to round your upper back.",
        "Move slowly through the whole range.",
    ),
)

private val pullApart = ExerciseGuide(
    cues = listOf(
        "Hold a band in front at shoulder height, arms straight, hands shoulder width.",
        "Pull the band apart until it touches your chest, squeezing your shoulder blades together.",
        "Return slowly without letting your shoulders creep up.",
    ),
)

private val proneYT = ExerciseGuide(
    cues = listOf(
        "Lie face down, forehead on a towel, arms out in a Y with your thumbs up.",
        "Lift your arms a few centimetres by squeezing your shoulder blades down and together, then lower.",
        "Do the next rep with your arms out to the side in a T. One Y and one T make a rep.",
    ),
)

private val facePull = ExerciseGuide(
    cues = listOf(
        "Arms straight in front at face height, palms facing down.",
        "Pull your hands to either side of your face, elbows high and out.",
        "Squeeze your shoulder blades together, then return slowly.",
    ),
)

private val singleLegCalf = calfRaise.setUp(
    "Stand on one foot, the other tucked behind, a hand on a wall for balance.",
)

private val singleLegCalfStep = calfRaiseStep.setUp(
    "One foot on the edge of a step, heel hanging off, a hand on a wall.",
)

private val sidePlankKnees = sidePlank.setUp(
    "Elbow under your shoulder, knees bent, a straight line from head to knees.",
)

private val sidePlankLegRaised = sidePlank.setUp(
    "Side plank on your elbow, then lift your top leg to hip height and hold it there.",
)

private val copenhagenShort = copenhagen.setUp(
    "Side plank with your top knee on a chair, bottom leg underneath it.",
)

private val diamondFeetRaised = diamondPushUp.setUp(
    "Feet on a box, hands together under your chest in a diamond.",
)

private val cossackSupported = cossack.setUp(
    "Wide stance, holding a door frame or post in front of you.",
)

/** The guide for every accessory exercise, by [Exercise.id]. */
internal val accessoryGuides: Map<String, ExerciseGuide> = mapOf(
    "biceps.doorway_curl" to doorwayCurl,
    "biceps.bar_curl_upright" to bodyweightCurl,
    "biceps.ring_curl_upright" to bodyweightCurl,
    "biceps.flexed_arm_hang" to flexedArmHang,
    "biceps.bar_curl" to bodyweightCurl,
    "biceps.ring_curl" to bodyweightCurl,
    "biceps.bar_curl_level" to bodyweightCurl,
    "biceps.ring_curl_level" to bodyweightCurl,
    "triceps.bench_dip_bent" to benchDip,
    "triceps.counter_extension" to counterExtension,
    "triceps.bench_dip" to benchDip,
    "triceps.bar_extension_high" to bodyweightExtension,
    "triceps.ring_extension_high" to bodyweightExtension,
    "triceps.diamond" to diamondPushUp,
    "triceps.bar_extension" to bodyweightExtension,
    "triceps.ring_extension" to bodyweightExtension,
    "triceps.diamond_feet_raised" to diamondFeetRaised,
    "triceps.ring_extension_level" to bodyweightExtension,
    "calves.raise" to calfRaise,
    "calves.raise_step" to calfRaiseStep,
    "calves.single_leg" to singleLegCalf,
    "calves.single_leg_step" to singleLegCalfStep,
    "side_core.side_plank_knees" to sidePlankKnees,
    "side_core.side_plank" to sidePlank,
    "side_core.side_plank_leg_raised" to sidePlankLegRaised,
    "side_core.copenhagen_short" to copenhagenShort,
    "side_core.copenhagen" to copenhagen,
    "lateral_hips.side_lying_abduction" to sideLyingRaise,
    "lateral_hips.clamshell" to clamshell,
    "lateral_hips.lateral_lunge" to lateralLunge,
    "lateral_hips.cossack_supported" to cossackSupported,
    "lateral_hips.cossack" to cossack,
    "shoulder_care.wall_slide" to wallSlide,
    "shoulder_care.scapular_push_up" to scapularPushUp,
    "shoulder_care.band_pull_apart" to pullApart,
    "shoulder_care.prone_y_t" to proneYT,
    "shoulder_care.ring_face_pull" to facePull,
    "shoulder_care.band_face_pull" to facePull,
)
