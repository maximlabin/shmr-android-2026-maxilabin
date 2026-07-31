package ru.labinmaxim.financeapp.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class AccountDto(
    val id: Int,
    val userId: Int,
    val name: String,
    val emoji: String = "💵",
    val balance: String,
    val currency: String,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
data class AccountBriefDto(
    val id: Int,
    val name: String,
    val emoji: String,
    val balance: String,
    val currency: String,
)

@Serializable
data class AccountCreateRequestDto(
    val name: String,
    val emoji: String = "💵",
    val balance: String,
    val currency: String,
)

@Serializable
data class AccountUpdateRequestDto(
    val name: String,
    val emoji: String? = null,
    val balance: String,
    val currency: String,
)

@Serializable
data class AccountResponseDto(
    val id: Int,
    val name: String,
    val emoji: String = "💵",
    val balance: String,
    val currency: String,
    val incomeStats: List<StatItemDto>,
    val expenseStats: List<StatItemDto>,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
data class StatItemDto(
    val categoryId: Int,
    val categoryName: String,
    val emoji: String,
    val amount: String,
)

@Serializable
data class AccountStateDto(
    val id: Int,
    val name: String,
    val emoji: String,
    val balance: String,
    val currency: String,
)

@Serializable
data class AccountHistoryDto(
    val id: Int,
    val accountId: Int,
    val changeType: String,
    val previousState: AccountStateDto? = null,
    val newState: AccountStateDto,
    val changeTimestamp: String,
    val createdAt: String,
)

@Serializable
data class AccountHistoryResponseDto(
    val accountId: Int,
    val accountName: String,
    val accountEmoji: String,
    val currency: String,
    val currentBalance: String,
    val history: List<AccountHistoryDto>,
)
