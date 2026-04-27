package com.example.chiltest.domain.usecase

import androidx.paging.PagingData
import com.example.chiltest.domain.model.Gif
import com.example.chiltest.domain.repository.GifRepository
import kotlinx.coroutines.flow.Flow

class SearchGifsUseCase(private val repository: GifRepository) {
    operator fun invoke(query: String): Flow<PagingData<Gif>> = repository.searchGifs(query)
}
