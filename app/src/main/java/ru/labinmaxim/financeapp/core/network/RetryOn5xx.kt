package ru.labinmaxim.financeapp.core.network

import kotlinx.coroutines.delay
import retrofit2.HttpException

/**
 * Runs [block], re-requesting up to [maxRetries] times with [delayMillis]
 * between attempts when the server answers with a 5xx. Unlike a blocking
 * interceptor this suspends via [delay], so it never ties up a thread and is
 * cancelled together with the calling coroutine. Non-5xx failures (and 5xx after
 * the retries are exhausted) propagate to the caller.
 */
suspend fun <T> retryOn5xx(
    maxRetries: Int = 3,
    delayMillis: Long = 2_000,
    block: suspend () -> T,
): T {
    var retries = 0
    while (true) {
        try {
            return block()
        } catch (e: HttpException) {
            if (e.code() !in 500..599 || retries >= maxRetries) throw e
            retries++
            delay(delayMillis)
        }
    }
}
