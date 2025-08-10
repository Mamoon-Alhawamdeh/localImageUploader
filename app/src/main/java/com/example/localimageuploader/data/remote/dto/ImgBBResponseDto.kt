package com.example.localimageuploader.data.remote.dto

/**
 * ImgBB API response DTOs (Data Transfer Objects)
 * These models represent the raw API response structure
 */
data class ImgBBResponseDto(
    val data: ImgBBDataDto?,
    val success: Boolean,
    val status: Int
)

data class ImgBBDataDto(
    val id: String,
    val title: String,
    val url_viewer: String,
    val url: String,
    val display_url: String,
    val width: String,
    val height: String,
    val size: String,
    val time: String,
    val expiration: String,
    val image: ImgBBImageDto,
    val thumb: ImgBBThumbDto,
    val medium: ImgBBMediumDto,
    val delete_url: String
)

data class ImgBBImageDto(
    val filename: String,
    val name: String,
    val mime: String,
    val extension: String,
    val url: String
)

data class ImgBBThumbDto(
    val filename: String,
    val name: String,
    val mime: String,
    val extension: String,
    val url: String
)

data class ImgBBMediumDto(
    val filename: String,
    val name: String,
    val mime: String,
    val extension: String,
    val url: String
)