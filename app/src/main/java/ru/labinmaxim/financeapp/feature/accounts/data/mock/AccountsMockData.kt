package ru.labinmaxim.financeapp.feature.accounts.data.mock

import ru.labinmaxim.financeapp.feature.accounts.domain.model.Account

object AccountsMockData {

    val items: List<Account> = listOf(
        Account(
            id = "1",
            title = "Дебетовая карта",
            createdAt = "2024-03-12T10:00:00",
            trailText = "68 500 ₽",
            emoji = "💳",
        ),
        Account(
            id = "2",
            title = "Накопительный счёт",
            createdAt = "2024-06-01T10:00:00",
            trailText = "250 000 ₽",
            emoji = "🐷",
        ),
        Account(
            id = "3",
            title = "Вклад",
            createdAt = "2025-01-15T10:00:00",
            trailText = "500 000 ₽",
            emoji = "🏦",
        ),
        Account(
            id = "4",
            title = "Брокерский счёт",
            createdAt = "2024-09-20T10:00:00",
            trailText = "94 500 ₽",
            emoji = "📈",
        ),
        Account(
            id = "5",
            title = "Наличные",
            createdAt = "2024-01-01T10:00:00",
            trailText = "12 000 ₽",
            emoji = "💵",
        ),
    )
}
