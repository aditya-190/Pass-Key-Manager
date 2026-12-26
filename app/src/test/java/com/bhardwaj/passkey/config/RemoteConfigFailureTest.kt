package com.bhardwaj.passkey.config

import android.text.TextUtils
import com.bhardwaj.passkey.testing.FakeClock
import com.bhardwaj.passkey.testing.RecordingAnalyticsTracker
import com.bhardwaj.passkey.testing.RecordingCrashReporter
import com.google.android.gms.tasks.Task
import com.google.firebase.installations.FirebaseInstallationsException
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigClientException
import com.google.firebase.remoteconfig.FirebaseRemoteConfigFetchThrottledException
import com.google.firebase.remoteconfig.FirebaseRemoteConfigServerException
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** 6.0.1: 406 of the 424 reports on 6.0.0 were phones without a connection, not faults. */
class RemoteConfigFailureTest {
    private val analytics = RecordingAnalyticsTracker()
    private val crashes = RecordingCrashReporter()

    /** Firebase exceptions check their message with TextUtils, which is only a stub in unit tests. */
    @Before
    fun stubTextUtils() {
        mockkStatic(TextUtils::class)
        every { TextUtils.isEmpty(any()) } answers { firstArg<CharSequence?>().isNullOrEmpty() }
    }

    @After
    fun unstubTextUtils() = unmockkStatic(TextUtils::class)

    private fun TestScope.managerFailingWith(error: Exception): RemoteConfigManager {
        val failed = mockk<Task<Boolean>> {
            every { addOnSuccessListener(any()) } returns this@mockk
            every { isComplete } returns true
            every { isCanceled } returns false
            every { exception } returns error
        }
        val rc = mockk<FirebaseRemoteConfig>(relaxed = true) { every { fetchAndActivate() } returns failed }
        return RemoteConfigManager(rc, analytics, crashes, FakeClock(), backgroundScope, isDebug = false)
    }

    private fun assertOnlyLogged(error: Exception) = runTest {
        assertFalse(managerFailingWith(error).fetchAndActivate())
        assertTrue("reported: $error", crashes.exceptions.isEmpty())
        assertTrue(crashes.logs.any { "success=false" in it })
        assertEquals("the failed fetch is still counted", 1, analytics.events.size)
    }

    private fun assertReported(error: Exception) = runTest {
        assertFalse(managerFailingWith(error).fetchAndActivate())
        assertEquals(listOf<Throwable>(error), crashes.exceptions)
        assertEquals(1, analytics.events.size)
    }

    private fun client(cause: Throwable) = FirebaseRemoteConfigClientException("client error", cause)

    @Test
    fun `no connection is not reported`() = assertOnlyLogged(client(UnknownHostException("no address")))

    @Test
    fun `a refused connection is not reported`() = assertOnlyLogged(client(ConnectException("refused")))

    @Test
    fun `a dropped connection is not reported`() = assertOnlyLogged(client(EOFException("connection closed")))

    @Test
    fun `an installation id the server no longer knows is not reported`() =
        assertOnlyLogged(client(IOException("Installation ID could not be validated")))

    @Test
    fun `an unavailable installations service is not reported`() = assertOnlyLogged(
        client(FirebaseInstallationsException("unavailable", FirebaseInstallationsException.Status.UNAVAILABLE))
    )

    @Test
    fun `throttling is not reported`() = assertOnlyLogged(FirebaseRemoteConfigFetchThrottledException(1L))

    @Test
    fun `a rejection by the server is reported`() =
        assertReported(FirebaseRemoteConfigServerException(403, "forbidden"))

    @Test
    fun `an unreadable response is reported`() =
        assertReported(client(IllegalStateException("fetch response could not be parsed")))

    @Test
    fun `a misconfigured installation is reported`() = assertReported(
        client(FirebaseInstallationsException("bad config", FirebaseInstallationsException.Status.BAD_CONFIG))
    )

    @Test
    fun `a cause that points back at itself does not hang`() {
        val a = IllegalStateException("a")
        val b = IllegalArgumentException("b", a)
        a.initCause(b)
        assertReported(client(a))
    }
}
