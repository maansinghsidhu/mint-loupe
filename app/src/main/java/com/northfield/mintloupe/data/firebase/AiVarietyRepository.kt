package com.northfield.mintloupe.data.firebase

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.mintloupe.domain.AiVarietyInspection
import com.northfield.mintloupe.domain.CoinSeries
import com.northfield.mintloupe.domain.NumismaticEngine
import com.northfield.mintloupe.domain.OpticalFilterMode
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AiVarietyRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val appContext = context.applicationContext

    suspend fun inspectSpecimen(
        series: CoinSeries,
        grade: Int,
        filterMode: OpticalFilterMode,
        rakingAngleDeg: Int,
        zoomLevel: Float,
        specimenBitmap: Bitmap? = null,
    ): AiVarietyInspection = withContext(ioDispatcher) {
        val fallback = NumismaticEngine.offlineFallbackInspection(
            series = series,
            grade = grade,
            filterMode = filterMode,
            rakingAngleDeg = rakingAngleDeg,
        )

        if (FirebaseApp.getApps(appContext).isEmpty()) {
            return@withContext fallback
        }

        val prompt = buildString {
            appendLine("You are a master PCGS/NGC numismatist performing a macro loupe inspection.")
            appendLine("Series: ${series.name} (${series.eraYears}).")
            appendLine("User optical settings: zoom=${zoomLevel}x, filter=${filterMode.name}, rakingAngle=${rakingAngleDeg}deg.")
            appendLine("User tentative Sheldon score: $grade.")
            appendLine("Return ONLY valid JSON with keys:")
            appendLine("mintMarkAssessment (string), wearPoints (string), counterfeitRisk (string),")
            appendLine("suggestedSheldonBand (string), varietyFlag (string), confidencePercent (int 1-99), isLiveModel (true).")
        }

        runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel(
                    modelName = "gemini-2.5-flash",
                    generationConfig = generationConfig {
                        temperature = 0.2f
                        responseMimeType = "application/json"
                    },
                )
            val response = if (specimenBitmap != null) {
                model.generateContent(
                    content {
                        image(specimenBitmap)
                        text(prompt)
                    },
                )
            } else {
                model.generateContent(prompt)
            }
            val parsed = response.text?.let { NumismaticEngine.parseAiInspectionJson(it, isLiveModel = true) }
            parsed ?: fallback
        }.getOrDefault(fallback)
    }
}
