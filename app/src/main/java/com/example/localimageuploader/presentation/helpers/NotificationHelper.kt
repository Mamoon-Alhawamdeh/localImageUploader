package com.example.localimageuploader.presentation.helpers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.localimageuploader.R
import com.example.localimageuploader.domain.entities.UploadItem
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Helper class for managing upload-related notifications.
 * 
 * This class handles all notification concerns for uploads:
 * - Upload start notifications
 * - Progress notifications
 * - Completion notifications
 * - Failure notifications
 */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val CHANNEL_ID = "upload_notifications"
        private const val CHANNEL_NAME = "Upload Notifications"
        private const val PROGRESS_NOTIFICATION_BASE_ID = 1000
        private const val COMPLETION_NOTIFICATION_BASE_ID = 2000
        private const val FAILURE_NOTIFICATION_BASE_ID = 3000
    }
    
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    init {
        createNotificationChannel()
    }
    
    /**
     * Show upload start notification
     */
    fun showUploadStartNotification(uploadItem: UploadItem) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Upload Started")
            .setContentText("Uploading ${uploadItem.fileName}")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(
            PROGRESS_NOTIFICATION_BASE_ID + uploadItem.id.toInt(),
            notification
        )
    }
    
    /**
     * Show upload progress notification
     */
    fun showUploadProgressNotification(uploadItem: UploadItem, progress: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Uploading ${uploadItem.fileName}")
            .setContentText("Progress: $progress%")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setProgress(100, progress, false)
            .setOngoing(true) // Cannot be dismissed while uploading
            .build()
        
        notificationManager.notify(
            PROGRESS_NOTIFICATION_BASE_ID + uploadItem.id.toInt(),
            notification
        )
    }
    
    /**
     * Show upload completed notification
     */
    fun showUploadCompletedNotification(uploadItem: UploadItem, downloadUrl: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Upload Completed")
            .setContentText("${uploadItem.fileName} uploaded successfully")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("${uploadItem.fileName} uploaded successfully\nDownload URL: $downloadUrl"))
            .build()
        
        // Remove progress notification
        notificationManager.cancel(PROGRESS_NOTIFICATION_BASE_ID + uploadItem.id.toInt())
        
        // Show completion notification
        notificationManager.notify(
            COMPLETION_NOTIFICATION_BASE_ID + uploadItem.id.toInt(),
            notification
        )
    }
    
    /**
     * Show upload failed notification
     */
    fun showUploadFailedNotification(uploadItem: UploadItem, error: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Upload Failed")
            .setContentText("Failed to upload ${uploadItem.fileName}")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Failed to upload ${uploadItem.fileName}\nError: $error"))
            .build()
        
        // Remove progress notification
        notificationManager.cancel(PROGRESS_NOTIFICATION_BASE_ID + uploadItem.id.toInt())
        
        // Show failure notification
        notificationManager.notify(
            FAILURE_NOTIFICATION_BASE_ID + uploadItem.id.toInt(),
            notification
        )
    }

    /**
     * Create notification channel
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for upload progress and status"
            }
            
            notificationManager.createNotificationChannel(channel)
        }
    }
}