package com.example.chiltest.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.chiltest.data.api.GiphyApi
import com.example.chiltest.data.api.dto.toDomain
import com.example.chiltest.data.paging.GifPagingSource
import com.example.chiltest.domain.model.Gif
import com.example.chiltest.domain.repository.GifRepository
import com.example.chiltest.util.Constants
import kotlinx.coroutines.flow.Flow

class GifRepositoryImpl(
    private val api: GiphyApi,
    private val apiKey: String,
) : GifRepository {

    override fun searchGifs(query: String): Flow<PagingData<Gif>> {
        return Pager(
            config = PagingConfig(
                pageSize = Constants.PAGE_SIZE,
                enablePlaceholders = false,
                prefetchDistance = Constants.PAGE_SIZE / 2,
            ),
            pagingSourceFactory = { GifPagingSource(api, apiKey, query) },
        ).flow
    }

    override suspend fun getGifById(id: String): Gif {
        return api.getGifById(gifId = id, apiKey = apiKey).data.toDomain()
    }
}
