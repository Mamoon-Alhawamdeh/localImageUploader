package com.example.localimageuploader.presentation.services

import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service manager for handling upload service lifecycle.
 * 
 * This class is responsible for:
 * - Starting and stopping the upload service
 * - Managing service state
 * - Providing service status information
 * 
 * This belongs in the presentation layer as it deals with Android-specific
 * service management and UI concerns.
 */
@Singleton
class UploadServiceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private var isServiceRunning = false
    
    /**
     * Start the upload foreground service
     * 
     * @return Result indicating success or failure
     */
    fun startUploadService(): Result<Unit> {
        return try {
            android.util.Log.d("UploadServiceManager", "Starting upload service...")
            
            val serviceIntent = Intent(context, UploadForegroundService::class.java)
            context.startForegroundService(serviceIntent)
            
            isServiceRunning = true
            android.util.Log.d("UploadServiceManager", "Upload service started successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UploadServiceManager", "Failed to start upload service", e)
            Result.failure(e)
        }
    }
    
    /**
     * Stop the upload service
     * 
     * @return Result indicating success or failure
     */
    fun stopUploadService(): Result<Unit> {
        return try {
            android.util.Log.d("UploadServiceManager", "Stopping upload service...")
            
            val serviceIntent = Intent(context, UploadForegroundService::class.java)
            context.stopService(serviceIntent)
            
            isServiceRunning = false
            android.util.Log.d("UploadServiceManager", "Upload service stopped successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UploadServiceManager", "Failed to stop upload service", e)
            Result.failure(e)
        }
    }
    
    /**
     * Check if the upload service is currently running
     * 
     * @return True if service is running
     */
    fun isServiceRunning(): Boolean {
        return isServiceRunning
    }
    
    /**
     * Restart the upload service (stop and start)
     * 
     * @return Result indicating success or failure
     */
    fun restartUploadService(): Result<Unit> {
        return try {
            stopUploadService()
            Thread.sleep(1000) // Give time for service to stop
            startUploadService()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}