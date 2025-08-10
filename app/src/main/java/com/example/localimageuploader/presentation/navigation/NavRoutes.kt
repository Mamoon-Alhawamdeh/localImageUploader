package com.example.localimageuploader.presentation.navigation

/**
 * Navigation routes for the Local Image Uploader app.
 * Follows the latest Android Navigation best practices.
 * 
 * @see https://developer.android.com/develop/ui/compose/navigation
 */
object NavRoutes {
    const val HOME = "home"
    const val IMAGE_SELECTION = "image_selection"
    const val UPLOAD_QUEUE = "upload_queue"
    
    /**
     * Navigation arguments for type-safe navigation
     */
    object Args {
        const val UPLOAD_ID = "uploadId"
        const val IMAGE_COUNT = "imageCount"
    }
    
    /**
     * Build route with arguments for type-safe navigation
     */
    fun uploadQueueWithArgs(uploadId: String? = null): String {
        return if (uploadId != null) {
            "$UPLOAD_QUEUE?${Args.UPLOAD_ID}=$uploadId"
        } else {
            UPLOAD_QUEUE
        }
    }
    
    fun imageSelectionWithCount(count: Int): String {
        return "$IMAGE_SELECTION?${Args.IMAGE_COUNT}=$count"
    }
} 