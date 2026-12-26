package com.bhardwaj.passkey.config

import com.google.firebase.installations.FirebaseInstallationsException
import com.google.firebase.remoteconfig.FirebaseRemoteConfigFetchThrottledException
import java.io.IOException

/**
 * Tells a failed fetch that is worth a report from one that is just a phone without a connection.
 *
 * Offline phones made up 406 of the 424 reports on 6.0.0 and buried the one real crash. Those failures are still
 * counted by the `remote_config_fetch` event and logged as a breadcrumb.
 */
internal object RemoteConfigFailure {
    /** Causes are few; the limit only stops a chain that points back at itself. */
    private const val MAX_CAUSES = 10

    /** True for anything the network does not explain: a server rejection, an unreadable response, bad set-up. */
    fun isFault(error: Throwable): Boolean = generateSequence(error) { it.cause }.take(MAX_CAUSES).none(::isExpected)

    private fun isExpected(error: Throwable): Boolean = when (error) {
        is IOException, is FirebaseRemoteConfigFetchThrottledException -> true
        is FirebaseInstallationsException -> error.status != FirebaseInstallationsException.Status.BAD_CONFIG
        else -> false
    }
}
