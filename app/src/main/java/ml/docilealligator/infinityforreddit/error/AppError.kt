package ml.docilealligator.infinityforreddit.error

import android.content.Context
import androidx.annotation.StringRes

sealed class AppError {
    data class Message(val message: String) : AppError()
    data class MessageRes(@param:StringRes val resId: Int) : AppError()
    data class ResponseCode(val code: Int) : AppError()

    fun getFullErrorMessage(context: Context, @StringRes messageResId: Int): String {
        return when (this) {
            is Message -> context.getString(messageResId, message)
            is MessageRes -> context.getString(messageResId, context.getString(resId))
            is ResponseCode -> context.getString(messageResId, code.toString())
        }
    }
}