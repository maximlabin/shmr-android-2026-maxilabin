package ru.labinmaxim.financeapp.feature.expenses.domain.model

data class Expenses(
    val id: String,
    val title: String,
    val subtitle: String,
    val createdAt: String,
    val trailTag: String,
    val trailText: String,
    val iconTag: String,
)

data class ExpensesDetailed(
    val id: String,
    val createdAt: String,
    val description: String,
    val sum: String,
    val dateText: String,
    val checkId: String,
    val expensesType: ExpensesType,
)

enum class ExpensesType {
    FOOD,
    TRANSPORT,
    HOUSING,
    ENTERTAINMENT,
    HEALTH,
    SHOPPING,
    OTHER,
}
