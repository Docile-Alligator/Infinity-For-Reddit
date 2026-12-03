package ml.docilealligator.infinityforreddit.customviews.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign

@Composable
fun CustomTextField(
    modifier: Modifier = Modifier,
    state: TextFieldState,
    placeholder: String,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default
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
        lineLimits = lineLimits,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(LocalAppTheme.current.primaryTextColor),
            unfocusedTextColor = Color(LocalAppTheme.current.primaryTextColor),
            focusedBorderColor = Color(LocalAppTheme.current.primaryTextColor),
            unfocusedBorderColor = Color(LocalAppTheme.current.secondaryTextColor),
            cursorColor = Color(LocalAppTheme.current.colorPrimary)
        )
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