package com.akshita.taxmate.models

/**
 * Data model representing a single bill / expense record.
 */
data class Bill(
    val id: Long = 0L,
    val amount: Double = 0.0,
    val category: String = "",
    val dateMillis: Long = 0L,
    val notes: String = ""
)
