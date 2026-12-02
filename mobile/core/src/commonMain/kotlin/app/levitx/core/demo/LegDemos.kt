package app.levitx.core.demo

/*
 * Demos for the legs: squats and lunges, hinges and bridges, calf raises and
 * the side-to-side hip work.
 */

private val STAND: Vec = floor()

/** Standing tall, arms by the sides. */
private val standing: Pose = pose(Pin.Foot(STAND), arm = Limb(4f))

/** The bottom of a full squat: hips below the knees, chest up, arms forward. */
private val squatBottom: Pose = pose(Pin.Foot(STAND), torso = 38f, arm = Limb(88f), leg = Limb(98f, -32f))

internal val bodyweightSquat: Demo = rep(standing, squatBottom, up = MOVE, down = MOVE)

internal val deepSquatHold: Demo = still(squatBottom)

/** Hips down to a chair behind, sitting lightly before standing. */
internal val squatToChair: Demo = run {
    val bottom = pose(Pin.Foot(STAND), torso = 34f, arm = Limb(85f), leg = Limb(82f, -18f))
    rep(standing, bottom, box(bottom.hip.x - 0.4f, bottom.hip.x + 0.04f, bottom.hip.y - 0.07f))
}

/** One leg squatting, the other held straight out in front. */
private fun pistolBottom(): Pose = pose(
    Pin.Foot(STAND),
    torso = 42f,
    arm = Limb(92f),
    leg = Limb(102f, -32f),
    farLeg = Limb(84f),
    feet = Feet.FLAT,
)

private val pistolTop: Pose = pose(Pin.Foot(STAND), arm = Limb(85f), leg = Limb(0f), farLeg = Limb(35f))

internal val pistolSquat: Demo = rep(pistolTop, pistolBottom())

internal val pistolToChair: Demo = run {
    val bottom = pose(Pin.Foot(STAND), torso = 36f, arm = Limb(90f), leg = Limb(86f, -20f), farLeg = Limb(80f))
    rep(pistolTop, bottom, box(bottom.hip.x - 0.4f, bottom.hip.x + 0.04f, bottom.hip.y - 0.07f))
}

/** Holding a post or door frame in front for balance. */
internal val pistolAssisted: Demo = run {
    val post = 0.62f
    val top = pose(Pin.Foot(STAND), leg = Limb(0f), farLeg = Limb(35f), hands = Vec(post, 1.0f), elbows = Bend.DOWN)
    val bottom = pose(
        Pin.Foot(STAND),
        torso = 30f,
        leg = Limb(100f, -30f),
        farLeg = Limb(84f),
        hands = Vec(post, 0.75f),
        elbows = Bend.DOWN,
    )
    rep(top, bottom, Prop.Wall(post + 0.02f, 1.6f))
}

/** One leg squatting, the back foot bent up behind, back knee lowering toward the floor. */
private fun shrimp(arms: Limb, farArm: Limb = arms, kneeDown: Boolean = false): Demo {
    val top = pose(Pin.Foot(STAND), torso = 8f, arm = arms, farArm = farArm, leg = Limb(0f), farLeg = Limb(-10f, -95f))
    val bottom = pose(
        Pin.Foot(STAND),
        torso = 30f,
        arm = arms,
        farArm = farArm,
        leg = Limb(95f, -30f),
        farLeg = Limb(-15f, -95f),
    )
    val lowered = if (kneeDown) {
        // The back knee comes right down to the floor.
        solve(60f, 130f, { thigh ->
            pose(
                Pin.Foot(STAND),
                torso = 30f,
                arm = arms,
                farArm = farArm,
                leg = Limb(thigh, -32f),
                farLeg = Limb(-15f, -95f),
            )
        }) { kotlin.math.abs(it.kneeFar.y - 0.05f) }
    } else {
        bottom
    }
    return rep(top, lowered)
}

internal val shrimpHandsForward: Demo = shrimp(Limb(88f))

internal val shrimpKneeDown: Demo = shrimp(Limb(88f), kneeDown = true)

/** The near hand forward, the far hand holding the back foot. */
internal val shrimpHoldingFoot: Demo = shrimp(Limb(80f), farArm = Limb(-25f, -60f))

/** A split stance with the front foot at [front] and the back toes at [back]; hips straight up and down. */
private fun split(front: Vec, back: Vec, low: Float, high: Float, vararg props: Prop): Demo {
    fun at(height: Float) = pose(
        Pin.Hip(Vec((front.x + back.x) / 2f - 0.05f, height)),
        torso = 4f,
        arm = Limb(4f),
        feet2 = front,
        farFoot = back,
        knees = Bend.FORWARD,
    )
    return rep(at(high), at(low), *props)
}

internal val splitSquat: Demo = split(floor(0.38f), floor(-0.5f), low = 0.5f, high = 0.82f)

internal val bulgarianSplitSquat: Demo =
    split(floor(0.42f), Vec(-0.55f, CHAIR_HEIGHT), low = 0.52f, high = 0.8f, box(-0.95f, -0.5f))

/** Feet together, then a long step back into a lunge, and back up. */
internal val reverseLunge: Demo = run {
    val front = floor(0.1f)
    val stand = pose(Pin.Foot(front), arm = Limb(4f))
    val lunge = pose(
        Pin.Hip(Vec(-0.2f, 0.5f)),
        torso = 6f,
        arm = Limb(4f),
        feet2 = front,
        farFoot = floor(-0.72f),
        knees = Bend.FORWARD,
    )
    rep(stand, lunge)
}

/** One foot on a high box, driving up to stand on it. */
internal val highStepUp: Demo = run {
    val step = Vec(0.32f, CHAIR_HEIGHT)
    val start = pose(Pin.Hip(Vec(0.02f, 0.92f)), torso = 12f, arm = Limb(10f), feet2 = step, farFoot = floor(-0.05f))
    val end = pose(Pin.Foot(step), arm = Limb(4f), farLeg = Limb(70f, -10f))
    rep(start, end, box(0.25f, 0.75f))
}

/* Hinges and bridges, lying face up: head toward -x, feet toward +x. */

/** Lying on the back, knees bent, feet flat at [feet]. Hips raised when [up]. */
private fun bridge(up: Boolean, feet: Vec = floor(0.42f), farLeg: Limb? = null): Pose = pose(
    Pin.Shoulder(Vec(-0.5f, 0.07f)),
    torso = if (up) -112f else -90f,
    neck = if (up) 22f else 0f,
    arm = Limb(90f),
    farLeg = farLeg ?: Limb(0f),
    feet = Feet.FLAT,
    feet2 = feet,
    farFoot = if (farLeg == null) feet else null,
    knees = Bend.UP,
)

internal val gluteBridge: Demo = rep(bridge(up = false), bridge(up = true))

internal val singleLegBridge: Demo =
    rep(bridge(up = false, farLeg = Limb(120f)), bridge(up = true, farLeg = Limb(100f)))

/** Shoulders on a box, hips from near the floor up to level. */
internal val hipThrust: Demo = run {
    val shoulders = Vec(-0.45f, CHAIR_HEIGHT)
    val feet = floor(0.35f)
    fun at(torso: Float) = pose(
        Pin.Shoulder(shoulders),
        torso = torso,
        neck = 90f + torso,
        arm = Limb(90f),
        feet2 = feet,
        knees = Bend.UP,
    )
    rep(at(-58f), at(-92f), box(-0.85f, -0.4f))
}

/** Heels on a sliding towel, hips up, pulling the heels in and pushing them away. */
internal val slidingLegCurl: Demo = run {
    val shoulders = Vec(-0.5f, 0.07f)
    val out =
        pose(Pin.Shoulder(shoulders), torso = -100f, neck = 10f, arm = Limb(90f), feet2 = floor(0.88f), knees = Bend.UP)
    val inn =
        pose(Pin.Shoulder(shoulders), torso = -114f, neck = 24f, arm = Limb(90f), feet2 = floor(0.4f), knees = Bend.UP)
    rep(out, inn, Prop.Slider(0.65f))
}

/** Kneeling tall, ankles held, falling forward slowly from the knees. */
private fun nordic(torso: Float, catching: Boolean = false): Pose = pose(
    Pin.Knee(Vec(0f, 0.05f)),
    torso = torso,
    arm = if (catching) Limb(70f) else Limb(55f, 150f),
    leg = Limb(-torso, -90f),
    feet = Feet.POINTED,
)

internal val nordicCurl: Demo = rep(nordic(0f), nordic(62f), up = SLOW, down = SLOW, endHold = PAUSE)

internal val nordicNegative: Demo = loop(
    Key(nordic(0f), 900, PAUSE),
    Key(nordic(70f, catching = true), SLOW, PAUSE),
)

/** Standing on one leg, hinging forward with the other leg reaching back. */
internal val singleLegDeadlift: Demo = rep(
    pose(Pin.Foot(STAND), arm = Limb(2f), farLeg = Limb(-6f)),
    pose(Pin.Foot(STAND), torso = 80f, arm = Limb(4f), leg = Limb(-5f), farLeg = Limb(-82f), feet = Feet.FLAT),
)

/* Calf raises. */

/** Heels lowered below the edge of a step, toes on it. */
private fun calf(heelHeight: Float, tiptoe: Boolean, farLeg: Limb? = null): Pose = pose(
    Pin.Foot(Vec(0f, heelHeight)),
    arm = Limb(4f),
    farLeg = farLeg ?: Limb(0f),
    feet = if (tiptoe) Feet.POINTED else Feet.FLAT,
)

private val LIFTED_FOOT = Limb(-12f, -80f)

internal val calfRaise: Demo = rep(calf(0f, false), calf(0.13f, true), up = 700, down = 700)

internal val singleLegCalfRaise: Demo =
    rep(calf(0f, false, LIFTED_FOOT), calf(0.13f, true, LIFTED_FOOT), up = 700, down = 700)

private val CALF_STEP: Prop = box(0.06f, 0.5f, STEP_HEIGHT)

internal val calfRaiseOnStep: Demo =
    rep(calf(STEP_HEIGHT - 0.05f, false), calf(STEP_HEIGHT + 0.13f, true), CALF_STEP, up = 800, down = 900)

internal val singleLegCalfRaiseOnStep: Demo = rep(
    calf(STEP_HEIGHT - 0.05f, false, LIFTED_FOOT),
    calf(STEP_HEIGHT + 0.13f, true, LIFTED_FOOT),
    CALF_STEP,
    up = 800,
    down = 900,
)

/* Side to side, seen from the front: "forward" is the figure's left. */

/** Feet wide, sitting into one leg with the other straight. */
private fun sideLunge(depth: Float, wide: Float, lean: Float): Demo {
    val near = floor(wide)
    val far = floor(-wide)
    val start =
        pose(Pin.Hip(Vec(0f, 0.8f)), arm = Limb(10f), farArm = Limb(-10f), feet2 = near, farFoot = far, front = true)
    val end = pose(
        Pin.Hip(Vec(wide * 0.55f, depth)),
        torso = lean,
        arm = Limb(40f),
        farArm = Limb(-5f),
        feet2 = near,
        farFoot = far,
        knees = Bend.FORWARD,
        front = true,
    )
    return rep(start, end, view = View.FRONT)
}

internal val lateralLunge: Demo = sideLunge(depth = 0.5f, wide = 0.48f, lean = 8f)

internal val cossackSquat: Demo = sideLunge(depth = 0.3f, wide = 0.55f, lean = 14f)

internal val cossackSupported: Demo = sideLunge(depth = 0.36f, wide = 0.55f, lean = 10f)

/** Lying on one side, seen from the front, the top leg lifting. */
private fun sideLying(topLeg: Limb): Pose = pose(
    Pin.Hip(Vec(0f, 0.12f)),
    torso = 90f,
    neck = -20f,
    arm = Limb(90f),
    farArm = Limb(-100f),
    leg = Limb(-90f),
    farLeg = topLeg,
    feet = Feet.POINTED,
    front = true,
)

internal val sideLyingLegRaise: Demo = rep(sideLying(Limb(-90f)), sideLying(Limb(-125f)), view = View.FRONT)

/** Lying on one side, knees bent, feet together, the top knee opening. */
internal val clamshell: Demo = run {
    fun at(open: Float) = pose(
        Pin.Hip(Vec(0f, 0.12f)), torso = 90f, neck = -20f, arm = Limb(90f), farArm = Limb(-100f),
        leg = Limb(-75f, -105f), farLeg = Limb(-105f - open, -80f + open * 0.4f), feet = Feet.POINTED, front = true,
    )
    rep(at(0f), at(35f), view = View.FRONT)
}
