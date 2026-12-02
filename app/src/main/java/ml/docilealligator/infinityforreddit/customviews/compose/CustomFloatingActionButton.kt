package ml.docilealligator.infinityforreddit.customviews.compose

import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun CustomExtendedFloatingActionButton(
    iconResId: Int,
    stringResId: Int,
    contentDescription: String = "",
    onClick: () -> Unit
) {
    ExtendedFloatingActionButton(
        containerColor = Color(LocalAppTheme.current.colorAccent),
        icon = {
            FloatingActionButtonIcon(
                drawableId = iconResId,
                contentDescription = contentDescription
            )
        },
        text = {
            FloatingActionButtonText(
                stringResId = stringResId
            )
        },
        onClick = onClick
    )
}