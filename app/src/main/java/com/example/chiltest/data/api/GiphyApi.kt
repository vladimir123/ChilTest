package com.example.chiltest.data.api

import com.example.chiltest.data.api.dto.SearchResponseDto
import com.example.chiltest.data.api.dto.SingleGifResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GiphyApi {

    @GET("gifs/search")
    suspend fun searchGifs(
        @Query("api_key") apiKey: String,
        @Query("q") query: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
        @Query("rating") rating: String = "g",
        @Query("lang") lang: String = "en",
    ): SearchResponseDto

    @GET("gifs/trending")
    suspend fun getTrendingGifs(
        @Query("api_key") apiKey: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
        @Query("rating") rating: String = "g",
    ): SearchResponseDto

    @GET("gifs/{gifId}")
    suspend fun getGifById(
        @Path("gifId") gifId: String,
        @Query("api_key") apiKey: String,
    ): SingleGifResponseDto
}
