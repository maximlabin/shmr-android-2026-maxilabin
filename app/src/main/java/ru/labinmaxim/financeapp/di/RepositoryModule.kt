package ru.labinmaxim.financeapp.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ru.labinmaxim.financeapp.core.data.repository.CategoriesRepository
import ru.labinmaxim.financeapp.core.data.repository.CategoriesRepositoryImpl
import ru.labinmaxim.financeapp.core.data.repository.TransactionsRepository
import ru.labinmaxim.financeapp.core.data.repository.TransactionsRepositoryImpl
import ru.labinmaxim.financeapp.core.sync.SyncManager
import ru.labinmaxim.financeapp.core.sync.SyncManagerImpl
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsRepository
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsRepositoryImpl
import ru.labinmaxim.financeapp.feature.analytics.data.repository.AnalyticsRepository
import ru.labinmaxim.financeapp.feature.analytics.data.repository.AnalyticsRepositoryImpl
import ru.labinmaxim.financeapp.feature.expenses.data.repository.ExpensesRepository
import ru.labinmaxim.financeapp.feature.expenses.data.repository.ExpensesRepositoryImpl
import ru.labinmaxim.financeapp.feature.income.data.repository.IncomeRepository
import ru.labinmaxim.financeapp.feature.income.data.repository.IncomeRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSyncManager(impl: SyncManagerImpl): SyncManager

    @Binds
    abstract fun bindExpensesRepository(impl: ExpensesRepositoryImpl): ExpensesRepository

    @Binds
    abstract fun bindIncomeRepository(impl: IncomeRepositoryImpl): IncomeRepository

    @Binds
    abstract fun bindAccountsRepository(impl: AccountsRepositoryImpl): AccountsRepository

    @Binds
    abstract fun bindAnalyticsRepository(impl: AnalyticsRepositoryImpl): AnalyticsRepository

    @Binds
    abstract fun bindCategoriesRepository(impl: CategoriesRepositoryImpl): CategoriesRepository

    @Binds
    abstract fun bindTransactionsRepository(impl: TransactionsRepositoryImpl): TransactionsRepository
}
