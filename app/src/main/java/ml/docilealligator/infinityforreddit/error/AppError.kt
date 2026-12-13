package ml.docilealligator.infinityforreddit.error

import androidx.annotation.StringRes

sealed class AppError {
    data class Message(val message: String) : AppError()
    data class MessageRes(@param:StringRes val resId: Int) : AppError()
}