package com.example.paisatracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaymentNotificationParserTest {
    @Test
    fun parsesEsweaPaymentAndPaisa() {
        val payment = PaymentNotificationParser.parse(
            "com.f1soft.esewa",
            "Payment Successful",
            "You have paid Rs. 1,250.50 to ABC Store."
        )

        assertEquals(125050L, payment?.amountPaisa)
    }

    @Test
    fun parsesNprAndNepaliRupeeAmounts() {
        assertEquals(50000L, PaymentNotificationParser.parse(
            "com.khalti", "Payment Successful", "NPR 500 paid."
        )?.amountPaisa)
        assertEquals(20000L, PaymentNotificationParser.parse(
            "com.khalti", "Payment Successful", "रु 200 paid."
        )?.amountPaisa)
    }

    @Test
    fun ignoresEsweaFailureAndReceivedMoney() {
        assertNull(PaymentNotificationParser.parse(
            "com.f1soft.esewa",
            "Payment Failed",
            "Your payment of Rs. 250.00 to ABC Store failed."
        ))
        assertNull(PaymentNotificationParser.parse(
            "com.f1soft.esewa",
            "Money Received",
            "You have received Rs. 500.00 from Ram."
        ))
    }

    @Test
    fun ignoresKhaltiIgnoredMessages() {
        listOf(
            "Wallet Loaded" to "Rs. 1,000 has been loaded to your wallet.",
            "Cashback Offer" to "Pay your bill and get Rs. 50 cashback",
            "OTP" to "Your OTP is 123456"
        ).forEach { (title, text) ->
            assertNull(PaymentNotificationParser.parse("com.khalti", title, text))
        }
    }

    @Test
    fun ignoresUnrelatedAppsAndNoAmount() {
        assertNull(PaymentNotificationParser.parse(
            "com.example.other",
            "Payment Successful",
            "Rs. 250 paid."
        ))
        assertNull(PaymentNotificationParser.parse(
            "com.khalti",
            "Payment Successful",
            "Payment completed."
        ))
    }
}
