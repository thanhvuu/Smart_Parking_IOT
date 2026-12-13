package com.example.smartparking.core.common

/**
 * Wrapper class representing async/realtime data states across data, domain, and presentation layers.
 */
sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : Resource<Nothing>()
}
