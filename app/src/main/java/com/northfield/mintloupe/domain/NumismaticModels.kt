package com.northfield.mintloupe.domain

import kotlinx.serialization.Serializable

enum class SpecimenKind {
    COIN,
    BANKNOTE,
}

enum class OpticalFilterMode {
    NATURAL,
    RAKING_CONTRAST,
    NEGATIVE_INVERT,
    EDGE_RELIEF,
}

enum class MetalPreset(
    val id: String,
    val label: String,
    val defaultGrossGrams: Double,
    val defaultPurity: Double,
    val defaultSpotUsdPerOz: Double,
    val metalSymbol: String,
) {
    MORGAN_PEACE_90(
        id = "morgan_90",
        label = "Morgan / Peace 90% Ag",
        defaultGrossGrams = 26.73,
        defaultPurity = 0.900,
        defaultSpotUsdPerOz = 31.50,
        metalSymbol = "Ag",
    ),
    MERCURY_DIME_90(
        id = "merc_90",
        label = "Mercury Dime 90% Ag",
        defaultGrossGrams = 2.50,
        defaultPurity = 0.900,
        defaultSpotUsdPerOz = 31.50,
        metalSymbol = "Ag",
    ),
    KENNEDY_HALF_40(
        id = "kennedy_40",
        label = "Kennedy 1965-70 40% Ag",
        defaultGrossGrams = 11.50,
        defaultPurity = 0.400,
        defaultSpotUsdPerOz = 31.50,
        metalSymbol = "Ag",
    ),
    WAR_NICKEL_35(
        id = "war_nickel_35",
        label = "War Nickel 35% Ag",
        defaultGrossGrams = 5.00,
        defaultPurity = 0.350,
        defaultSpotUsdPerOz = 31.50,
        metalSymbol = "Ag",
    ),
    STERLING_925(
        id = "sterling_925",
        label = "Sterling 92.5% Ag",
        defaultGrossGrams = 31.10,
        defaultPurity = 0.925,
        defaultSpotUsdPerOz = 31.50,
        metalSymbol = "Ag",
    ),
    GOLD_EAGLE_1OZ(
        id = "gold_eagle_1oz",
        label = "1 oz Gold Eagle (.9167)",
        defaultGrossGrams = 33.931,
        defaultPurity = 0.9167,
        defaultSpotUsdPerOz = 2650.00,
        metalSymbol = "Au",
    ),
    ST_GAUDENS_90(
        id = "st_gaudens_90",
        label = "Saint-Gaudens $20 (.900 Au)",
        defaultGrossGrams = 33.436,
        defaultPurity = 0.900,
        defaultSpotUsdPerOz = 2650.00,
        metalSymbol = "Au",
    ),
    COPPER_CENT_95(
        id = "copper_cent_95",
        label = "Pre-1982 Bronze Cent",
        defaultGrossGrams = 3.11,
        defaultPurity = 0.950,
        defaultSpotUsdPerOz = 0.28,
        metalSymbol = "Cu",
    ),
}

data class CoinSeries(
    val id: String,
    val name: String,
    val eraYears: String,
    val mintMarks: List<String>,
    val mintMarkPlacement: String,
    val highPointWearZones: List<String>,
    val defaultPreset: MetalPreset,
)

data class VarietyReference(
    val id: String,
    val seriesId: String,
    val code: String,
    val title: String,
    val diagnosticCue: String,
    val rarityTier: String,
)

data class SheldonGrade(
    val numericScore: Int,
    val code: String,
    val categoryTitle: String,
    val lusterAndWearCue: String,
    val kind: SpecimenKind,
)

data class MeltCalculation(
    val grossGrams: Double,
    val purity: Double,
    val pureGrams: Double,
    val pureTroyOunces: Double,
    val spotUsdPerTroyOz: Double,
    val meltValueUsd: Double,
)

@Serializable
data class SpecimenRecord(
    val id: String,
    val title: String,
    val seriesId: String,
    val mintMark: String,
    val year: Int,
    val kind: SpecimenKind,
    val sheldonGrade: Int,
    val metalSymbol: String,
    val grossWeightGrams: Double,
    val netPurity: Double,
    val meltValueUsd: Double,
    val filterUsed: OpticalFilterMode = OpticalFilterMode.RAKING_CONTRAST,
    val zoomLevel: Float = 4f,
    val rakingAngleDeg: Int = 45,
    val notes: String = "",
    val varietyCode: String = "",
    val varietyVerified: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Serializable
data class AiVarietyInspection(
    val mintMarkAssessment: String,
    val wearPoints: String,
    val counterfeitRisk: String,
    val suggestedSheldonBand: String,
    val varietyFlag: String,
    val confidencePercent: Int,
    val isLiveModel: Boolean,
)

@Serializable
data class AlbumBackupEnvelope(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val specimens: List<SpecimenRecord> = emptyList(),
)
