package com.example.chiltest.domain.usecase

import androidx.paging.PagingData
import com.example.chiltest.domain.model.Gif
import com.example.chiltest.domain.repository.GifRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertNotNull
import org.junit.Test

class SearchGifsUseCaseTest {

    private val repository: GifRepository = mockk()
    private val useCase = SearchGifsUseCase(repository)

    @Test
    fun `invoke delegates to repository with given query`() {
        val query = "cats"
        every { repository.searchGifs(query) } returns flowOf(PagingData.empty())

        val result = useCase(query)

        assertNotNull(result)
        verify(exactly = 1) { repository.searchGifs(query) }
    }

    @Test
    fun `invoke with empty query passes empty string to repository`() {
        every { repository.searchGifs("") } returns flowOf(PagingData.empty())

        useCase("")

        verify(exactly = 1) { repository.searchGifs("") }
    }
}
