package app.levitx.core.demo

/*
 * Demos for the arm and shoulder accessories: curls, triceps extensions and
 * the shoulder care moves.
 */

/** Heels on the floor at this x for the leaning moves under a low bar or rings. */
private val HEELS = floor(0.95f)

/**
 * Lying back under a grip at [grip]: arms straight at the start, then curled
 * so the hands come to the forehead with the elbows pointing at the grip.
 */
private fun curl(torso: Float, prop: (Vec) -> Prop): Demo {
    val bottom =
        pose(Pin.Foot(HEELS), torso = torso, leg = Limb(-torso), arm = Limb(180f + torso * 0.05f), feet = Feet.FLEXED)
    val grip = bottom.handNear
    // The body rises on the heels until the head is just under the hands.
    val top = solve(torso, torso + 40f, { t ->
        pose(Pin.Foot(HEELS), torso = t, leg = Limb(-t), feet = Feet.FLEXED, hands = grip, elbows = Bend.UP)
    }) { kotlin.math.abs(gap(it.headCentre, grip) - 0.2f) }
    return rep(bottom, top, prop(grip))
}

private val lowBar: (Vec) -> Prop = { Prop.Bar(it, stand = true) }
private val rings: (Vec) -> Prop = { ring(it) }

internal val barCurlUpright: Demo = curl(-35f, lowBar)
internal val barCurl: Demo = curl(-60f, lowBar)
internal val barCurlLevel: Demo = curl(-78f, lowBar)
internal val ringCurlUpright: Demo = curl(-35f, rings)
internal val ringCurl: Demo = curl(-60f, rings)
internal val ringCurlLevel: Demo = curl(-78f, rings)

/** Holding a door frame at waist height, leaning back, curling the body in. */
internal val doorwayCurl: Demo = run {
    val grip = Vec(0f, 1.05f)
    val feet = floor(-0.12f)
    val out = solve(-50f, 0f, { t ->
        pose(Pin.Foot(feet), torso = t, leg = Limb(-t * 0.4f), hands = grip, elbows = Bend.DOWN)
    }) { kotlin.math.abs(gap(it.shoulder, grip) - (Bones.ARM - 0.01f)) }
    val inn = pose(Pin.Foot(feet), torso = -8f, leg = Limb(3f), hands = grip, elbows = Bend.DOWN)
    rep(out, inn, Prop.Wall(0.03f, 2.05f))
}

/**
 * Leaning onto a grip at [grip] with straight arms, then bending only the
 * elbows so the head goes under the hands, and pressing back.
 */
private fun extension(grip: Vec, feetX: Float, vararg props: Prop): Demo {
    val feet = Vec(feetX, TOES_UP)
    val top = solve(0f, 85f, { t ->
        pose(Pin.Foot(feet), torso = t, leg = Limb(-t), feet = Feet.FLEXED, hands = grip, elbows = Bend.DOWN)
    }) {
        kotlin.math.abs(gap(it.shoulder, grip) - (Bones.ARM - 0.02f)) + if (it.shoulder.x >
            grip.x - 0.1f
        ) {
            10f
        } else {
            0f
        }
    }
    // Elbows bent until the head is level with the hands, still behind them.
    val bottom = solve(top.torso, top.torso + 40f, { t ->
        pose(Pin.Foot(feet), torso = t, leg = Limb(-t), feet = Feet.FLEXED, hands = grip, elbows = Bend.DOWN)
    }) { kotlin.math.abs(it.headCentre.y - grip.y) + if (it.headCentre.x > grip.x - 0.04f) 10f else 0f }
    return rep(top, bottom, *props)
}

internal val barExtensionHigh: Demo = run {
    val grip = Vec(0f, LOW_BAR_HEIGHT)
    extension(grip, -1.0f, Prop.Bar(grip, stand = true))
}

internal val barExtension: Demo = run {
    val grip = Vec(0f, 0.75f)
    extension(grip, -1.05f, Prop.Bar(grip, stand = true))
}

internal val ringExtensionHigh: Demo = run {
    val grip = Vec(0f, 1.2f)
    extension(grip, -0.85f, ring(grip))
}

internal val ringExtension: Demo = run {
    val grip = Vec(0f, 0.8f)
    extension(grip, -1.1f, ring(grip))
}

internal val ringExtensionLevel: Demo = run {
    val grip = Vec(0f, 0.45f)
    extension(grip, -1.25f, ring(grip))
}

internal val counterExtension: Demo = run {
    val grip = Vec(0f, 0.9f)
    extension(grip, -1.0f, box(0f, 0.6f, 0.9f))
}

/* Shoulder care. */

/** Plank with straight arms, letting the shoulder blades sink together and pushing them apart. */
internal val scapularPushUp: Demo = run {
    val top = pushUpDemo.keys.first().pose
    val sunk = pose(
        Pin.Foot(top.ankleNear),
        torso = top.torso + 2.5f,
        leg = Limb(-(top.torso + 2.5f)),
        feet = Feet.FLEXED,
        hands = top.handNear,
        elbows = Bend.BACK,
    )
    rep(top, sunk, up = 700, down = 700)
}

/** Back to a wall, seen from the front: arms in a W, sliding up to a Y. */
internal val wallSlide: Demo = run {
    val stand = floor()
    fun at(up: Boolean) = pose(
        Pin.Hip(Vec(0f, Bones.LEG)),
        arm = if (up) Limb(150f, 160f) else Limb(75f, 170f),
        farArm = if (up) Limb(-150f, -160f) else Limb(-75f, -170f),
        feet2 = stand + Vec(0.12f, 0f),
        farFoot = stand - Vec(0.12f, 0f),
        front = true,
    )
    rep(at(false), at(true), up = 1_200, down = 1_200, view = View.FRONT)
}

/** Seen from the front: hands together in front of the chest, pulled apart to a T. */
internal val bandPullApart: Demo = run {
    val stand = floor()
    fun at(apart: Boolean) = pose(
        Pin.Hip(Vec(0f, Bones.LEG)),
        arm = Limb(if (apart) 90f else 30f, if (apart) 90f else -20f),
        farArm = Limb(if (apart) -90f else -30f, if (apart) -90f else 20f),
        feet2 = stand + Vec(0.12f, 0f),
        farFoot = stand - Vec(0.12f, 0f),
        front = true,
    )
    rep(at(false), at(true), view = View.FRONT)
}

/** Lying face down, arms overhead on the floor, lifting them a hand's height. */
internal val proneYT: Demo = run {
    fun at(lift: Float) = pose(
        Pin.Hip(Vec(0f, 0.12f)),
        torso = 90f,
        neck = -6f,
        arm = Limb(88f + lift),
        leg = Limb(-90f),
        feet = Feet.POINTED,
    )
    rep(at(0f), at(16f), up = 800, down = 800)
}

/** Leaning back from the rings, pulling them to the face with the elbows high. */
internal val ringFacePull: Demo = run {
    val bottom = pose(Pin.Foot(HEELS), torso = -32f, leg = Limb(32f), arm = Limb(178f), feet = Feet.FLEXED)
    val grip = bottom.handNear
    val top = pose(Pin.Foot(HEELS), torso = -18f, leg = Limb(18f), feet = Feet.FLEXED, hands = grip, elbows = Bend.UP)
    rep(bottom, top, ring(grip))
}

/** Standing, a band anchored ahead at head height, pulled to the face with the elbows high. */
internal val bandFacePull: Demo = run {
    val anchor = Vec(1.25f, 1.55f)
    val start = pose(Pin.Foot(floor()), torso = -4f, arm = Limb(100f))
    val end = pose(Pin.Foot(floor()), torso = -4f, hands = Vec(0.12f, 1.52f), elbows = Bend.UP)
    rep(start, end, Prop.Band(anchor))
}
