package app.levitx.phone.body

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.levitx.core.coach.Equipment
import app.levitx.core.load.LoadKit
import app.levitx.design.LevitxColors
import app.levitx.phone.R
import app.levitx.phone.ui.BackHeader
import app.levitx.phone.ui.Caption
import app.levitx.phone.ui.DataUnavailable
import app.levitx.phone.ui.KitPicker
import app.levitx.phone.ui.LocalWeightUnit
import app.levitx.phone.ui.Rule
import app.levitx.phone.ui.ScreenPadding
import app.levitx.phone.ui.kitName

/** Your kit: connects [BodyViewModel] to [KitScreen]. */
@Composable
fun KitRoute(onBack: () -> Unit, viewModel: BodyViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    KitScreen(
        uiState = uiState,
        onBack = onBack,
        actions = BodyActions(
            onSaveBodyweight = viewModel::saveBodyweight,
            onChooseEquipment = viewModel::chooseEquipment,
            onAddBand = viewModel::addBand,
            onDeleteBand = viewModel::deleteBand,
            onOpenSettings = {},
            onChangeLoadKit = viewModel::updateLoadKit,
        ),
    )
}

/**
 * Everything the plan may use, on its own screen so the Body tab stays about
 * the body: the kit, the weights it can add, and the bands. Opened from the
 * kit row on Body. Changes save as they're made, as they did on Body.
 */
@Composable
fun KitScreen(uiState: BodyUiState, onBack: () -> Unit, actions: BodyActions, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().background(LevitxColors.Background)) {
        BackHeader(stringResource(R.string.kit_screen_title), onBack)
        when (uiState) {
            BodyUiState.Loading -> Unit

            BodyUiState.Unavailable -> DataUnavailable()

            is BodyUiState.Ready -> Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Column(modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 22.dp)) {
                    Caption(stringResource(R.string.body_kit_label), modifier = Modifier.padding(bottom = 12.dp))
                    KitPicker(
                        uiState.equipment,
                        onChooseNone = { actions.onChooseEquipment(null) },
                        onToggle = actions.onChooseEquipment,
                    )
                }
                Weights(uiState.loadKit, LocalWeightUnit.current, actions.onChangeLoadKit)
                Bands(
                    bands = uiState.bands,
                    bodyweightKg = uiState.trend?.currentKg,
                    onAddBand = actions.onAddBand,
                    onDeleteBand = actions.onDeleteBand,
                )
            }
        }
    }
}

/**
 * One row on Body that says what kit the plan can use, in a line, and opens
 * [KitScreen]. It replaces the kit, weights and bands that used to fill the
 * bottom half of the tab.
 */
@Composable
internal fun KitRow(equipment: Set<Equipment>, loadKit: LoadKit, onOpen: () -> Unit) {
    val summary = kitSummary(equipment, loadKit)
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onOpen)
                .padding(horizontal = ScreenPadding, vertical = 18.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Caption(stringResource(R.string.body_kit_label))
                Text(
                    text = summary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = LevitxColors.Text,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Icon(
                painterResource(R.drawable.ic_chevron_forward),
                contentDescription = null,
                tint = LevitxColors.TextFaint,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        Rule()
    }
}

/** "Pull-up bar or a park, Bands, Weighted vest", or what the plan uses with nothing. */
@Composable
private fun kitSummary(equipment: Set<Equipment>, loadKit: LoadKit): String {
    val names = Equipment.entries.filter { it in equipment }.map { kitName(it) } +
        listOfNotNull(
            stringResource(R.string.body_vest).takeIf { loadKit.vestMaxKg > 0.0 },
            stringResource(R.string.body_belt).takeIf { loadKit.hasBelt },
            stringResource(R.string.kit_summary_plates).takeIf { loadKit.platesKg.isNotEmpty() },
        )
    return if (names.isEmpty()) stringResource(R.string.kit_summary_none) else names.joinToString()
}
