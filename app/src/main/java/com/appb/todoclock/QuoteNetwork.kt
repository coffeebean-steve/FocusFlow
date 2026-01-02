package com.appb.todoclock

// 使用 Retrofit 获取免费的 API（例如一言 Hitokoto）
interface QuoteApi {
    @GET("/")
    suspend fun getDailyQuote(@Query("c") category: String = "i"): QuoteResponse
}

data class QuoteResponse(val hitokoto: String, val from: String)