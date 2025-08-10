package com.example.localimageuploader.domain.usecases

import com.example.localimageuploader.domain.entities.UploadStatus
import com.example.localimageuploader.domain.repositories.UploadRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Use case for fixing uploads that are stuck in UPLOADING status.
 *
 * This can happen if the app crashes or is force-stopped during upload processing.
 */
class FixStuckUploadsUseCase @Inject constructor(
    private val uploadRepository: UploadRepository
) {

    /**
     * Fix uploads that have been stuck in UPLOADING status for too long
     *
     * @param maxAgeMinutes Maximum age in minutes for an upload to be in UPLOADING status
     * @return Result containing number of fixed uploads
     */
    suspend fun fixStuckUploads(maxAgeMinutes: Int = 30): Result<Int> {
        return try {
            android.util.Log.d(
                "FixStuckUploadsUseCase",
                "Checking for stuck uploads older than $maxAgeMinutes minutes"
            )

            val uploads = uploadRepository.getUploads().first()
            val currentTime = System.currentTimeMillis()
            val maxAgeMs = maxAgeMinutes * 60 * 1000L

            val stuckUploads = uploads.filter { upload ->
                upload.status == UploadStatus.UPLOADING &&
                        (currentTime - upload.updatedAt) > maxAgeMs
            }

            android.util.Log.d("FixStuckUploadsUseCase", "Found ${stuckUploads.size} stuck uploads")

            var fixedCount = 0
            stuckUploads.forEach { upload ->
                android.util.Log.d(
                    "FixStuckUploadsUseCase",
                    "Fixing stuck upload: ${upload.fileName}"
                )

                val fixedUpload = upload.copy(
                    status = UploadStatus.PENDING, // Reset to pending so it can be retried
                    uploadProgress = 0,
                    updatedAt = System.currentTimeMillis()
                )

                val updateResult = uploadRepository.updateUpload(fixedUpload)
                if (updateResult.isSuccess) {
                    fixedCount++
                    android.util.Log.d(
                        "FixStuckUploadsUseCase",
                        "Fixed stuck upload: ${upload.fileName}"
                    )
                } else {
                    android.util.Log.e(
                        "FixStuckUploadsUseCase",
                        "Failed to fix stuck upload: ${upload.fileName}, Error: ${updateResult.exceptionOrNull()?.message}"
                    )
                }
            }

            android.util.Log.d(
                "FixStuckUploadsUseCase",
                "Fixed $fixedCount out of ${stuckUploads.size} stuck uploads"
            )
            Result.success(fixedCount)

        } catch (e: Exception) {
            android.util.Log.e("FixStuckUploadsUseCase", "Error fixing stuck uploads", e)
            Result.failure(e)
        }
    }
}