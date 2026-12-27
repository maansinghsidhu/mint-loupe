package com.northfield.mintloupe.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.mintloupe.AppContainer
import com.northfield.mintloupe.BuildConfig
import com.northfield.mintloupe.MintLoupeApp
import com.northfield.mintloupe.data.billing.BillingState
import com.northfield.mintloupe.data.firebase.CloudAuthState
import com.northfield.mintloupe.data.local.StudioPreferences
import com.northfield.mintloupe.domain.AiVarietyInspection
import com.northfield.mintloupe.domain.CoinSeries
import com.northfield.mintloupe.domain.MeltCalculation
import com.northfield.mintloupe.domain.MetalPreset
import com.northfield.mintloupe.domain.NumismaticEngine
import com.northfield.mintloupe.domain.OpticalFilterMode
import com.northfield.mintloupe.domain.SpecimenKind
import com.northfield.mintloupe.domain.SpecimenRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.UUID

enum class MintRoute(val route: String) {
    LOUPE("loupe"),
    GRADE("grade"),
    BULLION("bullion"),
    ALBUM("album"),
}

enum class AlbumFilter {
    ALL,
    COINS,
    BANKNOTES,
    VARIETIES,
}

data class LoupeWorkbenchState(
    val activeRoute: MintRoute = MintRoute.LOUPE,
    val selectedSeriesId: String = "morgan_dollar",
    val zoomLevel: Float = 4f,
    val rakingAngleDeg: Int = 45,
    val edgeContrastGain: Float = 0.55f,
    val filterMode: OpticalFilterMode = OpticalFilterMode.RAKING_CONTRAST,
    val torchEnabled: Boolean = false,
    val cameraAvailable: Boolean = false,
    val specimenKind: SpecimenKind = SpecimenKind.COIN,
    val sheldonScore: Int = 63,
    val specimenTitleInput: String = "1921-S Morgan Dollar",
    val mintMarkInput: String = "S",
    val yearInput: String = "1921",
    val notesInput: String = "",
    val activePreset: MetalPreset = MetalPreset.MORGAN_PEACE_90,
    val grossGramsInput: String = "26.73",
    val purityInput: String = "0.900",
    val spotPriceInput: String = "31.50",
    val albumSearchQuery: String = "",
    val albumFilter: AlbumFilter = AlbumFilter.ALL,
    val showSettingsSheet: Boolean = false,
    val isAiInspecting: Boolean = false,
    val latestAiResult: AiVarietyInspection? = null,
    val latestExportFile: File? = null,
    val snackbarMessage: String? = null,
)

data class MintLoupeUiState(
    val workbench: LoupeWorkbenchState = LoupeWorkbenchState(),
    val preferences: StudioPreferences = StudioPreferences(),
    val billing: BillingState = BillingState(),
    val cloudAuth: CloudAuthState = CloudAuthState(),
    val specimens: List<SpecimenRecord> = emptyList(),
    val verifiedVarieties: Set<String> = emptySet(),
) {
    val catalog: List<CoinSeries>
        get() = NumismaticEngine.coinCatalog()

    val selectedSeries: CoinSeries
        get() = catalog.firstOrNull { it.id == workbench.selectedSeriesId } ?: catalog.first()

    val isProActive: Boolean
        get() = billing.isProActive

    val meltCalculation: MeltCalculation
        get() = NumismaticEngine.calculateMeltValue(
            grossGrams = workbench.grossGramsInput.toDoubleOrNull() ?: 0.0,
            purity = workbench.purityInput.toDoubleOrNull() ?: 0.0,
            spotPerTroyOzUsd = workbench.spotPriceInput.toDoubleOrNull() ?: 0.0,
        )

    val filteredSpecimens: List<SpecimenRecord>
        get() {
            val query = workbench.albumSearchQuery.trim().lowercase()
            return specimens.filter { s ->
                val matchesKind = when (workbench.albumFilter) {
                    AlbumFilter.ALL -> true
                    AlbumFilter.COINS -> s.kind == SpecimenKind.COIN
                    AlbumFilter.BANKNOTES -> s.kind == SpecimenKind.BANKNOTE
                    AlbumFilter.VARIETIES -> s.varietyVerified || s.varietyCode.isNotBlank()
                }
                val matchesQuery = query.isEmpty() ||
                    s.title.lowercase().contains(query) ||
                    s.mintMark.lowercase().contains(query) ||
                    s.year.toString().contains(query) ||
                    s.notes.lowercase().contains(query)
                matchesKind && matchesQuery
            }
        }
}

class MintLoupeViewModel @JvmOverloads constructor(
    application: Application,
    private val container: AppContainer = (application as MintLoupeApp).container,
) : AndroidViewModel(application) {

    private val workbenchFlow = MutableStateFlow(LoupeWorkbenchState())
    private val _snackbar = MutableStateFlow<String?>(null)
    val snackbar: StateFlow<String?> = _snackbar.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = container.preferencesRepository.current()
            if (BuildConfig.DEBUG && prefs.debugProPreview) {
                container.billingRepository.setDebugProPreview(true)
            }
            if (prefs.selectedSeriesId != workbenchFlow.value.selectedSeriesId) {
                selectSeries(prefs.selectedSeriesId)
            }
        }
    }

    val uiState: StateFlow<MintLoupeUiState> = combine(
        combine(
            workbenchFlow,
            container.preferencesRepository.preferencesFlow,
            container.billingRepository.state,
        ) { wb, prefs, bill -> Triple(wb, prefs, bill) },
        combine(
            container.cloudSyncRepository.state,
            container.vaultRepository.specimensFlow,
            container.vaultRepository.verifiedVarietiesFlow,
        ) { cloud, specs, vars -> Triple(cloud, specs, vars) },
    ) { (wb, prefs, bill), (cloud, specs, vars) ->
        MintLoupeUiState(
            workbench = wb,
            preferences = prefs,
            billing = bill,
            cloudAuth = cloud,
            specimens = specs,
            verifiedVarieties = vars,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MintLoupeUiState(),
    )

    fun navigateTo(route: MintRoute) {
        workbenchFlow.update { it.copy(activeRoute = route) }
    }

    fun navigateToRouteName(routeName: String?) {
        val target = MintRoute.entries.firstOrNull { it.route.equals(routeName, ignoreCase = true) }
        if (target != null) {
            navigateTo(target)
        }
    }

    fun setZoomLevel(zoom: Float) {
        workbenchFlow.update { it.copy(zoomLevel = zoom.coerceIn(1f, 8f)) }
    }

    fun setRakingAngle(deg: Int) {
        workbenchFlow.update { it.copy(rakingAngleDeg = ((deg % 360) + 360) % 360) }
    }

    fun setEdgeContrastGain(gain: Float) {
        workbenchFlow.update { it.copy(edgeContrastGain = gain.coerceIn(0f, 1f)) }
    }

    fun setFilterMode(mode: OpticalFilterMode) {
        workbenchFlow.update { it.copy(filterMode = mode) }
    }

    fun toggleTorch() {
        workbenchFlow.update { it.copy(torchEnabled = !it.torchEnabled) }
    }

    fun setCameraAvailable(available: Boolean) {
        workbenchFlow.update { it.copy(cameraAvailable = available) }
    }

    fun selectSeries(seriesId: String) {
        val series = NumismaticEngine.coinCatalog().firstOrNull { it.id == seriesId } ?: return
        workbenchFlow.update {
            it.copy(
                selectedSeriesId = series.id,
                activePreset = series.defaultPreset,
                grossGramsInput = series.defaultPreset.defaultGrossGrams.toString(),
                purityInput = series.defaultPreset.defaultPurity.toString(),
                spotPriceInput = series.defaultPreset.defaultSpotUsdPerOz.toString(),
            )
        }
        viewModelScope.launch {
            container.preferencesRepository.setSelectedSeriesId(seriesId)
        }
    }

    fun setSpecimenKind(kind: SpecimenKind) {
        workbenchFlow.update { it.copy(specimenKind = kind) }
    }

    fun setSheldonScore(score: Int) {
        workbenchFlow.update { it.copy(sheldonScore = score.coerceIn(1, 70)) }
    }

    fun updateSpecimenForm(
        title: String? = null,
        mintMark: String? = null,
        year: String? = null,
        notes: String? = null,
    ) {
        workbenchFlow.update { current ->
            current.copy(
                specimenTitleInput = title ?: current.specimenTitleInput,
                mintMarkInput = mintMark ?: current.mintMarkInput,
                yearInput = year ?: current.yearInput,
                notesInput = notes ?: current.notesInput,
            )
        }
    }

    fun selectMetalPreset(preset: MetalPreset) {
        workbenchFlow.update {
            it.copy(
                activePreset = preset,
                grossGramsInput = preset.defaultGrossGrams.toString(),
                purityInput = preset.defaultPurity.toString(),
                spotPriceInput = preset.defaultSpotUsdPerOz.toString(),
            )
        }
    }

    fun updateBullionInputs(
        grossGrams: String? = null,
        purity: String? = null,
        spotPrice: String? = null,
    ) {
        workbenchFlow.update { current ->
            current.copy(
                grossGramsInput = grossGrams ?: current.grossGramsInput,
                purityInput = purity ?: current.purityInput,
                spotPriceInput = spotPrice ?: current.spotPriceInput,
            )
        }
    }

    fun applyBullionToNewSpecimen() {
        val wb = workbenchFlow.value
        workbenchFlow.update {
            it.copy(
                activeRoute = MintRoute.GRADE,
                specimenTitleInput = "${wb.activePreset.label} Specimen",
            )
        }
    }

    fun saveSpecimenFromStudio(successMessage: String) {
        val state = uiState.value
        val wb = state.workbench
        val melt = state.meltCalculation
        val cleanTitle = wb.specimenTitleInput.trim().ifBlank { state.selectedSeries.name }
        val cleanYear = wb.yearInput.toIntOrNull()?.coerceIn(1700, 2100) ?: 1921
        val record = SpecimenRecord(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            seriesId = wb.selectedSeriesId,
            mintMark = wb.mintMarkInput.trim().ifBlank { "P" },
            year = cleanYear,
            kind = wb.specimenKind,
            sheldonGrade = wb.sheldonScore,
            metalSymbol = wb.activePreset.metalSymbol,
            grossWeightGrams = melt.grossGrams,
            netPurity = melt.purity,
            meltValueUsd = melt.meltValueUsd,
            filterUsed = wb.filterMode,
            zoomLevel = wb.zoomLevel,
            rakingAngleDeg = wb.rakingAngleDeg,
            notes = wb.notesInput.trim(),
            varietyCode = "",
            varietyVerified = false,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            container.vaultRepository.saveSpecimen(record)
            workbenchFlow.update { it.copy(notesInput = "", activeRoute = MintRoute.ALBUM) }
            postMessage(successMessage)
        }
    }

    fun logQuickFrameFromLoupe(message: String) {
        val state = uiState.value
        val wb = state.workbench
        val melt = state.meltCalculation
        val record = SpecimenRecord(
            id = UUID.randomUUID().toString(),
            title = "${state.selectedSeries.name} (${wb.zoomLevel.toInt()}x Frame)",
            seriesId = wb.selectedSeriesId,
            mintMark = wb.mintMarkInput.trim().ifBlank { "P" },
            year = wb.yearInput.toIntOrNull() ?: 1921,
            kind = wb.specimenKind,
            sheldonGrade = wb.sheldonScore,
            metalSymbol = wb.activePreset.metalSymbol,
            grossWeightGrams = melt.grossGrams,
            netPurity = melt.purity,
            meltValueUsd = melt.meltValueUsd,
            filterUsed = wb.filterMode,
            zoomLevel = wb.zoomLevel,
            rakingAngleDeg = wb.rakingAngleDeg,
            notes = "Loupe ${wb.filterMode.name} at ${wb.rakingAngleDeg}deg",
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            container.vaultRepository.saveSpecimen(record)
            postMessage(message)
        }
    }

    fun deleteSpecimen(id: String) {
        viewModelScope.launch {
            container.vaultRepository.deleteSpecimen(id)
        }
    }

    fun toggleVarietyVerified(varietyId: String, currentlyVerified: Boolean) {
        viewModelScope.launch {
            container.vaultRepository.setVarietyVerified(varietyId, !currentlyVerified)
        }
    }

    fun updateAlbumSearch(query: String) {
        workbenchFlow.update { it.copy(albumSearchQuery = query) }
    }

    fun setAlbumFilter(filter: AlbumFilter) {
        workbenchFlow.update { it.copy(albumFilter = filter) }
    }

    fun openSettingsSheet(open: Boolean) {
        workbenchFlow.update { it.copy(showSettingsSheet = open) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setUseDynamicColor(enabled)
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        container.billingRepository.setDebugProPreview(enabled)
        viewModelScope.launch {
            container.preferencesRepository.setDebugProPreview(enabled)
        }
    }

    fun launchBillingPlan(activity: Activity?, productId: String) {
        if (activity != null) {
            container.billingRepository.launchPurchase(activity, productId)
        }
    }

    fun restorePurchases() {
        container.billingRepository.restorePurchases()
    }

    fun refreshOnResume() {
        container.billingRepository.onResumeReconcile()
        container.cloudSyncRepository.refreshAuthState()
    }

    fun runAiVarietyInspection(upsellMessage: String) {
        val state = uiState.value
        if (!state.isProActive) {
            workbenchFlow.update { it.copy(showSettingsSheet = true) }
            postMessage(upsellMessage)
            return
        }
        if (workbenchFlow.value.isAiInspecting) return
        workbenchFlow.update { it.copy(isAiInspecting = true) }
        viewModelScope.launch {
            val result = runCatching {
                val bitmap = renderOpticalCalibrationBitmap(state.workbench.rakingAngleDeg)
                try {
                    container.aiVarietyRepository.inspectSpecimen(
                        series = state.selectedSeries,
                        grade = state.workbench.sheldonScore,
                        filterMode = state.workbench.filterMode,
                        rakingAngleDeg = state.workbench.rakingAngleDeg,
                        zoomLevel = state.workbench.zoomLevel,
                        specimenBitmap = bitmap,
                    )
                } finally {
                    bitmap.recycle()
                }
            }.getOrElse {
                NumismaticEngine.offlineFallbackInspection(
                    series = state.selectedSeries,
                    grade = state.workbench.sheldonScore,
                    filterMode = state.workbench.filterMode,
                    rakingAngleDeg = state.workbench.rakingAngleDeg,
                )
            }
            workbenchFlow.update {
                it.copy(
                    isAiInspecting = false,
                    latestAiResult = result,
                )
            }
        }
    }

    fun dismissAiResult() {
        workbenchFlow.update { it.copy(latestAiResult = null) }
    }

    fun exportCsv(onReady: (File, String) -> Unit) {
        val records = uiState.value.specimens
        viewModelScope.launch {
            val csv = NumismaticEngine.exportAlbumCsv(records)
            container.dealerPdfGenerator.writeExportText("MintLoupe_Album.csv", csv)
                .onSuccess { file ->
                    workbenchFlow.update { it.copy(latestExportFile = file) }
                    onReady(file, "text/csv")
                }
        }
    }

    fun exportJsonBackup(onReady: (File, String) -> Unit) {
        val records = uiState.value.specimens
        viewModelScope.launch {
            val payload = NumismaticEngine.exportAlbumJson(records)
            container.dealerPdfGenerator.writeExportText("MintLoupe_Backup.json", payload)
                .onSuccess { file ->
                    workbenchFlow.update { it.copy(latestExportFile = file) }
                    onReady(file, "application/json")
                }
        }
    }

    fun exportDealerPdf(proRequiredMessage: String, onReady: (File, String) -> Unit) {
        val state = uiState.value
        if (!state.isProActive) {
            workbenchFlow.update { it.copy(showSettingsSheet = true) }
            postMessage(proRequiredMessage)
            return
        }
        viewModelScope.launch {
            container.dealerPdfGenerator.generateDealerCatalogPdf(state.specimens)
                .onSuccess { file ->
                    workbenchFlow.update { it.copy(latestExportFile = file) }
                    onReady(file, "application/pdf")
                }
        }
    }

    fun importBackupUri(uri: Uri, successFormat: String, errorMsg: String) {
        viewModelScope.launch {
            val boundedBytes = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        val maxAllowed = NumismaticEngine.MAX_IMPORT_BYTES
                        val buffer = ByteArray(8192)
                        val out = ByteArrayOutputStream()
                        while (true) {
                            val read = stream.read(buffer)
                            if (read <= 0) break
                            if (out.size() + read > maxAllowed) {
                                return@use null
                            }
                            out.write(buffer, 0, read)
                        }
                        out.toByteArray()
                    }
                }.getOrNull()
            }
            if (boundedBytes == null) {
                postMessage(errorMsg)
                return@launch
            }
            importBackupBytes(boundedBytes, successFormat, errorMsg)
        }
    }

    fun importBackupBytes(bytes: ByteArray, successFormat: String, errorMsg: String) {
        viewModelScope.launch {
            if (bytes.size > NumismaticEngine.MAX_IMPORT_BYTES) {
                postMessage(errorMsg)
                return@launch
            }
            val parsed = NumismaticEngine.importAlbumJson(bytes.toString(Charsets.UTF_8))
            parsed.onSuccess { list ->
                container.vaultRepository.importSpecimens(list)
                postMessage(String.format(Locale.getDefault(), successFormat, list.size))
            }.onFailure {
                postMessage(errorMsg)
            }
        }
    }

    fun signInWithGoogle(activity: Activity?) {
        if (activity == null) return
        viewModelScope.launch {
            container.cloudSyncRepository.signInWithGoogle(activity)
                .onSuccess { email -> postMessage(email) }
                .onFailure { err -> postMessage(err.message ?: "Sign-in unavailable offline") }
        }
    }

    fun signOutCloud() {
        container.cloudSyncRepository.signOut()
    }

    fun syncCloudNow(proRequiredMessage: String) {
        val state = uiState.value
        if (!state.isProActive) {
            workbenchFlow.update { it.copy(showSettingsSheet = true) }
            postMessage(proRequiredMessage)
            return
        }
        viewModelScope.launch {
            container.cloudSyncRepository.syncSpecimensToCloud(state.specimens)
                .onSuccess { merged ->
                    container.vaultRepository.importSpecimens(merged)
                    container.preferencesRepository.setLastCloudSync(System.currentTimeMillis())
                    postMessage("Synced ${merged.size} specimens")
                }
                .onFailure { err ->
                    postMessage(err.message ?: "Offline vault active")
                }
        }
    }

    fun postMessage(msg: String) {
        _snackbar.value = msg
    }

    fun clearMessage() {
        _snackbar.value = null
    }

    private fun renderOpticalCalibrationBitmap(rakingAngleDeg: Int): Bitmap {
        val bmp = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(16, 20, 19))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(196, 143, 42)
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawCircle(128f, 128f, 96f, paint)
        paint.textSize = 18f
        paint.style = Paint.Style.FILL
        canvas.drawText("MINTLOUPE ${rakingAngleDeg}DEG", 40f, 134f, paint)
        return bmp
    }
}
