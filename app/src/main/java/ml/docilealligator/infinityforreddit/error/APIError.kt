package ml.docilealligator.infinityforreddit.error

import androidx.annotation.StringRes

sealed class APIError {
    data class Message(val message: String) : APIError()
    data class MessageRes(@param:StringRes val resId: Int) : APIError()
    data class ResponseCode(val code: Int) : APIError()
}