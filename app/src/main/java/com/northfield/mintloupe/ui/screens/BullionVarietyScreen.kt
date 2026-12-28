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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.northfield.mintloupe.domain.MetalPreset
import com.northfield.mintloupe.domain.NumismaticEngine
import com.northfield.mintloupe.ui.MintLoupeUiState
import com.northfield.mintloupe.ui.MintLoupeViewModel
import com.northfield.mintloupe.ui.theme.TabularMetricStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BullionVarietyScreen(
    state: MintLoupeUiState,
    viewModel: MintLoupeViewModel,
    modifier: Modifier = Modifier,
) {
    val wb = state.workbench
    val melt = state.meltCalculation
    val formattedUsd = String.format(Locale.US, "$%.2f", melt.meltValueUsd)
    val formattedOz = String.format(Locale.US, "%.4f ozt (%.2fg)", melt.pureTroyOunces, melt.pureGrams)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.bullion_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        // Intrinsic Melt Floor Readout Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.bullion_intrinsic_floor),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = formattedUsd,
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.testTag("txt_melt_usd"),
                )
                Text(
                    text = "${stringResource(R.string.bullion_pure_metal_oz)}: $formattedOz",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    modifier = Modifier.testTag("txt_pure_oz"),
                )
            }
        }

        // Coin Presets
        Text(
            text = stringResource(R.string.bullion_preset_coins),
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MetalPreset.entries.forEach { preset ->
                FilterChip(
                    selected = wb.activePreset == preset,
                    onClick = { viewModel.selectMetalPreset(preset) },
                    label = { Text(preset.label) },
                    modifier = Modifier.testTag("preset_${preset.id}"),
                )
            }
        }

        // Weight, Fineness, Spot inputs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = wb.grossGramsInput,
                onValueChange = { viewModel.updateBullionInputs(grossGrams = it) },
                label = { Text(stringResource(R.string.bullion_gross_weight_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_gross_grams"),
            )
            OutlinedTextField(
                value = wb.purityInput,
                onValueChange = { viewModel.updateBullionInputs(purity = it) },
                label = { Text(stringResource(R.string.bullion_purity_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_purity"),
            )
        }

        OutlinedTextField(
            value = wb.spotPriceInput,
            onValueChange = { viewModel.updateBullionInputs(spotPrice = it) },
            label = { Text(stringResource(R.string.bullion_spot_price_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_spot_price"),
        )

        OutlinedButton(
            onClick = viewModel::applyBullionToNewSpecimen,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_apply_weight"),
        ) {
            Text(stringResource(R.string.bullion_apply_to_specimen))
        }

        Spacer(Modifier.height(4.dp))

        // Die Variety & VAM Reference Guide
        Text(
            text = stringResource(R.string.bullion_variety_guide_title),
            style = MaterialTheme.typography.titleMedium,
        )
        if (!state.isProActive) {
            Text(
                text = stringResource(R.string.bullion_variety_pro_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        NumismaticEngine.varietyGuides().forEach { variety ->
            val checked = variety.id in state.verifiedVarieties
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "${variety.code} · ${variety.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = variety.diagnosticCue,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = variety.rarityTier,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { viewModel.toggleVarietyVerified(variety.id, checked) },
                        modifier = Modifier.testTag("variety_check_${variety.id}"),
                    )
                }
            }
        }
    }
}
