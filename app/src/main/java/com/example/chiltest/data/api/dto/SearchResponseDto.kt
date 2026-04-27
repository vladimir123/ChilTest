package com.example.chiltest.data.api.dto

import com.google.gson.annotations.SerializedName

data class SearchResponseDto(
    @SerializedName("data") val data: List<GifDto>,
    @SerializedName("pagination") val pagination: PaginationDto,
)

data class PaginationDto(
    @SerializedName("total_count") val totalCount: Int,
    @SerializedName("count") val count: Int,
    @SerializedName("offset") val offset: Int,
)
