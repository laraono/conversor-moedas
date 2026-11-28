package com.example.conversor_moedas.model

import java.math.BigDecimal

data class MoneyModel(
    var code : String,
    var balance : BigDecimal
){
    val formattedName: String
        get() = when (code) {
            "BRL" -> "Real"
            "USD" -> "Dólar"
            "EUR" -> "Euro"
            "BTC" -> "Bitcoin"
            "ETH" -> "Ethereum"
            else -> code
        }

    val formattedBalance: String
        get() = when (code) {
            "BRL" -> "R$ $balance"
            "USD" -> "$ $balance"
            "EUR" -> "€ $balance"
            else -> "$balance"
        }
}