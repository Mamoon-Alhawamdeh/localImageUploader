package com.example.localimageuploader.core.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Network utility functions
 * 
 * Provides network connectivity checks and troubleshooting
 */
object NetworkUtils {
    
    /**
     * Check if device has internet connectivity
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
    
    /**
     * Test connection to a specific host and port
     */
    suspend fun testConnection(host: String, port: Int = 443): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val socket = Socket()
                socket.connect(InetSocketAddress(host, port), 10000) // 10 second timeout
                socket.close()
                Log.d("NetworkUtils", "Connection to $host:$port successful")
                true
            } catch (e: Exception) {
                Log.e("NetworkUtils", "Connection to $host:$port failed: ${e.message}")
                false
            }
        }
    }
    
    /**
     * Test Freeimage.host connectivity
     */
    suspend fun testFreeimageHostConnectivity(): Boolean {
        return testConnection("freeimage.host", 443)
    }
    
    /**
     * Test ImgBB connectivity
     */
    suspend fun testImgbbConnectivity(): Boolean {
        return testConnection("api.imgbb.com", 443)
    }
    
    /**
     * Get network diagnostics information
     */
    fun getNetworkDiagnostics(context: Context): String {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val activeNetwork = network?.let { connectivityManager.getNetworkCapabilities(it) }
        
        return buildString {
            appendLine("Network Diagnostics:")
            appendLine("Active Network: ${network != null}")
            appendLine("Network Capabilities: ${activeNetwork != null}")
            
            if (activeNetwork != null) {
                appendLine("WiFi: ${activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)}")
                appendLine("Cellular: ${activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)}")
                appendLine("Ethernet: ${activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)}")
                appendLine("Internet: ${activeNetwork.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)}")
                appendLine("Validated: ${activeNetwork.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)}")
            }
        }
    }
} 