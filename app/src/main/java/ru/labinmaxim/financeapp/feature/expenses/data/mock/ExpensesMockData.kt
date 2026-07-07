package ru.labinmaxim.financeapp.feature.expenses.data.mock

import ru.labinmaxim.financeapp.feature.expenses.domain.model.Expenses

object ExpensesMockData {

    val items: List<Expenses> = listOf(
        Expenses(
            id = "1",
            title = "Продукты",
            subtitle = "Пятёрочка",
            createdAt = "2026-07-06T19:20:00",
            trailTag = "food",
            trailText = "-1 240 ₽",
            iconTag = "food",
        ),
        Expenses(
            id = "2",
            title = "Такси",
            subtitle = "Яндекс Такси",
            createdAt = "2026-07-06T09:05:00",
            trailTag = "transport",
            trailText = "-560 ₽",
            iconTag = "transport",
        ),
        Expenses(
            id = "3",
            title = "Аренда квартиры",
            subtitle = "Июль",
            createdAt = "2026-07-05T10:00:00",
            trailTag = "housing",
            trailText = "-35 000 ₽",
            iconTag = "housing",
        ),
        Expenses(
            id = "4",
            title = "Кино",
            subtitle = "Каро Фильм",
            createdAt = "2026-07-04T21:30:00",
            trailTag = "entertainment",
            trailText = "-800 ₽",
            iconTag = "entertainment",
        ),
        Expenses(
            id = "5",
            title = "Аптека",
            subtitle = "Ригла",
            createdAt = "2026-07-03T14:15:00",
            trailTag = "health",
            trailText = "-1 120 ₽",
            iconTag = "health",
        ),
        Expenses(
            id = "6",
            title = "Одежда",
            subtitle = "Zara",
            createdAt = "2026-07-01T17:45:00",
            trailTag = "shopping",
            trailText = "-4 300 ₽",
            iconTag = "shopping",
        ),
    )
}
