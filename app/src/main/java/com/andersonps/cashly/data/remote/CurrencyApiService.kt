package com.andersonps.cashly.data.remote

import com.andersonps.cashly.data.remote.dto.AwesomeCurrencyDto
import com.andersonps.cashly.data.remote.dto.FrankfurterResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CurrencyApiService {
    @GET("last/{pairs}")
    suspend fun getAwesomeRates(
        @Path("pairs") pairs: String
    ): Map<String, AwesomeCurrencyDto>

    @GET("latest")
    suspend fun getFrankfurterRates(
        @Query("from") from: String,
        @Query("to") to: String
    ): FrankfurterResponseDto
}
