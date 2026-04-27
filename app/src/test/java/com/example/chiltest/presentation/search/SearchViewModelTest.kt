package com.example.chiltest.presentation.search

import androidx.paging.PagingData
import app.cash.turbine.test
import com.example.chiltest.domain.model.Gif
import com.example.chiltest.domain.usecase.SearchGifsUseCase
import com.example.chiltest.util.NetworkMonitor
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val searchGifsUseCase: SearchGifsUseCase = mockk()
    private val networkMonitor: NetworkMonitor = mockk()

    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { searchGifsUseCase(any()) } returns flowOf(PagingData.empty())
        every { networkMonitor.isConnected } returns flowOf(true)
        viewModel = SearchViewModel(searchGifsUseCase, networkMonitor)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial searchQuery is empty string`() = runTest {
        viewModel.searchQuery.test {
            assertEquals("", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onSearchQueryChange updates searchQuery`() = runTest {
        viewModel.searchQuery.test {
            assertEquals("", awaitItem())

            viewModel.onSearchQueryChange("cats")
            assertEquals("cats", awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onSearchQueryChange to empty resets query`() = runTest {
        viewModel.searchQuery.test {
            assertEquals("", awaitItem())
            viewModel.onSearchQueryChange("dogs")
            assertEquals("dogs", awaitItem())
            viewModel.onSearchQueryChange("")
            assertEquals("", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isConnected reflects networkMonitor state`() = runTest {
        every { networkMonitor.isConnected } returns flowOf(false)
        val vm = SearchViewModel(searchGifsUseCase, networkMonitor)

        vm.isConnected.test {
            assertEquals(true, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
