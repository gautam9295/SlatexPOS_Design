package com.slatex.pos.domain

sealed class LoadResult<out T> {
    data object Loading : LoadResult<Nothing>()
    data class Done<out T>(val result: T) : LoadResult<T>()
    data class Error(val cause: Throwable) : LoadResult<Nothing>()
}
