package ml.docilealligator.infinityforreddit.result

import androidx.annotation.StringRes

sealed class APIResult<out T> {
    data class Success<T>(val data: T): APIResult<T>()
    data class Error(val error: APIError): APIResult<Nothing>()
}

sealed class APIError {
    data class Message(val message: String) : APIError()
    data class MessageRes(@param:StringRes val resId: Int) : APIError()
    data class ResponseCode(val code: Int) : APIError()
}