package ru.labinmaxim.financeapp.feature.accounts.data.mock

import ru.labinmaxim.financeapp.feature.accounts.domain.model.Account

object AccountsMockData {

    val items: List<Account> = listOf(
        Account(
            id = "1",
            title = "Дебетовая карта",
            subtitle = "Т-Банк · *4821",
            createdAt = "2024-03-12T10:00:00",
            trailTag = "card",
            trailText = "68 500 ₽",
            emoji = "💳",
        ),
        Account(
            id = "2",
            title = "Накопительный счёт",
            subtitle = "Сбер · 16% годовых",
            createdAt = "2024-06-01T10:00:00",
            trailTag = "savings",
            trailText = "250 000 ₽",
            emoji = "🐷",
        ),
        Account(
            id = "3",
            title = "Вклад",
            subtitle = "ВТБ · до 2027 года",
            createdAt = "2025-01-15T10:00:00",
            trailTag = "deposit",
            trailText = "500 000 ₽",
            emoji = "🏦",
        ),
        Account(
            id = "4",
            title = "Брокерский счёт",
            subtitle = "Т-Инвестиции",
            createdAt = "2024-09-20T10:00:00",
            trailTag = "investments",
            trailText = "94 500 ₽",
            emoji = "📈",
        ),
        Account(
            id = "5",
            title = "Наличные",
            subtitle = "Кошелёк",
            createdAt = "2024-01-01T10:00:00",
            trailTag = "cash",
            trailText = "12 000 ₽",
            emoji = "💵",
        ),
    )
}
