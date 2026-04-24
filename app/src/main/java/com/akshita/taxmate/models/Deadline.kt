package com.akshita.taxmate.models

/**
 * Data model representing a compliance deadline (ITR / GST / TDS etc).
 */
data class Deadline(
    val id: Long = 0L,
    val name: String = "",
    val description: String = "",
    val dateMillis: Long = 0L,
    val filed: Boolean = false
)
