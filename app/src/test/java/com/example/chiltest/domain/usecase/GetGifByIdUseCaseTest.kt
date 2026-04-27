package com.example.chiltest.domain.usecase

import com.example.chiltest.domain.model.Gif
import com.example.chiltest.domain.repository.GifRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetGifByIdUseCaseTest {

    private val repository: GifRepository = mockk()
    private val useCase = GetGifByIdUseCase(repository)

    private fun makeGif(id: String) = Gif(
        id = id,
        title = "Test GIF",
        url = "https://giphy.com/gifs/$id",
        thumbnailUrl = "https://media.giphy.com/still.jpg",
        previewUrl = "https://media.giphy.com/preview.gif",
        originalUrl = "https://media.giphy.com/orig.gif",
        previewWidth = 200,
        previewHeight = 200,
        rating = "g",
        username = "tester",
    )

    @Test
    fun `invoke returns gif from repository`() = runTest {
        val gif = makeGif("abc123")
        coEvery { repository.getGifById("abc123") } returns gif

        val result = useCase("abc123")

        assertEquals(gif, result)
    }

    @Test
    fun `invoke delegates to repository with correct id`() = runTest {
        val gif = makeGif("xyz")
        coEvery { repository.getGifById("xyz") } returns gif

        useCase("xyz")

        coVerify(exactly = 1) { repository.getGifById("xyz") }
    }

    @Test
    fun `invoke propagates exception from repository`() = runTest {
        coEvery { repository.getGifById(any()) } throws RuntimeException("Network error")

        val exception = runCatching { useCase("abc") }.exceptionOrNull()

        assert(exception is RuntimeException)
        assertEquals("Network error", exception?.message)
    }
}
