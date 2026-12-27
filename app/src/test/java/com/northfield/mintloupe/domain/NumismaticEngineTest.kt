package com.northfield.mintloupe.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NumismaticEngineTest {

    @Test
    fun sheldonGradeInfo_clampsAndMapsCoinAndBanknoteScales() {
        val low = NumismaticEngine.sheldonGradeInfo(-5, SpecimenKind.COIN)
        assertEquals(1, low.numericScore)
        assertEquals("P-1", low.code)

        val ms65 = NumismaticEngine.sheldonGradeInfo(65, SpecimenKind.COIN)
        assertEquals("MS-65", ms65.code)
        assertEquals("Gem Mint State", ms65.categoryTitle)

        val high = NumismaticEngine.sheldonGradeInfo(99, SpecimenKind.COIN)
        assertEquals(70, high.numericScore)
        assertEquals("MS-70", high.code)

        val noteUnc = NumismaticEngine.sheldonGradeInfo(65, SpecimenKind.BANKNOTE)
        assertEquals("Gem UNC-65", noteUnc.code)
    }

    @Test
    fun calculateMeltValue_computesMorganSilverMeltAccurately() {
        val result = NumismaticEngine.calculateMeltValue(
            grossGrams = 26.73,
            purity = 0.900,
            spotPerTroyOzUsd = 31.50,
        )
        // 26.73 * 0.900 = 24.057g; 24.057 / 31.1034768 * 31.50 = 24.36
        assertEquals(24.057, result.pureGrams, 0.001)
        assertEquals(24.36, result.meltValueUsd, 0.02)
    }

    @Test
    fun sanitizeCsvCell_escapesFormulaInjectionPrefixes() {
        assertEquals("\"'=cmd|'/C calc'!A0\"", NumismaticEngine.sanitizeCsvCell("=cmd|'/C calc'!A0"))
        assertEquals("\"'+1+1\"", NumismaticEngine.sanitizeCsvCell("+1+1"))
        assertEquals("\"'-2+3\"", NumismaticEngine.sanitizeCsvCell("-2+3"))
        assertEquals("\"'@SUM(A1:A2)\"", NumismaticEngine.sanitizeCsvCell("@SUM(A1:A2)"))
        assertEquals("\"'\tTAB\"", NumismaticEngine.sanitizeCsvCell("\tTAB"))
        assertEquals("\"Normal \"\"Morgan\"\"\"", NumismaticEngine.sanitizeCsvCell("Normal \"Morgan\""))
    }

    @Test
    fun exportAndImportJson_enforcesBoundsAndRoundTrips() {
        val sample = SpecimenRecord(
            id = "spec-1",
            title = "1921-S Morgan Dollar",
            seriesId = "morgan_dollar",
            mintMark = "S",
            year = 1921,
            kind = SpecimenKind.COIN,
            sheldonGrade = 64,
            metalSymbol = "Ag",
            grossWeightGrams = 26.73,
            netPurity = 0.90,
            meltValueUsd = 24.36,
            notes = "Strong cartwheel luster",
        )
        val encoded = NumismaticEngine.exportAlbumJson(listOf(sample))
        val decoded = NumismaticEngine.importAlbumJson(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals(1, decoded.getOrThrow().size)
        assertEquals("1921-S Morgan Dollar", decoded.getOrThrow().first().title)

        val oversized = "x".repeat(NumismaticEngine.MAX_IMPORT_BYTES + 64)
        assertTrue(NumismaticEngine.importAlbumJson(oversized).isFailure)
    }

    @Test
    fun parseAiInspectionJson_extractsJsonPayloadAndFallbackWorks() {
        val payload = """
            ```json
            {
              "mintMarkAssessment": "Centered S mint mark above DO",
              "wearPoints": "Trace friction on cheekbone",
              "counterfeitRisk": "Low",
              "suggestedSheldonBand": "MS-63 to MS-64",
              "varietyFlag": "Normal reverse",
              "confidencePercent": 88,
              "isLiveModel": true
            }
            ```
        """.trimIndent()
        val parsed = NumismaticEngine.parseAiInspectionJson(payload, isLiveModel = true)
        assertNotNull(parsed)
        assertEquals(88, parsed?.confidencePercent)
        assertTrue(parsed?.isLiveModel == true)

        val morgan = NumismaticEngine.coinCatalog().first()
        val fallback = NumismaticEngine.offlineFallbackInspection(
            series = morgan,
            grade = 55,
            filterMode = OpticalFilterMode.RAKING_CONTRAST,
            rakingAngleDeg = 45,
        )
        assertFalse(fallback.isLiveModel)
        assertTrue(fallback.suggestedSheldonBand.contains("AU+-55"))
    }
}
