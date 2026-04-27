package com.example.chiltest.domain.repository

import androidx.paging.PagingData
import com.example.chiltest.domain.model.Gif
import kotlinx.coroutines.flow.Flow

interface GifRepository {
    fun searchGifs(query: String): Flow<PagingData<Gif>>
    suspend fun getGifById(id: String): Gif
}
