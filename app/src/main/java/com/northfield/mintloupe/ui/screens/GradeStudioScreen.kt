package com.northfield.mintloupe.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.mintloupe.R
import com.northfield.mintloupe.domain.NumismaticEngine
import com.northfield.mintloupe.domain.SpecimenKind
import com.northfield.mintloupe.ui.MintLoupeUiState
import com.northfield.mintloupe.ui.MintLoupeViewModel
import com.northfield.mintloupe.ui.components.SheldonLadderCanvas
import com.northfield.mintloupe.ui.theme.TabularMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradeStudioScreen(
    state: MintLoupeUiState,
    viewModel: MintLoupeViewModel,
    modifier: Modifier = Modifier,
) {
    val wb = state.workbench
    val gradeInfo = NumismaticEngine.sheldonGradeInfo(wb.sheldonScore, wb.specimenKind)
    val series = state.selectedSeries
    val savedMsg = stringResource(R.string.grade_saved_msg)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.grade_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        // Coin Sheldon vs Banknote IBNS toggle
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = wb.specimenKind == SpecimenKind.COIN,
                onClick = { viewModel.setSpecimenKind(SpecimenKind.COIN) },
                label = { Text(stringResource(R.string.grade_mode_coin)) },
                modifier = Modifier.testTag("mode_coin"),
            )
            FilterChip(
                selected = wb.specimenKind == SpecimenKind.BANKNOTE,
                onClick = { viewModel.setSpecimenKind(SpecimenKind.BANKNOTE) },
                label = { Text(stringResource(R.string.grade_mode_banknote)) },
                modifier = Modifier.testTag("mode_banknote"),
            )
        }

        // Active Grade Hero Card + Tactile Sheldon Ladder Canvas
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.grade_active_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${gradeInfo.code} · ${gradeInfo.categoryTitle}",
                            style = TabularMetricStyle,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("txt_selected_grade"),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.setSheldonScore(wb.sheldonScore - 1) },
                            modifier = Modifier.testTag("btn_grade_minus"),
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "-1")
                        }
                        IconButton(
                            onClick = { viewModel.setSheldonScore(wb.sheldonScore + 1) },
                            modifier = Modifier.testTag("btn_grade_plus"),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "+1")
                        }
                    }
                }

                SheldonLadderCanvas(
                    score = wb.sheldonScore,
                    onScoreChange = viewModel::setSheldonScore,
                    modifier = Modifier.testTag("sheldon_ladder_canvas"),
                )

                // Quick detent grade chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(4, 12, 20, 40, 50, 58, 63, 65, 67).forEach { stop ->
                        FilterChip(
                            selected = wb.sheldonScore == stop,
                            onClick = { viewModel.setSheldonScore(stop) },
                            label = {
                                Text(
                                    text = NumismaticEngine.sheldonGradeInfo(stop, wb.specimenKind).code,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            modifier = Modifier.testTag("chip_grade_$stop"),
                        )
                    }
                }

                Text(
                    text = gradeInfo.lusterAndWearCue,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        // High-Point Wear Diagnostic & Mint Mark Placement Guide
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${series.name} (${series.eraYears})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.grade_wear_rubric_title),
                    style = MaterialTheme.typography.labelLarge,
                )
                series.highPointWearZones.forEach { zone ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                        Text(text = zone, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.grade_mint_mark_guide_title),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = series.mintMarkPlacement,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Specimen Logging Form
        OutlinedTextField(
            value = wb.specimenTitleInput,
            onValueChange = { viewModel.updateSpecimenForm(title = it) },
            label = { Text(stringResource(R.string.grade_specimen_title_label)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_specimen_title"),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = wb.yearInput,
                onValueChange = { viewModel.updateSpecimenForm(year = it.filter(Char::isDigit).take(4)) },
                label = { Text(stringResource(R.string.grade_year_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_specimen_year"),
            )
            OutlinedTextField(
                value = wb.mintMarkInput,
                onValueChange = { viewModel.updateSpecimenForm(mintMark = it.take(6)) },
                label = { Text(stringResource(R.string.grade_mint_mark_label)) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_specimen_mint_mark"),
            )
        }

        OutlinedTextField(
            value = wb.notesInput,
            onValueChange = { viewModel.updateSpecimenForm(notes = it) },
            label = { Text(stringResource(R.string.grade_notes_label)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_specimen_notes"),
        )

        Button(
            onClick = { viewModel.saveSpecimenFromStudio(savedMsg) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("btn_save_specimen"),
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.grade_save_specimen_btn))
        }
        Spacer(Modifier.height(24.dp))
    }
}
