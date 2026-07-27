package ru.labinmaxim.financeapp.core.data.local.entity

/** Local sync status of a row that can be mutated offline. */
enum class SyncState {
    /** In sync with the server. */
    SYNCED,

    /** Created or updated locally, not yet pushed. */
    PENDING,

    /** Marked for deletion locally, not yet pushed. Hidden from reads. */
    DELETED,
}

/** Which table a queued [PendingOperationEntity] targets. */
enum class EntityType {
    ACCOUNT,
    TRANSACTION,
}

/** Kind of mutation queued for the server. */
enum class OpType {
    CREATE,
    UPDATE,
    DELETE,
}
