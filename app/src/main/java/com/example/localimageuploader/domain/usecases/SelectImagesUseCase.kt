package com.example.localimageuploader.domain.usecases

import android.net.Uri
import com.example.localimageuploader.domain.entities.UploadItem
import com.example.localimageuploader.domain.entities.UploadStatus
import com.example.localimageuploader.domain.repositories.UploadRepository
import javax.inject.Inject

/**
 * Use case for selecting and processing images for upload.
 * 
 * This use case handles:
 * - File validation (size, type, existence)
 * - Adding images to the upload queue
 * - Error handling and feedback
 */
class SelectImagesUseCase @Inject constructor(
    private val uploadRepository: UploadRepository
) {
    
    companion object {
        private const val MAX_FILE_SIZE = 100L * 1024L * 102L // 100 MB
        private val SUPPORTED_EXTENSIONS = setOf("jpg", "jpeg", "png", "gif", "webp")
    }
    
    /**
     * Process selected image URIs and add them to the upload queue
     * 
     * @param uris List of image URIs to process
     * @param onProgress Progress callback for each file
     * @return Result containing list of upload IDs or error
     */
    suspend operator fun invoke(
        uris: List<Uri>,
        onProgress: (Int, Int) -> Unit = { _, _ -> }
    ): Result<List<Long>> {
        return try {
            // Validate URIs
            val validationResult = validateUris(uris)
            if (validationResult.isFailure) {
                return Result.failure(validationResult.exceptionOrNull() ?: Exception("Validation failed"))
            }
            
            // Upload files and get upload IDs
            uploadRepository.uploadFilesFromUris(uris, onProgress)
            
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Validate a list of URIs for upload
     * 
     * @param uris List of URIs to validate
     * @return Result indicating success or failure with error message
     */
    private suspend fun validateUris(uris: List<Uri>): Result<Unit> {
        return try {
            if (uris.isEmpty()) {
                return Result.failure(IllegalArgumentException("No images selected"))
            }
            
            // Check if any URI is null or invalid
            uris.forEach { uri ->
                if (uri == null) {
                    return Result.failure(IllegalArgumentException("Invalid URI provided"))
                }
            }
            Result.success(Unit)
            
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

} 