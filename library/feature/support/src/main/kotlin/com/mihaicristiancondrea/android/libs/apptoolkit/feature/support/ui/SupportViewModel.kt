/*
 * Copyright (©) 2026 Mihai-Cristian Condrea
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui

import android.app.Activity
import androidx.lifecycle.Lifecycle
import com.android.billingclient.api.ProductDetails
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailableAt
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.UiText
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toErrorMessage
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toFailed
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.UiMessage
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.data.constants.DonationProductIds
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.analytics.SUPPORT_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.analytics.SupportAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.analytics.beginCheckoutEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.analytics.donationResultEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.constants.SupportOperationNames
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.contracts.SupportEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.mappers.toDonationOptions
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.mappers.toUiText
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.models.DonationOption
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.support.ui.states.SupportUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.PurchaseResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.repositories.BillingRepository
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * ViewModel for the support page: the donation options, and the purchase of one.
 *
 * [BillingRepository] is main-safe, so this needs no dispatcher. It reports a failed product query
 * through [BillingRepository.purchaseResult] instead of throwing, so a failure that arrives before
 * any options have loaded becomes the page's failure state with a retry. Once the options show, a
 * failed purchase is a message and the options stay.
 */
class SupportViewModel(
    private val billingRepository: BillingRepository,
    telemetryRepository: TelemetryRepository,
) : LoggedScreenViewModel<SupportUiState, SupportEvent>(
    initialState = SupportUiState(),
    telemetryRepository = telemetryRepository,
    screenName = SUPPORT_SCREEN.name,
    viewModelName = "SupportViewModel",
) {
    /** Play's details for each loaded product, which launching its purchase needs. */
    private var productDetails: Map<String, ProductDetails> = emptyMap()

    /**
     * The donation this screen started and has not yet heard back about.
     *
     * Purchase results also arrive for purchases recovered in the background, such as one finished
     * while the app was closed. Only a result for a donation started here is a step in this
     * screen's funnel, so only those are reported.
     */
    private var checkoutProductId: String? = null

    private var productDetailsJob: Job? = null
    private var purchaseResultJob: Job? = null
    private var queryJob: Job? = null
    private var billingLaunchJob: Job? = null

    init {
        onEvent(SupportEvent.QueryProductDetails)
    }

    override fun handleEvent(event: SupportEvent) {
        when (event) {
            is SupportEvent.QueryProductDetails -> load()
            is SupportEvent.Donate -> donate(activity = event.activity, productId = event.productId)
        }
    }

    /**
     * Observes the products and the purchase results where they are not observed already, so a
     * retry also restarts a stream that failed, then queries the products.
     */
    private fun load() {
        productDetailsJob = productDetailsJob.ifIsActive(::observeProductDetails)
        purchaseResultJob = purchaseResultJob.ifIsActive(::observePurchaseResults)
        queryProductDetails()
    }

    /** The repository replays its last result, so a page opened again shows its options at once. */
    private fun observeProductDetails(): Job =
        billingRepository.productDetails.collectReport(
            action = SupportOperationNames.OBSERVE_PRODUCT_DETAILS,
            onError = { error -> showLoadFailure(error = error) },
        ) { details ->
            productDetails = details
            setState {
                copy(
                    donationOptions = if (details.isEmpty()) {
                        Loadable.Empty()
                    } else {
                        Loadable.Ready(details.toDonationOptions(productIds = DonationProducts))
                    },
                )
            }
        }

    private fun observePurchaseResults(): Job =
        billingRepository.purchaseEvents.collectReport(
            action = SupportOperationNames.OBSERVE_PURCHASE_RESULT,
            onError = { error ->
                endBillingLaunch()
                showMessage(error.toErrorMessage(fallback = UiText.StringResource(CoreUiR.string.screen_error_generic)))
            },
        ) { event ->
            val activeProduct: String? = checkoutProductId
            val productIds: List<String>? = event.productIds
            if (activeProduct == null || productIds == null || activeProduct in productIds) {
                onPurchaseResult(result = event.result)
            }
        }

    /**
     * Options already on screen stay while the query runs. The query publishes its result through
     * [BillingRepository.productDetails], which [observeProductDetails] renders.
     */
    private fun queryProductDetails() {
        queryJob = queryJob.restart {
            launchReport(
                action = SupportOperationNames.QUERY_PRODUCT_DETAILS,
                onError = { error -> showLoadFailure(error = error) },
            ) {
                setState {
                    if (donationOptions is Loadable.Ready) {
                        this
                    } else {
                        copy(donationOptions = Loadable.Loading)
                    }
                }
                billingRepository.queryProductDetails(productIds = DonationProducts)
            }
        }
    }

    /**
     * Launches Play's purchase sheet and keeps the donation buttons disabled until a result arrives,
     * or for [BillingLaunchTimeout] when Play never answers. The [activity] reference is dropped
     * once Play has it, so the wait cannot keep a destroyed activity alive.
     */
    private fun donate(activity: Activity, productId: String) {
        if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED) || currentState.isBillingInProgress) return

        val option: DonationOption? = when (val options = currentState.donationOptions) {
            is Loadable.Ready -> options.value[productId]
            else -> null
        }
        val details: ProductDetails? = productDetails[productId]
        if (option?.isEligible != true || details == null) {
            showMessage(UiMessage(text = OfferUnavailableText, isError = true))
            return
        }

        val hostName: String = activity::class.java.name
        val host: AtomicReference<Activity?> = AtomicReference(activity)
        telemetryRepository.logEvent(beginCheckoutEvent(productId = productId, details = details))
        checkoutProductId = productId
        setState { copy(isBillingInProgress = true) }
        billingLaunchJob = billingLaunchJob.restart {
            launchReport(
                action = SupportOperationNames.DONATE_CLICKED,
                extra = mapOf(
                    SupportOperationNames.ExtraKeys.PRODUCT_ID to productId,
                    SupportOperationNames.ExtraKeys.ACTIVITY to hostName,
                ),
                onError = { error ->
                    reportDonationResult(outcome = SupportAnalytics.Outcomes.FAILED)
                    setState { copy(isBillingInProgress = false) }
                    showMessage(error.toErrorMessage(fallback = UiText.StringResource(CoreUiR.string.screen_error_generic)))
                },
            ) {
                billingRepository.launchInAppDonationFlow(
                    activity = checkNotNull(host.getAndSet(null)),
                    details = details,
                )
                delay(BillingLaunchTimeout)
                // The sheet may still be open, so keep the checkout and report its result when it arrives.
                setState { copy(isBillingInProgress = false) }
            }
        }
    }

    /** An outcome for the active product ends the wait for the sheet. */
    private fun onPurchaseResult(result: PurchaseResult) {
        reportDonationResult(outcome = result.toOutcome())
        endBillingLaunch()
        when (result) {
            is PurchaseResult.Pending ->
                showMessage(UiMessage(text = UiText.StringResource(R.string.purchase_pending)))

            is PurchaseResult.Success ->
                showMessage(UiMessage(text = UiText.StringResource(R.string.purchase_thank_you)))

            is PurchaseResult.UserCancelled ->
                showMessage(UiMessage(text = UiText.StringResource(R.string.purchase_cancelled)))

            is PurchaseResult.Failed -> showPurchaseFailure(failure = result)
        }
    }

    /**
     * Before any options have loaded, the failure is the product query's, so the page shows its
     * failure state with a retry. Otherwise the options stay, and a message says what went wrong in
     * the person's language. Play's own message is for developers and is never shown.
     */
    private fun showPurchaseFailure(failure: PurchaseResult.Failed) {
        when (currentState.donationOptions) {
            is Loadable.Loading ->
                setState { copy(donationOptions = Loadable.Failed(message = LoadFailedText)) }

            is Loadable.Failed -> Unit

            is Loadable.Empty, is Loadable.Ready ->
                showMessage(UiMessage(text = failure.reason.toUiText(), isError = true))
        }
    }

    /** Options already on screen stay, with a message; otherwise the failure replaces the page. */
    private fun showLoadFailure(error: Throwable) {
        if (currentState.donationOptions is Loadable.Ready) {
            showMessage(error.toErrorMessage(fallback = LoadFailedText))
        } else {
            setState { copy(donationOptions = error.toFailed(fallback = LoadFailedText)) }
        }
    }

    private fun endBillingLaunch() {
        billingLaunchJob?.cancel()
        billingLaunchJob = null
        setState { copy(isBillingInProgress = false) }
    }

    /** Reports how the donation this screen started ended, once, and forgets it. */
    private fun reportDonationResult(outcome: String) {
        val productId: String = checkoutProductId ?: return
        checkoutProductId = null
        telemetryRepository.logEvent(donationResultEvent(productId = productId, outcome = outcome))
    }

    private fun PurchaseResult.toOutcome(): String = when (this) {
        is PurchaseResult.Pending -> SupportAnalytics.Outcomes.PENDING
        is PurchaseResult.Success -> SupportAnalytics.Outcomes.SUCCESS
        is PurchaseResult.Failed -> SupportAnalytics.Outcomes.FAILED
        is PurchaseResult.UserCancelled -> SupportAnalytics.Outcomes.CANCELLED
    }

    private companion object {
        /** The donation tiers, in the order the page shows them. */
        val DonationProducts: List<String> = listOf(
            DonationProductIds.LOW_DONATION,
            DonationProductIds.NORMAL_DONATION,
            DonationProductIds.HIGH_DONATION,
            DonationProductIds.EXTREME_DONATION,
        )

        val BillingLaunchTimeout: Duration = 20.seconds

        /** Fallback shown when loading donation product details fails without a specific message. */
        val LoadFailedText = UiText.StringResource(R.string.error_failed_to_load_sku_details)

        val OfferUnavailableText = UiText.StringResource(R.string.support_offer_unavailable)
    }
}
