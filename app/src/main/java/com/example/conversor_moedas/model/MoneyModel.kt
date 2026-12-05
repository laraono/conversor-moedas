package com.example.conversor_moedas.model

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

data class MoneyModel(
    var code: String,
    var balance: BigDecimal
) {
    val formattedName: String
        get() = when (code) {
            "BRL" -> "Real brasileiro (BRL)"
            "USD" -> "Dólar americano (USD)"
            "EUR" -> "Euro (EUR)"
            "BTC" -> "Bitcoin (BTC)"
            "ETH" -> "Ethereum (ETH)"
            else -> code
        }

    val formattedBalance: String
        get() = when (code) {
            "BRL" -> NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
                .format(balance)
            "USD" -> NumberFormat.getCurrencyInstance(Locale.US).format(balance)
            "EUR" -> NumberFormat.getCurrencyInstance(Locale.GERMANY).format(balance)
            "BTC", "ETH" -> {
                val decimalPlaces = if (code == "BTC") 8 else 18
                NumberFormat.getNumberInstance(Locale.US).apply {
                    minimumFractionDigits = decimalPlaces
                    maximumFractionDigits = decimalPlaces
                }.format(balance) + " $code"
            }
            else -> "${balance.toPlainString()} $code"
        }
}
