package com.example.localimageuploader.domain.usecases

import com.example.localimageuploader.data.remote.services.UploadService
import com.example.localimageuploader.data.remote.services.UploadService as NetworkUploadService
import com.example.localimageuploader.domain.entities.UploadItem
import java.io.File
import javax.inject.Inject

/**
 * Use case for uploading individual files.
 * 
 * This use case handles:
 * - File upload to remote server
 * - Progress tracking
 * - Error handling and retry logic
 * - Network communication coordination
 */
class UploadFileUseCase @Inject constructor(
    private val uploadService: UploadService
) {
    
    /**
     * Upload a single file and return the download URL
     * 
     * @param uploadItem The upload item containing file information
     * @param onProgress Progress callback (0-100)
     * @return Result containing download URL or error
     */
    suspend operator fun invoke(
        uploadItem: UploadItem,
        onProgress: (Int) -> Unit = {}
    ): Result<String> {
        return try {
            val file = File(uploadItem.filePath)
            
            if (!file.exists()) {
                return Result.failure(Exception("File not found: ${uploadItem.filePath}"))
            }
            
            // Delegate to network upload service
            uploadService.uploadFile(file, onProgress)
            
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}