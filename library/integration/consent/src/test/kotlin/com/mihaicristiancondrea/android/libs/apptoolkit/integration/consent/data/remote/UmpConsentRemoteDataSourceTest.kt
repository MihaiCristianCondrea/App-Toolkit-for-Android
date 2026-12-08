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
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.ump.ConsentForm
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local.AdMobAppIdDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.constants.ConsentTimeoutConstants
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
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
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
        val consentInfo = mockk<ConsentInformation>()
        every { UserMessagingPlatform.getConsentInformation(any()) } returns consentInfo
        every {
            consentInfo.requestConsentInfoUpdate(any(), any(), any(), any())
        } answers {
            val success = thirdArg<ConsentInformation.OnConsentInfoUpdateSuccessListener>()
            success.onConsentInfoUpdateSuccess()
        }
        every { consentInfo.consentStatus } returns ConsentInformation.ConsentStatus.NOT_REQUIRED

        val withId = UmpConsentRemoteDataSource(
            adMobAppIdDataSource = AdMobAppIdDataSource { "ca-app-pub-3940256099942544~3347511713" },
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
        )
        withId.requestConsent(host = host(), showIfRequired = true)
        verify(exactly = 1) {
            anyConstructed<ConsentRequestParameters.Builder>()
                .setAdMobAppId("ca-app-pub-3940256099942544~3347511713")
        }

        val withoutId = UmpConsentRemoteDataSource(
            adMobAppIdDataSource = AdMobAppIdDataSource { null },
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
        )
        withoutId.requestConsent(host = host(), showIfRequired = true)
        verify(exactly = 1) {
            anyConstructed<ConsentRequestParameters.Builder>().setAdMobAppId(any())
        }
    }

    @Test
    fun `requestConsent catches synchronous exceptions from showing a required form`() = runTest {
        val consentInfo = mockk<ConsentInformation>()
        val consentForm = mockk<ConsentForm>()
        every { UserMessagingPlatform.getConsentInformation(any()) } returns consentInfo
        every {
            consentInfo.requestConsentInfoUpdate(any(), any(), any(), any())
        } answers {
            thirdArg<ConsentInformation.OnConsentInfoUpdateSuccessListener>().onConsentInfoUpdateSuccess()
        }
        every { consentInfo.consentStatus } returns ConsentInformation.ConsentStatus.REQUIRED
        every { UserMessagingPlatform.loadConsentForm(any(), any(), any()) } answers {
            secondArg<UserMessagingPlatform.OnConsentFormLoadSuccessListener>().onConsentFormLoadSuccess(consentForm)
        }
        every { consentForm.show(any(), any()) } throws IllegalStateException("window token invalid")

        val dataSource = UmpConsentRemoteDataSource(
            adMobAppIdDataSource = AdMobAppIdDataSource { null },
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
        )

        val failure = assertFailsWith<ConsentException> {
            dataSource.requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.FORM_FAILED, failure.reason)
    }

    @Test
    fun `requestConsent catches synchronous exceptions from loadConsentForm`() = runTest {
        val consentInfo = mockk<ConsentInformation>()
        every { UserMessagingPlatform.getConsentInformation(any()) } returns consentInfo
        every {
            consentInfo.requestConsentInfoUpdate(any(), any(), any(), any())
        } answers {
            thirdArg<ConsentInformation.OnConsentInfoUpdateSuccessListener>().onConsentInfoUpdateSuccess()
        }
        every { consentInfo.consentStatus } returns ConsentInformation.ConsentStatus.REQUIRED
        every {
            UserMessagingPlatform.loadConsentForm(any(), any(), any())
        } throws IllegalStateException("ump init failed")

        val dataSource = UmpConsentRemoteDataSource(
            adMobAppIdDataSource = AdMobAppIdDataSource { null },
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
        )

        val failure = assertFailsWith<ConsentException> {
            dataSource.requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.FORM_FAILED, failure.reason)
    }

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

        val dataSource = UmpConsentRemoteDataSource(
            adMobAppIdDataSource = AdMobAppIdDataSource { null },
            dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
        )

        val failure = assertFailsWith<ConsentException> {
            dataSource.requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.REQUEST_FAILED, failure.reason)
    }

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
            val consentInfo = mockk<ConsentInformation>()
            every { UserMessagingPlatform.getConsentInformation(activity) } returns consentInfo
            every {
                consentInfo.requestConsentInfoUpdate(any(), any(), any(), any())
            } answers {
                currentState = Lifecycle.State.CREATED
                thirdArg<ConsentInformation.OnConsentInfoUpdateSuccessListener>().onConsentInfoUpdateSuccess()
            }
            every { consentInfo.consentStatus } returns ConsentInformation.ConsentStatus.REQUIRED

            val dataSource = UmpConsentRemoteDataSource(
                adMobAppIdDataSource = AdMobAppIdDataSource { null },
                dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
            )

            val failure = assertFailsWith<ConsentException> {
                dataSource.requestConsent(host = ConsentHost(activity = activity), showIfRequired = true)
            }

            assertEquals(ConsentException.Reason.HOST_UNAVAILABLE, failure.reason)
            verify(exactly = 0) { UserMessagingPlatform.loadConsentForm(any(), any(), any()) }
        }

    @Test
    fun `requestConsent fails with HOST_UNAVAILABLE if host stops while consent form is loading`() =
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
            val consentInfo = mockk<ConsentInformation>()
            val consentForm = mockk<ConsentForm>(relaxed = true)
            every { UserMessagingPlatform.getConsentInformation(activity) } returns consentInfo
            every {
                consentInfo.requestConsentInfoUpdate(any(), any(), any(), any())
            } answers {
                thirdArg<ConsentInformation.OnConsentInfoUpdateSuccessListener>().onConsentInfoUpdateSuccess()
            }
            every { consentInfo.consentStatus } returns ConsentInformation.ConsentStatus.REQUIRED
            every {
                UserMessagingPlatform.loadConsentForm(activity, any(), any())
            } answers {
                currentState = Lifecycle.State.CREATED
                secondArg<UserMessagingPlatform.OnConsentFormLoadSuccessListener>()
                    .onConsentFormLoadSuccess(consentForm)
            }

            val dataSource = UmpConsentRemoteDataSource(
                adMobAppIdDataSource = AdMobAppIdDataSource { null },
                dispatchers = TestDispatchers(UnconfinedTestDispatcher(testScheduler)),
            )

            val failure = assertFailsWith<ConsentException> {
                dataSource.requestConsent(host = ConsentHost(activity = activity), showIfRequired = true)
            }

            assertEquals(ConsentException.Reason.HOST_UNAVAILABLE, failure.reason)
            verify(exactly = 0) { consentForm.show(any(), any()) }
        }

    private fun dataSource(scheduler: kotlinx.coroutines.test.TestCoroutineScheduler) = UmpConsentRemoteDataSource(
        adMobAppIdDataSource = AdMobAppIdDataSource { null },
        dispatchers = TestDispatchers(UnconfinedTestDispatcher(scheduler)),
    )

    /** An activity with a lifecycle whose observers the test can drive. */
    private class LifecycleHost {
        val observers = mutableListOf<LifecycleEventObserver>()
        val lifecycle = mockk<Lifecycle> {
            every { currentState } returns Lifecycle.State.RESUMED
            every { addObserver(any()) } answers { observers += firstArg<LifecycleEventObserver>() }
            every { removeObserver(any()) } answers { observers -= firstArg<LifecycleEventObserver>() }
        }
        val activity = mockk<Activity>(moreInterfaces = arrayOf(LifecycleOwner::class), relaxed = true) {
            every { isFinishing } returns false
            every { isDestroyed } returns false
            every { isChangingConfigurations } returns false
            every { (this@mockk as LifecycleOwner).lifecycle } returns lifecycle
        }
        val host = ConsentHost(activity = activity)

        fun destroy() {
            observers.toList().forEach { it.onStateChanged(activity as LifecycleOwner, Lifecycle.Event.ON_DESTROY) }
        }
    }

    /** UMP's consent information, answering each update with the next of [answers]. */
    private fun consentInfo(
        status: Int = ConsentInformation.ConsentStatus.NOT_REQUIRED,
        answers: MutableList<(ConsentInformation.OnConsentInfoUpdateSuccessListener) -> Unit> = mutableListOf(),
    ): ConsentInformation {
        val consentInfo = mockk<ConsentInformation>()
        every { UserMessagingPlatform.getConsentInformation(any()) } returns consentInfo
        every { consentInfo.consentStatus } returns status
        every { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) } answers {
            val success = thirdArg<ConsentInformation.OnConsentInfoUpdateSuccessListener>()
            if (answers.isEmpty()) success.onConsentInfoUpdateSuccess() else answers.removeAt(0)(success)
        }
        return consentInfo
    }

    @Test
    fun `an update UMP never answers fails after its timeout and grants nothing`() = runTest {
        val consentInfo = consentInfo(answers = mutableListOf({ _ -> }))

        val failure = assertFailsWith<ConsentException> {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.REQUEST_FAILED, failure.reason)
        assertEquals(ConsentTimeoutConstants.INFO_UPDATE_TIMEOUT_MS, testScheduler.currentTime)
        verify(exactly = 0) { UserMessagingPlatform.loadConsentForm(any(), any(), any()) }
        verify(exactly = 1) { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) }
    }

    @Test
    fun `a late answer after a timeout shows no form and the next request starts at once`() = runTest {
        var late: ConsentInformation.OnConsentInfoUpdateSuccessListener? = null
        val consentInfo = consentInfo(
            status = ConsentInformation.ConsentStatus.REQUIRED,
            answers = mutableListOf({ success -> late = success }),
        )
        val dataSource = dataSource(testScheduler)
        assertFailsWith<ConsentException> { dataSource.requestConsent(host = host(), showIfRequired = true) }

        late!!.onConsentInfoUpdateSuccess()
        verify(exactly = 0) { UserMessagingPlatform.loadConsentForm(any(), any(), any()) }

        every { consentInfo.consentStatus } returns ConsentInformation.ConsentStatus.NOT_REQUIRED
        val startedAt = testScheduler.currentTime
        dataSource.requestConsent(host = host(), showIfRequired = true)
        assertEquals(startedAt, testScheduler.currentTime)
        verify(exactly = 2) { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) }
    }

    @Test
    fun `a new request never overlaps a UMP call that has not answered`() = runTest {
        var late: ConsentInformation.OnConsentInfoUpdateSuccessListener? = null
        val consentInfo = consentInfo(answers = mutableListOf({ success -> late = success }))
        val dataSource = dataSource(testScheduler)
        assertFailsWith<ConsentException> { dataSource.requestConsent(host = host(), showIfRequired = true) }

        val blocked = assertFailsWith<ConsentException> {
            dataSource.requestConsent(host = host(), showIfRequired = true)
        }
        assertEquals(ConsentException.Reason.REQUEST_FAILED, blocked.reason)
        verify(exactly = 1) { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) }

        // Once UMP answers the obsolete call, consent can be requested again.
        late!!.onConsentInfoUpdateSuccess()
        dataSource.requestConsent(host = host(), showIfRequired = true)
        verify(exactly = 2) { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) }
    }

    @Test
    fun `a cancelled request shows no form when UMP answers afterwards`() = runTest {
        var late: ConsentInformation.OnConsentInfoUpdateSuccessListener? = null
        consentInfo(
            status = ConsentInformation.ConsentStatus.REQUIRED,
            answers = mutableListOf({ success -> late = success }),
        )
        val request = launch { dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true) }
        runCurrent()

        request.cancel()
        runCurrent()
        late!!.onConsentInfoUpdateSuccess()

        verify(exactly = 0) { UserMessagingPlatform.loadConsentForm(any(), any(), any()) }
    }

    @Test
    fun `a form load UMP never answers fails after its timeout`() = runTest {
        consentInfo(status = ConsentInformation.ConsentStatus.REQUIRED)
        every { UserMessagingPlatform.loadConsentForm(any(), any(), any()) } answers { }

        val failure = assertFailsWith<ConsentException> {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.FORM_FAILED, failure.reason)
        assertEquals(ConsentTimeoutConstants.FORM_LOAD_TIMEOUT_MS, testScheduler.currentTime)
    }

    @Test
    fun `a form the person keeps open is waited for, however long it takes`() = runTest {
        consentInfo(status = ConsentInformation.ConsentStatus.REQUIRED)
        val consentForm = mockk<ConsentForm>()
        var dismiss: ConsentForm.OnConsentFormDismissedListener? = null
        every { UserMessagingPlatform.loadConsentForm(any(), any(), any()) } answers {
            secondArg<UserMessagingPlatform.OnConsentFormLoadSuccessListener>().onConsentFormLoadSuccess(consentForm)
        }
        every { consentForm.show(any(), any()) } answers { dismiss = secondArg() }

        val request = async { runCatching { dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true) } }
        advanceTimeBy(10 * 60_000L)
        assertEquals(false, request.isCompleted)

        dismiss!!.onConsentFormDismissed(null)
        dismiss!!.onConsentFormDismissed(null)
        assertEquals(true, request.await().isSuccess)
    }

    @Test
    fun `destroying a shown form's activity ends the wait but not UMP's operation`() = runTest {
        val consentInfo = consentInfo(status = ConsentInformation.ConsentStatus.REQUIRED)
        val consentForm = mockk<ConsentForm>()
        var dismiss: ConsentForm.OnConsentFormDismissedListener? = null
        every { UserMessagingPlatform.loadConsentForm(any(), any(), any()) } answers {
            secondArg<UserMessagingPlatform.OnConsentFormLoadSuccessListener>().onConsentFormLoadSuccess(consentForm)
        }
        every { consentForm.show(any(), any()) } answers { dismiss = secondArg() }
        val recreated = LifecycleHost()
        val dataSource = dataSource(testScheduler)

        val request = async { runCatching { dataSource.requestConsent(host = recreated.host, showIfRequired = true) } }
        runCurrent()
        assertEquals(1, recreated.observers.size)
        recreated.destroy()

        val failure = assertIs<ConsentException>(request.await().exceptionOrNull())
        assertEquals(ConsentException.Reason.HOST_UNAVAILABLE, failure.reason)
        assertTrue(recreated.observers.isEmpty())

        // Google does not document that the form ends with its activity: until UMP answers, no new
        // UMP work starts.
        every { consentInfo.consentStatus } returns ConsentInformation.ConsentStatus.NOT_REQUIRED
        val blocked = assertFailsWith<ConsentException> { dataSource.requestConsent(host = host(), showIfRequired = true) }
        assertEquals(ConsentException.Reason.REQUEST_FAILED, blocked.reason)
        verify(exactly = 1) { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) }

        dismiss!!.onConsentFormDismissed(null)
        dataSource.requestConsent(host = host(), showIfRequired = true)
        verify(exactly = 2) { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) }
    }

    @Test
    fun `direct concurrent requests never interleave UMP steps`() = runTest {
        val consentInfo = consentInfo(status = ConsentInformation.ConsentStatus.REQUIRED)
        val consentForm = mockk<ConsentForm>()
        var dismiss: ConsentForm.OnConsentFormDismissedListener? = null
        every { UserMessagingPlatform.loadConsentForm(any(), any(), any()) } answers {
            secondArg<UserMessagingPlatform.OnConsentFormLoadSuccessListener>().onConsentFormLoadSuccess(consentForm)
        }
        every { consentForm.show(any(), any()) } answers { dismiss = secondArg() }
        val dataSource = dataSource(testScheduler)

        val first = async { runCatching { dataSource.requestConsent(host = host(), showIfRequired = true) } }
        runCurrent()
        val second = assertFailsWith<ConsentException> {
            dataSource.requestConsent(host = host(), showIfRequired = false)
        }

        assertEquals(ConsentException.Reason.REQUEST_FAILED, second.reason)
        verify(exactly = 1) { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) }
        verify(exactly = 0) { UserMessagingPlatform.showPrivacyOptionsForm(any(), any()) }
        dismiss!!.onConsentFormDismissed(null)
        assertTrue(first.await().isSuccess)
    }

    @Test
    fun `a direct request cannot start between the steps of another`() = runTest {
        var update: ConsentInformation.OnConsentInfoUpdateSuccessListener? = null
        val consentInfo = consentInfo(
            status = ConsentInformation.ConsentStatus.REQUIRED,
            answers = mutableListOf({ success -> update = success }),
        )
        every { UserMessagingPlatform.loadConsentForm(any(), any(), any()) } answers { }
        val dataSource = dataSource(testScheduler)

        val first = async { runCatching { dataSource.requestConsent(host = host(), showIfRequired = true) } }
        runCurrent()
        val second = async { runCatching { dataSource.requestConsent(host = host(), showIfRequired = true) } }
        runCurrent()

        // The first request's update answers and it goes on to load its form: the second must not
        // start its own update meanwhile.
        update!!.onConsentInfoUpdateSuccess()
        runCurrent()
        verify(exactly = 1) { UserMessagingPlatform.loadConsentForm(any(), any(), any()) }
        verify(exactly = 1) { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) }

        val failure = assertIs<ConsentException>(second.await().exceptionOrNull())
        assertEquals(ConsentException.Reason.REQUEST_FAILED, failure.reason)
        verify(exactly = 1) { consentInfo.requestConsentInfoUpdate(any(), any(), any(), any()) }
        first.cancel()
    }

    @Test
    fun `a wait for the round trip that ends as the lock frees never leaves it locked`() = runTest {
        val consentInfo = consentInfo(status = ConsentInformation.ConsentStatus.REQUIRED)
        val consentForm = mockk<ConsentForm>()
        var dismiss: ConsentForm.OnConsentFormDismissedListener? = null
        every { UserMessagingPlatform.loadConsentForm(any(), any(), any()) } answers {
            secondArg<UserMessagingPlatform.OnConsentFormLoadSuccessListener>().onConsentFormLoadSuccess(consentForm)
        }
        every { consentForm.show(any(), any()) } answers { dismiss = secondArg() }
        val dataSource = dataSource(testScheduler)

        val first = async { runCatching { dataSource.requestConsent(host = host(), showIfRequired = true) } }
        runCurrent()
        val waiting = async { runCatching { dataSource.requestConsent(host = host(), showIfRequired = true) } }
        // The form is dismissed, freeing the lock, at the very moment the second caller's wait ends.
        launch {
            kotlinx.coroutines.delay(ConsentTimeoutConstants.PREVIOUS_CALL_WAIT_MS)
            every { consentInfo.consentStatus } returns ConsentInformation.ConsentStatus.NOT_REQUIRED
            dismiss!!.onConsentFormDismissed(null)
        }
        assertTrue(first.await().isSuccess)
        waiting.await()

        // Whichever way that race went, the lock is free: a later request runs at once.
        val startedAt = testScheduler.currentTime
        dataSource.requestConsent(host = host(), showIfRequired = true)
        assertEquals(startedAt, testScheduler.currentTime)
    }

    @Test
    fun `a caller cancelled while waiting for the round trip leaves nothing locked`() = runTest {
        val consentInfo = consentInfo(status = ConsentInformation.ConsentStatus.REQUIRED)
        val consentForm = mockk<ConsentForm>()
        var dismiss: ConsentForm.OnConsentFormDismissedListener? = null
        every { UserMessagingPlatform.loadConsentForm(any(), any(), any()) } answers {
            secondArg<UserMessagingPlatform.OnConsentFormLoadSuccessListener>().onConsentFormLoadSuccess(consentForm)
        }
        every { consentForm.show(any(), any()) } answers { dismiss = secondArg() }
        val dataSource = dataSource(testScheduler)

        val first = async { runCatching { dataSource.requestConsent(host = host(), showIfRequired = true) } }
        runCurrent()
        val cancelled = launch { dataSource.requestConsent(host = host(), showIfRequired = true) }
        runCurrent()
        cancelled.cancel()
        every { consentInfo.consentStatus } returns ConsentInformation.ConsentStatus.NOT_REQUIRED
        dismiss!!.onConsentFormDismissed(null)
        assertTrue(first.await().isSuccess)

        val startedAt = testScheduler.currentTime
        dataSource.requestConsent(host = host(), showIfRequired = true)
        assertEquals(startedAt, testScheduler.currentTime)
    }

    @Test
    fun `a caller's own timeout reaches the caller as cancellation, not as a consent failure`() = runTest {
        consentInfo(answers = mutableListOf({ _ -> }))

        val result = withTimeoutOrNull(1_000L) {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
            "completed"
        }

        assertEquals(null, result)
        assertEquals(1_000L, testScheduler.currentTime)
    }

    @Test
    fun `a form that is not required is neither loaded nor shown`() = runTest {
        consentInfo(status = ConsentInformation.ConsentStatus.OBTAINED)

        dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)

        verify(exactly = 0) { UserMessagingPlatform.loadConsentForm(any(), any(), any()) }
    }

    @Test
    fun `the privacy options entry shows UMP's privacy options form, not the consent form`() = runTest {
        consentInfo(status = ConsentInformation.ConsentStatus.OBTAINED)
        every { UserMessagingPlatform.showPrivacyOptionsForm(any(), any()) } answers {
            secondArg<ConsentForm.OnConsentFormDismissedListener>().onConsentFormDismissed(null)
        }

        dataSource(testScheduler).requestConsent(host = host(), showIfRequired = false)

        verify(exactly = 1) { UserMessagingPlatform.showPrivacyOptionsForm(any(), any()) }
        verify(exactly = 0) { UserMessagingPlatform.loadConsentForm(any(), any(), any()) }
    }

    @Test
    fun `privacy options UMP cannot show fail the request`() = runTest {
        consentInfo(status = ConsentInformation.ConsentStatus.NOT_REQUIRED)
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
        consentInfo(status = ConsentInformation.ConsentStatus.REQUIRED)
        val consentForm = mockk<ConsentForm>()
        val formError = mockk<FormError> { every { message } returns "internal error" }
        every { UserMessagingPlatform.loadConsentForm(any(), any(), any()) } answers {
            secondArg<UserMessagingPlatform.OnConsentFormLoadSuccessListener>().onConsentFormLoadSuccess(consentForm)
        }
        every { consentForm.show(any(), any()) } answers {
            secondArg<ConsentForm.OnConsentFormDismissedListener>().onConsentFormDismissed(formError)
            secondArg<ConsentForm.OnConsentFormDismissedListener>().onConsentFormDismissed(null)
        }

        val failure = assertFailsWith<ConsentException> {
            dataSource(testScheduler).requestConsent(host = host(), showIfRequired = true)
        }

        assertEquals(ConsentException.Reason.FORM_FAILED, failure.reason)
    }
}
