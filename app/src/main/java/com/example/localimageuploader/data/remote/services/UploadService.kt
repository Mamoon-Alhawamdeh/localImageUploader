package com.example.localimageuploader.data.remote.services

import com.example.localimageuploader.data.remote.api.ImgBBApi
import com.example.localimageuploader.data.remote.network.ProgressRequestBody
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service for handling file uploads to ImgBB
 *
 * Features:
 * - Single and multiple file uploads (up to 32MB)
 * - Progress tracking
 * - Error handling
 * - Large file support
 * - Background upload capability
 * - Optional expiration time
 * - Automatic name detection
 */
@Singleton
class UploadService @Inject constructor(
    private val imgBBApi: ImgBBApi
) {

    companion object {
        private const val MAX_RETRY_ATTEMPTS = 3
        private const val RETRY_DELAY_MS = 1000L

        // ImgBB API key - You need to get your own from https://api.imgbb.com/
        private const val IMGBB_API_KEY = "fdf373ab37f22d56c2ce2d790e6b2434"

        // Optional: Set expiration time in seconds (60-15552000), null for no expiration
        private val DEFAULT_EXPIRATION: Int? = null // No expiration
    }
    
    // Mutex to prevent race conditions in progress tracking
    private val progressMutex = Mutex()

    /**
     * Upload a single file to ImgBB
     *
     * @param file The file to upload
     * @param onProgress Progress callback (0-100)
     * @return Result containing the download URL or error
     */
    suspend fun uploadFile(
        file: File,
        onProgress: (Int) -> Unit = {}
    ): Result<String> {
        android.util.Log.d(
            "UploadService",
            "Starting uploadFile: ${file.name}, size: ${file.length()} bytes"
        )
        return try {
            // Validate file
            if (!file.exists()) {
                android.util.Log.e("UploadService", "File does not exist: ${file.path}")
                return Result.failure(IllegalArgumentException("File does not exist: ${file.path}"))
            }

            if (!file.canRead()) {
                android.util.Log.e("UploadService", "Cannot read file: ${file.path}")
                return Result.failure(IllegalArgumentException("Cannot read file: ${file.path}"))
            }

            if (file.length() == 0L) {
                android.util.Log.e("UploadService", "File is empty: ${file.path}")
                return Result.failure(IllegalArgumentException("File is empty: ${file.path}"))
            }

            android.util.Log.d("UploadService", "Creating multipart request for file: ${file.name}")
            android.util.Log.d(
                "UploadService",
                "File exists: ${file.exists()}, File size: ${file.length()} bytes, File canRead: ${file.canRead()}"
            )

            // Create multipart request for ImgBB with proper content type
            val contentType = when {
                file.name.endsWith(".jpg", true) || file.name.endsWith(
                    ".jpeg",
                    true
                ) -> "image/jpeg"

                file.name.endsWith(".png", true) -> "image/png"
                file.name.endsWith(".gif", true) -> "image/gif"
                file.name.endsWith(".bmp", true) -> "image/bmp"
                file.name.endsWith(".webp", true) -> "image/webp"
                else -> "image/*"
            }
            
            // Create base request body
            val baseRequestBody = file.asRequestBody(contentType.toMediaType())
            android.util.Log.d(
                "UploadService",
                "Base RequestBody created: contentType=${baseRequestBody.contentType()}, contentLength=${baseRequestBody.contentLength()}"
            )
            
            // Wrap with progress tracking for real-time upload progress
            val progressRequestBody = ProgressRequestBody(baseRequestBody) { progress ->
                // Use tryLock to prevent blocking during progress updates
                if (progressMutex.tryLock()) {
                    try {
                        android.util.Log.v("UploadService", "Real-time upload progress for ${file.name}: $progress%")
                        onProgress(progress)
                    } catch (e: Exception) {
                        android.util.Log.w("UploadService", "Error reporting progress: ${e.message}")
                    } finally {
                        progressMutex.unlock()
                    }
                }
            }

            // Create multipart body for ImgBB API with progress tracking
            val multipartBody = MultipartBody.Part.createFormData(
                "image",
                file.name,
                progressRequestBody
            )
            android.util.Log.d(
                "UploadService",
                "MultipartBody created: ${multipartBody.body.contentType()}, ${multipartBody.body.contentLength()} bytes"
            )

            android.util.Log.d("UploadService", "Starting upload with retry logic...")
            // Upload with retry logic
            var lastException: Exception? = null
            for (attempt in 1..MAX_RETRY_ATTEMPTS) {
                try {
                    android.util.Log.d(
                        "UploadService",
                        "Upload attempt $attempt for file: ${file.name}"
                    )
                    // Progress is now handled automatically by ProgressRequestBody

                    android.util.Log.d(
                        "UploadService",
                        "Making API call to ImgBB with API key: $IMGBB_API_KEY"
                    )
                    android.util.Log.d(
                        "UploadService",
                        "File details: name=${file.name}, size=${file.length()} bytes, contentType=$contentType"
                    )
                    android.util.Log.d(
                        "UploadService",
                        "Multipart body: ${multipartBody.body.contentType()}, ${multipartBody.body.contentLength()} bytes"
                    )

                    val response = imgBBApi.uploadImage(
                        apiKey = IMGBB_API_KEY,
                        image = multipartBody,
                        name = file.nameWithoutExtension,
                        expiration = DEFAULT_EXPIRATION
                    )

                    android.util.Log.d(
                        "UploadService",
                        "Response received for file ${file.name}: code=${response.code()}, success=${response.isSuccessful}"
                    )

                    // Log response body for debugging
                    val responseBody = response.body()
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.d("UploadService", "Response body: $responseBody")
                    android.util.Log.d("UploadService", "Error body: $errorBody")

                    if (response.isSuccessful) {
                        val imgBBResponse = response.body()
                        if (imgBBResponse?.success == true && imgBBResponse.data?.url != null) {
                            val downloadUrl = imgBBResponse.data.url
                            android.util.Log.d(
                                "UploadService",
                                "Download URL for file ${file.name}: $downloadUrl"
                            )
                            // Progress completion (100%) is handled automatically by ProgressRequestBody
                            android.util.Log.d(
                                "UploadService",
                                "File ${file.name} uploaded successfully"
                            )
                            return Result.success(downloadUrl)
                        } else {
                            android.util.Log.e(
                                "UploadService",
                                "Invalid response from ImgBB for file: ${file.name}"
                            )
                            throw IllegalStateException("Invalid response from ImgBB")
                        }
                    } else {
                        android.util.Log.e(
                            "UploadService",
                            "Upload failed for file ${file.name} with code: ${response.code()}"
                        )
                        android.util.Log.e("UploadService", "Error details: $errorBody")
                        throw IllegalStateException("Upload failed with code: ${response.code()}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e(
                        "UploadService",
                        "Upload attempt $attempt failed for file ${file.name}",
                        e
                    )
                    
                    // Reset progress on failure for better UX
                    progressMutex.withLock {
                        try {
                            onProgress(0)
                        } catch (progressException: Exception) {
                            android.util.Log.w("UploadService", "Error resetting progress: ${progressException.message}")
                        }
                    }
                    
                    lastException = e
                    if (attempt < MAX_RETRY_ATTEMPTS) {
                        android.util.Log.d(
                            "UploadService",
                            "Retrying upload for file ${file.name} in ${RETRY_DELAY_MS * attempt}ms"
                        )
                        kotlinx.coroutines.delay(RETRY_DELAY_MS * attempt)
                    }
                }
            }

            android.util.Log.e("UploadService", "All upload attempts failed for file ${file.name}")
            Result.failure(
                lastException
                    ?: IllegalStateException("Upload failed after $MAX_RETRY_ATTEMPTS attempts")
            )

        } catch (e: Exception) {
            android.util.Log.e("UploadService", "Upload error for file ${file.name}", e)
            Result.failure(e)
        }
    }
}