package ru.labinmaxim.financeapp.core.util

import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.HttpException
import ru.labinmaxim.financeapp.R

/**
 * Maps a failure to a user-facing [UiText]. Known, common cases get a friendly
 * localized message; anything else falls back to the throwable's own message,
 * and finally to the generic "Что-то пошло не так" when nothing is available.
 */
fun Throwable.toErrorText(): UiText = when (this) {
    is UnknownHostException, is ConnectException ->
        UiText.Res(R.string.error_no_internet)

    is SocketTimeoutException ->
        UiText.Res(R.string.error_timeout)

    is HttpException -> when (code()) {
        401, 403 -> UiText.Res(R.string.error_auth)
        409 -> UiText.Res(R.string.error_account_has_transactions)
        in 500..599 -> UiText.Res(R.string.error_server)
        else -> rawOrGeneric()
    }

    // Any other network/disk I/O failure (e.g. offline with no route).
    is IOException -> UiText.Res(R.string.error_no_internet)

    else -> rawOrGeneric()
}

private fun Throwable.rawOrGeneric(): UiText =
    toUserMessage()?.let(UiText::Raw) ?: UiText.Res(R.string.error_generic)

/**
 * Whether a failure is a plain connectivity/offline problem (no network, no route,
 * timeout) rather than a server- or app-level error. Offline-first screens suppress
 * these — the app keeps working on cached Room data and the global offline banner
 * already tells the user they're offline — while still surfacing genuine errors
 * (e.g. an HTTP 500 reached from the server).
 */
fun Throwable.isConnectivityError(): Boolean {
    var current: Throwable? = this
    while (current != null) {
        when (current) {
            // We got an HTTP response, so the server was reachable: not offline.
            is HttpException -> return false
            is UnknownHostException, is ConnectException, is SocketTimeoutException -> return true
            is IOException -> return true
        }
        current = current.cause
    }
    return false
}

/**
 * User-facing message pulled from a throwable, walking the cause chain so
 * wrappers (e.g. Retrofit around an IO error) still surface the reason. Returns
 * `null` when nothing meaningful can be extracted.
 */
fun Throwable.toUserMessage(): String? {
    var current: Throwable? = this
    while (current != null) {
        val message = current.message?.trim()
        if (!message.isNullOrEmpty()) return message
        current = current.cause
    }
    return null
}
