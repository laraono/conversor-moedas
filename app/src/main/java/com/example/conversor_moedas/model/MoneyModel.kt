package com.example.conversor_moedas.model

import java.math.BigDecimal

data class MoneyModel(
    var code : String,
    var balance : BigDecimal
)