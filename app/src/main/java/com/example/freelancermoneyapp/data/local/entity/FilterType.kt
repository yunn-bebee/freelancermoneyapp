package com.example.freelancermoneyapp.data.local.entity

/**
 * Filter options for the transaction list.
 * Kept in the entity package because it describes a *data* view, not a UI concern.
 */
enum class FilterType {
    ALL,
    INCOME,
    EXPENSE
}