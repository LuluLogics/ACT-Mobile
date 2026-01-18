package com.example.act_mobile.utils

fun getCurrencyDisplayName(ticker: String?): String {
    return when (ticker) {
        "AAPL" -> "South African Rand"
        "AMZN" -> "Mozambique Metical"
        else -> ticker ?: "Unknown Currency"
    }
}
