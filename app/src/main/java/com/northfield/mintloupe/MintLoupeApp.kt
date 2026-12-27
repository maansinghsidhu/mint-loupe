package com.northfield.mintloupe

import android.app.Application
import com.northfield.mintloupe.data.billing.BillingRepository
import com.northfield.mintloupe.data.export.DealerPdfGenerator
import com.northfield.mintloupe.data.firebase.AiVarietyRepository
import com.northfield.mintloupe.data.firebase.CloudSyncRepository
import com.northfield.mintloupe.data.local.LocalVaultRepository
import com.northfield.mintloupe.data.local.MintLoupeDatabase
import com.northfield.mintloupe.data.local.PreferencesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class AppContainer(
    application: Application,
    private val databaseOverride: MintLoupeDatabase? = null,
    private val aiDispatcherOverride: CoroutineDispatcher = Dispatchers.IO,
) {
    val database: MintLoupeDatabase by lazy {
        databaseOverride ?: MintLoupeDatabase.getInstance(application)
    }
    val vaultRepository: LocalVaultRepository by lazy { LocalVaultRepository(database.specimenDao()) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(application) }
    val billingRepository: BillingRepository by lazy { BillingRepository(application) }
    val cloudSyncRepository: CloudSyncRepository by lazy { CloudSyncRepository(application) }
    val aiVarietyRepository: AiVarietyRepository by lazy {
        AiVarietyRepository(application, aiDispatcherOverride)
    }
    val dealerPdfGenerator: DealerPdfGenerator by lazy { DealerPdfGenerator(application) }
}

class MintLoupeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.billingRepository.startConnectionAndSync()
        container.cloudSyncRepository.refreshAuthState()
    }
}
