package app.levitx.core.demo

/*
 * Demos for hanging and pulling: pull-ups and their steps, rows, and the
 * hanging core moves.
 */

/** Hanging from the bar with straight arms, a slight hollow so the arms read in front of the face. */
private fun hang(torso: Float = -12f, leg: Limb = Limb(10f, 3f)): Pose =
    pose(Pin.Hand(BAR_GRIP), torso = torso, arm = Limb(166f), leg = leg, feet = Feet.POINTED)

/** Chin over the bar. */
private fun pulledUp(torso: Float = -16f, leg: Limb = Limb(14f, 5f)): Pose =
    pose(Pin.Hand(BAR_GRIP), torso = torso, arm = Limb(40f, 168f), leg = leg, feet = Feet.POINTED)

/** Chest to the bar: higher, elbows driven back. */
private val chestToBar: Pose =
    pose(Pin.Hand(BAR_GRIP), torso = -18f, arm = Limb(-15f, 150f), leg = Limb(15f, 6f), feet = Feet.POINTED)

/** Shoulders pulled down from a dead hang, arms still straight but for a soft elbow. */
private val scapularPull: Pose =
    pose(Pin.Hand(BAR_GRIP), torso = -16f, arm = Limb(152f, 178f), leg = Limb(12f, 4f), feet = Feet.POINTED)

internal val deadHang: Demo = still(hang(torso = -8f, leg = Limb(6f, 1f)), bar())

internal val pullUp: Demo = rep(hang(), pulledUp(), bar())

internal val scapularPullUp: Demo = rep(hang(), scapularPull, bar(), up = 700, down = 700)

internal val negativePullUp: Demo = rep(hang(), pulledUp(), bar(), up = 700, down = SLOW, endHold = PAUSE)

internal val bandPullUp: Demo = rep(hang(), pulledUp(), bar(), Prop.Band(BAR_GRIP, toFoot = true))

internal val chestToBarPullUp: Demo = rep(hang(), chestToBar, bar())

internal val flexedArmHang: Demo = still(pulledUp(), bar())

/** Front view: hands wide on the bar, pulling up beside one hand with the other arm straight. */
private const val WIDE_GRIP = 0.42f

private fun wideHang(): Pose = pose(
    Pin.Shoulder(Vec(0f, BAR_HEIGHT - 0.53f)),
    leg = Limb(3f),
    farLeg = Limb(-3f),
    feet = Feet.POINTED,
    hands = Vec(WIDE_GRIP, BAR_HEIGHT),
    farHand = Vec(-WIDE_GRIP, BAR_HEIGHT),
    elbows = Bend.DOWN,
    front = true,
)

private fun archerTop(toward: Float): Pose = pose(
    Pin.Shoulder(Vec(WIDE_GRIP * 0.55f * toward, BAR_HEIGHT - 0.2f)),
    leg = Limb(3f),
    farLeg = Limb(-3f),
    feet = Feet.POINTED,
    hands = Vec(WIDE_GRIP, BAR_HEIGHT),
    farHand = Vec(-WIDE_GRIP, BAR_HEIGHT),
    elbows = Bend.DOWN,
    front = true,
)

internal val archerPullUp: Demo = loop(
    Key(wideHang(), MOVE, PAUSE),
    Key(archerTop(1f), MOVE, TOP_PAUSE),
    Key(wideHang(), MOVE, PAUSE),
    Key(archerTop(-1f), MOVE, TOP_PAUSE),
    props = listOf(bar()),
    view = View.FRONT,
)

internal val typewriterPullUp: Demo = loop(
    Key(wideHang(), MOVE, PAUSE),
    Key(archerTop(1f), MOVE, PAUSE),
    Key(archerTop(-1f), 1_600, PAUSE),
    props = listOf(bar()),
    view = View.FRONT,
)

/** One arm on the bar, the other down by the side, lowering slowly. */
internal val oneArmNegative: Demo = rep(
    pose(
        Pin.Hand(BAR_GRIP),
        torso = -12f,
        arm = Limb(166f),
        farArm = Limb(5f),
        leg = Limb(10f, 3f),
        feet = Feet.POINTED,
    ),
    pose(
        Pin.Hand(BAR_GRIP),
        torso = -16f,
        arm = Limb(40f, 168f),
        farArm = Limb(5f),
        leg = Limb(14f, 5f),
        feet = Feet.POINTED,
    ),
    bar(),
    up = 700,
    down = SLOW,
    endHold = PAUSE,
)

internal val hangingKneeRaise: Demo = rep(
    hang(),
    pose(Pin.Hand(BAR_GRIP), torso = -14f, arm = Limb(168f), leg = Limb(95f, 0f), feet = Feet.POINTED),
    bar(),
)

internal val hangingLegRaise: Demo = rep(
    hang(),
    pose(Pin.Hand(BAR_GRIP), torso = -20f, arm = Limb(165f), leg = Limb(92f), feet = Feet.POINTED),
    bar(),
)

internal val toesToBar: Demo = rep(
    hang(),
    pose(Pin.Hand(BAR_GRIP), torso = -55f, arm = Limb(150f), leg = Limb(170f), feet = Feet.POINTED),
    bar(),
    up = 1_100,
)

/* Rows: lying back under a bar or rings, heels on the floor, pulling the chest up. */

/** Where the heels sit for a row, the bar being found from the body. */
private val ROW_HEELS = floor(0.95f)

/** A row's bottom: body straight at [torso], arms straight up to the grip. */
private fun rowBottom(torso: Float, heels: Vec = ROW_HEELS, kneesBent: Boolean = false): Pose = pose(
    Pin.Foot(heels),
    torso = torso,
    leg = if (kneesBent) Limb(-torso + 35f, 10f) else Limb(-torso),
    arm = Limb(180f + torso * 0.05f),
    feet = Feet.FLEXED,
)

/** The grip for a row whose bottom is [bottom]: straight up the arms. */
private fun gripOver(bottom: Pose): Vec = bottom.handNear

/** A row's top: the body pivoted up on the heels, chest to the grip, elbows back. */
private fun rowTop(bottom: Pose, lift: Float, heels: Vec = ROW_HEELS, kneesBent: Boolean = false): Pose = pose(
    Pin.Foot(heels),
    torso = bottom.torso + lift,
    leg = if (kneesBent) Limb(-(bottom.torso + lift) + 35f, 10f) else Limb(-(bottom.torso + lift)),
    feet = Feet.FLEXED,
    hands = gripOver(bottom),
    elbows = Bend.DOWN,
)

private fun row(torso: Float, prop: (Vec) -> Prop, lift: Float = 14f, kneesBent: Boolean = false): Demo {
    val bottom = rowBottom(torso, kneesBent = kneesBent)
    return rep(bottom, rowTop(bottom, lift, kneesBent = kneesBent), prop(gripOver(bottom)))
}

private val lowBar: (Vec) -> Prop = { Prop.Bar(it, stand = true) }
private val rings: (Vec) -> Prop = { ring(it) }

internal val australianRow: Demo = row(-68f, lowBar)

internal val australianRowKneesBent: Demo = row(-62f, lowBar, kneesBent = true)

internal val ringRow: Demo = row(-62f, rings)

internal val ringRowUpright: Demo = row(-35f, rings, lift = 12f)

/** Heels up on a box, so the body is level with the floor. */
private fun feetRaisedRow(prop: (Vec) -> Prop): Demo {
    val heels = Vec(0.95f, CHAIR_HEIGHT)
    val bottom = rowBottom(-86f, heels)
    return rep(bottom, rowTop(bottom, 12f, heels), prop(gripOver(bottom)), box(0.85f, 1.3f))
}

internal val australianRowFeetRaised: Demo = feetRaisedRow(lowBar)

internal val ringRowFeetRaised: Demo = feetRaisedRow(rings)

/**
 * Body level and face up under the bar, knees tucked to the chest: arms
 * straight, or [rowed] with the chest up to the bar.
 */
private fun tuckLever(rowed: Boolean): Pose = pose(
    Pin.Shoulder(BAR_GRIP + if (rowed) Vec(-0.16f, -0.14f) else Vec(-0.42f, -0.42f)),
    torso = -90f,
    leg = Limb(-112f, 75f),
    feet = Feet.POINTED,
    hands = BAR_GRIP,
    elbows = Bend.DOWN,
)

internal val tuckFrontLeverRow: Demo = rep(tuckLever(rowed = false), tuckLever(rowed = true), bar())

internal val ringTuckFrontLeverRow: Demo = rep(tuckLever(rowed = false), tuckLever(rowed = true), ring(BAR_GRIP))

/** Sitting on the floor, legs out, a band round the feet, rowing the hands to the ribs. */
internal val seatedBandRow: Demo = run {
    val seat = Vec(0f, 0.1f)
    val start = pose(Pin.Hip(seat), torso = -5f, leg = Limb(88f), arm = Limb(78f), feet = Feet.FLEXED)
    val end = pose(Pin.Hip(seat), torso = -10f, leg = Limb(88f), arm = Limb(-25f, 80f), feet = Feet.FLEXED)
    rep(start, end, Prop.Band(start.toesNear))
}
