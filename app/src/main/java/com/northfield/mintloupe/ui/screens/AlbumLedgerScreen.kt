package com.northfield.mintloupe.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.mintloupe.R
import com.northfield.mintloupe.domain.NumismaticEngine
import com.northfield.mintloupe.domain.SpecimenRecord
import com.northfield.mintloupe.ui.AlbumFilter
import com.northfield.mintloupe.ui.MintLoupeUiState
import com.northfield.mintloupe.ui.MintLoupeViewModel
import com.northfield.mintloupe.ui.MintRoute
import com.northfield.mintloupe.ui.theme.TabularMetricStyle
import java.io.File
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlbumLedgerScreen(
    state: MintLoupeUiState,
    viewModel: MintLoupeViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<SpecimenRecord?>(null) }

    val importSuccessFmt = stringResource(R.string.album_import_success)
    val importErrorMsg = stringResource(R.string.album_import_error)
    val exportReadyFmt = stringResource(R.string.album_export_success)
    val proRequiredMsg = stringResource(R.string.settings_pro_card_desc)

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.readBytes()
                }
            }.getOrNull()?.let { bytes ->
                viewModel.importBackupBytes(bytes, importSuccessFmt, importErrorMsg)
            }
        }
    }

    fun shareExportFile(file: File, mimeType: String) {
        viewModel.postMessage(String.format(exportReadyFmt, file.name))
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, file.name)
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }

    val totalMelt = state.specimens.sumOf { it.meltValueUsd }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.album_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        // Portfolio Analytics Summary Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.album_portfolio_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.album_total_specimens),
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Text(
                                text = state.specimens.size.toString(),
                                style = TabularMetricStyle,
                                modifier = Modifier.testTag("txt_album_count"),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.album_total_melt),
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Text(
                                text = String.format(Locale.US, "$%.2f", totalMelt),
                                style = TabularMetricStyle,
                                modifier = Modifier.testTag("txt_album_total_melt"),
                            )
                        }
                    }
                }
            }
        }

        // Export / Import / Pro PDF / Cloud Sync Action Row
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { viewModel.exportCsv(::shareExportFile) },
                    modifier = Modifier.testTag("btn_export_csv"),
                ) {
                    Text(stringResource(R.string.album_export_csv))
                }
                OutlinedButton(
                    onClick = { viewModel.exportJsonBackup(::shareExportFile) },
                    modifier = Modifier.testTag("btn_export_json"),
                ) {
                    Text(stringResource(R.string.album_export_json))
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                    modifier = Modifier.testTag("btn_import_json"),
                ) {
                    Text(stringResource(R.string.album_import_json))
                }
                Button(
                    onClick = { viewModel.exportDealerPdf(proRequiredMsg, ::shareExportFile) },
                    modifier = Modifier.testTag("btn_export_pdf"),
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.album_export_pdf))
                }
                OutlinedButton(
                    onClick = { viewModel.syncCloudNow(proRequiredMsg) },
                    modifier = Modifier.testTag("btn_cloud_sync"),
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.album_sync_now))
                }
            }
        }

        // Search & Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.workbench.albumSearchQuery,
                    onValueChange = viewModel::updateAlbumSearch,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text(stringResource(R.string.album_search_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_album_search"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val chips = listOf(
                        AlbumFilter.ALL to R.string.album_filter_all,
                        AlbumFilter.COINS to R.string.album_filter_coins,
                        AlbumFilter.BANKNOTES to R.string.album_filter_banknotes,
                        AlbumFilter.VARIETIES to R.string.album_filter_varieties,
                    )
                    chips.forEach { (filter, resId) ->
                        FilterChip(
                            selected = state.workbench.albumFilter == filter,
                            onClick = { viewModel.setAlbumFilter(filter) },
                            label = { Text(stringResource(resId)) },
                            modifier = Modifier.testTag("album_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        if (state.filteredSpecimens.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.album_empty_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = stringResource(R.string.album_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Button(
                            onClick = { viewModel.navigateTo(MintRoute.GRADE) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("btn_empty_open_grade"),
                        ) {
                            Text(stringResource(R.string.album_empty_cta))
                        }
                    }
                }
            }
        } else {
            items(state.filteredSpecimens, key = { it.id }) { item ->
                val grade = NumismaticEngine.sheldonGradeInfo(item.sheldonGrade, item.kind)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.testTag("album_item_${item.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "${item.year}-${item.mintMark} ${item.title}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${grade.code} (${grade.categoryTitle}) · ${
                                    String.format(Locale.US, "$%.2f", item.meltValueUsd)
                                } ${item.metalSymbol}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            if (item.notes.isNotBlank()) {
                                Text(
                                    text = item.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(
                            onClick = { pendingDelete = item },
                            modifier = Modifier.testTag("btn_delete_${item.id}"),
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.album_delete_confirm))
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = {
                Text(
                    text = stringResource(R.string.album_delete_title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.album_delete_body, target.title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSpecimen(target.id)
                        pendingDelete = null
                    },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_delete"),
                ) {
                    Text(stringResource(R.string.album_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDelete = null },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_cancel_delete"),
                ) {
                    Text(stringResource(R.string.album_cancel))
                }
            },
        )
    }
}
