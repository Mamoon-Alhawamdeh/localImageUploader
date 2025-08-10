package com.example.localimageuploader.presentation.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.localimageuploader.R
import com.example.localimageuploader.core.utils.FileUtils
import com.example.localimageuploader.domain.usecases.ProcessUploadQueueUseCase
import com.example.localimageuploader.domain.usecases.StartUploadUseCase
import com.example.localimageuploader.domain.usecases.UploadFileUseCase
import com.example.localimageuploader.presentation.helpers.NotificationHelper
import com.example.localimageuploader.presentation.services.UploadProgressManager
import java.io.File
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

/**
 * Foreground service for handling background uploads.
 * 
 * This service follows Clean Architecture principles:
 * - Uses domain use cases for business logic
 * - No direct data layer dependencies
 * - Handles only presentation concerns (notifications, service lifecycle)
 * - Coordinates upload processing through use cases
 */
@AndroidEntryPoint
class UploadForegroundService : Service() {
    
    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "upload_service_channel"
        private const val CHANNEL_NAME = "Upload Service"
    }
    
    // Domain use cases - Clean Architecture
    @Inject
    lateinit var processUploadQueueUseCase: ProcessUploadQueueUseCase
    
    @Inject
    lateinit var startUploadUseCase: StartUploadUseCase
    
    @Inject
    lateinit var uploadFileUseCase: UploadFileUseCase
    
    // Presentation helpers
    @Inject
    lateinit var notificationHelper: NotificationHelper
    
    @Inject
    lateinit var uploadProgressManager: UploadProgressManager
    
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var isProcessing = false
    private var emptyQueueCount = 0
    private var consecutiveErrorCount = 0
    private val maxEmptyQueueChecks = 6 // Stop after 30 seconds of empty queue (6 x 5 seconds)
    private val maxConsecutiveErrors = 5 // Stop after 5 consecutive errors
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        android.util.Log.d("UploadForegroundService", "Service created")
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        android.util.Log.d("UploadForegroundService", "Service started")
        
        // Start foreground service with notification
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Upload Service")
            .setContentText("Processing uploads in background")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        
        startForeground(NOTIFICATION_ID, notification)
        
        // Start processing the upload queue
        if (!isProcessing) {
            startQueueProcessing()
        }
        
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        isProcessing = false
        android.util.Log.d("UploadForegroundService", "Service destroyed")
    }
    
    /**
     * Start processing the upload queue using Clean Architecture
     */
    private fun startQueueProcessing() {
        android.util.Log.d("UploadForegroundService", "Starting queue processing")
        isProcessing = true
        
        serviceScope.launch {
            while (isActive && isProcessing) {
                try {
                    android.util.Log.d("UploadForegroundService", "Checking for pending uploads...")
                    
                    // Check if there are pending uploads using use case
                    val hasPending = processUploadQueueUseCase.hasPendingUploads()
                    android.util.Log.d("UploadForegroundService", "Has pending uploads: $hasPending")
                    
                    if (hasPending) {
                        // Reset counters when work is found
                        emptyQueueCount = 0
                        consecutiveErrorCount = 0
                        
                        // Get next upload using use case
                        val nextUploadResult = startUploadUseCase.getNextUpload()
                        
                        if (nextUploadResult.isSuccess) {
                            val nextUpload = nextUploadResult.getOrNull()
                            
                            if (nextUpload != null) {
                                android.util.Log.d("UploadForegroundService", 
                                    "Processing upload: ${nextUpload.fileName}")
                                
                                // Send start notification
                                notificationHelper.showUploadStartNotification(nextUpload)
                                
                                // Process the upload using use case
                                processUpload(nextUpload)
                            }
                        } else {
                            android.util.Log.e("UploadForegroundService", 
                                "Failed to get next upload: ${nextUploadResult.exceptionOrNull()?.message}")
                        }
                    } else {
                        // No pending uploads - increment counter and check if we should stop
                        emptyQueueCount++
                        android.util.Log.d("UploadForegroundService", 
                            "No pending uploads, waiting... (${emptyQueueCount}/${maxEmptyQueueChecks})")
                        
                        if (emptyQueueCount >= maxEmptyQueueChecks) {
                            android.util.Log.d("UploadForegroundService", 
                                "Queue empty for ${maxEmptyQueueChecks * 5} seconds. Auto-stopping service.")
                            
                            // Show completion notification
                            showAllUploadsCompletedNotification()
                            
                            // Stop the service
                            stopSelfSafely()
                            break
                        }
                        
                        delay(5000) // 5 seconds
                    }
                } catch (e: Exception) {
                    consecutiveErrorCount++
                    android.util.Log.e("UploadForegroundService", 
                        "Error in queue processing (${consecutiveErrorCount}/${maxConsecutiveErrors})", e)
                    
                    if (consecutiveErrorCount >= maxConsecutiveErrors) {
                        android.util.Log.e("UploadForegroundService", 
                            "Too many consecutive errors. Stopping service.")
                        
                        // Show error notification
                        showServiceErrorNotification()
                        
                        // Stop the service
                        stopSelfSafely()
                        break
                    }
                    
                    delay(10000) // 10 seconds on error
                }
            }
            
            android.util.Log.d("UploadForegroundService", "Queue processing stopped")
        }
    }
    
    /**
     * Process individual upload using Clean Architecture
     */
    private suspend fun processUpload(uploadItem: com.example.localimageuploader.domain.entities.UploadItem) {
        try {
            android.util.Log.d("UploadForegroundService", 
                "Starting upload for: ${uploadItem.fileName}")
            
            // Check if upload was canceled before starting
            val currentUpload = startUploadUseCase.getUploadById(uploadItem.id)
            if (currentUpload?.status == com.example.localimageuploader.domain.entities.UploadStatus.CANCELED) {
                android.util.Log.d("UploadForegroundService", 
                    "Upload was canceled before processing: ${uploadItem.fileName}")
                cleanupTempFile(uploadItem.filePath)
                return
            }
            
            // Upload file using use case
            val uploadResult = uploadFileUseCase(uploadItem) { progress ->
                // Use progress manager to handle updates without blocking or race conditions
                uploadProgressManager.updateProgress(
                    uploadId = uploadItem.id,
                    fileName = uploadItem.fileName,
                    progress = progress,
                    scope = serviceScope
                )
            }
            
            if (uploadResult.isSuccess) {
                val downloadUrl = uploadResult.getOrThrow()
                
                // Wait for any pending progress updates to complete before setting final status
                uploadProgressManager.waitForPendingUpdates(uploadItem.id)
                
                // Complete upload using use case
                val completeResult = startUploadUseCase.completeUpload(uploadItem.id, downloadUrl)
                
                if (completeResult.isSuccess) {
                    android.util.Log.d("UploadForegroundService", 
                        "Upload completed successfully: ${uploadItem.fileName}")
                    
                    // Show completion notification
                    notificationHelper.showUploadCompletedNotification(uploadItem, downloadUrl)
                    
                    // Clean up temporary file after successful upload
                    cleanupTempFile(uploadItem.filePath)
                } else {
                    android.util.Log.e("UploadForegroundService", 
                        "Failed to mark upload as completed: ${uploadItem.fileName}, Error: ${completeResult.exceptionOrNull()?.message}")
                    
                    // Fallback: Mark as failed since we couldn't update status
                    startUploadUseCase.failUpload(uploadItem.id, "Failed to update completion status")
                    notificationHelper.showUploadFailedNotification(uploadItem, "Failed to update status")
                    // Keep temp file for potential retry
                    android.util.Log.d("UploadForegroundService", 
                        "Keeping temp file for potential retry (status update failed): ${uploadItem.filePath}")
                }
                
            } else {
                val error = uploadResult.exceptionOrNull()?.message ?: "Unknown error"
                
                // Cancel any pending progress updates before setting final status
                uploadProgressManager.cancelProgressUpdates(uploadItem.id)
                
                // Mark upload as failed using use case
                val failResult = startUploadUseCase.failUpload(uploadItem.id, error)
                
                if (failResult.isSuccess) {
                    android.util.Log.e("UploadForegroundService", 
                        "Upload failed: ${uploadItem.fileName}, Error: $error")
                } else {
                    android.util.Log.e("UploadForegroundService", 
                        "Upload failed AND couldn't update status: ${uploadItem.fileName}, Upload Error: $error, Status Error: ${failResult.exceptionOrNull()?.message}")
                }
                
                // Show failure notification
                notificationHelper.showUploadFailedNotification(uploadItem, error)
                
                // DO NOT clean up temporary file for failed uploads - keep it for retry
                android.util.Log.d("UploadForegroundService", 
                    "Keeping temp file for potential retry: ${uploadItem.filePath}")
            }
            
        } catch (e: Exception) {
            android.util.Log.e("UploadForegroundService", 
                "Error processing upload: ${uploadItem.fileName}", e)
            
            // Cancel any pending progress updates before setting final status
            uploadProgressManager.cancelProgressUpdates(uploadItem.id)
            
            // Mark as failed
            val failResult = startUploadUseCase.failUpload(uploadItem.id, e.message ?: "Unknown error")
            if (failResult.isFailure) {
                android.util.Log.e("UploadForegroundService", 
                    "Failed to mark upload as failed for ${uploadItem.fileName}: ${failResult.exceptionOrNull()?.message}")
            }
            
            notificationHelper.showUploadFailedNotification(uploadItem, e.message ?: "Unknown error")
            
            // DO NOT clean up temporary file for failed uploads - keep it for retry
            android.util.Log.d("UploadForegroundService", 
                "Keeping temp file for potential retry (exception): ${uploadItem.filePath}")
        }
    }
    
    /**
     * Clean up temporary file after upload completion or cancellation.
     * Note: Failed uploads keep their temp files for retry capability.
     */
    private fun cleanupTempFile(filePath: String) {
        try {
            val file = File(filePath)
            if (file.exists() && file.path.contains("/cache/uploads/")) {
                val deleted = file.delete()
                android.util.Log.d("UploadForegroundService", 
                    "Temp file cleanup: ${file.name}, deleted: $deleted")
            }
        } catch (e: Exception) {
            android.util.Log.e("UploadForegroundService", 
                "Error cleaning up temp file: $filePath", e)
        }
    }
    
    /**
     * Show notification when all uploads are completed
     */
    private fun showAllUploadsCompletedNotification() {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Upload Complete")
            .setContentText("All uploads have been completed successfully")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager?.notify(NOTIFICATION_ID + 1, notification)
    }
    
    /**
     * Show notification when service encounters too many errors
     */
    private fun showServiceErrorNotification() {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Upload Service Error")
            .setContentText("Service stopped due to repeated errors. Please check your connection.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager?.notify(NOTIFICATION_ID + 2, notification)
    }
    
    /**
     * Stop the service safely
     */
    private fun stopSelfSafely() {
        try {
            isProcessing = false
            serviceScope.cancel()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
            stopSelf()
            android.util.Log.d("UploadForegroundService", "Service stopped safely")
        } catch (e: Exception) {
            android.util.Log.e("UploadForegroundService", "Error stopping service", e)
        }
    }
    
    /**
     * Create notification channel for the service
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Upload service notifications"
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }
}