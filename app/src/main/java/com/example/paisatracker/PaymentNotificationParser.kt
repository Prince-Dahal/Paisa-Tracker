package com.example.paisatracker

data class ParsedPayment(val amountPaisa: Long)

object PaymentNotificationParser {
    private val ignoredTerms = listOf(
        "otp", "verification code", "failed", "failure", "declined", "cancelled", "canceled",
        "money received", "received", "wallet loaded", "wallet load", "loaded to",
        "payment request", "request money", "due reminder", "due soon", "bill due",
        "cashback", "offer", "promotion", "promo"
    )
    private val amountRegex =
        Regex("""(?i)(?:Rs\.?|NPR|रु)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""")
    private val positivePatterns = listOf(
        Regex("""(?i)payment\s+successful"""),
        Regex("""(?i)\bpaid\b""")
    )

    fun parse(packageName: String, title: String, text: String): ParsedPayment? {
        val combined = "$title\n$text"
        val normalized = combined.lowercase()
        if (packageName !in setOf("com.f1soft.esewa", "com.khalti", "com.android.shell")) return null
        if (ignoredTerms.any { normalized.contains(it) }) return null
        if (positivePatterns.none { it.containsMatchIn(combined) }) return null

        val amountMatch = amountRegex.find(combined) ?: return null
        val amountPaisa = rupeesToPaisa(amountMatch.groupValues[1]) ?: return null
        return ParsedPayment(amountPaisa)
    }

    fun rupeesToPaisa(rawAmount: String): Long? {
        val normalized = rawAmount.replace(",", "").trim()
        val dot = normalized.indexOf('.')
        val whole = if (dot >= 0) normalized.substring(0, dot) else normalized
        val fraction = if (dot >= 0) normalized.substring(dot + 1) else ""
        val wholePaisa = whole.toLongOrNull()?.times(100) ?: return null
        val fractionPaisa = when (fraction.length) {
            0 -> 0
            1 -> fraction.toIntOrNull()?.times(10) ?: return null
            2 -> fraction.toIntOrNull() ?: return null
            else -> return null
        }
        return wholePaisa + fractionPaisa
    }
}
