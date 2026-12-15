package ml.docilealligator.infinityforreddit.customviews.compose

import android.util.Log
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationSource
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun keyboardVisibilityState(): State<Boolean> {
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    return rememberUpdatedState(isImeVisible)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ObserveKeyboardAnimationEnd(
    onKeyboardAnimationFinished: (isVisible: Boolean) -> Unit
) {
    val density = LocalDensity.current
    val imeInsets = WindowInsets.ime
    val imeTarget = WindowInsets.imeAnimationTarget
    val imeSource = WindowInsets.imeAnimationSource
    val isImeVisible by keyboardVisibilityState()

    LaunchedEffect(Unit) {
        snapshotFlow {
            val currentBottom = imeInsets.getBottom(density)
            val targetBottom = imeTarget.getBottom(density)
            val sourceBottom = imeSource.getBottom(density)

            // Animation is complete when current matches target (and isn't just idle before starting)
            val isAnimating = targetBottom != sourceBottom
            val isFinished = !isAnimating && currentBottom == targetBottom

            Pair(isFinished, isImeVisible)
        }
            .distinctUntilChanged()
            .collect { (isFinished, visible) ->
                if (isFinished) {
                    onKeyboardAnimationFinished(visible)
                }
            }
    }
}