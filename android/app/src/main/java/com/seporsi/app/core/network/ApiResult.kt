package com.seporsi.app.core.network

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T, val message: String) : ApiResult<T>
    data class Failure(
        val code: Int,
        val message: String,
        val fieldErrors: Map<String, List<String>> = emptyMap(),
    ) : ApiResult<Nothing>
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
