package app.levitx.phone.ui

import android.animation.ValueAnimator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import app.levitx.core.demo.Bones
import app.levitx.core.demo.Demo
import app.levitx.core.demo.Demos
import app.levitx.core.demo.Pose
import app.levitx.core.demo.Prop
import app.levitx.core.demo.Vec
import app.levitx.core.demo.View
import app.levitx.design.LevitxColors
import app.levitx.phone.R
import kotlin.math.min

/*
 * The moving figure that shows how an exercise is done.
 *
 * Every exercise has one (core's Demos). It's drawn, not filmed, so it costs
 * nothing to download, works offline, and matches the app. A filmed clip can
 * replace it for an exercise later: ExerciseDemo is the one place that
 * decides what to show, so a clip only needs adding there.
 */

/** Frames sampled across a loop to find how much room the figure needs. */
private const val FIT_SAMPLES = 24

/** Space left around the figure, in metres. */
private const val MARGIN = 0.12f

/** Limb thickness, in metres: bold enough to read at a glance from the floor. */
private const val LIMB = 0.06f

/** How faint the limbs on the far side are, seen from the side. */
private const val FAR_ALPHA = 0.42f

/** Thickness of the floor, walls and kit, as a share of a limb. */
private const val KIT_SHARE = 0.35f

/** Half the drawn length of a bar seen end-on from the side, and from the front, in metres. */
private const val BAR_SIDE = 0.12f
private const val BAR_FRONT = 0.55f

/** The widest and narrowest a demo sized to its figure gets, as width over height. */
private const val WIDEST = 3.2f
private const val NARROWEST = 1.6f

/**
 * The demo for the exercise with [exerciseId], moving on a loop, or nothing
 * if there's no demo. When the phone's animations are off, it shows the
 * hardest point of the move, still.
 *
 * @param name The exercise's name, for screen readers.
 * @param sizeToFigure True to take a height that suits the figure for the
 *   width it's given: a push-up is wide and low, a pull-up tall. Leave it
 *   false when [modifier] sets the size.
 */
@Composable
fun ExerciseDemo(exerciseId: String, name: String, modifier: Modifier = Modifier, sizeToFigure: Boolean = false) {
    val demo = remember(exerciseId) { Demos.forExercise(exerciseId) } ?: return
    val fit = remember(demo) { Fit.of(demo) }
    val shaped = if (sizeToFigure) {
        modifier.aspectRatio((fit.width / fit.height).coerceIn(NARROWEST, WIDEST))
    } else {
        modifier
    }
    DemoFigure(demo, fit, stringResource(R.string.demo_description, name), shaped)
}

/** Draws [demo] framed by [fit], animated unless the phone's animations are off or it's a hold. */
@Composable
private fun DemoFigure(demo: Demo, fit: Fit, description: String, modifier: Modifier) {
    // Previews and screenshots show the still pose, so they're the same every time.
    val moving = !demo.isStill && !LocalInspectionMode.current && ValueAnimator.areAnimatorsEnabled()
    val time = remember(demo) { mutableLongStateOf(0L) }
    if (moving) {
        LaunchedEffect(demo) {
            val start = withFrameMillis { it }
            // Only the drawing reads the time, so each frame redraws without recomposing.
            // Frames stop coming while the app is in the background, so this costs nothing then.
            while (true) withFrameMillis { time.longValue = it - start }
        }
    }
    Canvas(
        // Ring straps run up out of the picture; nothing is drawn past its edges.
        modifier = modifier.clipToBounds().semantics {
            contentDescription = description
            role = Role.Image
        },
    ) {
        val pose = if (moving) demo.frameAt(time.longValue) else demo.stillPose
        drawDemo(demo, pose, fit)
    }
}

/**
 * The box the figure and its kit fill through the whole loop, so the
 * picture is framed once and doesn't jump about as the figure moves.
 */
private data class Fit(val left: Float, val right: Float, val bottom: Float, val top: Float, val floor: Boolean) {
    val width: Float
        get() = right - left
    val height: Float
        get() = top - bottom

    companion object {
        fun of(demo: Demo): Fit {
            val points = mutableListOf<Vec>()
            for (i in 0..FIT_SAMPLES) points += demo.frameAt(demo.cycleMillis.toLong() * i / FIT_SAMPLES).points
            demo.props.forEach { points += it.points }
            val lowest = points.minOf { it.y }
            // The floor shows when something stands, sits or lies on it, or kit stands on it.
            val floor =
                lowest < FLOOR_NEAR ||
                    demo.props.any { it is Prop.Box || it is Prop.Wall || (it as? Prop.Bar)?.stand == true }
            return Fit(
                left = points.minOf { it.x } - MARGIN,
                right = points.maxOf { it.x } + MARGIN,
                bottom = (if (floor) 0f else lowest) - MARGIN / 2f,
                top = points.maxOf { it.y } + MARGIN,
                floor = floor,
            )
        }

        /** A figure this close to the floor is touching it. */
        private const val FLOOR_NEAR = 0.08f
    }
}

/** Maps metres in the demo to pixels in this canvas: fitted, centred, floor at the bottom. */
private class Camera(fit: Fit, size: Size) {
    val scale = min(size.width / fit.width, size.height / fit.height)
    private val originX = size.width / 2f - (fit.left + fit.width / 2f) * scale
    private val originY = size.height - (size.height - fit.height * scale) / 2f + fit.bottom * scale

    fun at(v: Vec): Offset = Offset(originX + v.x * scale, originY - v.y * scale)
}

private fun DrawScope.drawDemo(demo: Demo, pose: Pose, fit: Fit) {
    val camera = Camera(fit, size)
    val limb = LIMB * camera.scale
    val kit = limb * KIT_SHARE
    if (fit.floor) {
        drawLine(LevitxColors.Outline, camera.at(Vec(fit.left, 0f)), camera.at(Vec(fit.right, 0f)), kit)
    }
    demo.props.forEach { drawProp(it, pose, demo.view, camera, kit) }
    val ink = LevitxColors.Text
    val far = if (demo.view == View.FRONT) ink else ink.copy(alpha = FAR_ALPHA)
    fun bone(from: Vec, to: Vec, color: Color) =
        drawLine(color, camera.at(from), camera.at(to), limb, cap = StrokeCap.Round)
    // Back to front: far limbs, then the body, then near limbs over it.
    bone(pose.shoulderFar, pose.elbowFar, far)
    bone(pose.elbowFar, pose.handFar, far)
    bone(pose.hipFar, pose.kneeFar, far)
    bone(pose.kneeFar, pose.ankleFar, far)
    bone(pose.ankleFar, pose.toesFar, far)
    bone(pose.hip, pose.shoulder, ink)
    if (pose.front) {
        bone(pose.shoulderFar, pose.shoulderNear, ink)
        bone(pose.hipFar, pose.hipNear, ink)
    }
    bone(pose.hipNear, pose.kneeNear, ink)
    bone(pose.kneeNear, pose.ankleNear, ink)
    bone(pose.ankleNear, pose.toesNear, ink)
    bone(pose.shoulderNear, pose.elbowNear, ink)
    bone(pose.elbowNear, pose.handNear, ink)
    drawCircle(ink, radius = Bones.HEAD * camera.scale, center = camera.at(pose.headCentre))
}

private fun DrawScope.drawProp(prop: Prop, pose: Pose, view: View, camera: Camera, kit: Float) {
    val color = LevitxColors.Outline
    when (prop) {
        is Prop.Bar -> {
            if (prop.stand) drawLine(color, camera.at(prop.at), camera.at(Vec(prop.at.x, 0f)), kit)
            val half = if (view == View.FRONT) BAR_FRONT else BAR_SIDE
            drawLine(
                color,
                camera.at(prop.at - Vec(half, 0f)),
                camera.at(prop.at + Vec(half, 0f)),
                kit * 2f,
                cap = StrokeCap.Round,
            )
        }

        is Prop.Ring -> {
            val radius = Prop.RING_RADIUS * camera.scale
            val centre = camera.at(prop.at + Vec(0f, Prop.RING_RADIUS))
            drawLine(
                color,
                camera.at(Vec(prop.at.x, prop.at.y + 2f * Prop.RING_RADIUS)),
                camera.at(Vec(prop.at.x, prop.strapTop)),
                kit,
            )
            drawCircle(color, radius, centre, style = Stroke(kit))
        }

        is Prop.Box -> {
            val topLeft = camera.at(Vec(prop.left, prop.height))
            val bottomRight = camera.at(Vec(prop.right, 0f))
            drawRect(
                color,
                topLeft,
                Size(bottomRight.x - topLeft.x, bottomRight.y - topLeft.y),
                style = Stroke(kit),
            )
        }

        is Prop.Wall -> drawLine(color, camera.at(Vec(prop.x, 0f)), camera.at(Vec(prop.x, prop.height)), kit)

        is Prop.Band ->
            drawLine(
                LevitxColors.Accent,
                camera.at(prop.anchor),
                camera.at(if (prop.toFoot) pose.ankleNear else pose.handNear),
                kit,
            )

        is Prop.Slider -> {
            val half = BAR_SIDE * camera.scale
            val at = camera.at(Vec(prop.x, 0f))
            drawLine(LevitxColors.Accent, at - Offset(half, kit), at + Offset(half, -kit), kit * 2f)
        }
    }
}
