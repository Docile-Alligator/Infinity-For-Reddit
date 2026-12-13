package ml.docilealligator.infinityforreddit.result

import ml.docilealligator.infinityforreddit.error.APIError

sealed class APIResult<out T> {
    data class Success<T>(val data: T): APIResult<T>()
    data class Error(val error: APIError): APIResult<Nothing>()
}