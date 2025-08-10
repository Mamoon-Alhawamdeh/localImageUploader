package com.example.localimageuploader.domain.exceptions

/**
 * Base exception for upload-related errors
 */
sealed class UploadException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Exception thrown when file is not found
 */
class FileNotFoundException(message: String, cause: Throwable? = null) : UploadException(message, cause)

/**
 * Exception thrown when file is too large
 */
class FileTooLargeException(message: String, cause: Throwable? = null) : UploadException(message, cause)

/**
 * Exception thrown when file type is not supported
 */
class UnsupportedFileTypeException(message: String, cause: Throwable? = null) : UploadException(message, cause)

/**
 * Exception thrown when network is not available
 */
class NetworkUnavailableException(message: String, cause: Throwable? = null) : UploadException(message, cause)

/**
 * Exception thrown when upload fails after all retry attempts
 */
class UploadFailedException(message: String, cause: Throwable? = null) : UploadException(message, cause)

/**
 * Exception thrown when upload is cancelled
 */
class UploadCancelledException(message: String, cause: Throwable? = null) : UploadException(message, cause)

/**
 * Exception thrown when upload queue is full
 */
class QueueFullException(message: String, cause: Throwable? = null) : UploadException(message, cause) 