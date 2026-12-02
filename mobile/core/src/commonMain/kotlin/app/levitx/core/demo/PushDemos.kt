package app.levitx.core.demo

/*
 * Demos for pushing: push-ups and their steps, dips, pike and handstand
 * push-ups, and the straight-armed shoulder work.
 */

/** Ankles or knees sit this far up off their surface, the tucked toes or the shin making up the rest. */
internal const val TOES_UP = 0.13f
private const val KNEE_UP = 0.05f

/** At the bottom of a push-up the shoulders are this far above the hands: chest a fist off the floor. */
private const val CHEST_GAP = 0.17f

/**
 * A push-up with hands at [hands] and toes (or knees, when [knees]) on a
 * surface [feetHeight] high, pivoting on them. [farArm] is for one-arm work.
 */
private fun pushUp(
    hands: Vec,
    feetHeight: Float = 0f,
    knees: Boolean = false,
    farArm: Limb? = null,
    vararg props: Prop,
): Demo {
    val shoulders = hands + Vec(0f, Bones.ARM)
    fun legs(torso: Float) = if (knees) Limb(-torso, -100f) else Limb(-torso)
    val contactHeight = feetHeight + if (knees) KNEE_UP else TOES_UP
    val top = solve(-40f, 80f, { e ->
        val torso = 90f - e
        pose(
            Pin.Shoulder(shoulders),
            torso = torso,
            arm = Limb(0f),
            farArm = farArm ?: Limb(0f),
            leg = legs(torso),
            feet = Feet.FLEXED,
        )
    }) { kotlin.math.abs((if (knees) it.kneeNear else it.ankleNear).y - contactHeight) }
    val pivot = if (knees) Pin.Knee(top.kneeNear) else Pin.Foot(top.ankleNear)
    val bottom = solve(-40f, 80f, { e ->
        val torso = 90f - e
        pose(
            pivot,
            torso = torso,
            farArm = farArm ?: Limb(0f),
            leg = legs(torso),
            feet = Feet.FLEXED,
            hands = hands,
            farHand = if (farArm == null) hands else null,
            elbows = Bend.BACK,
        )
    }) { kotlin.math.abs(it.shoulder.y - (hands.y + CHEST_GAP)) }
    return rep(top, bottom, *props)
}

/** Where the hands go on the floor. */
private val HANDS = floor(0.5f)

/** A box with its top edge under [x], the near edge just past it. */
private fun boxUnder(x: Float, height: Float): Prop = box(x - 0.3f, x + 0.12f, height)

internal val pushUpDemo: Demo = pushUp(HANDS)

/** Lowering slowly from the top, then back to the top on the knees or however is easiest. */
internal val pushUpNegative: Demo = pushUpDemo.slowDown()

internal val kneePushUp: Demo = pushUp(HANDS, knees = true)

internal val pushUpHands30: Demo = pushUp(Vec(0.5f, 0.3f), props = arrayOf(boxUnder(0.5f, 0.3f)))

internal val pushUpHands61: Demo = pushUp(Vec(0.5f, 0.61f), props = arrayOf(boxUnder(0.5f, 0.61f)))

/** Feet on a box: the box sits under the toes, found once the pose is. */
private fun declinePushUp(height: Float): Demo {
    val demo = pushUp(HANDS, feetHeight = height)
    val toes = demo.keys.first().pose.ankleNear.x
    return demo.copy(props = listOf(box(toes - 0.35f, toes + 0.1f, height)))
}

internal val pushUpFeet30: Demo = declinePushUp(0.3f)

internal val pushUpFeet61: Demo = declinePushUp(0.61f)

internal val ringPushUp: Demo = run {
    val grip = Vec(0.5f, 0.15f)
    pushUp(grip, props = arrayOf(ring(grip)))
}

/** The far arm tucked behind the back for one-arm work. */
private val BEHIND_BACK = Limb(-110f, -70f)

internal val oneArmPushUp: Demo = pushUp(HANDS, farArm = BEHIND_BACK)

internal val oneArmPushUpNegative: Demo = oneArmPushUp.slowDown()

/** Hands by the hips and shoulders leaning well past them. */
internal val pseudoPlanchePushUp: Demo = run {
    val hands = floor(0.45f)
    val top = solve(0f, 40f, { e ->
        val torso = 90f - e
        pose(Pin.Hand(hands), torso = torso, arm = Limb(-28f), leg = Limb(-torso), feet = Feet.FLEXED)
    }) { kotlin.math.abs(it.ankleNear.y - TOES_UP) }
    val bottom = solve(0f, 40f, { e ->
        val torso = 90f - e
        pose(
            Pin.Foot(top.ankleNear),
            torso = torso,
            leg = Limb(-torso),
            feet = Feet.FLEXED,
            hands = hands,
            elbows = Bend.BACK,
        )
    }) { kotlin.math.abs(it.shoulder.y - (hands.y + CHEST_GAP + 0.03f)) }
    rep(top, bottom)
}

/** Standing at arm's length from a wall, hands on it at shoulder height. */
internal val wallPushUp: Demo = run {
    val hands = Vec(0f, 1.45f)
    val feet = floor(-0.7f)
    fun lean(gapWanted: Float) = solve(0f, 50f, { t ->
        pose(Pin.Foot(feet), torso = t, leg = Limb(-t), hands = hands, elbows = Bend.DOWN)
    }) {
        // Only leans that keep the shoulders on this side of the wall.
        kotlin.math.abs(gap(it.shoulder, hands) - gapWanted) + if (it.headCentre.x > hands.x - Bones.HEAD) 10f else 0f
    }
    rep(lean(0.57f), lean(0.34f), Prop.Wall(0.03f))
}

/* Dips. */

private val DIP_GRIP = Vec(0f, DIP_HEIGHT)

private val dipTop: Pose =
    pose(Pin.Hand(DIP_GRIP), torso = 6f, arm = Limb(-4f), leg = Limb(-8f, -70f), feet = Feet.POINTED)

/** Shoulders down to elbow height, leaning forward over the hands, elbows back. */
private fun dipBottom(): Pose =
    pose(Pin.Hand(DIP_GRIP), torso = 30f, arm = Limb(-85f, 15f), leg = Limb(5f, -60f), feet = Feet.POINTED)

private val dipBars: Prop = Prop.Bar(DIP_GRIP, stand = true)

internal val dip: Demo = rep(dipTop, dipBottom(), dipBars)

internal val dipSupport: Demo = still(dipTop, dipBars)

internal val negativeDip: Demo = rep(dipTop, dipBottom(), dipBars, up = 700, down = SLOW, endHold = PAUSE)

internal val ringDip: Demo = rep(dipTop, dipBottom(), ring(DIP_GRIP))

/** Hands on a box behind, heels on the floor ahead, lowering the hips. */
private fun benchDip(kneesBent: Boolean): Demo {
    val hands = Vec(-0.05f, CHAIR_HEIGHT)
    val heels = floor(if (kneesBent) 0.55f else 0.66f)
    val top = pose(
        Pin.Shoulder(hands + Vec(0.02f, Bones.ARM - 0.01f)),
        arm = Limb(-2f),
        feet2 = heels,
        knees = Bend.UP,
        feet = if (kneesBent) Feet.FLAT else Feet.FLEXED,
    )
    val bottom = pose(
        Pin.Shoulder(hands + Vec(0.08f, 0.3f)),
        torso = 4f,
        hands = hands,
        elbows = Bend.BACK,
        feet2 = heels,
        knees = Bend.UP,
        feet = if (kneesBent) Feet.FLAT else Feet.FLEXED,
    )
    return rep(top, bottom, box(-0.5f, 0f))
}

internal val benchDipStraight: Demo = benchDip(kneesBent = false)

internal val benchDipBent: Demo = benchDip(kneesBent = true)

/* Pike and handstand push-ups. */

/**
 * Hips high, hands at [hands] and feet at [feet], head lowering to the floor
 * between the hands while the hips stay put.
 */
private fun pikePushUp(hands: Vec, feet: Vec, vararg props: Prop): Demo {
    // Arms carry on the line of the torso; the torso angle is the one that lets the legs just reach the feet.
    val top = solve(95f, 175f, { t ->
        pose(
            Pin.Hand(hands),
            torso = t,
            neck = PIKE_NECK,
            arm = Limb(180f - t),
            feet = Feet.FLEXED,
            feet2 = feet,
            knees = Bend.FORWARD,
        )
    }) { kotlin.math.abs(gap(it.hip, feet) - Bones.LEG * 0.99f) }
    // At the bottom the head is just in front of the hands, a little off the floor.
    val bottom = pose(
        Pin.Shoulder(hands + Vec(-0.06f, 0.26f)),
        torso = top.torso + 12f,
        neck = PIKE_NECK,
        feet = Feet.FLEXED,
        feet2 = feet,
        knees = Bend.FORWARD,
        hands = hands,
        elbows = Bend.BACK,
    )
    return rep(top, bottom, *props)
}

/** The chin tucked a little, so the head shows between the arms rather than on their line. */
private const val PIKE_NECK = 28f

internal val pikePushUpDemo: Demo = pikePushUp(floor(0.45f), floor(-0.45f))

internal val pikePushUpFeetRaised: Demo =
    pikePushUp(floor(0.45f), Vec(-0.4f, CHAIR_HEIGHT), box(-0.75f, -0.3f))

internal val pikePushUpHandsRaised: Demo =
    pikePushUp(Vec(0.5f, CHAIR_HEIGHT), floor(-0.4f), box(0.35f, 0.85f))

/** Upside down, back to a wall, heels resting on it. */
private val WALL_HANDS = floor(0.18f)

private val wallHandstand: Pose =
    pose(Pin.Hand(WALL_HANDS), torso = 176f, arm = Limb(-2f), leg = Limb(178f), feet = Feet.POINTED)

private val wallHandstandBottom: Pose = pose(
    Pin.Shoulder(WALL_HANDS + Vec(-0.02f, 0.2f)),
    torso = 172f,
    leg = Limb(176f),
    feet = Feet.POINTED,
    hands = WALL_HANDS,
    elbows = Bend.BACK,
)

/** A wall just behind the heels of a [wallHandstand]. */
private val HANDSTAND_WALL: Prop = Prop.Wall(wallHandstand.ankleNear.x - 0.05f)

internal val wallHandstandPushUp: Demo = rep(wallHandstand, wallHandstandBottom, HANDSTAND_WALL)

internal val wallHandstandNegative: Demo =
    rep(wallHandstand, wallHandstandBottom, HANDSTAND_WALL, up = 900, down = SLOW, endHold = PAUSE)

internal val wallHandstandHold: Demo = still(wallHandstand, HANDSTAND_WALL)
