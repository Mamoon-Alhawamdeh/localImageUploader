package com.example.localimageuploader.data.repositories

import android.content.Context
import android.net.Uri
import com.example.localimageuploader.core.utils.FileUtils
import com.example.localimageuploader.data.local.dao.UploadDao
import com.example.localimageuploader.data.local.entities.UploadItemEntity
import com.example.localimageuploader.domain.entities.UploadItem
import com.example.localimageuploader.domain.entities.UploadStatus
import com.example.localimageuploader.domain.repositories.UploadRepository
import com.example.localimageuploader.domain.repositories.UploadStats
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of UploadRepository that combines local database operations
 * with remote upload functionality.
 *
 * Features:
 * - Local queue management
 * - Remote file uploads
 * - Progress tracking
 * - Error handling
 * - Status updates
 */
@Singleton
class UploadRepositoryImpl @Inject constructor(
    private val uploadDao: UploadDao,
    @ApplicationContext private val context: Context
) : UploadRepository {

    override suspend fun addUpload(uploadItem: UploadItem): Result<Long> {
        return try {
            val entity = UploadItemEntity.fromDomain(uploadItem)
            val id = uploadDao.insertUpload(entity)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUploads(): Flow<List<UploadItem>> {
        return uploadDao.getAllUploads().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getUploadById(id: Long): UploadItem? {
        return uploadDao.getUploadById(id)?.toDomain()
    }

    override suspend fun getNextPendingUpload(): UploadItem? {
        android.util.Log.d("UploadRepository", "Getting next pending upload in FIFO order")
        return uploadDao.getNextUpload()?.toDomain()
    }

    override suspend fun updateUpload(uploadItem: UploadItem): Result<Unit> {
        return try {
            val entity = UploadItemEntity.fromDomain(uploadItem)
            uploadDao.updateUpload(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteUpload(id: Long): Result<Unit> {
        return try {
            uploadDao.deleteUpload(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUploadStats(): UploadStats {
        val total = uploadDao.getTotalCount()
        val pending = uploadDao.getCountByStatus(UploadStatus.PENDING)
        val uploading = uploadDao.getCountByStatus(UploadStatus.UPLOADING)
        val paused = uploadDao.getCountByStatus(UploadStatus.PAUSED)
        val completed = uploadDao.getCountByStatus(UploadStatus.COMPLETED)
        val failed = uploadDao.getCountByStatus(UploadStatus.FAILED)
        val canceled = uploadDao.getCountByStatus(UploadStatus.CANCELED)

        return UploadStats(
            total = total,
            pending = pending,
            uploading = uploading,
            paused = paused,
            completed = completed,
            failed = failed,
            canceled = canceled
        )
    }

    /**
     * Upload files from URIs and add them to the queue
     *
     * @param uris List of file URIs to upload
     * @param onProgress Progress callback for each file
     * @return Result containing list of upload IDs
     */
    override suspend fun uploadFilesFromUris(
        uris: List<Uri>,
        onProgress: (Int, Int) -> Unit
    ): Result<List<Long>> {
        return try {
            val uploadIds = mutableListOf<Long>()

            uris.forEachIndexed { index, uri ->
                android.util.Log.d("UploadRepository", "Processing URI: $uri")

                // Copy URI content to temporary file
                val tempFile = FileUtils.copyUriToTempFile(context, uri)
                android.util.Log.d(
                    "UploadRepository",
                    "Copied to temp file: ${tempFile.absolutePath}"
                )

                // Create upload item
                val uploadItem = UploadItem(
                    id = 0, // Will be set by database
                    fileName = FileUtils.getFileNameFromUri(context, uri),
                    filePath = tempFile.absolutePath, // Use temp file path instead of URI
                    fileSize = FileUtils.getFileSizeFromUri(context, uri),
                    status = UploadStatus.PENDING, // Always start as PENDING (queued)
                    downloadUrl = null,
                    uploadProgress = 0,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                // Add to database (queue)
                val uploadId = addUpload(uploadItem).getOrThrow()
                uploadIds.add(uploadId)

                // Progress callback for UI feedback
                onProgress(index, 0)
            }

            Result.success(uploadIds)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cancel an upload by ID
     *
     * @param uploadId ID of the upload to cancel
     * @return Result indicating success or failure
     */
    override suspend fun cancelUpload(uploadId: Long): Result<Unit> {
        return try {
            val upload = getUploadById(uploadId)
            if (upload != null) {
                val canceledUpload = upload.copy(
                    status = UploadStatus.CANCELED,
                    updatedAt = System.currentTimeMillis()
                )
                updateUpload(canceledUpload)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Pause all uploads (both PENDING and UPLOADING)
     *
     * @return Result indicating success or failure
     */
    override suspend fun pauseAllUploads(): Result<Unit> {
        return try {
            // Get all non-completed uploads (PENDING and UPLOADING)
            val pendingUploads = uploadDao.getUploadsByStatus(UploadStatus.PENDING)
            val uploadingUploads = uploadDao.getUploadsByStatus(UploadStatus.UPLOADING)

            // Pause all PENDING uploads
            pendingUploads.forEach { entity ->
                val pausedUpload = entity.copy(
                    status = UploadStatus.PAUSED,
                    updatedAt = System.currentTimeMillis()
                )
                uploadDao.updateUpload(pausedUpload)
            }

            // Pause all UPLOADING uploads
            uploadingUploads.forEach { entity ->
                val pausedUpload = entity.copy(
                    status = UploadStatus.PAUSED,
                    updatedAt = System.currentTimeMillis()
                )
                uploadDao.updateUpload(pausedUpload)
            }

            android.util.Log.d(
                "UploadRepository",
                "Paused ${pendingUploads.size + uploadingUploads.size} uploads"
            )
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UploadRepository", "Failed to pause uploads", e)
            Result.failure(e)
        }
    }

    /**
     * Resume all paused uploads (convert PAUSED back to PENDING)
     * The service will pick them up in FIFO order automatically
     *
     * @return Result indicating success or failure
     */
    override suspend fun resumeAllUploads(): Result<Unit> {
        return try {
            // Get all PAUSED uploads
            val pausedUploads = uploadDao.getUploadsByStatus(UploadStatus.PAUSED)

            // Convert all PAUSED uploads back to PENDING
            pausedUploads.forEach { entity ->
                val resumedUpload = entity.copy(
                    status = UploadStatus.PENDING,
                    updatedAt = System.currentTimeMillis()
                )
                uploadDao.updateUpload(resumedUpload)
            }

            android.util.Log.d(
                "UploadRepository",
                "Resumed ${pausedUploads.size} uploads - they will be processed by service"
            )
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UploadRepository", "Failed to resume uploads", e)
            Result.failure(e)
        }
    }


}