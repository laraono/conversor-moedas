package com.example.conversor_moedas

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

class MoneyRateAPI {

    @GET("json/last/:moedas")
    suspend fun getRate(
        @Query("moedas") search: String
    ): Response<MoneyConvertionModel>
}