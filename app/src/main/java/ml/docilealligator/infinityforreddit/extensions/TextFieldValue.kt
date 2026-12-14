package ml.docilealligator.infinityforreddit.extensions

import androidx.compose.ui.text.input.TextFieldValue
import kotlin.math.max
import kotlin.math.min

fun TextFieldValue.getSelectionStart(): Int {
    return selection.start
}

fun TextFieldValue.getSelectionEnd(): Int {
    return selection.end
}

fun TextFieldValue.getValidSelectionRange(): IntRange {
    val start = selection.start
    val end = selection.end
    return IntRange(min(start, end), max(start, end))
}