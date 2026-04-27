package com.example.chiltest.data.api.dto

import com.example.chiltest.domain.model.Gif
import com.google.gson.annotations.SerializedName

data class GifDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("url") val url: String,
    @SerializedName("username") val username: String,
    @SerializedName("rating") val rating: String,
    @SerializedName("images") val images: ImagesDto,
)

fun GifDto.toDomain(): Gif {
    val animated = images.fixedHeight ?: images.downsizedMedium ?: images.original
    val still = images.fixedHeightStill ?: animated
    return Gif(
        id = id,
        title = title.ifBlank { "Untitled" },
        url = url,
        thumbnailUrl = still?.url.orEmpty(),
        previewUrl = animated?.url.orEmpty(),
        originalUrl = images.original?.url.orEmpty(),
        previewWidth = animated?.width?.toIntOrNull() ?: 0,
        previewHeight = animated?.height?.toIntOrNull() ?: 0,
        rating = rating,
        username = username,
    )
}
