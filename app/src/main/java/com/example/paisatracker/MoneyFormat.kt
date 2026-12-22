package com.example.paisatracker

const val DEFAULT_MONTHLY_BUDGET_PAISA = 5_000_000L

fun Long.formatPaisa(): String {
    val rupees = this / 100
    val paisa = (this % 100).toInt()
    val rupeesText = rupees.toString().reversed().chunked(3).joinToString(",").reversed()
    return if (paisa == 0) rupeesText else "$rupeesText.${paisa.toString().padStart(2, '0')}"
}
