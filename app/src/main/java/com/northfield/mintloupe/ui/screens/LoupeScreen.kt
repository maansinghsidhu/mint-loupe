package com.northfield.mintloupe.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.mintloupe.R
import com.northfield.mintloupe.domain.AiVarietyInspection
import com.northfield.mintloupe.domain.OpticalFilterMode
import com.northfield.mintloupe.ui.MintLoupeUiState
import com.northfield.mintloupe.ui.MintLoupeViewModel
import com.northfield.mintloupe.ui.components.CameraMacroPreview
import com.northfield.mintloupe.ui.components.LoupeReticleCanvas
import com.northfield.mintloupe.ui.theme.BrassDarkPrimary
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoupeScreen(
    state: MintLoupeUiState,
    viewModel: MintLoupeViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    val wb = state.workbench
    val upsellMsg = stringResource(R.string.loupe_ai_pro_upsell)
    val capturedMsg = stringResource(R.string.loupe_captured_msg)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.loupe_subtitle),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Optical Macro Stage + Interactive Loupe Reticle Canvas
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C100F)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.12f)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                CameraMacroPreview(
                    hasCameraPermission = hasCameraPermission,
                    zoomLevel = wb.zoomLevel,
                    torchEnabled = wb.torchEnabled,
                    onCameraAvailabilityChanged = viewModel::setCameraAvailable,
                    modifier = Modifier.fillMaxSize(),
                )

                LoupeReticleCanvas(
                    rakingAngleDeg = wb.rakingAngleDeg,
                    edgeContrastGain = wb.edgeContrastGain,
                    zoomLevel = wb.zoomLevel,
                    filterMode = wb.filterMode,
                    showCalibrationCoin = !wb.cameraAvailable,
                    onRakingAngleChange = viewModel::setRakingAngle,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("loupe_reticle_canvas"),
                )

                // Top bar inside stage: zoom/angle badge + torch toggle with non-overlapping clearance
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC101413))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.loupe_zoom_label, wb.zoomLevel.roundToInt()),
                            style = MaterialTheme.typography.labelLarge,
                            color = BrassDarkPrimary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.loupe_raking_angle_label, wb.rakingAngleDeg),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF2EFE7),
                        )
                    }

                    IconButton(
                        onClick = viewModel::toggleTorch,
                        modifier = Modifier.testTag("btn_torch"),
                    ) {
                        Icon(
                            imageVector = if (wb.torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = stringResource(R.string.cd_toggle_torch),
                            tint = if (wb.torchEnabled) BrassDarkPrimary else Color(0xFFF2EFE7),
                        )
                    }
                }

                // Bottom camera permission or live indicator
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0xBB101413))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (wb.cameraAvailable) {
                            stringResource(R.string.loupe_camera_ready)
                        } else {
                            stringResource(R.string.loupe_stage_fallback)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF2EFE7),
                        modifier = Modifier.weight(1f),
                    )
                    if (!hasCameraPermission) {
                        TextButton(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.textButtonColors(contentColor = BrassDarkPrimary),
                            modifier = Modifier.testTag("btn_enable_camera"),
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.loupe_enable_camera))
                        }
                    }
                }
            }
        }

        // Magnification selector (1x, 2x, 4x, 8x)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(1f, 2f, 4f, 8f).forEach { factor ->
                val intZoom = factor.toInt()
                FilterChip(
                    selected = wb.zoomLevel.roundToInt() == intZoom,
                    onClick = { viewModel.setZoomLevel(factor) },
                    label = { Text("${intZoom}x", style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("zoom_${intZoom}x"),
                )
            }
        }

        // Optical Filter Matrix selector
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val filters = listOf(
                OpticalFilterMode.NATURAL to R.string.loupe_filter_natural,
                OpticalFilterMode.RAKING_CONTRAST to R.string.loupe_filter_raking,
                OpticalFilterMode.NEGATIVE_INVERT to R.string.loupe_filter_invert,
                OpticalFilterMode.EDGE_RELIEF to R.string.loupe_filter_edge,
            )
            filters.forEach { (mode, labelRes) ->
                FilterChip(
                    selected = wb.filterMode == mode,
                    onClick = { viewModel.setFilterMode(mode) },
                    label = { Text(stringResource(labelRes)) },
                    modifier = Modifier.testTag("filter_${mode.name.lowercase()}"),
                )
            }
        }

        // Raking-light azimuth & edge-contrast sliders
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.loupe_raking_angle_label, wb.rakingAngleDeg),
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = wb.rakingAngleDeg.toFloat(),
                    onValueChange = { viewModel.setRakingAngle(it.roundToInt()) },
                    valueRange = 0f..359f,
                    modifier = Modifier.testTag("slider_raking_angle"),
                )
                Text(
                    text = stringResource(R.string.loupe_contrast_label, (wb.edgeContrastGain * 100).roundToInt()),
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = wb.edgeContrastGain,
                    onValueChange = viewModel::setEdgeContrastGain,
                    valueRange = 0f..1f,
                    modifier = Modifier.testTag("slider_edge_contrast"),
                )
            }
        }

        // Reference coin series chips
        Text(
            text = stringResource(R.string.loupe_specimen_label),
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            state.catalog.forEach { series ->
                FilterChip(
                    selected = series.id == wb.selectedSeriesId,
                    onClick = { viewModel.selectSeries(series.id) },
                    label = { Text(series.name) },
                    modifier = Modifier.testTag("series_${series.id}"),
                )
            }
        }

        // Primary Loupe Actions: AI Variety Check + Log Frame
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { viewModel.logQuickFrameFromLoupe(capturedMsg) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("btn_log_frame"),
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.loupe_save_frame_btn))
            }

            Button(
                onClick = { viewModel.runAiVarietyInspection(upsellMsg) },
                enabled = !wb.isAiInspecting,
                modifier = Modifier
                    .weight(1.2f)
                    .heightIn(min = 50.dp)
                    .testTag("btn_ai_inspect"),
            ) {
                if (wb.isAiInspecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (wb.isAiInspecting) {
                        stringResource(R.string.loupe_ai_running)
                    } else {
                        stringResource(R.string.loupe_ai_inspect_btn)
                    },
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    wb.latestAiResult?.let { aiResult ->
        AiDiagnosticDialog(
            result = aiResult,
            onDismiss = viewModel::dismissAiResult,
        )
    }
}

@Composable
private fun AiDiagnosticDialog(
    result: AiVarietyInspection,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                Text(
                    text = stringResource(R.string.ai_result_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = if (result.isLiveModel) {
                        stringResource(R.string.ai_source_live)
                    } else {
                        stringResource(R.string.ai_source_offline)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.testTag("ai_result_source_badge"),
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AiSection(stringResource(R.string.ai_mint_mark_heading), result.mintMarkAssessment)
                AiSection(stringResource(R.string.ai_wear_points_heading), result.wearPoints)
                AiSection(stringResource(R.string.ai_counterfeit_heading), result.counterfeitRisk)
                AiSection(stringResource(R.string.ai_suggested_band_heading), result.suggestedSheldonBand)
                AiSection(stringResource(R.string.ai_variety_flag_heading), result.varietyFlag)
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_close_ai_dialog"),
            ) {
                Text(stringResource(R.string.ai_close))
            }
        },
    )
}

@Composable
private fun AiSection(heading: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
