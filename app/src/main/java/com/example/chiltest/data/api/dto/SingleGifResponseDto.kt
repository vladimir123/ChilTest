package com.example.chiltest.data.api.dto

import com.google.gson.annotations.SerializedName

data class SingleGifResponseDto(
    @SerializedName("data") val data: GifDto,
)
