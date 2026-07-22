package ru.labinmaxim.financeapp.di

import ru.labinmaxim.financeapp.feature.analytics.data.repository.AnalyticsRepository

/**
 * Manual composition root for the analytics feature. Keeps construction of
 * [AnalyticsRepository] out of the ViewModel so it can be substituted in tests
 * (see [AnalyticsViewModel.Factory]). A placeholder until a DI framework lands.
 */
object AnalyticsModule {
    fun provideRepository(): AnalyticsRepository = AnalyticsRepository()
}
