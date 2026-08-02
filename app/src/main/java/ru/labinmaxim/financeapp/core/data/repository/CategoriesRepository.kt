package ru.labinmaxim.financeapp.core.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import ru.labinmaxim.financeapp.core.data.local.dao.CategoryDao
import ru.labinmaxim.financeapp.core.data.local.entity.CategoryEntity
import ru.labinmaxim.financeapp.di.IoDispatcher
import ru.labinmaxim.financeapp.core.domain.model.Category
import ru.labinmaxim.financeapp.core.network.FinanceApi
import ru.labinmaxim.financeapp.core.network.retryOn5xx
import javax.inject.Inject

/** Offline-first access to categories (reference data) for pickers. */
interface CategoriesRepository {
    fun observeCategories(isIncome: Boolean): Flow<List<Category>>
    fun observeAllCategories(): Flow<List<Category>>
    suspend fun getCategories(isIncome: Boolean): List<Category>
    suspend fun refresh()
}

class CategoriesRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val api: FinanceApi,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CategoriesRepository {

    override fun observeCategories(isIncome: Boolean): Flow<List<Category>> =
        categoryDao.observeByType(isIncome).map { list -> list.map { it.toDomain() } }

    override fun observeAllCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getCategories(isIncome: Boolean): List<Category> = withContext(ioDispatcher) {
        categoryDao.getAll().filter { it.isIncome == isIncome }.map { it.toDomain() }
    }

    override suspend fun refresh() = withContext(ioDispatcher) {
        val categories = retryOn5xx { api.getCategories() }
        categoryDao.upsertAll(
            categories.map { CategoryEntity(it.id, it.name, it.emoji, it.isIncome) },
        )
    }

    private fun CategoryEntity.toDomain() = Category(
        id = id,
        name = name,
        emoji = emoji,
        isIncome = isIncome,
    )
}
