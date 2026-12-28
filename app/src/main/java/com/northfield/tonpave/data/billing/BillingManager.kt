package com.northfield.tonpave.data.billing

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ProPlanType {
    MONTHLY,
    YEARLY,
    LIFETIME,
}

data class BillingPlanOffer(
    val productId: String,
    val planType: ProPlanType,
    val formattedPrice: String,
    val productDetails: ProductDetails? = null,
    val offerToken: String? = null,
)

data class BillingUiState(
    val isConnected: Boolean = false,
    val hasActivePurchase: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val offers: List<BillingPlanOffer> = defaultFallbackOffers(),
    val statusMessage: String? = null,
) {
    companion object {
        const val SKU_MONTHLY = "tonpave_pro_monthly"
        const val SKU_YEARLY = "tonpave_pro_yearly"
        const val SKU_LIFETIME = "tonpave_pro_lifetime"

        fun defaultFallbackOffers(): List<BillingPlanOffer> = listOf(
            BillingPlanOffer(
                productId = SKU_YEARLY,
                planType = ProPlanType.YEARLY,
                formattedPrice = "$39.99/yr",
            ),
            BillingPlanOffer(
                productId = SKU_MONTHLY,
                planType = ProPlanType.MONTHLY,
                formattedPrice = "$5.99/mo",
            ),
            BillingPlanOffer(
                productId = SKU_LIFETIME,
                planType = ProPlanType.LIFETIME,
                formattedPrice = "$69.99",
            ),
        )
    }
}

class BillingManager(
    context: Context,
    private val onEntitlementChanged: (Boolean) -> Unit,
) : PurchasesUpdatedListener {

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun startConnectionAndRefresh() {
        if (billingClient.isReady) {
            queryProductDetails()
            queryActivePurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isConnected = true, statusMessage = null) }
                            queryProductDetails()
                            queryActivePurchases()
                        } else {
                            _state.update { it.copy(isConnected = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isConnected = false) }
                    }
                },
            )
        }
    }

    fun queryActivePurchases() {
        if (!billingClient.isReady) return
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        var subsOk = false
        var subsPurchased = false
        var subsPending = false

        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsList ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                subsOk = true
                subsPurchased = subsList.any {
                    it.purchaseState == Purchase.PurchaseState.PURCHASED
                }
                subsPending = subsList.any {
                    it.purchaseState == Purchase.PurchaseState.PENDING
                }
                acknowledgeUnacknowledged(subsList)
            }
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppList ->
                val inAppOk = inAppResult.responseCode == BillingClient.BillingResponseCode.OK
                val inAppPurchased = if (inAppOk) {
                    acknowledgeUnacknowledged(inAppList)
                    inAppList.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                } else {
                    false
                }
                val inAppPending = if (inAppOk) {
                    inAppList.any { it.purchaseState == Purchase.PurchaseState.PENDING }
                } else {
                    false
                }
                if (subsOk && inAppOk) {
                    val active = subsPurchased || inAppPurchased
                    val pending = subsPending || inAppPending
                    _state.update {
                        it.copy(
                            hasActivePurchase = active,
                            hasPendingPurchase = pending,
                        )
                    }
                    onEntitlementChanged(active)
                }
            }
        }
    }

    private fun queryProductDetails() {
        if (!billingClient.isReady) return
        val subsProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingUiState.SKU_YEARLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingUiState.SKU_MONTHLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        )
        val inAppProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingUiState.SKU_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )

        val collected = mutableMapOf<String, BillingPlanOffer>()
        BillingUiState.defaultFallbackOffers().forEach { collected[it.productId] = it }

        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subsProducts).build(),
        ) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { details ->
                    val offer = details.subscriptionOfferDetails?.firstOrNull()
                    val price = offer?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
                    val type = if (details.productId == BillingUiState.SKU_YEARLY) {
                        ProPlanType.YEARLY
                    } else {
                        ProPlanType.MONTHLY
                    }
                    if (!price.isNullOrBlank()) {
                        collected[details.productId] = BillingPlanOffer(
                            productId = details.productId,
                            planType = type,
                            formattedPrice = price,
                            productDetails = details,
                            offerToken = offer.offerToken,
                        )
                    }
                }
            }

            billingClient.queryProductDetailsAsync(
                QueryProductDetailsParams.newBuilder().setProductList(inAppProducts).build(),
            ) { inAppResult, inAppQueryResult ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    inAppQueryResult.productDetailsList.forEach { details ->
                        val price = details.oneTimePurchaseOfferDetails?.formattedPrice
                        if (!price.isNullOrBlank()) {
                            collected[details.productId] = BillingPlanOffer(
                                productId = details.productId,
                                planType = ProPlanType.LIFETIME,
                                formattedPrice = price,
                                productDetails = details,
                            )
                        }
                    }
                }
                _state.update {
                    it.copy(
                        offers = listOfNotNull(
                            collected[BillingUiState.SKU_YEARLY],
                            collected[BillingUiState.SKU_MONTHLY],
                            collected[BillingUiState.SKU_LIFETIME],
                        ),
                    )
                }
            }
        }
    }

    fun launchPurchase(activity: Activity, offer: BillingPlanOffer) {
        val details = offer.productDetails
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Google Play Billing unavailable offline. Use Offline QA Pro Preview in Settings.",
                )
            }
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (!offer.offerToken.isNullOrBlank()) {
            productParamsBuilder.setOfferToken(offer.offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val list = purchases.orEmpty()
                val active = list.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                val pending = list.any { it.purchaseState == Purchase.PurchaseState.PENDING }
                acknowledgeUnacknowledged(list)
                _state.update {
                    it.copy(
                        hasActivePurchase = active || it.hasActivePurchase,
                        hasPendingPurchase = pending,
                        statusMessage = null,
                    )
                }
                if (active) {
                    onEntitlementChanged(true)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = null) }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = billingResult.debugMessage.ifBlank { "Billing unavailable" })
                }
            }
        }
    }

    private fun acknowledgeUnacknowledged(purchases: List<Purchase>) {
        purchases.filter {
            it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged
        }.forEach { purchase ->
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(ackParams) { }
        }
    }

    fun endConnection() {
        runCatching { billingClient.endConnection() }
    }
}
