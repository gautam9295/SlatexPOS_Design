package com.slatex.pos.data.remote

sealed class NetworkResponse<out T : Any> {
    data class Success<T : Any>(val data: T) : NetworkResponse<T>()
    data class Error(val error: Throwable) : NetworkResponse<Nothing>()
}
