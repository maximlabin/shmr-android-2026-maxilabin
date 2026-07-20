package ru.labinmaxim.financeapp.core.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import ru.labinmaxim.financeapp.core.network.dto.AccountCreateRequestDto
import ru.labinmaxim.financeapp.core.network.dto.AccountDto
import ru.labinmaxim.financeapp.core.network.dto.AccountHistoryResponseDto
import ru.labinmaxim.financeapp.core.network.dto.AccountResponseDto
import ru.labinmaxim.financeapp.core.network.dto.AccountUpdateRequestDto
import ru.labinmaxim.financeapp.core.network.dto.CategoryDto
import ru.labinmaxim.financeapp.core.network.dto.TransactionDto
import ru.labinmaxim.financeapp.core.network.dto.TransactionRequestDto
import ru.labinmaxim.financeapp.core.network.dto.TransactionResponseDto

interface FinanceApi {

    @GET("accounts")
    suspend fun getAccounts(): List<AccountDto>

    @POST("accounts")
    suspend fun createAccount(@Body request: AccountCreateRequestDto): AccountDto

    @GET("accounts/{id}")
    suspend fun getAccount(@Path("id") id: Int): AccountResponseDto

    @PUT("accounts/{id}")
    suspend fun updateAccount(
        @Path("id") id: Int,
        @Body request: AccountUpdateRequestDto,
    ): AccountDto

    @DELETE("accounts/{id}")
    suspend fun deleteAccount(@Path("id") id: Int)

    @GET("accounts/{id}/history")
    suspend fun getAccountHistory(@Path("id") id: Int): AccountHistoryResponseDto

    @GET("categories")
    suspend fun getCategories(): List<CategoryDto>

    @GET("categories/type/{isIncome}")
    suspend fun getCategoriesByType(@Path("isIncome") isIncome: Boolean): List<CategoryDto>

    @POST("transactions")
    suspend fun createTransaction(@Body request: TransactionRequestDto): TransactionDto

    @GET("transactions/{id}")
    suspend fun getTransaction(@Path("id") id: Int): TransactionResponseDto

    @PUT("transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Int,
        @Body request: TransactionRequestDto,
    ): TransactionResponseDto

    @DELETE("transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: Int)

    @GET("transactions/account/{accountId}/period")
    suspend fun getTransactionsForPeriod(
        @Path("accountId") accountId: Int,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
    ): List<TransactionResponseDto>
}
