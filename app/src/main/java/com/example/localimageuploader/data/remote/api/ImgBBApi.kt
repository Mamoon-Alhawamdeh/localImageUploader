package com.example.localimageuploader.data.remote.api

import com.example.localimageuploader.data.remote.dto.ImgBBResponseDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

/**
 * ImgBB API interface for image uploads
 *
 * Based on: https://api.imgbb.com/
 * Features:
 * - Free image hosting (up to 32MB)
 * - Multiple image formats support
 * - Direct download URLs
 * - Optional expiration time
 * - Automatic name detection
 */
interface ImgBBApi {

    /**
     * Upload image to ImgBB
     *
     * @param apiKey The API key (required)
     * @param image The image file (binary file, base64 data, or URL)
     * @param name Optional name for the file (auto-detected if not provided)
     * @param expiration Optional expiration time in seconds (60-15552000)
     * @return Response containing upload result
     */
    @Multipart
    @POST("1/upload")
    suspend fun uploadImage(
        @Query("key") apiKey: String,
        @Part image: MultipartBody.Part,
        @Query("name") name: String? = null,
        @Query("expiration") expiration: Int? = null
    ): Response<ImgBBResponseDto>
}