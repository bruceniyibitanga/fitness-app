package app.levitx.core.demo

/*
 * Demos for the skill paths that aren't already in the ladders: levers,
 * planche work, handstands, the muscle-up and one-arm work.
 */

/* On the bar. */

/** Straight-armed support above the bar, the top of a muscle-up. */
private val overBar: Pose =
    pose(Pin.Hand(BAR_GRIP), torso = 8f, arm = Limb(-8f), leg = Limb(-4f, -10f), feet = Feet.POINTED)

/** Shoulders down to the bar, leaning over it, elbows back: the bottom of a straight-bar dip. */
private val overBarLow: Pose =
    pose(Pin.Hand(BAR_GRIP), torso = 32f, arm = Limb(-85f, 15f), leg = Limb(4f, -12f), feet = Feet.POINTED)

internal val straightBarDip: Demo = rep(overBar, overBarLow, bar())

internal val muscleUp: Demo = run {
    val hang = pose(Pin.Hand(BAR_GRIP), torso = -14f, arm = Limb(166f), leg = Limb(14f, 4f), feet = Feet.POINTED)
    val pulled =
        pose(Pin.Hand(BAR_GRIP), torso = -22f, arm = Limb(-20f, 150f), leg = Limb(22f, 8f), feet = Feet.POINTED)
    loop(
        Key(hang, 900, PAUSE),
        Key(pulled, 700, 100),
        Key(overBarLow, 500, 100),
        Key(overBar, 700, TOP_PAUSE),
        props = listOf(bar()),
    )
}

internal val oneArmHang: Demo = still(
    pose(Pin.Hand(BAR_GRIP), torso = -6f, arm = Limb(172f), farArm = Limb(8f), leg = Limb(6f, 2f), feet = Feet.POINTED),
    bar(),
)

internal val oneArmPullUp: Demo = rep(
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
    up = 1_400,
)

/* Back levers: face down under the bar, arms straight behind. */

private fun backLever(leg: Limb, farLeg: Limb = leg, torso: Float = 90f): Pose =
    pose(Pin.Hand(BAR_GRIP), torso = torso, arm = Limb(-152f), leg = leg, farLeg = farLeg, feet = Feet.POINTED)

internal val backLeverFull: Demo = still(backLever(Limb(-90f)), bar())
internal val backLeverStraddle: Demo = still(backLever(Limb(-90f), Limb(-100f)), bar())
internal val backLeverTuck: Demo = still(backLever(Limb(40f, -80f)), bar())
internal val backLeverAdvancedTuck: Demo = still(backLever(Limb(-30f, 40f)), bar())

/** Hanging below the bar with the arms straight up behind the back. */
private val germanHang: Pose =
    pose(Pin.Hand(BAR_GRIP), torso = 30f, arm = Limb(-165f), leg = Limb(-30f, -10f), feet = Feet.POINTED)

internal val germanHangHold: Demo = still(germanHang, bar())

/** From a hang, knees up and over backwards into a German hang, and back. */
internal val skinTheCat: Demo = run {
    val hang = pose(Pin.Hand(BAR_GRIP), torso = -8f, arm = Limb(172f), leg = Limb(6f, 2f), feet = Feet.POINTED)
    val inverted = pose(Pin.Hand(BAR_GRIP), torso = -170f, arm = Limb(178f), leg = Limb(150f, 20f), feet = Feet.POINTED)
    val german = germanHang.copy(torso = germanHang.torso - 360f, head = germanHang.head - 360f)
    loop(Key(hang, 1_200, PAUSE), Key(inverted, 1_400, 200), Key(german, 1_400, TOP_PAUSE), props = listOf(bar()))
}

/* Front levers: face up under the bar, arms straight toward the hips. */

private fun frontLever(leg: Limb, farLeg: Limb = leg): Pose =
    pose(Pin.Hand(BAR_GRIP), torso = -90f, arm = Limb(140f), leg = leg, farLeg = farLeg, feet = Feet.POINTED)

internal val frontLeverFull: Demo = still(frontLever(Limb(90f)), bar())
internal val frontLeverStraddle: Demo = still(frontLever(Limb(90f), Limb(100f)), bar())
internal val frontLeverHalfLay: Demo = still(frontLever(Limb(90f, 0f)), bar())
internal val frontLeverOneLeg: Demo = still(frontLever(Limb(90f), Limb(-125f, 75f)), bar())
internal val frontLeverTuck: Demo = still(frontLever(Limb(-125f, 75f)), bar())
internal val frontLeverAdvancedTuck: Demo = still(frontLever(Limb(178f, 90f)), bar())

/* Planche work: hands on the floor, shoulders leaning past them. */

private val PLANCHE_HANDS = floor(0f)

internal val plancheLean: Demo = still(pseudoPlanchePushUp.keys.first().pose)

internal val tuckPlanche: Demo = still(
    pose(
        Pin.Hand(PLANCHE_HANDS),
        torso = 98f,
        neck = -10f,
        arm = Limb(-30f),
        leg = Limb(20f, -120f),
        feet = Feet.POINTED,
    ),
)

/** Balancing on the hands, knees resting on the backs of the upper arms, feet off the floor. */
internal val frogStand: Demo = still(
    pose(
        Pin.Hand(PLANCHE_HANDS),
        torso = 72f,
        neck = -15f,
        arm = Limb(-8f, 4f),
        leg = Limb(60f, -75f),
        feet = Feet.POINTED,
    ),
)

internal val crowPose: Demo = still(
    pose(
        Pin.Hand(PLANCHE_HANDS),
        torso = 66f,
        neck = -15f,
        arm = Limb(-14f, 8f),
        leg = Limb(48f, -110f),
        feet = Feet.POINTED,
    ),
)

/* Handstands. The figure's front faces -x when upside down. */

private val HANDSTAND_HANDS = floor(0.2f)

/** Upside down and stacked, [lean] tipping it toward the front. */
private fun handstand(lean: Float = 0f): Pose =
    pose(Pin.Hand(HANDSTAND_HANDS), torso = 180f + lean, arm = Limb(lean), leg = Limb(180f + lean), feet = Feet.POINTED)

internal val freestandingHandstand: Demo = still(handstand())

/** Chest to the wall: hands a hand's width out, body leaning into the wall in front. */
internal val chestToWallHandstand: Demo = run {
    val pose = handstand(lean = 4f)
    still(pose, Prop.Wall(pose.ankleNear.x - 0.06f))
}

/** Toes resting on the wall behind, back to it. */
internal val toesOnWallHandstand: Demo = run {
    val pose = handstand(lean = -6f)
    still(pose, Prop.Wall(pose.ankleNear.x + 0.06f))
}

/** Hands on the floor, hips stacked over them, legs level with the floor and feet flat on the wall. */
internal val wallPlank: Demo = run {
    val pose = pose(Pin.Hand(floor(0.9f)), torso = 180f, arm = Limb(0f), leg = Limb(-90f), feet = Feet.FLEXED)
    still(pose, Prop.Wall(pose.ankleNear.x - 0.03f))
}
