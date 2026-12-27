package com.northfield.mintloupe.data

import androidx.test.core.app.ApplicationProvider
import com.northfield.mintloupe.MintLoupeApp
import com.northfield.mintloupe.data.billing.BillingProducts
import com.northfield.mintloupe.data.billing.BillingRepository
import com.northfield.mintloupe.data.firebase.AiVarietyRepository
import com.northfield.mintloupe.domain.NumismaticEngine
import com.northfield.mintloupe.domain.OpticalFilterMode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndRepositoryTest {

    @Test
    fun billingRepository_offlinePreviewAndProductCatalog() {
        val app = ApplicationProvider.getApplicationContext<MintLoupeApp>()
        val repo = BillingRepository(app, enableLiveClient = false)
        repo.startConnectionAndSync()

        assertFalse(repo.state.value.isProActive)
        assertEquals(3, repo.state.value.offers.size)
        assertTrue(repo.state.value.offers.any { it.productId == BillingProducts.PRO_YEARLY && it.isBestValue })

        repo.setDebugProPreview(true)
        assertTrue(repo.state.value.isProActive)

        repo.setDebugProPreview(false)
        assertFalse(repo.state.value.isProActive)
    }

    @Test
    fun aiVarietyRepository_fallsBackCleanlyWithoutFirebaseConfig() = runTest {
        val app = ApplicationProvider.getApplicationContext<MintLoupeApp>()
        val repo = AiVarietyRepository(app)
        val series = NumismaticEngine.coinCatalog().first()
        val inspection = repo.inspectSpecimen(
            series = series,
            grade = 63,
            filterMode = OpticalFilterMode.EDGE_RELIEF,
            rakingAngleDeg = 90,
            zoomLevel = 4f,
            specimenBitmap = null,
        )
        assertFalse(inspection.isLiveModel)
        assertTrue(inspection.suggestedSheldonBand.contains("MS-63"))
    }
}
