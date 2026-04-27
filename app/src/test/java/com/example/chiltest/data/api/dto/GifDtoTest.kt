package com.example.chiltest.data.api.dto

import org.junit.Assert.assertEquals
import org.junit.Test

class GifDtoTest {

    private fun makeDto(
        id: String = "abc",
        title: String = "Test GIF",
        fixedHeightUrl: String? = "https://media.giphy.com/fixed.gif",
        fixedHeightStillUrl: String? = "https://media.giphy.com/fixed_still.jpg",
        originalUrl: String? = "https://media.giphy.com/orig.gif",
        width: String? = "200",
        height: String? = "150",
    ) = GifDto(
        id = id,
        title = title,
        url = "https://giphy.com/gifs/$id",
        username = "tester",
        rating = "g",
        images = ImagesDto(
            fixedHeight = fixedHeightUrl?.let { ImageDto(it, width, height, null) },
            fixedHeightStill = fixedHeightStillUrl?.let { ImageDto(it, width, height, null) },
            original = originalUrl?.let { ImageDto(it, "480", "480", null) },
            downsizedMedium = null,
        )
    )

    @Test
    fun `toDomain maps id and title correctly`() {
        val domain = makeDto(id = "xyz", title = "Cool GIF").toDomain()
        assertEquals("xyz", domain.id)
        assertEquals("Cool GIF", domain.title)
    }

    @Test
    fun `toDomain uses fixedHeightStill as thumbnailUrl`() {
        val domain = makeDto(fixedHeightStillUrl = "https://still.jpg").toDomain()
        assertEquals("https://still.jpg", domain.thumbnailUrl)
    }

    @Test
    fun `toDomain uses fixedHeight url as previewUrl`() {
        val domain = makeDto(fixedHeightUrl = "https://preview.gif").toDomain()
        assertEquals("https://preview.gif", domain.previewUrl)
    }

    @Test
    fun `toDomain uses original url as originalUrl`() {
        val domain = makeDto(originalUrl = "https://original.gif").toDomain()
        assertEquals("https://original.gif", domain.originalUrl)
    }

    @Test
    fun `toDomain falls back to animated when fixedHeightStill is null`() {
        val dto = makeDto(fixedHeightStillUrl = null, fixedHeightUrl = "https://animated.gif")
        assertEquals("https://animated.gif", dto.toDomain().thumbnailUrl)
    }

    @Test
    fun `toDomain falls back to original when fixedHeight is null`() {
        val dto = makeDto(fixedHeightUrl = null, originalUrl = "https://original.gif")
        assertEquals("https://original.gif", dto.toDomain().previewUrl)
    }

    @Test
    fun `toDomain replaces blank title with Untitled`() {
        val domain = makeDto(title = "  ").toDomain()
        assertEquals("Untitled", domain.title)
    }

    @Test
    fun `toDomain parses width and height from fixedHeight`() {
        val domain = makeDto(width = "300", height = "200").toDomain()
        assertEquals(300, domain.previewWidth)
        assertEquals(200, domain.previewHeight)
    }

    @Test
    fun `toDomain handles null width height gracefully`() {
        val domain = makeDto(width = null, height = null).toDomain()
        assertEquals(0, domain.previewWidth)
        assertEquals(0, domain.previewHeight)
    }
}
