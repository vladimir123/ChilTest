package com.example.chiltest.domain.model

data class Gif(
    val id: String,
    val title: String,
    val url: String,
    val thumbnailUrl: String,  // static JPEG, for grid
    val previewUrl: String,    // animated GIF (fixed_height), for detail
    val originalUrl: String,
    val previewWidth: Int,
    val previewHeight: Int,
    val rating: String,
    val username: String,
)
