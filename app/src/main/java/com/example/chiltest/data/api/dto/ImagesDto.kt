package com.example.chiltest.data.api.dto

import com.google.gson.annotations.SerializedName

data class ImagesDto(
    @SerializedName("fixed_height") val fixedHeight: ImageDto?,
    @SerializedName("fixed_height_still") val fixedHeightStill: ImageDto?,
    @SerializedName("original") val original: ImageDto?,
    @SerializedName("downsized_medium") val downsizedMedium: ImageDto?,
)

data class ImageDto(
    @SerializedName("url") val url: String?,
    @SerializedName("width") val width: String?,
    @SerializedName("height") val height: String?,
    @SerializedName("mp4") val mp4: String?,
)
