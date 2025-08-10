package com.example.localimageuploader.core.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

/**
 * Utility class for file operations, especially handling content URIs.
 */
object FileUtils {
    
    /**
     * Copy content from URI to a temporary file
     * 
     * @param context Android context
     * @param uri Source URI (content://)
     * @param fileName Optional file name, will be generated if null
     * @return File object pointing to the copied temporary file
     */
    fun copyUriToTempFile(context: Context, uri: Uri, fileName: String? = null): File {
        val actualFileName = fileName ?: getFileNameFromUri(context, uri)
        val tempFile = File(context.cacheDir, "uploads/$actualFileName")
        
        // Create uploads directory if it doesn't exist
        tempFile.parentFile?.mkdirs()
        
        // Copy content from URI to temporary file
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(tempFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        } ?: throw IllegalStateException("Cannot open input stream for URI: $uri")
        
        return tempFile
    }
    
    /**
     * Get file name from URI using ContentResolver
     * 
     * @param context Android context
     * @param uri Source URI
     * @return File name or generated name if not available
     */
    fun getFileNameFromUri(context: Context, uri: Uri): String {
        var fileName = "unknown_file"
        
        android.util.Log.d("FileUtils", "Extracting file name from URI: $uri")
        
        // Try to get the file name from the URI
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    val extractedName = cursor.getString(nameIndex)
                    if (!extractedName.isNullOrBlank()) {
                        fileName = extractedName
                        android.util.Log.d("FileUtils", "Found display name: $fileName")
                    }
                }
            }
        }
        
        // Fallback to URI segments
        if (fileName == "unknown_file") {
            val lastSegment = uri.lastPathSegment
            if (!lastSegment.isNullOrBlank()) {
                fileName = lastSegment
                android.util.Log.d("FileUtils", "Using URI segment: $fileName")
            }
        }
        
        // If still unknown, generate a better default name
        if (fileName == "unknown_file") {
            val timestamp = System.currentTimeMillis()
            fileName = "image_$timestamp"
            android.util.Log.d("FileUtils", "Generated fallback name: $fileName")
        }
        
        // Ensure file has an extension
        if (!fileName.contains('.')) {
            // Try to detect MIME type for better extension
            val mimeType = context.contentResolver.getType(uri)
            val extension = when (mimeType) {
                "image/jpeg" -> ".jpg"
                "image/png" -> ".png"
                "image/gif" -> ".gif"
                "image/webp" -> ".webp"
                else -> ".jpg" // Default fallback
            }
            fileName += extension
            android.util.Log.d("FileUtils", "Added extension based on MIME type ($mimeType): $fileName")
        }
        
        android.util.Log.d("FileUtils", "Final file name: $fileName")
        return fileName
    }
    
    /**
     * Get file size from URI
     * 
     * @param context Android context
     * @param uri Source URI
     * @return File size in bytes, or 0 if cannot be determined
     */
    fun getFileSizeFromUri(context: Context, uri: Uri): Long {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIndex != -1) {
                        return cursor.getLong(sizeIndex)
                    }
                }
            }
            0L
        } catch (e: Exception) {
            0L
        }
    }
    
    /**
     * Clean up temporary upload files
     * 
     * @param context Android context
     */
    fun cleanupTempFiles(context: Context) {
        try {
            val uploadsDir = File(context.cacheDir, "uploads")
            if (uploadsDir.exists()) {
                uploadsDir.listFiles()?.forEach { file ->
                    if (file.isFile) {
                        file.delete()
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("FileUtils", "Error cleaning up temp files", e)
        }
    }
}