package com.appb.todoclock.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// 1. 数据模型 (对应 JSON 结构)
data class QuoteResponse(
    val id: Int,
    val hitokoto: String, // 金句内容
    val from: String?     // 出处
)

// 2. API 接口
interface QuoteApi {
    // 免费 API: https://v1.hitokoto.cn/?c=i (c=i 代表励志类)
    @GET("/")
    suspend fun getDailyQuote(@Query("c") category: String = "i"): QuoteResponse
}

// 3. 单例网络客户端
object RetrofitClient {
    private const val BASE_URL = "https://v1.hitokoto.cn/"

    val api: QuoteApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuoteApi::class.java)
    }
}