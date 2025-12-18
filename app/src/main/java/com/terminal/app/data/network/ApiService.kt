package com.terminal.app.data.network

import com.terminal.app.data.model.Result
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {

    @GET("aggs/ticker/AAPL/range/{timeframe}/2023-12-11/2024-12-11?adjusted=true&sort=asc&limit=50000&apiKey=YAOjp73qW5H1XSfL9zzK7w44S8EPT8Yi")
    suspend fun loadBars(
        @Path("timeframe") timeframe: String,
    ): Result


}