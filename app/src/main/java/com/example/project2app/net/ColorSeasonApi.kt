package com.example.project2app.net

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface ColorSeasonApi {

    @Headers("Content-Type: application/json")
    @POST("api/seasonal-color-hex")
    fun analyzeHex(
        @Query("hex") hex: String,
        @Body body: HexRequest
    ): Call<HexResponse>
}