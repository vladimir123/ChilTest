package com.example.chiltest.domain.usecase

import com.example.chiltest.domain.model.Gif
import com.example.chiltest.domain.repository.GifRepository

class GetGifByIdUseCase(private val repository: GifRepository) {
    suspend operator fun invoke(id: String): Gif = repository.getGifById(id)
}
