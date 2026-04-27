package com.example.chiltest.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.chiltest.data.api.GiphyApi
import com.example.chiltest.data.api.dto.toDomain
import com.example.chiltest.domain.model.Gif
import com.example.chiltest.util.Constants

class GifPagingSource(
    private val api: GiphyApi,
    private val apiKey: String,
    private val query: String,
) : PagingSource<Int, Gif>() {

    override fun getRefreshKey(state: PagingState<Int, Gif>): Int? {
        return state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.prevKey?.plus(Constants.PAGE_SIZE) ?: page?.nextKey?.minus(Constants.PAGE_SIZE)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Gif> {
        return try {
            val offset = params.key ?: 0
            val response = if (query.isBlank()) {
                api.getTrendingGifs(
                    apiKey = apiKey,
                    limit = params.loadSize,
                    offset = offset,
                )
            } else {
                api.searchGifs(
                    apiKey = apiKey,
                    query = query,
                    limit = params.loadSize,
                    offset = offset,
                )
            }
            val gifs = response.data.map { it.toDomain() }
            LoadResult.Page(
                data = gifs,
                prevKey = if (offset == 0) null else offset - params.loadSize,
                nextKey = if (gifs.isEmpty()) null else offset + params.loadSize,
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
