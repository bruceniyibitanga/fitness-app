package app.levitx.phone.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.levitx.design.LevitxColors
import app.levitx.phone.R
import app.levitx.phone.progress.WeekSquares
import app.levitx.phone.ui.Caption
import app.levitx.phone.ui.Rule
import app.levitx.phone.ui.ScreenPadding

/**
 * The way into Progress from Today: workouts per week for the last
 * [TODAY_WEEKS] weeks as the same squares Progress uses, with the total.
 * The whole card opens Progress. It only shows once there's a workout to show.
 */
@Composable
internal fun ProgressCard(weeks: List<Int>, onOpen: () -> Unit) {
    val total = weeks.sum()
    val openLabel = stringResource(R.string.today_progress_open)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = openLabel, onClick = onOpen)
            .padding(horizontal = ScreenPadding, vertical = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Caption(stringResource(R.string.today_progress_label), modifier = Modifier.weight(1f))
            Caption(openLabel, color = LevitxColors.Accent)
            Icon(
                painterResource(R.drawable.ic_chevron_forward),
                contentDescription = null,
                tint = LevitxColors.Accent,
                modifier = Modifier.padding(start = 4.dp).size(16.dp),
            )
        }
        Text(
            text = pluralStringResource(R.plurals.today_progress_total, total, total),
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            color = LevitxColors.Text,
            modifier = Modifier.padding(top = 10.dp),
        )
        WeekSquares(weeks, Modifier.padding(top = 14.dp).fillMaxWidth(), square = 8.dp)
    }
    Rule()
}
