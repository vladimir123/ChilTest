package com.example.chiltest.presentation.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.chiltest.domain.model.Gif
import com.example.chiltest.domain.usecase.GetGifByIdUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getGifByIdUseCase: GetGifByIdUseCase = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun makeGif(id: String = "abc123") = Gif(
        id = id,
        title = "Cool Cat",
        url = "https://giphy.com/gifs/$id",
        thumbnailUrl = "https://media.giphy.com/still.jpg",
        previewUrl = "https://media.giphy.com/preview.gif",
        originalUrl = "https://media.giphy.com/orig.gif",
        previewWidth = 200,
        previewHeight = 200,
        rating = "g",
        username = "tester",
    )

    private fun buildViewModel(gifId: String = "abc123"): DetailViewModel {
        val savedStateHandle = SavedStateHandle(mapOf("gifId" to gifId))
        return DetailViewModel(savedStateHandle, getGifByIdUseCase)
    }

    @Test
    fun `initial state is Loading`() = runTest {
        coEvery { getGifByIdUseCase(any()) } returns makeGif()

        val viewModel = buildViewModel()

        viewModel.uiState.test {
            assertTrue(awaitItem() is DetailUiState.Loading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits Success with gif when use case succeeds`() = runTest {
        val gif = makeGif("abc123")
        coEvery { getGifByIdUseCase("abc123") } returns gif

        val viewModel = buildViewModel("abc123")

        viewModel.uiState.test {
            assertTrue(awaitItem() is DetailUiState.Loading)
            testDispatcher.scheduler.advanceUntilIdle()
            val success = awaitItem() as DetailUiState.Success
            assertEquals(gif, success.gif)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits Error when use case throws`() = runTest {
        coEvery { getGifByIdUseCase(any()) } throws IOException("Network failure")

        val viewModel = buildViewModel()

        viewModel.uiState.test {
            assertTrue(awaitItem() is DetailUiState.Loading)
            testDispatcher.scheduler.advanceUntilIdle()
            val error = awaitItem() as DetailUiState.Error
            assertEquals("Network failure", error.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `retry reloads gif after error`() = runTest {
        val gif = makeGif()
        coEvery { getGifByIdUseCase(any()) }
            .throws(IOException("fail"))
            .andThen(gif)

        val viewModel = buildViewModel()

        viewModel.uiState.test {
            assertTrue(awaitItem() is DetailUiState.Loading)  // initial load starts
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue(awaitItem() is DetailUiState.Error)    // first attempt fails

            viewModel.retry()
            assertTrue(awaitItem() is DetailUiState.Loading)  // retry starts
            testDispatcher.scheduler.advanceUntilIdle()
            val success = awaitItem() as DetailUiState.Success // retry succeeds
            assertEquals(gif, success.gif)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `gifId is read from SavedStateHandle`() = runTest {
        val gif = makeGif("specific_id")
        coEvery { getGifByIdUseCase("specific_id") } returns gif

        val viewModel = buildViewModel("specific_id")

        viewModel.uiState.test {
            awaitItem() // Loading
            testDispatcher.scheduler.advanceUntilIdle()
            val success = awaitItem() as DetailUiState.Success
            assertEquals("specific_id", success.gif.id)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
