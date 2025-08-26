package com.example.notes.domain.model

enum class SortType {
    TITLE,
    DATE_CREATED,
    DATE_UPDATED
}

enum class SortOrder {
    ASCENDING,
    DESCENDING
}

data class SortSpec(
    val type: SortType = SortType.DATE_UPDATED,
    val order: SortOrder = SortOrder.DESCENDING
)
