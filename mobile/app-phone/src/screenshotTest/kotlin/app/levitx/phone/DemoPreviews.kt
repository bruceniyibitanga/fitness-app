package app.levitx.phone

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.levitx.design.LevitxColors
import app.levitx.phone.theme.LevitxTheme
import app.levitx.phone.ui.ExerciseDemo
import com.android.tools.screenshot.PreviewTest

/*
 * Galleries of exercise demos, still at their hardest point, so a change to
 * the figure or a pose can be checked by eye in CI.
 */

/** Columns in a gallery. */
private const val ACROSS = 4

@Composable
private fun Gallery(ids: List<String>) {
    LevitxTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxSize().background(LevitxColors.Background).padding(8.dp),
        ) {
            ids.chunked(ACROSS).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { id ->
                        Column(modifier = Modifier.weight(1f)) {
                            ExerciseDemo(
                                id,
                                id,
                                Modifier.aspectRatio(1f).background(LevitxColors.Surface),
                            )
                            Text(id.substringAfter('.'), fontSize = 8.sp, color = LevitxColors.TextFaint)
                        }
                    }
                    repeat(ACROSS - row.size) { Column(modifier = Modifier.weight(1f)) {} }
                }
            }
        }
    }
}

@PreviewTest
@Preview(name = "90 Demos, pulling and pushing", widthDp = 390, heightDp = 1100)
@Composable
fun PullPushDemosScreenshot() {
    Gallery(
        listOf(
            "vertical_pull.dead_hang", "vertical_pull.scapular_pull_up", "vertical_pull.pull_up",
            "vertical_pull.chest_to_bar", "vertical_pull.archer", "vertical_pull.one_arm_negative",
            "horizontal_pull.band_row", "horizontal_pull.ring_row_upright", "horizontal_pull.row",
            "horizontal_pull.row_feet_raised", "horizontal_pull.tuck_front_lever_row", "horizontal_push.wall",
            "horizontal_push.knees", "horizontal_push.hands_61cm", "horizontal_push.push_up",
            "horizontal_push.feet_61cm", "horizontal_push.pseudo_planche", "horizontal_push.one_arm",
            "vertical_push.pike", "vertical_push.pike_feet_raised", "vertical_push.dip",
            "vertical_push.wall_hspu", "triceps.bench_dip", "triceps.bar_extension_high",
        ),
    )
}

@PreviewTest
@Preview(name = "91 Demos, legs, core and arms", widthDp = 390, heightDp = 1100)
@Composable
fun LegCoreDemosScreenshot() {
    Gallery(
        listOf(
            "squat.bodyweight", "squat.box", "squat.split", "squat.bulgarian", "squat.pistol",
            "squat.shrimp", "hinge.glute_bridge", "hinge.hip_thrust", "hinge.nordic",
            "hinge.single_leg_deadlift", "calves.raise_step", "lateral_hips.cossack",
            "core.plank", "core.hollow_hold", "core.hanging_leg_raise", "core.l_sit",
            "core.dragon_flag_negative", "side_core.side_plank", "side_core.copenhagen",
            "biceps.ring_curl", "biceps.doorway_curl", "shoulder_care.wall_slide",
            "shoulder_care.band_pull_apart", "shoulder_care.band_face_pull",
        ),
    )
}

@PreviewTest
@Preview(name = "92 Demos, skills and moves", widthDp = 390, heightDp = 1100)
@Composable
fun SkillMoveDemosScreenshot() {
    Gallery(
        listOf(
            "front_lever.tuck", "front_lever.full", "back_lever.full", "back_lever.german_hang",
            "tuck_planche.five", "handstand.crow", "handstand.wall_plank", "handstand.freestanding",
            "muscle_up.muscle_up", "muscle_up.dips", "one_arm_pull_up.one", "first_dip.support",
            "cardio.burpees", "cardio.jumping_jacks", "cardio.mountain_climbers", "cardio.high_knees",
            "mobility.cat_cow", "mobility.worlds_greatest", "mobility.couch_stretch", "mobility.pigeon",
            "mobility.hamstring", "mobility.childs_pose", "mobility.pass_through", "mobility.thread_needle",
        ),
    )
}
