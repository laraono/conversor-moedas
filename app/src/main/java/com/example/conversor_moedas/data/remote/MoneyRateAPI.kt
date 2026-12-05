package com.example.conversor_moedas.data.remote

import com.example.conversor_moedas.model.MoneyConvertionModel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
interface MoneyRateAPI {

    @GET("last/{moedas}")
    suspend fun getRate(
        @Path("moedas") search: String
    ): Response<Map<String, MoneyConvertionModel>>

}
