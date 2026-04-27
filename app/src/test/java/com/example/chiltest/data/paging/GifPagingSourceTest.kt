package com.example.chiltest.data.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.testing.TestPager
import com.example.chiltest.data.api.GiphyApi
import com.example.chiltest.data.api.dto.GifDto
import com.example.chiltest.data.api.dto.ImageDto
import com.example.chiltest.data.api.dto.ImagesDto
import com.example.chiltest.data.api.dto.PaginationDto
import com.example.chiltest.data.api.dto.SearchResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class GifPagingSourceTest {

    private val api: GiphyApi = mockk()
    private val apiKey = "test_key"

    private fun makeGifDto(id: String) = GifDto(
        id = id,
        title = "GIF $id",
        url = "https://giphy.com/gifs/$id",
        username = "user",
        rating = "g",
        images = ImagesDto(
            fixedHeight = ImageDto("https://media.giphy.com/$id.gif", "200", "200", null),
            fixedHeightStill = ImageDto("https://media.giphy.com/${id}_still.jpg", "200", "200", null),
            original = ImageDto("https://media.giphy.com/${id}_orig.gif", "480", "480", null),
            downsizedMedium = null,
        )
    )

    private fun makeResponse(count: Int, offset: Int = 0): SearchResponseDto {
        val items = (0 until count).map { makeGifDto("id_${offset + it}") }
        return SearchResponseDto(
            data = items,
            pagination = PaginationDto(totalCount = 100, count = count, offset = offset),
        )
    }

    @Test
    fun `load returns page with data on success`() = runTest {
        coEvery { api.searchGifs(apiKey, "cats", any(), 0, any(), any()) } returns makeResponse(20)

        val pagingSource = GifPagingSource(api, apiKey, "cats")
        // initialLoadSize must match pageSize so refresh uses loadSize=20 → nextKey=20
        val pager = TestPager(PagingConfig(pageSize = 20, initialLoadSize = 20), pagingSource)

        val result = pager.refresh() as PagingSource.LoadResult.Page

        assertEquals(20, result.data.size)
        assertNull(result.prevKey)
        assertEquals(20, result.nextKey)
    }

    @Test
    fun `load returns empty page sets nextKey to null`() = runTest {
        coEvery { api.searchGifs(apiKey, "cats", any(), 0, any(), any()) } returns makeResponse(0)

        val pagingSource = GifPagingSource(api, apiKey, "cats")
        val pager = TestPager(PagingConfig(pageSize = 20), pagingSource)

        val result = pager.refresh() as PagingSource.LoadResult.Page

        assertTrue(result.data.isEmpty())
        assertNull(result.nextKey)
    }

    @Test
    fun `load returns error on api exception`() = runTest {
        coEvery { api.searchGifs(any(), any(), any(), any(), any(), any()) } throws IOException("Network error")

        val pagingSource = GifPagingSource(api, apiKey, "cats")
        val pager = TestPager(PagingConfig(pageSize = 20), pagingSource)

        val result = pager.refresh()

        assertTrue(result is PagingSource.LoadResult.Error)
        assertTrue((result as PagingSource.LoadResult.Error).throwable is IOException)
    }

    @Test
    fun `load uses trending endpoint when query is blank`() = runTest {
        coEvery { api.getTrendingGifs(apiKey, any(), 0, any()) } returns makeResponse(20)

        val pagingSource = GifPagingSource(api, apiKey, "")
        val pager = TestPager(PagingConfig(pageSize = 20), pagingSource)

        val result = pager.refresh() as PagingSource.LoadResult.Page

        assertEquals(20, result.data.size)
    }
}
