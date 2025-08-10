package com.example.localimageuploader.data.remote.network

import com.example.localimageuploader.data.remote.api.ImgBBApi
// import io.nerdythings.okhttp.profiler.OkHttpProfilerInterceptor // Commented out for release builds
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Network configuration for the application.
 * 
 * Provides OkHttp client and Retrofit instances configured for:
 * - ImgBB API
 * - Proper timeout handling
 * - Logging for debugging
 * - Large file upload support (up to 32MB)
 */
@Singleton
class NetworkConfig @Inject constructor() {
    
    companion object {
        private const val IMGBB_BASE_URL = "https://api.imgbb.com/"
        private const val CONNECT_TIMEOUT = 60L // Increased to 60 seconds for connection
        private const val READ_TIMEOUT = 120L // Increased to 120 seconds for read (large files)
        private const val WRITE_TIMEOUT = 120L // Increased to 120 seconds for write (large files)
    }
    
    /**
     * OkHttp client configured for file uploads with:
     * - Extended timeouts for large files
     * - Logging interceptor for debugging
     * - OkHttp Profiler for network debugging
     * - Connection pooling
     */
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
            .addInterceptor(createLoggingInterceptor())
            // .addInterceptor(OkHttpProfilerInterceptor()) // Commented out for release builds
            .build()
    }
    
    /**
     * Retrofit instance for ImgBB API
     */
    private val imgBBRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(IMGBB_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    /**
     * ImgBB API service
     */
    val imgBBApi: ImgBBApi by lazy {
        imgBBRetrofit.create(ImgBBApi::class.java)
    }
    
    /**
     * Creates logging interceptor for debugging network requests
     */
    private fun createLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }
}