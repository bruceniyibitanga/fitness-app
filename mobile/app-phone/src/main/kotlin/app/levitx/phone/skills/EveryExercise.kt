package app.levitx.phone.skills

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.levitx.core.coach.ExerciseCatalogue
import app.levitx.design.LevitxColors
import app.levitx.design.LevitxType
import app.levitx.phone.R
import app.levitx.phone.ui.Caption
import app.levitx.phone.ui.Rule
import app.levitx.phone.ui.ScreenPadding

private val RowHeight = 52.dp
private val StepColumn = 32.dp

/**
 * Every exercise on the chosen movement's ladder, easiest first, numbered by
 * step. Options on the same step share a number. The one trained now is
 * marked; steps already passed are dimmed. Tapping one opens its page with
 * the cues. This is the exercise library for the movement, and it fills the
 * space that used to sit empty under the card.
 */
@Composable
internal fun EveryExercise(standing: LadderStanding, onOpenExercise: (String) -> Unit) {
    val rungs = ExerciseCatalogue.ladder(standing.pattern).rungs
    Caption(
        stringResource(R.string.skills_every_exercise),
        modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 8.dp, bottom = 4.dp),
    )
    Column {
        rungs.forEachIndexed { index, rung ->
            rung.options.forEach { exercise ->
                val current = exercise.id == standing.exercise?.id
                val passed = index < standing.rung
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = RowHeight)
                        .clickable(role = Role.Button, onClick = { onOpenExercise(exercise.id) })
                        .padding(horizontal = ScreenPadding, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.skills_step_number, index + 1),
                        style = LevitxType.Micro,
                        color = if (current) LevitxColors.Accent else LevitxColors.TextFaint,
                        modifier = Modifier.width(StepColumn),
                    )
                    Text(
                        text = exercise.name,
                        fontSize = 15.sp,
                        fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (passed) LevitxColors.TextFaint else LevitxColors.Text,
                        modifier = Modifier.weight(1f),
                    )
                    if (current) {
                        Text(
                            text = stringResource(R.string.exercise_rung_current),
                            style = LevitxType.Micro,
                            color = LevitxColors.Accent,
                        )
                    }
                }
                Rule(Modifier.padding(horizontal = ScreenPadding))
            }
        }
    }
}
