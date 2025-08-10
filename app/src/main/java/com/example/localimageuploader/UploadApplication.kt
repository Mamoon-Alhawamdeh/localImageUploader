package com.example.localimageuploader

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for the Local Image Upload Queue application.
 * This initializes Hilt for dependency injection.
 */
@HiltAndroidApp
class UploadApplication : Application() 