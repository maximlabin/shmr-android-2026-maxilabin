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
