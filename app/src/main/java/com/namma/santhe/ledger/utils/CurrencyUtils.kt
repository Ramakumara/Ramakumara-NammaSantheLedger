package com.namma.santhe.ledger.utils

import java.util.Locale

object CurrencyUtils {

    fun formatAmount(amount: Double): String {
        return if (amount == amount.toLong().toDouble()) {
            "₹${String.format(Locale.getDefault(), "%,d", amount.toLong())}"
        } else {
            "₹${String.format(Locale.getDefault(), "%,.2f", amount)}"
        }
    }

    fun formatAmountWithSign(amount: Double, isCredit: Boolean): String {
        val sign = if (isCredit) "-" else "+"
        return "$sign${formatAmount(amount)}"
    }
}
