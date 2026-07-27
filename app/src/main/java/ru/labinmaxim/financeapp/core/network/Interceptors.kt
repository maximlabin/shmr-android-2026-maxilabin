package ru.labinmaxim.financeapp.core.network

import okhttp3.Interceptor
import okhttp3.Response
import ru.labinmaxim.financeapp.BuildConfig

/** Attaches the bearer token from [BuildConfig.API_TOKEN] to every request. */
internal class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer ${BuildConfig.API_TOKEN}")
            .build()
        return chain.proceed(request)
    }
}

/** Retries 5xx responses up to [maxAttempts] times with a fixed [delayMillis] backoff. */
internal class RetryInterceptor(
    private val maxAttempts: Int = 3,
    private val delayMillis: Long = 2_000,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var response = chain.proceed(chain.request())
        var attempt = 1
        while (response.code in 500..599 && attempt < maxAttempts) {
            response.close()
            Thread.sleep(delayMillis)
            response = chain.proceed(chain.request())
            attempt++
        }
        return response
    }
}
