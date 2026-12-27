package com.northfield.mintloupe.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.mintloupe.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object BillingProducts {
    const val PRO_MONTHLY = "mintloupe_pro_monthly"
    const val PRO_YEARLY = "mintloupe_pro_yearly"
    const val PRO_LIFETIME = "mintloupe_pro_lifetime"

    val subscriptionIds = listOf(PRO_MONTHLY, PRO_YEARLY)
    val inAppIds = listOf(PRO_LIFETIME)
}

enum class BillingConnectionState {
    IDLE,
    CONNECTING,
    CONNECTED,
    UNAVAILABLE,
}

data class BillingPlanOffer(
    val productId: String,
    val title: String,
    val fallbackPrice: String,
    val formattedPrice: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean,
)

data class BillingState(
    val connectionState: BillingConnectionState = BillingConnectionState.IDLE,
    val hasPlayProEntitlement: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val debugProPreview: Boolean = false,
    val statusMessage: String = "Play Store idle",
    val offers: List<BillingPlanOffer> = defaultOffers(),
) {
    val isProActive: Boolean
        get() = hasPlayProEntitlement || debugProPreview

    companion object {
        fun defaultOffers(): List<BillingPlanOffer> = listOf(
            BillingPlanOffer(
                productId = BillingProducts.PRO_YEARLY,
                title = "Annual Pro Studio",
                fallbackPrice = "$24.99/yr",
                formattedPrice = "$24.99/yr",
                isSubscription = true,
                isBestValue = true,
            ),
            BillingPlanOffer(
                productId = BillingProducts.PRO_MONTHLY,
                title = "Monthly Pro Studio",
                fallbackPrice = "$3.99/mo",
                formattedPrice = "$3.99/mo",
                isSubscription = true,
                isBestValue = false,
            ),
            BillingPlanOffer(
                productId = BillingProducts.PRO_LIFETIME,
                title = "Lifetime Studio Unlock",
                fallbackPrice = "$49.99",
                formattedPrice = "$49.99",
                isSubscription = false,
                isBestValue = false,
            ),
        )
    }
}

class BillingRepository(
    context: Context,
    private val enableLiveClient: Boolean = true,
) : PurchasesUpdatedListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(BillingState())
    val state: StateFlow<BillingState> = _state.asStateFlow()

    private val productDetailsById = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient? by lazy {
        if (!enableLiveClient) {
            null
        } else {
            runCatching {
                BillingClient.newBuilder(appContext)
                    .setListener(this)
                    .enablePendingPurchases(
                        PendingPurchasesParams.newBuilder()
                            .enableOneTimeProducts()
                            .enablePrepaidPlans()
                            .build(),
                    )
                    .enableAutoServiceReconnection()
                    .build()
            }.getOrNull()
        }
    }

    fun startConnectionAndSync() {
        val client = billingClient ?: run {
            _state.update {
                it.copy(
                    connectionState = BillingConnectionState.UNAVAILABLE,
                    statusMessage = "Offline billing preview mode",
                )
            }
            return
        }
        if (client.isReady) {
            scope.launch { refreshAllPurchasesAndProducts(client) }
            return
        }
        _state.update { it.copy(connectionState = BillingConnectionState.CONNECTING) }
        client.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.update {
                            it.copy(
                                connectionState = BillingConnectionState.CONNECTED,
                                statusMessage = "Play Billing connected",
                            )
                        }
                        scope.launch { refreshAllPurchasesAndProducts(client) }
                    } else {
                        _state.update {
                            it.copy(
                                connectionState = BillingConnectionState.UNAVAILABLE,
                                statusMessage = "Play Store unavailable (${result.responseCode})",
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update {
                        it.copy(
                            connectionState = BillingConnectionState.IDLE,
                            statusMessage = "Reconnecting to Play Billing...",
                        )
                    }
                }
            },
        )
    }

    fun onResumeReconcile() {
        val client = billingClient ?: return
        if (client.isReady) {
            scope.launch { reconcileActivePurchases(client) }
        } else {
            startConnectionAndSync()
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        _state.update { it.copy(debugProPreview = enabled) }
    }

    fun restorePurchases() {
        val client = billingClient
        if (client == null || !client.isReady) {
            startConnectionAndSync()
            return
        }
        scope.launch {
            reconcileActivePurchases(client)
            _state.update {
                val msg = if (it.hasPlayProEntitlement) {
                    "Pro entitlement restored"
                } else {
                    "No active Play purchase found"
                }
                it.copy(statusMessage = msg)
            }
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val client = billingClient
        val details = productDetailsById[productId]
        if (client == null || !client.isReady || details == null) {
            _state.update {
                it.copy(statusMessage = "Play product not loaded — use Debug Pro Preview offline")
            }
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        details.subscriptionOfferDetails?.firstOrNull()?.let { offer ->
            productParamsBuilder.setOfferToken(offer.offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        val result = client.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(statusMessage = "Checkout cancelled or unavailable (${result.responseCode})")
            }
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val list = purchases.orEmpty()
                scope.launch { applyPurchasesList(list) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase cancelled") }
            }
            else -> {
                _state.update { it.copy(statusMessage = "Billing notice (${result.responseCode})") }
            }
        }
    }

    private suspend fun refreshAllPurchasesAndProducts(client: BillingClient) {
        queryCatalogProducts(client)
        reconcileActivePurchases(client)
    }

    private suspend fun queryCatalogProducts(client: BillingClient) {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                BillingProducts.subscriptionIds.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                },
            )
            .build()
        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                BillingProducts.inAppIds.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                },
            )
            .build()

        val subsResult = withContext(Dispatchers.IO) { client.queryProductDetails(subsParams) }
        val inAppResult = withContext(Dispatchers.IO) { client.queryProductDetails(inAppParams) }

        val merged = (subsResult.productDetailsList.orEmpty() + inAppResult.productDetailsList.orEmpty())
        merged.forEach { productDetailsById[it.productId] = it }

        if (merged.isNotEmpty()) {
            _state.update { current ->
                current.copy(
                    offers = current.offers.map { offer ->
                        val matched = productDetailsById[offer.productId]
                        val livePrice = matched?.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                            ?: matched?.oneTimePurchaseOfferDetails?.formattedPrice
                        if (livePrice != null) offer.copy(formattedPrice = livePrice) else offer
                    },
                )
            }
        }
    }

    private suspend fun reconcileActivePurchases(client: BillingClient) {
        val subsPurchases = withContext(Dispatchers.IO) {
            client.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build(),
            )
        }
        val inAppPurchases = withContext(Dispatchers.IO) {
            client.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(),
            )
        }
        applyPurchasesList(subsPurchases.purchasesList + inAppPurchases.purchasesList)
    }

    private suspend fun applyPurchasesList(purchases: List<Purchase>) {
        val validIds = setOf(
            BillingProducts.PRO_MONTHLY,
            BillingProducts.PRO_YEARLY,
            BillingProducts.PRO_LIFETIME,
        )
        var entitled = false
        var pending = false

        purchases.forEach { purchase ->
            val matchesPro = purchase.products.any { it in validIds }
            if (!matchesPro) return@forEach

            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    entitled = true
                    if (!purchase.isAcknowledged) {
                        acknowledgeSafely(purchase.purchaseToken)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
                else -> Unit
            }
        }

        _state.update { current ->
            val msg = when {
                entitled -> "Google Play Pro active"
                pending -> "Purchase pending confirmation"
                else -> current.statusMessage
            }
            current.copy(
                hasPlayProEntitlement = entitled,
                hasPendingPurchase = pending,
                statusMessage = msg,
            )
        }
    }

    private suspend fun acknowledgeSafely(purchaseToken: String) {
        val client = billingClient ?: return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()
        withContext(Dispatchers.IO) {
            client.acknowledgePurchase(params)
        }
    }
}
