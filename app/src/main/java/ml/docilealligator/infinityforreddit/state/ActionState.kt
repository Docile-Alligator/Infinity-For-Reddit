package ml.docilealligator.infinityforreddit.state

import ml.docilealligator.infinityforreddit.error.AppError

sealed interface ActionState<out T> {
    object Idle: ActionState<Nothing>
    object Running: ActionState<Nothing>
    class Success<T>(val data: T): ActionState<T>
    class Error(val error: AppError): ActionState<Nothing>
}