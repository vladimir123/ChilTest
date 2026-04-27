package com.example.chiltest.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chiltest.domain.model.Gif
import com.example.chiltest.domain.usecase.GetGifByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val gif: Gif) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val getGifByIdUseCase: GetGifByIdUseCase,
) : ViewModel() {

    private val gifId: String = checkNotNull(savedStateHandle["gifId"]) {
        "gifId navigation argument is required"
    }

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadGif()
    }

    fun retry() {
        loadGif()
    }

    private fun loadGif() {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            try {
                val gif = getGifByIdUseCase(gifId)
                _uiState.value = DetailUiState.Success(gif)
            } catch (e: Exception) {
                _uiState.value = DetailUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
