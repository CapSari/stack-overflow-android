package com.dvesari.stackoverflow.domain.model

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val error: AppError) : AppResult<Nothing>
}

sealed class AppError(val message: String) {
    data object NoNetwork : AppError("No internet connection. Please check your network and try again.")
    data class Http(val code: Int) : AppError("Server error ($code). Please try again later.")
    data object Timeout : AppError("The request timed out. Please try again.")
    data class Unknown(val cause: String?) : AppError(cause ?: "Something went wrong. Please try again.")
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Error -> this
}
