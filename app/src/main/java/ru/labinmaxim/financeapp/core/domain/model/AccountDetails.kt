package ru.labinmaxim.financeapp.core.domain.model

/**
 * Full, editable state of a single account, resolved from Room. Used by the
 * account add/edit screen (Wave 2).
 */
data class AccountDetails(
    val localId: Long,
    val serverId: Int?,
    val name: String,
    val emoji: String,
    val balance: String,
    val currency: String,
)
