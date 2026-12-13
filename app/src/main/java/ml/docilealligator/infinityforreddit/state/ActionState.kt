package ml.docilealligator.infinityforreddit.state

import ml.docilealligator.infinityforreddit.error.AppError

sealed interface ActionState<out T> {
    object Idle: ActionState<Nothing>
    object Running: ActionState<Nothing>
    data class Success<T>(val data: T): ActionState<T>
    data class Error(val error: AppError): ActionState<Nothing>
}