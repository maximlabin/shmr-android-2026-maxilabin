package ru.labinmaxim.financeapp.feature.income.data.mock

import ru.labinmaxim.financeapp.feature.income.domain.model.Income

object IncomeMockData {

    val items: List<Income> = listOf(
        Income(
            id = "1",
            title = "Зарплата",
            subtitle = "Аванс за июль",
            createdAt = "2026-07-05T12:00:00",
            trailTag = "salary",
            trailText = "150 000 ₽",
            emoji = "💰",
        ),
        Income(
            id = "2",
            title = "Фриланс",
            subtitle = "Вёрстка лендинга",
            createdAt = "2026-07-04T18:30:00",
            trailTag = "freelance",
            trailText = "35 000 ₽",
            emoji = "💻",
        ),
        Income(
            id = "3",
            title = "Дивиденды",
            subtitle = "Брокерский счёт",
            createdAt = "2026-07-03T10:00:00",
            trailTag = "investments",
            trailText = "12 300 ₽",
            emoji = "📈",
        ),
        Income(
            id = "4",
            title = "Подарок",
            subtitle = "День рождения",
            createdAt = "2026-07-02T20:15:00",
            trailTag = "gift",
            trailText = "5 000 ₽",
            emoji = "🎁",
        ),
        Income(
            id = "5",
            title = "Проценты по вкладу",
            subtitle = "Накопительный счёт",
            createdAt = "2026-07-01T09:00:00",
            trailTag = "deposit",
            trailText = "2 150 ₽",
            emoji = "🏦",
        ),
        Income(
            id = "6",
            title = "Кэшбэк",
            subtitle = "Дебетовая карта",
            createdAt = "2026-07-01T08:00:00",
            trailTag = "cashback",
            trailText = "1 450 ₽",
            emoji = "💳",
        ),
    )
}
