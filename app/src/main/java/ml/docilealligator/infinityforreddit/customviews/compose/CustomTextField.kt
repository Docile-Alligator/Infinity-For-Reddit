package ml.docilealligator.infinityforreddit.customviews.compose

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CustomTextField(
    modifier: Modifier = Modifier,
    state: TextFieldState,
    placeholder: String,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    supportingText: @Composable (() -> Unit)? = null,
) {
    OutlinedTextField(
        modifier = modifier,
        state = state,
        placeholder = {
            Text(
                text = placeholder,
                color = Color(LocalAppTheme.current.secondaryTextColor)
            )
        },
        lineLimits = TextFieldLineLimits.MultiLine(minLines, maxLines),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(LocalAppTheme.current.primaryTextColor),
            unfocusedTextColor = Color(LocalAppTheme.current.primaryTextColor),
            focusedBorderColor = Color(LocalAppTheme.current.primaryTextColor),
            unfocusedBorderColor = Color(LocalAppTheme.current.secondaryTextColor),
            cursorColor = Color(LocalAppTheme.current.colorPrimary)
        ),
        trailingIcon = trailingIcon,
        shape = shape,
        keyboardOptions = keyboardOptions,
        supportingText = supportingText
    )
}

@Composable
fun CustomTextField(
    modifier: Modifier = Modifier,
    value: String,
    placeholder: String,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    maxChar: Int? = null,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        modifier = modifier,
        placeholder = {
            Text(
                text = placeholder,
                color = Color(LocalAppTheme.current.secondaryTextColor)
            )
        },
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(LocalAppTheme.current.primaryTextColor),
            unfocusedTextColor = Color(LocalAppTheme.current.primaryTextColor),
            focusedBorderColor = Color(LocalAppTheme.current.primaryTextColor),
            unfocusedBorderColor = Color(LocalAppTheme.current.secondaryTextColor),
            cursorColor = Color(LocalAppTheme.current.colorPrimary)
        ),
        trailingIcon = trailingIcon,
        shape = shape,
        keyboardOptions = keyboardOptions,
        supportingText = maxChar?.let {
            {
                SecondaryText(
                    "${value.length} / $it",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                )
            }
        },
        onValueChange = { value ->
            maxChar?.let {
                if (value.length <= it) {
                    onValueChange(value)
                }
            } ?: run {
                onValueChange(value)
            }
        }
    )
}

@Composable
fun CustomTextField(
    modifier: Modifier = Modifier,
    value: TextFieldValue,
    placeholder: String,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    maxChar: Int? = null,
    supportingText: @Composable (() -> Unit)? = null,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    onValueChange: (TextFieldValue) -> Unit
) {
    EnhancedOutlinedTextField(
        value = value,
        modifier = modifier,
        placeholder = {
            Text(
                text = placeholder,
                color = Color(LocalAppTheme.current.secondaryTextColor)
            )
        },
        maxLines = maxLines,
        minLines = minLines,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(LocalAppTheme.current.primaryTextColor),
            unfocusedTextColor = Color(LocalAppTheme.current.primaryTextColor),
            focusedBorderColor = Color(LocalAppTheme.current.primaryTextColor),
            unfocusedBorderColor = Color(LocalAppTheme.current.secondaryTextColor),
            cursorColor = Color(LocalAppTheme.current.colorPrimary)
        ),
        trailingIcon = trailingIcon,
        shape = shape,
        keyboardOptions = keyboardOptions,
        supportingText = supportingText,
        onTextLayout = onTextLayout,
        onValueChange = { value ->
            maxChar?.let {
                if (value.text.length <= it) {
                    onValueChange(value)
                }
            } ?: run {
                onValueChange(value)
            }
        }
    )
}

@Composable
fun defaultTextFieldShape(): Shape {
    return RoundedCornerShape(16.dp)
}

@Composable
fun MaxCharTextFieldSupportingText(
    currentLength: Int,
    maxChar: Int
) {
    SecondaryText(
        "$currentLength / $maxChar",
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.End,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedOutlinedTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    // If color is not provided via the text style, use content color as a default
    val textColor =
        textStyle.color.takeOrElse {
            val focused = interactionSource.collectIsFocusedAsState().value
            colors.textColor(enabled, isError, focused)
        }
    val mergedTextStyle = textStyle.merge(TextStyle(color = textColor))

    CompositionLocalProvider(LocalTextSelectionColors provides colors.textSelectionColors) {
        BasicTextField(
            value = value,
            modifier =
                modifier
                    .then(
                        if (label != null) {
                            Modifier
                                // Merge semantics at the beginning of the modifier chain to ensure
                                // padding is considered part of the text field.
                                .semantics(mergeDescendants = true) {}
                                .padding(top = minimizedLabelHalfHeight())
                        } else {
                            Modifier
                        }
                    )
                    .defaultMinSize(
                        minWidth = OutlinedTextFieldDefaults.MinWidth,
                        minHeight = OutlinedTextFieldDefaults.MinHeight,
                    ),
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = mergedTextStyle,
            cursorBrush = SolidColor(colors.cursorColor(isError)),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            onTextLayout = onTextLayout,
            decorationBox =
                @Composable { innerTextField ->
                    OutlinedTextFieldDefaults.DecorationBox(
                        value = value.text,
                        visualTransformation = visualTransformation,
                        innerTextField = innerTextField,
                        placeholder = placeholder,
                        label = label,
                        leadingIcon = leadingIcon,
                        trailingIcon = trailingIcon,
                        prefix = prefix,
                        suffix = suffix,
                        supportingText = supportingText,
                        singleLine = singleLine,
                        enabled = enabled,
                        isError = isError,
                        interactionSource = interactionSource,
                        colors = colors,
                        container = {
                            OutlinedTextFieldDefaults.Container(
                                enabled = enabled,
                                isError = isError,
                                interactionSource = interactionSource,
                                colors = colors,
                                shape = shape,
                            )
                        },
                    )
                },
        )
    }
}

@Composable
internal fun minimizedLabelHalfHeight(): Dp {
    val compositionLocalValue = MaterialTheme.typography.bodySmall.lineHeight
    val fallbackValue = 16.0.sp
    val value = if (compositionLocalValue.isSp) compositionLocalValue else fallbackValue
    return with(LocalDensity.current) { value.toDp() / 2 }
}