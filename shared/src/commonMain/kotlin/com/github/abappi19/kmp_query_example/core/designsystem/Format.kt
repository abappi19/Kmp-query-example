package com.github.abappi19.kmp_query_example.core.designsystem

import kotlin.math.roundToLong

// Common code has no String.format, so we do the two decimals by hand.
fun formatPrice(value: Double): String {
    val cents = (value * 100).roundToLong()
    return "$${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}

fun formatRating(value: Double): String = ((value * 10).roundToLong() / 10.0).toString()
