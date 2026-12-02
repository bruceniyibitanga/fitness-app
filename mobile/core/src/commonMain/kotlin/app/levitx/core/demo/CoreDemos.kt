package app.levitx.core.demo

/*
 * Demos for the trunk: planks, hollow work, leg raises, L-sits, dragon flags
 * and the side planks.
 */

/** A forearm plank: elbows under the shoulders, body straight to the toes. */
private val forearmPlank: Pose = solve(0f, 40f, { e ->
    val torso = 90f - e
    pose(Pin.Hand(floor(0.62f)), torso = torso, arm = Limb(0f, 90f), leg = Limb(-torso), feet = Feet.FLEXED)
}) { kotlin.math.abs(it.ankleNear.y - TOES_UP) }

internal val plank: Demo = still(forearmPlank)

/** Arms-straight plank: the top of a push-up. */
internal val highPlank: Demo = still(pushUpDemo.keys.first().pose)

/* Lying on the back: head toward -x. */

private val BACK_ON_FLOOR = Vec(0f, 0.08f)

/** Lower back down, shoulders and legs just off the floor, arms overhead. */
private val hollow: Pose =
    pose(Pin.Hip(BACK_ON_FLOOR), torso = -76f, neck = 14f, arm = Limb(-102f), leg = Limb(98f), feet = Feet.POINTED)

internal val hollowHold: Demo = still(hollow)

internal val lyingLegRaise: Demo = rep(
    pose(Pin.Hip(BACK_ON_FLOOR), torso = -90f, arm = Limb(90f), leg = Limb(84f), feet = Feet.POINTED),
    pose(Pin.Hip(BACK_ON_FLOOR), torso = -90f, arm = Limb(90f), leg = Limb(178f), feet = Feet.POINTED),
)

/** Arms up and knees bent over the hips, then the near arm and far leg reaching out. */
internal val deadBug: Demo = run {
    fun at(reach: Boolean) = pose(
        Pin.Hip(BACK_ON_FLOOR),
        torso = -90f,
        arm = if (reach) Limb(-100f) else Limb(180f),
        farArm = Limb(180f),
        leg = Limb(180f, 90f),
        farLeg = if (reach) Limb(84f) else Limb(180f, 90f),
        feet = Feet.POINTED,
    )
    rep(at(false), at(true), up = 1_300, down = 1_300)
}

/* Supported holds: hands on parallettes or a low box, hips off the floor. */

private val HOLD_GRIP = Vec(0f, 0.22f)

private val parallettes: Prop = Prop.Bar(HOLD_GRIP, stand = true)

private fun support(leg: Limb, farLeg: Limb = leg): Pose =
    pose(Pin.Hand(HOLD_GRIP), torso = 2f, arm = Limb(-4f), leg = leg, farLeg = farLeg, feet = Feet.POINTED)

internal val lSit: Demo = still(support(Limb(90f)), parallettes)

internal val tuckLSit: Demo = still(support(Limb(125f, 20f)), parallettes)

internal val oneLegLSit: Demo = still(support(Limb(90f), Limb(125f, 20f)), parallettes)

/* Dragon flags: lying on a bench, holding it behind the head, body straight from the shoulders. */

private val BENCH_TOP = CHAIR_HEIGHT
private val FLAG_SHOULDERS = Vec(0f, BENCH_TOP + 0.05f)

private fun flag(torso: Float, tuck: Boolean): Pose = pose(
    Pin.Shoulder(FLAG_SHOULDERS),
    torso = torso,
    // The head stays down on the bench whatever the body does.
    neck = -90f - torso,
    leg = if (tuck) Limb(-torso - 60f, -torso + 60f) else Limb(-torso),
    feet = Feet.POINTED,
    hands = Vec(-0.28f, BENCH_TOP),
    elbows = Bend.UP,
)

private val flagBench: Prop = box(-0.45f, 0.75f, BENCH_TOP)

internal val dragonFlagNegative: Demo =
    rep(flag(-175f, tuck = false), flag(-102f, tuck = false), flagBench, up = 900, down = SLOW, endHold = PAUSE)

internal val tuckDragonFlagNegative: Demo =
    rep(flag(-175f, tuck = true), flag(-105f, tuck = true), flagBench, up = 900, down = SLOW, endHold = PAUSE)

internal val dragonFlag: Demo = still(flag(-118f, tuck = false), flagBench)

/* Side planks, seen from the front, propped on the near forearm. */

/** Body in a line from the propping elbow, [legs] to the floor; [topLeg] lifts the far leg. */
private fun sidePlank(knees: Boolean = false, topLeg: Limb? = null): Pose {
    val elbow = Vec(0.62f, 0f)
    return solve(0f, 50f, { e ->
        val torso = 90f - e
        pose(
            Pin.Hand(elbow),
            torso = torso,
            arm = Limb(0f, 4f),
            farArm = Limb(180f),
            leg = if (knees) Limb(-torso, -torso - 60f) else Limb(-torso),
            farLeg = topLeg ?: if (knees) Limb(-torso, -torso - 60f) else Limb(-torso),
            feet = Feet.POINTED,
            front = true,
        )
    }) { kotlin.math.abs((if (knees) it.kneeNear else it.ankleNear).y - 0.05f) }
}

internal val sidePlankHold: Demo = still(sidePlank(), view = View.FRONT)

internal val sidePlankKnees: Demo = still(sidePlank(knees = true), view = View.FRONT)

internal val sidePlankLegRaised: Demo = still(sidePlank(topLeg = Limb(-110f)), view = View.FRONT)

/** Top leg on a chair, bottom leg lifted off the floor under it. */
private fun copenhagen(short: Boolean): Demo {
    val elbow = Vec(0.62f, 0f)
    val chairX = if (short) -0.35f else -0.72f
    val body = solve(-10f, 40f, { e ->
        val torso = 90f - e
        pose(
            Pin.Hand(elbow),
            torso = torso,
            arm = Limb(0f, 4f),
            farArm = Limb(-150f),
            leg = Limb(-torso - 18f),
            farLeg = if (short) Limb(-torso, -10f) else Limb(-torso),
            feet = Feet.POINTED,
            front = true,
        )
    }) { kotlin.math.abs((if (short) it.kneeFar else it.ankleFar).y - CHAIR_HEIGHT - 0.05f) }
    return still(body, box(chairX - 0.3f, chairX + 0.15f), view = View.FRONT)
}

internal val copenhagenPlank: Demo = copenhagen(short = false)

internal val copenhagenShort: Demo = copenhagen(short = true)
