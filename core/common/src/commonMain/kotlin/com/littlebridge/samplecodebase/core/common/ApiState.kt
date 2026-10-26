package com.littlebridge.samplecodebase.core.common

/**
 * The single wrapper for every async/API-backed piece of state in the app.
 *
 * `Idle` = not started, `Loading` = in flight, `Success` = data ready,
 * `Error` = failed with a typed error.
 */
sealed interface ApiState<out T> {

    data object Idle : ApiState<Nothing>

    data object Loading : ApiState<Nothing>

    data class Success<T>(val data: T) : ApiState<T>

    data class Error(val error: AppError) : ApiState<Nothing>

    val isIdle: Boolean get() = this is Idle
    val isLoading: Boolean get() = this is Loading
    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error

    fun dataOrNull(): T? = (this as? Success)?.data
    fun errorOrNull(): AppError? = (this as? Error)?.error

    fun <R> map(transform: (T) -> R): ApiState<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
        Idle -> Idle
        Loading -> Loading
    }
}

fun <T> T.asSuccess(): ApiState<T> = ApiState.Success(this)

fun AppError.asError(): ApiState<Nothing> = ApiState.Error(this)
