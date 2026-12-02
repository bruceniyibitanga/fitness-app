package app.levitx.core.demo

/*
 * Demos for the cardio and mobility moves in the interval workouts.
 */

private val STAND: Vec = floor()
private val upright: Pose = pose(Pin.Foot(STAND), arm = Limb(4f))

/** A brisk step on the spot: [step] ms per knee. */
private fun knees(height: Float, step: Int): Demo {
    fun lift(nearUp: Boolean) = pose(
        Pin.Foot(STAND),
        arm = if (nearUp) Limb(-30f, 40f) else Limb(30f, 110f),
        farArm = if (nearUp) Limb(30f, 110f) else Limb(-30f, 40f),
        leg = if (nearUp) Limb(0f) else Limb(height, 0f),
        farLeg = if (nearUp) Limb(height, 0f) else Limb(0f),
        feet = Feet.FLAT,
    ).let { if (nearUp) it else it.shifted(STAND - it.ankleFar) }
    return loop(Key(lift(true), step), Key(lift(false), step))
}

internal val marching: Demo = knees(55f, 450)

internal val highKnees: Demo = knees(90f, 280)

/** Seen from the front: feet together and arms down, then jumping out wide with arms overhead. */
private fun jack(jump: Boolean): Demo {
    val lift = if (jump) 0.16f else 0f
    val closed = pose(
        Pin.Hip(Vec(0f, Bones.LEG - 0.01f)),
        arm = Limb(10f),
        farArm = Limb(-10f),
        feet2 = floor(0.1f),
        farFoot = floor(-0.1f),
        front = true,
    )
    val open = pose(
        Pin.Hip(Vec(0f, Bones.LEG - 0.06f + lift)),
        arm = Limb(160f),
        farArm = Limb(-160f),
        feet2 = Vec(0.42f, lift),
        farFoot = Vec(-0.42f, lift),
        feet = if (jump) Feet.POINTED else Feet.FLAT,
        front = true,
    )
    return loop(Key(closed, 350), Key(open, 350), view = View.FRONT)
}

internal val jumpingJacks: Demo = jack(jump = true)

internal val stepJacks: Demo = jack(jump = false)

private val squatLow: Pose = pose(Pin.Foot(STAND), torso = 30f, arm = Limb(40f), leg = Limb(85f, -20f))

internal val squatJumps: Demo = run {
    val air = pose(Pin.Foot(Vec(0f, 0.25f)), torso = -2f, arm = Limb(170f), feet = Feet.POINTED)
    loop(Key(squatLow, 500, 150), Key(air, 350, 80))
}

internal val burpees: Demo = run {
    val crouch = pose(Pin.Foot(STAND), torso = 60f, arm = Limb(15f), leg = Limb(115f, -35f), hands = floor(0.45f))
    val plankTop = pushUpDemo.keys.first().pose.shifted(Vec(-0.05f, 0f))
    val air = pose(Pin.Foot(Vec(0f, 0.2f)), torso = -2f, arm = Limb(170f), feet = Feet.POINTED)
    loop(
        Key(upright, 400),
        Key(crouch, 400),
        Key(plankTop, 400, 150),
        Key(crouch, 400),
        Key(air, 400, 80),
    )
}

/** From a high plank, driving one knee to the chest then the other. */
internal val mountainClimbers: Demo = run {
    val top = pushUpDemo.keys.first().pose
    fun drive(near: Boolean) = pose(
        Pin.Hand(top.handNear),
        torso = top.torso,
        arm = Limb(0f),
        leg = if (near) Limb(100f, -40f) else Limb(-top.torso),
        farLeg = if (near) Limb(-top.torso) else Limb(100f, -40f),
        feet = Feet.FLEXED,
    )
    // Both knees pass under the body on the way, so the feet clear the floor.
    val passing = pose(
        Pin.Hand(top.handNear),
        torso = top.torso,
        arm = Limb(0f),
        leg = Limb(40f, -110f),
        feet = Feet.FLEXED,
    )
    loop(Key(drive(true), 150), Key(passing, 150), Key(drive(false), 150), Key(passing, 150))
}

/** Small springy hops on the balls of the feet, hands by the hips turning the rope. */
private fun hops(time: Int): Demo {
    val down = pose(Pin.Foot(STAND), arm = Limb(25f, 70f), leg = Limb(8f, -8f))
    val up = pose(Pin.Foot(Vec(0f, 0.17f)), arm = Limb(25f, 70f), feet = Feet.POINTED)
    return loop(Key(down, time), Key(up, time))
}

internal val skippingEasy: Demo = hops(260)

internal val skippingFast: Demo = hops(170)

/** Stance with the near foot forward, punching one hand then the other. */
internal val shadowBoxing: Demo = run {
    fun punch(near: Boolean) = pose(
        Pin.Hip(Vec(0f, Bones.LEG - 0.04f)),
        torso = 6f,
        arm = if (near) Limb(88f) else Limb(-20f, 150f),
        farArm = if (near) Limb(-20f, 150f) else Limb(88f),
        feet2 = floor(0.25f),
        farFoot = floor(-0.25f),
    )
    loop(Key(punch(true), 250, 100), Key(punch(false), 250, 100))
}

/* Mobility. */

/** On hands and knees, [torso] tipping the back and [neck] the head. */
private fun allFours(torso: Float, neck: Float, arm: Limb = Limb(0f)): Pose {
    val knee = Pin.Knee(Vec(-0.05f, 0.05f))
    val base = pose(knee, torso = torso, neck = neck, arm = arm, leg = Limb(0f, -90f), feet = Feet.POINTED)
    // Hands flat on the floor under the shoulders.
    return pose(
        knee,
        torso = torso,
        neck = neck,
        leg = Limb(0f, -90f),
        feet = Feet.POINTED,
        hands = floor(base.shoulder.x + 0.02f),
        elbows = Bend.BACK,
    )
}

internal val catCow: Demo = rep(allFours(84f, 30f), allFours(96f, -35f), up = 1_500, down = 1_500)

internal val threadTheNeedle: Demo = rep(
    allFours(90f, 0f),
    allFours(104f, 40f, arm = Limb(0f)).let { base ->
        pose(
            Pin.Knee(base.kneeNear), torso = 98f, neck = 40f, farArm = Limb(-40f),
            hands = base.handNear, farHand = null, elbows = Bend.BACK,
            leg = Limb(0f, -90f), feet = Feet.POINTED,
        )
    },
    up = 1_500,
    down = 1_500,
)

internal val childsPose: Demo = still(
    pose(
        Pin.Knee(Vec(0f, 0.05f)),
        torso = 110f,
        neck = -10f,
        arm = Limb(95f),
        leg = Limb(55f, -90f),
        feet = Feet.POINTED,
    ),
)

/** On hands and knees, rocking the weight forward over the hands. */
internal val wristStretch: Demo = rep(allFours(90f, 0f), allFours(78f, 0f), up = 1_500, down = 1_500)

/** Knees wide on the floor, seen from the front, hips sinking back. */
internal val frogStretch: Demo = run {
    fun at(depth: Float) = pose(
        Pin.Hip(Vec(0f, depth)),
        torso = 0f,
        arm = Limb(35f, 5f),
        farArm = Limb(-35f, -5f),
        leg = Limb(55f, -90f),
        farLeg = Limb(-55f, 90f),
        feet = Feet.POINTED,
        front = true,
    )
    rep(at(0.42f), at(0.3f), up = 1_500, down = 1_500, view = View.FRONT)
}

internal val deepSquat: Demo = still(pose(Pin.Foot(STAND), torso = 30f, arm = Limb(85f, 120f), leg = Limb(98f, -32f)))

/** Kneeling on the back knee, front foot flat, hips easing forward. */
private fun halfKneel(shift: Float, backShin: Limb = Limb(-90f), arms: Limb = Limb(4f)): Pose = pose(
    Pin.Knee(Vec(0f, 0.05f)),
    torso = -3f,
    arm = arms,
    leg = Limb(-15f + shift, backShin.lower),
    feet = Feet.FLAT,
    farFoot = floor(0.5f),
    knees = Bend.UP,
)

internal val hipFlexorStretch: Demo = rep(halfKneel(0f), halfKneel(-15f), up = 1_500, down = 1_500)

/** The back shin up against a wall or couch. */
internal val couchStretch: Demo = run {
    val start = halfKneel(0f, Limb(0f, -170f))
    still(start, Prop.Wall(start.ankleNear.x - 0.08f, 0.8f))
}

/** Front shin across the floor, back leg long behind, chest tall. */
internal val pigeonStretch: Demo = still(
    pose(
        Pin.Hip(Vec(0f, 0.22f)),
        torso = 10f,
        arm = Limb(15f),
        leg = Limb(55f, -95f),
        farLeg = Limb(-88f),
        feet = Feet.POINTED,
    ),
)

/** One heel forward on the floor, leg straight, hinging forward over it. */
internal val hamstringStretch: Demo = rep(
    pose(Pin.FarFoot(STAND), torso = 10f, arm = Limb(4f), leg = Limb(30f), farLeg = Limb(-6f), feet = Feet.FLEXED),
    pose(
        Pin.FarFoot(STAND),
        torso = 55f,
        arm = Limb(40f),
        leg = Limb(30f),
        farLeg = Limb(-6f, 10f),
        feet = Feet.FLEXED,
    ),
    up = 1_500,
    down = 1_500,
)

/** A long lunge, near hand down inside the front foot, then the far arm reaching up. */
internal val worldsGreatest: Demo = run {
    val front = floor(0.45f)
    val back = floor(-0.65f)
    fun at(reach: Boolean) = pose(
        Pin.Hip(Vec(-0.08f, 0.5f)),
        torso = 55f,
        arm = Limb(0f),
        farArm = if (reach) Limb(180f) else Limb(10f),
        feet2 = front,
        farFoot = back,
        knees = Bend.FORWARD,
    )
    rep(at(false), at(true), up = 1_400, down = 1_400)
}

/** Lying on the back, knees bent, one arm reaching up and opening out to the floor behind the head. */
internal val openBook: Demo = run {
    fun at(open: Boolean) = pose(
        Pin.Shoulder(Vec(-0.5f, 0.07f)),
        torso = -90f,
        arm = Limb(90f),
        farArm = if (open) Limb(-95f) else Limb(178f),
        feet2 = floor(0.42f),
        knees = Bend.UP,
    )
    rep(at(false), at(true), up = 1_500, down = 1_500)
}

/** Arms straight holding a band or stick, sweeping from the hips over the head to behind. */
internal val passThrough: Demo = loop(
    Key(pose(Pin.Foot(STAND), arm = Limb(20f)), 900, 150),
    Key(pose(Pin.Foot(STAND), arm = Limb(178f)), 900),
    Key(pose(Pin.Foot(STAND), arm = Limb(-30f)), 900, 150),
    Key(pose(Pin.Foot(STAND), arm = Limb(178f)), 900),
)

/** Forearm on a door frame at shoulder height, stepping through. */
internal val doorwayChestStretch: Demo = run {
    val frame = 0.25f
    fun at(through: Boolean) = pose(
        Pin.Foot(floor(if (through) 0.15f else -0.05f)),
        torso = if (through) 6f else 0f,
        hands = Vec(frame, 1.5f),
        farArm = Limb(4f),
        elbows = Bend.DOWN,
    )
    rep(at(false), at(true), Prop.Wall(frame + 0.03f), up = 1_500, down = 1_500)
}
