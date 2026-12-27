package com.northfield.mintloupe.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale
import kotlin.math.roundToInt

object NumismaticEngine {
    const val GRAMS_PER_TROY_OUNCE = 31.1034768
    const val MAX_IMPORT_BYTES = 2_000_000
    const val MAX_IMPORT_ITEMS = 500

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    val sheldonDetentStops: List<Int> = listOf(1, 3, 4, 6, 8, 12, 15, 20, 30, 40, 45, 50, 55, 58, 60, 63, 65, 67, 70)

    fun sheldonGradeInfo(rawScore: Int, kind: SpecimenKind = SpecimenKind.COIN): SheldonGrade {
        val score = rawScore.coerceIn(1, 70)
        return if (kind == SpecimenKind.BANKNOTE) {
            banknoteGradeInfo(score)
        } else {
            coinGradeInfo(score)
        }
    }

    private fun coinGradeInfo(score: Int): SheldonGrade {
        val (prefix, title, cue) = when (score) {
            1 -> Triple("P", "Poor", "Barely identifiable type and date; rim merged into fields.")
            2 -> Triple("FR", "Fair", "Mostly worn smooth; outline of portrait and major legends remain.")
            3 -> Triple("AG", "About Good", "Heavy wear; rim worn into tops of lettering, date readable.")
            in 4..5 -> Triple("G", "Good", "Full rim separates fields from edge; major hair/feather lines flat.")
            in 6..7 -> Triple("G+", "Good Plus", "Strong full rim with faint separation on peripheral design elements.")
            in 8..11 -> Triple("VG", "Very Good", "3+ letters of LIBERTY visible; major raised outlines defined.")
            in 12..14 -> Triple("F", "Fine", "All LIBERTY letters legible; moderate even wear over high points.")
            in 15..19 -> Triple("F+", "Fine Plus", "Sharp mid-level details; hair strands begin separating near crown.")
            in 20..29 -> Triple("VF", "Very Fine", "Light wear only on highest hair/wing tips; crisp lettering.")
            in 30..39 -> Triple("VF+", "Choice Very Fine", "Complete design separation with minor flatness at apexes.")
            in 40..44 -> Triple("EF", "Extremely Fine", "Sharp detail throughout; traces of mint luster in protected recesses.")
            in 45..49 -> Triple(
                "EF+",
                "Choice Extremely Fine",
                "Up to half of original mint luster remains around stars and legends.",
            )
            in 50..54 -> Triple("AU", "About Uncirculated", "Slight friction on highest focal points; 50%+ mint luster intact.")
            in 55..57 -> Triple(
                "AU+",
                "Choice About Uncirculated",
                "75%+ lustrous surfaces with trace cabinet rub on crown/cheek.",
            )
            in 58..59 -> Triple(
                "AU",
                "Gem About Uncirculated",
                "Full cartwheel luster with near-microscopic high-point friction.",
            )
            in 60..62 -> Triple("MS", "Mint State", "Uncirculated with zero wear; noticeable contact marks or bag chatter.")
            in 63..64 -> Triple("MS", "Choice Mint State", "Strong luster and eye appeal with scattered minor contact marks.")
            in 65..66 -> Triple("MS", "Gem Mint State", "Crisp strike, booming cartwheel luster, and clean primary focal zones.")
            in 67..69 -> Triple("MS", "Superb Gem", "Virtually flawless surfaces under 5x loupe; needle-sharp strike.")
            else -> Triple("MS", "Perfect Mint State", "Zero post-strike marks visible under 5x–8x optical magnification.")
        }
        return SheldonGrade(
            numericScore = score,
            code = "$prefix-$score",
            categoryTitle = title,
            lusterAndWearCue = cue,
            kind = SpecimenKind.COIN,
        )
    }

    private fun banknoteGradeInfo(score: Int): SheldonGrade {
        val (prefix, title, cue) = when (score) {
            in 1..3 -> Triple("P", "Poor / Rag", "Severe limpness, missing pieces, taped tears, or heavy soiling.")
            in 4..7 -> Triple("G", "Good", "Heavily circulated, limp paper, rounded corners, small margin splits.")
            in 8..11 -> Triple("VG", "Very Good", "Numerous folds and creases; intact design, moderate toning.")
            in 12..19 -> Triple("F", "Fine", "Noticeable circulation and soft paper; no major edge tears.")
            in 20..34 -> Triple("VF", "Very Fine", "Crispness remaining with 5–10 light folds and clean margins.")
            in 35..49 -> Triple("EF", "Extremely Fine", "Crisp original sizing with up to three light folds; sharp corners.")
            in 50..59 -> Triple(
                "AU",
                "About Uncirculated",
                "Near-new paper snap with a single light counting flick or center fold.",
            )
            in 60..64 -> Triple("UNC", "Uncirculated", "Zero folds or creases; minor handling wave or slight centering shift.")
            in 65..69 -> Triple("Gem UNC", "Gem Uncirculated", "Original embossed intaglio ink, crisp paper snap, wide margins.")
            else -> Triple("Superb Gem", "Perfect Note", "Flawless 70/30+ centering, untouched corners, peak embossing.")
        }
        return SheldonGrade(
            numericScore = score,
            code = "$prefix-$score",
            categoryTitle = title,
            lusterAndWearCue = cue,
            kind = SpecimenKind.BANKNOTE,
        )
    }

    fun calculateMeltValue(
        grossGrams: Double,
        purity: Double,
        spotPerTroyOzUsd: Double,
    ): MeltCalculation {
        val safeGrams = grossGrams.coerceIn(0.0, 100_000.0)
        val safePurity = purity.coerceIn(0.0, 1.0)
        val safeSpot = spotPerTroyOzUsd.coerceIn(0.0, 1_000_000.0)
        val pureGrams = safeGrams * safePurity
        val pureOz = pureGrams / GRAMS_PER_TROY_OUNCE
        val rawUsd = pureOz * safeSpot
        val roundedUsd = (rawUsd * 100.0).roundToInt() / 100.0
        return MeltCalculation(
            grossGrams = safeGrams,
            purity = safePurity,
            pureGrams = pureGrams,
            pureTroyOunces = pureOz,
            spotUsdPerTroyOz = safeSpot,
            meltValueUsd = roundedUsd,
        )
    }

    fun coinCatalog(): List<CoinSeries> = listOf(
        CoinSeries(
            id = "morgan_dollar",
            name = "Morgan Silver Dollar",
            eraYears = "1878–1921",
            mintMarks = listOf("P (None)", "O", "S", "CC", "D"),
            mintMarkPlacement = "Reverse below wreath ribbon bow, directly above 'DO' in DOLLAR.",
            highPointWearZones = listOf(
                "Obverse: Hair curls above ear & cotton bolls",
                "Obverse: Cheekbone luster breaks",
                "Reverse: Eagle breast feathers & wing tips",
            ),
            defaultPreset = MetalPreset.MORGAN_PEACE_90,
        ),
        CoinSeries(
            id = "mercury_dime",
            name = "Mercury Winged Liberty Dime",
            eraYears = "1916–1945",
            mintMarks = listOf("P (None)", "D", "S"),
            mintMarkPlacement = "Reverse lower-left rim, right of the 'E' in ONE and left of fasces.",
            highPointWearZones = listOf(
                "Obverse: Wing feathers above temple",
                "Reverse: Horizontal center bands on fasces (Split Bands check)",
                "Reverse: Diagonal fasces rod lines",
            ),
            defaultPreset = MetalPreset.MERCURY_DIME_90,
        ),
        CoinSeries(
            id = "lincoln_cent",
            name = "Lincoln Wheat / Memorial Cent",
            eraYears = "1909–Present",
            mintMarks = listOf("P (None)", "D", "S"),
            mintMarkPlacement = "Obverse directly beneath the four-digit date.",
            highPointWearZones = listOf(
                "Obverse: Cheekbone & jawline beard ridge",
                "Obverse: 'LIBERTY' & date doubling check",
                "Reverse: Wheat stalk tips / Memorial steps",
            ),
            defaultPreset = MetalPreset.COPPER_CENT_95,
        ),
        CoinSeries(
            id = "walking_half",
            name = "Walking Liberty Half Dollar",
            eraYears = "1916–1947",
            mintMarks = listOf("P (None)", "D", "S"),
            mintMarkPlacement = "1916–17 obverse below IN GOD WE TRUST; 1917–47 reverse lower-left rim.",
            highPointWearZones = listOf(
                "Obverse: Liberty head, left hand & extended drapery fold",
                "Reverse: Eagle breast & upper leg feathers",
            ),
            defaultPreset = MetalPreset.MORGAN_PEACE_90,
        ),
        CoinSeries(
            id = "saint_gaudens",
            name = "Saint-Gaudens $20 Double Eagle",
            eraYears = "1907–1933",
            mintMarks = listOf("P (None)", "D", "S"),
            mintMarkPlacement = "Obverse directly above the date numerals (between '2' and '0' / right).",
            highPointWearZones = listOf(
                "Obverse: Liberty knee, chest & torch flame",
                "Reverse: Upper wing edges & sun rays",
            ),
            defaultPreset = MetalPreset.ST_GAUDENS_90,
        ),
    )

    fun varietyGuides(): List<VarietyReference> = listOf(
        VarietyReference(
            id = "vam_1888o_hotlips",
            seriesId = "morgan_dollar",
            code = "VAM-4",
            title = "1888-O 'Hot Lips' Doubled Die Obverse",
            diagnosticCue = "Strong doubling across Liberty's lips, nose, and chin; check under 6x raking light.",
            rarityTier = "Top 100 VAM",
        ),
        VarietyReference(
            id = "vam_1921d_cuds",
            seriesId = "morgan_dollar",
            code = "VAM-1A",
            title = "1921-D 'Cap' Die Break",
            diagnosticCue = "Raised die crack connecting 'UNUM' and the top wreath leaves.",
            rarityTier = "Key Variety",
        ),
        VarietyReference(
            id = "merc_1942_41",
            seriesId = "mercury_dime",
            code = "FS-101",
            title = "1942/1 Overdate",
            diagnosticCue = "Bold '1' numeral visible inside and slightly left of the '2' at 8x magnification.",
            rarityTier = "Major Overdate",
        ),
        VarietyReference(
            id = "merc_1916d",
            seriesId = "mercury_dime",
            code = "KEY-16D",
            title = "1916-D Mint Mark Authenticity Check",
            diagnosticCue = "Verify serifed triangular D loop and four diagonal die polish lines; beware added mint marks.",
            rarityTier = "High Counterfeit Risk",
        ),
        VarietyReference(
            id = "linc_1955_ddo",
            seriesId = "lincoln_cent",
            code = "FS-101",
            title = "1955 Doubled Die Obverse",
            diagnosticCue = "Dramatic twin-strike spread on '1955', 'LIBERTY', and 'IN GOD WE TRUST'.",
            rarityTier = "Iconic DDO",
        ),
        VarietyReference(
            id = "linc_1972_ddo",
            seriesId = "lincoln_cent",
            code = "FS-101",
            title = "1972 Doubled Die Obverse",
            diagnosticCue = "Clockwise hub doubling across 'LIBERTY' and date; switch to Raking Contrast filter.",
            rarityTier = "Cherrypickers'",
        ),
    )

    fun sanitizeCsvCell(raw: String): String {
        val normalized = raw.replace("\r\n", " ").replace('\n', ' ')
        val trimmedStart = normalized.trimStart()
        val startsDangerous = (normalized.isNotEmpty() && normalized[0] in charArrayOf('\t', '\r')) ||
            (trimmedStart.isNotEmpty() && trimmedStart[0] in charArrayOf('=', '+', '-', '@'))
        val safe = if (startsDangerous) "'$normalized" else normalized
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun exportAlbumCsv(records: List<SpecimenRecord>): String {
        val header = listOf(
            "ID",
            "Title",
            "Kind",
            "Series",
            "Year",
            "MintMark",
            "SheldonGrade",
            "Metal",
            "GrossGrams",
            "Purity",
            "MeltUSD",
            "VarietyCode",
            "VarietyVerified",
            "Notes",
        ).joinToString(",")
        val rows = records.map { r ->
            listOf(
                sanitizeCsvCell(r.id),
                sanitizeCsvCell(r.title),
                sanitizeCsvCell(r.kind.name),
                sanitizeCsvCell(r.seriesId),
                r.year.toString(),
                sanitizeCsvCell(r.mintMark),
                r.sheldonGrade.toString(),
                sanitizeCsvCell(r.metalSymbol),
                String.format(Locale.US, "%.3f", r.grossWeightGrams),
                String.format(Locale.US, "%.4f", r.netPurity),
                String.format(Locale.US, "%.2f", r.meltValueUsd),
                sanitizeCsvCell(r.varietyCode),
                r.varietyVerified.toString(),
                sanitizeCsvCell(r.notes),
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun exportAlbumJson(records: List<SpecimenRecord>): String {
        return json.encodeToString(AlbumBackupEnvelope(specimens = records))
    }

    fun importAlbumJson(raw: String): Result<List<SpecimenRecord>> {
        return runCatching {
            val bytes = raw.toByteArray(Charsets.UTF_8)
            require(bytes.size <= MAX_IMPORT_BYTES) { "Backup file exceeds 2 MB safety limit" }
            val envelope = json.decodeFromString<AlbumBackupEnvelope>(raw)
            require(envelope.specimens.size <= MAX_IMPORT_ITEMS) { "Backup exceeds 500 specimen limit" }
            envelope.specimens.map { item ->
                item.copy(
                    title = item.title.take(120).ifBlank { "Untitled Specimen" },
                    mintMark = item.mintMark.take(12),
                    sheldonGrade = item.sheldonGrade.coerceIn(1, 70),
                    grossWeightGrams = item.grossWeightGrams.coerceIn(0.0, 50_000.0),
                    netPurity = item.netPurity.coerceIn(0.0, 1.0),
                    meltValueUsd = item.meltValueUsd.coerceIn(0.0, 1_000_000.0),
                    notes = item.notes.take(1000),
                )
            }
        }
    }

    fun parseAiInspectionJson(rawJson: String, isLiveModel: Boolean): AiVarietyInspection? {
        return runCatching {
            val start = rawJson.indexOf('{')
            val end = rawJson.lastIndexOf('}')
            if (start < 0 || end <= start) return null
            val slice = rawJson.substring(start, end + 1)
            val parsed = json.decodeFromString<AiVarietyInspection>(slice)
            parsed.copy(
                confidencePercent = parsed.confidencePercent.coerceIn(1, 99),
                isLiveModel = isLiveModel,
            )
        }.getOrNull()
    }

    fun offlineFallbackInspection(
        series: CoinSeries,
        grade: Int,
        filterMode: OpticalFilterMode,
        rakingAngleDeg: Int,
    ): AiVarietyInspection {
        val gradeInfo = sheldonGradeInfo(grade, SpecimenKind.COIN)
        val filterTip = when (filterMode) {
            OpticalFilterMode.RAKING_CONTRAST -> "Raking contrast at ${rakingAngleDeg}deg highlights raised serif edges."
            OpticalFilterMode.NEGATIVE_INVERT -> "Inverted relief exposes concealed hairlines and altered fields."
            OpticalFilterMode.EDGE_RELIEF -> "Edge gradient accentuates doubled-die split serifs."
            OpticalFilterMode.NATURAL -> "Switch to Raking Contrast at 35-65deg to inspect mint mark base."
        }
        return AiVarietyInspection(
            mintMarkAssessment = "${series.mintMarkPlacement} $filterTip",
            wearPoints = series.highPointWearZones.joinToString(" | "),
            counterfeitRisk = "Low (Offline Rubric): Confirm weight (" +
                "${series.defaultPreset.defaultGrossGrams}g) and non-magnetic alloy.",
            suggestedSheldonBand = "${gradeInfo.code} (${gradeInfo.categoryTitle})",
            varietyFlag = "No live AI cloud key active — verify ${series.name} die diagnostics against the Variety Bench.",
            confidencePercent = 72,
            isLiveModel = false,
        )
    }
}
