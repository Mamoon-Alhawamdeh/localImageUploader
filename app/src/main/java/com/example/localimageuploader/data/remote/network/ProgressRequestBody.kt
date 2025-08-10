package com.example.localimageuploader.data.remote.network

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.RequestBody
import okio.Buffer
import okio.BufferedSink
import okio.ForwardingSink
import okio.Sink
import okio.buffer
import kotlin.math.max

/**
 * RequestBody wrapper that provides real-time upload progress tracking
 * 
 * This class wraps an existing RequestBody and monitors the bytes being written
 * to provide accurate upload progress for large files.
 * 
 * Features:
 * - Real-time progress updates during upload
 * - Debounced progress callbacks to prevent UI flooding
 * - Accurate byte-level tracking
 * - Coroutine-based progress reporting
 */
class ProgressRequestBody(
    private val requestBody: RequestBody,
    private val onProgress: (Int) -> Unit
) : RequestBody() {
    
    companion object {
        private const val PROGRESS_UPDATE_THRESHOLD = 1024 * 50 // Update every 50KB
        private const val MIN_PROGRESS_INTERVAL_MS = 100L // Minimum 100ms between updates
    }
    
    private var lastProgressTime = 0L
    private var lastProgressBytes = 0L
    
    override fun contentType(): MediaType? = requestBody.contentType()
    
    override fun contentLength(): Long = requestBody.contentLength()
    
    override fun writeTo(sink: BufferedSink) {
        android.util.Log.d("ProgressRequestBody", "Starting upload tracking for ${contentLength()} bytes")
        
        val progressSink = progressSink(sink)
        val bufferedSink = progressSink.buffer()
        
        try {
            requestBody.writeTo(bufferedSink)
            bufferedSink.flush()
            android.util.Log.d("ProgressRequestBody", "Upload tracking completed successfully")
        } catch (e: Exception) {
            android.util.Log.e("ProgressRequestBody", "Error during upload tracking", e)
            throw e
        }
    }
    
    private fun progressSink(sink: Sink): Sink {
        return object : ForwardingSink(sink) {
            private var bytesWritten = 0L
            private val totalBytes = contentLength()
            
            override fun write(source: Buffer, byteCount: Long) {
                super.write(source, byteCount)
                
                bytesWritten += byteCount
                val currentTime = System.currentTimeMillis()
                
                // Calculate progress percentage
                val progress = if (totalBytes > 0) {
                    max(0, ((bytesWritten * 100) / totalBytes).toInt())
                } else {
                    0
                }
                
                // Debounce progress updates to prevent overwhelming the UI
                val shouldUpdate = shouldUpdateProgress(currentTime, bytesWritten, progress)
                
                if (shouldUpdate) {
                    lastProgressTime = currentTime
                    lastProgressBytes = bytesWritten
                    
                    android.util.Log.d("ProgressRequestBody", 
                        "Upload progress: $progress% ($bytesWritten/$totalBytes bytes)")
                    
                    // Report progress on IO dispatcher to avoid blocking the upload
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            onProgress(progress)
                        } catch (e: Exception) {
                            android.util.Log.w("ProgressRequestBody", 
                                "Error reporting progress: ${e.message}")
                        }
                    }
                }
                
                // Always report 100% completion
                if (bytesWritten >= totalBytes && progress >= 100) {
                    android.util.Log.d("ProgressRequestBody", "Upload completed: 100%")
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            onProgress(100)
                        } catch (e: Exception) {
                            android.util.Log.w("ProgressRequestBody", 
                                "Error reporting completion: ${e.message}")
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Determines if progress should be updated based on time and byte thresholds
     */
    private fun shouldUpdateProgress(currentTime: Long, currentBytes: Long, progress: Int): Boolean {
        val timeDiff = currentTime - lastProgressTime
        val bytesDiff = currentBytes - lastProgressBytes
        
        return when {
            // Always update first progress report
            lastProgressTime == 0L -> true
            
            // Update if enough time has passed
            timeDiff >= MIN_PROGRESS_INTERVAL_MS -> true
            
            // Update if significant bytes have been transferred
            bytesDiff >= PROGRESS_UPDATE_THRESHOLD -> true
            
            // Update for major progress milestones (every 10%)
            progress > 0 && progress % 10 == 0 && progress != (lastProgressBytes * 100 / contentLength()).toInt() -> true
            
            // Don't update otherwise
            else -> false
        }
    }
}