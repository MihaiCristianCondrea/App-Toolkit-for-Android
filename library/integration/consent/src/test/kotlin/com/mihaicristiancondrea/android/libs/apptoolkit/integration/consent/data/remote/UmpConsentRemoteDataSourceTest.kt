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
package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.remote

import android.app.Activity
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.google.android.ump.ConsentForm
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local.AdMobAppIdDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.exceptions.ConsentException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UmpConsentRemoteDataSourceTest {

    @BeforeEach
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.w(any(), any<String>()) } returns 0
        every { Log.w(any(), any<String>(), any()) } returns 0
        every { Log.e(any(), any<String>(), any()) } returns 0

        mockkStatic(UserMessagingPlatform::class)
        mockkConstructor(ConsentRequestParameters.Builder::class)
        val builtParams = mockk<ConsentRequestParameters>(relaxed = true)
        every { anyConstructed<ConsentRequestParameters.Builder>().setTagForUnderAgeOfConsent(any()) } answers {
            self as ConsentRequestParameters.Builder
        }
        every { anyConstructed<ConsentRequestParameters.Builder>().setAdMobAppId(any()) } answers {
            self as ConsentRequestParameters.Builder
        }
        every { anyConstructed<ConsentRequestParameters.Builder>().build() } returns builtParams
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    private fun host(
        finishing: Boolean = false,
        destroyed: Boolean = false,
        changingConfigurations: Boolean = false,
    ): ConsentHost {
        val activity = mockk<Activity>(relaxed = true) {
            every { isFinishing } returns finishing
            every { isDestroyed } returns destroyed
            every { isChangingConfigurations } returns changingConfigurations
        }
        return ConsentHost(activity = activity)
    }

    private fun dataSource(
        scheduler: TestCoroutineScheduler,
        appId: String? = null,
    ) = UmpConsentRemoteDataSource(
        adMobAppIdDataSource = AdMobAppIdDataSource { appId },
        dispatchers = TestDispatchers(UnconfinedTestDispatcher(scheduler)),
    )

    /** UMP's consent information, answering each update through [answer]; success by default. */
    private fun consentInfo(
        answer: (ConsentInformation.OnConsentInfoUpdateSuccessListener) -> Unit = { it.onConsentInfoUpdateSuccess() },
    ): ConsentInformation {
        val consentInfo = mockk<ConsentInformation>()
        every { UserMessagingPlatform.getConsentInformation(any()) } returns consentInfo
        every { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) } answers {
            answer(thirdArg())
        }
        return consentInfo
    }

    /** `loadAndShowConsentFormIfRequired`, answering through [dismiss]; at once, with no error, by default. */
    private fun consentForm(dismiss: (ConsentForm.OnConsentFormDismissedListener) -> Unit = { it.onConsentFormDismissed(null) }) {
        every { UserMessagingPlatform.loadAndShowConsentFormIfRequired(any(), any()) } answers { dismiss(secondArg()) }
    }

    @Test
    fun `requestConsent fails with HOST_UNAVAILABLE if host dies while resolving app id`() = runTest {
        var changing = false
        val activity = mockk<Activity>(relaxed = true) {
            every { isFinishing } returns false
            every { isDestroyed } returns false
            every { isChangingConfigurations } answers { changing }
        }
        val dataSource = UmpConsentRemoteDataSource(
            adMobAppIdDataSource = {
                changing = true
                "ca-app-pub-3940256099942544~3347511713"
            },
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
        )

        val failure = assertFailsWith<ConsentException> {
            dataSource.requestConsent(host = ConsentHost(activity = activity), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.HOST_UNAVAILABLE, failure.reason)
        verify(exactly = 0) { UserMessagingPlatform.getConsentInformation(any()) }
    }

    @Test
    fun `requestConsent sets AdMob app id only when host provides one`() = runTest {
        consentInfo()
        consentForm()

        dataSource(testScheduler, appId = "ca-app-pub-3940256099942544~3347511713")
            .requestConsent(host = host(), showIfRequired = true)
        verify(exactly = 1) {
            anyConstructed<ConsentRequestParameters.Builder>()
                .setAdMobAppId("ca-app-pub-3940256099942544~3347511713")
        }

        dataSource(testScheduler, appId = null).requestConsent(host = host(), showIfRequired = true)
        verify(exactly = 1) {
            anyConstructed<ConsentRequestParameters.Builder>().setAdMobAppId(any())
        }
    }

    @Test
    fun `the consent form goes through loadAndShowConsentFormIfRequired`() = runTest {
        consentInfo()
        consentForm()

        dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)

        verify(exactly = 1) { UserMessagingPlatform.loadAndShowConsentFormIfRequired(any(), any()) }
        verify(exactly = 0) { UserMessagingPlatform.showPrivacyOptionsForm(any(), any()) }
    }

    @Test
    fun `the privacy options entry shows UMP's privacy options form`() = runTest {
        consentInfo()
        every { UserMessagingPlatform.showPrivacyOptionsForm(any(), any()) } answers {
            secondArg<ConsentForm.OnConsentFormDismissedListener>().onConsentFormDismissed(null)
        }

        dataSource(testScheduler).requestConsent(host = host(), showIfRequired = false)

        verify(exactly = 1) { UserMessagingPlatform.showPrivacyOptionsForm(any(), any()) }
        verify(exactly = 0) { UserMessagingPlatform.loadAndShowConsentFormIfRequired(any(), any()) }
    }

    @Test
    fun `privacy options UMP cannot show fail the request`() = runTest {
        consentInfo()
        val formError = mockk<FormError> { every { message } returns "Privacy options form is not required." }
        every { UserMessagingPlatform.showPrivacyOptionsForm(any(), any()) } answers {
            secondArg<ConsentForm.OnConsentFormDismissedListener>().onConsentFormDismissed(formError)
        }

        val failure = assertFailsWith<ConsentException> {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = false)
        }

        assertEquals(ConsentException.Reason.FORM_FAILED, failure.reason)
    }

    @Test
    fun `a form dismissed with an error fails the request`() = runTest {
        consentInfo()
        val formError = mockk<FormError> { every { message } returns "internal error" }
        consentForm { dismiss -> dismiss.onConsentFormDismissed(formError) }

        val failure = assertFailsWith<ConsentException> {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.FORM_FAILED, failure.reason)
    }

    @Test
    fun `requestConsent catches synchronous exceptions from showing the consent form`() = runTest {
        consentInfo()
        every {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(any(), any())
        } throws IllegalStateException("window token invalid")

        val failure = assertFailsWith<ConsentException> {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.FORM_FAILED, failure.reason)
    }

    @Test
    fun `requestConsent catches synchronous exceptions from the consent update`() = runTest {
        every { UserMessagingPlatform.getConsentInformation(any()) } throws IllegalStateException("ump init failed")

        val failure = assertFailsWith<ConsentException> {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.REQUEST_FAILED, failure.reason)
    }

    /** UMP has answered twice; resuming twice throws, as billing's "Already resumed" crash showed. */
    @Test
    fun `requestConsent ignores duplicate callbacks from UMP`() = runTest {
        val consentInfo = mockk<ConsentInformation>()
        val errorSlot = slot<ConsentInformation.OnConsentInfoUpdateFailureListener>()
        every { UserMessagingPlatform.getConsentInformation(any()) } returns consentInfo
        every {
            consentInfo.requestConsentInfoUpdate(any(), any(), any(), capture(errorSlot))
        } answers {
            val formError = mockk<FormError> { every { message } returns "network error" }
            errorSlot.captured.onConsentInfoUpdateFailure(formError)
            errorSlot.captured.onConsentInfoUpdateFailure(formError)
        }

        val failure = assertFailsWith<ConsentException> {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.REQUEST_FAILED, failure.reason)
    }

    @Test
    fun `a form dismissed twice ends the request once`() = runTest {
        consentInfo()
        consentForm { dismiss ->
            dismiss.onConsentFormDismissed(null)
            dismiss.onConsentFormDismissed(mockk<FormError> { every { message } returns "late" })
        }

        dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
    }

    /** The recorded non-fatal: a host that stopped while UMP updated cannot show a form. */
    @Test
    fun `requestConsent fails with HOST_UNAVAILABLE if host stops while consent info update is in flight`() =
        runTest {
            var currentState = Lifecycle.State.STARTED
            val lifecycle = mockk<Lifecycle> {
                every { this@mockk.currentState } answers { currentState }
            }
            val activity = mockk<Activity>(moreInterfaces = arrayOf(LifecycleOwner::class), relaxed = true) {
                every { isFinishing } returns false
                every { isDestroyed } returns false
                every { isChangingConfigurations } returns false
                every { (this@mockk as LifecycleOwner).lifecycle } returns lifecycle
            }
            consentInfo { success ->
                currentState = Lifecycle.State.CREATED
                success.onConsentInfoUpdateSuccess()
            }

            val failure = assertFailsWith<ConsentException> {
                dataSource(testScheduler).requestConsent(host = ConsentHost(activity = activity), showIfRequired = true)
            }

            assertEquals(ConsentException.Reason.HOST_UNAVAILABLE, failure.reason)
            verify(exactly = 0) { UserMessagingPlatform.loadAndShowConsentFormIfRequired(any(), any()) }
        }

    @Test
    fun `an activity destroyed by recreation during the update gets no form`() = runTest {
        var destroyed = false
        val activity = mockk<Activity>(relaxed = true) {
            every { isFinishing } returns false
            every { isDestroyed } answers { destroyed }
            every { isChangingConfigurations } answers { destroyed }
        }
        consentInfo { success ->
            destroyed = true
            success.onConsentInfoUpdateSuccess()
        }

        val failure = assertFailsWith<ConsentException> {
            dataSource(testScheduler).requestConsent(host = ConsentHost(activity = activity), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.HOST_UNAVAILABLE, failure.reason)
        verify(exactly = 0) { UserMessagingPlatform.loadAndShowConsentFormIfRequired(any(), any()) }
    }

    @Test
    fun `a cancelled request shows no form when UMP answers afterwards`() = runTest {
        var late: ConsentInformation.OnConsentInfoUpdateSuccessListener? = null
        consentInfo { success -> late = success }
        consentForm()
        val request = launch { dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true) }
        runCurrent()

        request.cancel()
        runCurrent()
        late!!.onConsentInfoUpdateSuccess()

        verify(exactly = 0) { UserMessagingPlatform.loadAndShowConsentFormIfRequired(any(), any()) }
    }

    @Test
    fun `a caller's own timeout reaches the caller as cancellation`() = runTest {
        consentInfo { }

        val result = withTimeoutOrNull(1_000L) {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
            "completed"
        }

        assertEquals(null, result)
        assertEquals(1_000L, testScheduler.currentTime)
    }

    @Test
    fun `a form the person keeps open is waited for, however long it takes`() = runTest {
        consentInfo()
        var dismiss: ConsentForm.OnConsentFormDismissedListener? = null
        consentForm { listener -> dismiss = listener }

        val request = async { runCatching { dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true) } }
        advanceTimeBy(10 * 60_000L)
        assertEquals(false, request.isCompleted)

        dismiss!!.onConsentFormDismissed(null)
        assertTrue(request.await().isSuccess)
    }

    @Test
    fun `ads are allowed right after the update is asked for when earlier consent holds`() = runTest {
        var update: ConsentInformation.OnConsentInfoUpdateSuccessListener? = null
        val consentInfo = consentInfo { success -> update = success }
        every { consentInfo.canRequestAds() } returns true
        every { consentInfo.privacyOptionsRequirementStatus } returns
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        consentForm()
        val dataSource = dataSource(testScheduler)
        assertEquals(false, dataSource.canRequestAds.value)

        val request = async { runCatching { dataSource.requestConsent(host = host(), showIfRequired = true) } }
        runCurrent()

        // UMP has not answered yet: its answer comes from the earlier session's consent.
        assertEquals(true, dataSource.canRequestAds.value)
        assertEquals(true, dataSource.isPrivacyOptionsRequired.value)
        update!!.onConsentInfoUpdateSuccess()
        assertTrue(request.await().isSuccess)
    }

    @Test
    fun `a failed update keeps what UMP says from the earlier session`() = runTest {
        val consentInfo = mockk<ConsentInformation>()
        every { UserMessagingPlatform.getConsentInformation(any()) } returns consentInfo
        every { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) } answers {
            val formError = mockk<FormError> { every { message } returns "offline" }
            arg<ConsentInformation.OnConsentInfoUpdateFailureListener>(3).onConsentInfoUpdateFailure(formError)
        }
        every { consentInfo.canRequestAds() } returns true
        every { consentInfo.privacyOptionsRequirementStatus } returns
            ConsentInformation.PrivacyOptionsRequirementStatus.NOT_REQUIRED
        val dataSource = dataSource(testScheduler)

        assertFailsWith<ConsentException> { dataSource.requestConsent(host = host(), showIfRequired = true) }

        assertEquals(true, dataSource.canRequestAds.value)
        assertEquals(false, dataSource.isPrivacyOptionsRequired.value)
    }

    @Test
    fun `ads are allowed once the person answers the consent form`() = runTest {
        val consentInfo = consentInfo()
        var answered = false
        every { consentInfo.canRequestAds() } answers { answered }
        every { consentInfo.privacyOptionsRequirementStatus } returns
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        var dismiss: ConsentForm.OnConsentFormDismissedListener? = null
        consentForm { listener -> dismiss = listener }
        val dataSource = dataSource(testScheduler)

        val request = async { runCatching { dataSource.requestConsent(host = host(), showIfRequired = true) } }
        runCurrent()
        assertEquals(false, dataSource.canRequestAds.value)

        answered = true
        dismiss!!.onConsentFormDismissed(null)
        assertTrue(request.await().isSuccess)
        assertEquals(true, dataSource.canRequestAds.value)
    }
}
