package ml.docilealligator.infinityforreddit.utils

import android.app.Activity
import android.content.DialogInterface
import android.view.View
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.slider.Slider
import com.google.android.material.textfield.TextInputEditText
import ml.docilealligator.infinityforreddit.R
import ml.docilealligator.infinityforreddit.adapters.MarkdownBottomBarRecyclerViewAdapter
import ml.docilealligator.infinityforreddit.extensions.getValidSelectionRange

fun bindEditTextWithItemClickListener(
    activity: Activity,
    textFieldValue: TextFieldValue,
    item: Int,
    onResult: (TextFieldValue) -> Unit
) {
    when (item) {
        MarkdownBottomBarRecyclerViewAdapter.BOLD -> {
            onResult(wrapWithMarkdown(textFieldValue, "**"))
        }

        MarkdownBottomBarRecyclerViewAdapter.ITALIC -> {
            onResult(wrapWithMarkdown(textFieldValue, "*"))
        }

        MarkdownBottomBarRecyclerViewAdapter.LINK -> {
            val dialogView: View =
                activity.layoutInflater.inflate(R.layout.dialog_insert_link, null)
            val textEditText: TextInputEditText =
                dialogView.findViewById(R.id.edit_text_insert_link_dialog)
            val linkEditText: TextInputEditText =
                dialogView.findViewById(R.id.edit_link_insert_link_dialog)

            val range = textFieldValue.getValidSelectionRange()
            if (range.last != range.first) {
                val currentSelection = textFieldValue.text.substring(range.first, range.last)
                textEditText.setText(currentSelection)
            }

            MaterialAlertDialogBuilder(activity, R.style.MaterialAlertDialogTheme)
                .setTitle(R.string.insert_link)
                .setView(dialogView)
                .setPositiveButton(
                    R.string.ok
                ) { _: DialogInterface?, _: Int ->
                    var text = textEditText.text.toString()
                    val link = linkEditText.text.toString()
                    if (text.isEmpty()) {
                        text = link
                    }
                    onResult(
                        textFieldValue.copy(
                            text = textFieldValue.text.replaceRange(
                                range.first,
                                range.last,
                                "[$text]($link)"
                            ),
                            selection = TextRange(range.first + "[$text]($link)".length)
                        )
                    )
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        MarkdownBottomBarRecyclerViewAdapter.STRIKE_THROUGH -> {
            onResult(wrapWithMarkdown(textFieldValue, "~~"))
        }

        MarkdownBottomBarRecyclerViewAdapter.SUPERSCRIPT -> {
            onResult(wrapWithMarkdown(textFieldValue, "^(", ")"))
        }

        MarkdownBottomBarRecyclerViewAdapter.HEADER -> {
            val dialogView: View =
                activity.layoutInflater.inflate(R.layout.dialog_select_header, null)
            val seekBar: Slider = dialogView.findViewById(R.id.seek_bar_dialog_select_header)
            MaterialAlertDialogBuilder(activity, R.style.MaterialAlertDialogTheme)
                .setTitle(R.string.select_header_size)
                .setView(dialogView)
                .setPositiveButton(
                    R.string.ok
                ) { _: DialogInterface?, _: Int ->
                    val range = textFieldValue.getValidSelectionRange()
                    val hashTags = when (seekBar.value.toInt()) {
                        1 -> "# "
                        2 -> "## "
                        3 -> "### "
                        4 -> "#### "
                        5 -> "##### "
                        else -> "###### "
                    }
                    if (range.last != range.first) {
                        val currentSelection = textFieldValue.text.substring(range.first, range.last)
                        onResult(
                            textFieldValue.copy(
                                text = textFieldValue.text.replaceRange(
                                    range.first,
                                    range.last,
                                    hashTags + currentSelection
                                ),
                                selection = TextRange(range.first + "$hashTags$currentSelection".length)
                            )
                        )
                    } else {
                        onResult(
                            textFieldValue.copy(
                                text = textFieldValue.text.replaceRange(
                                    range.first,
                                    range.last,
                                    hashTags
                                ),
                                selection = TextRange(range.first + hashTags.length)
                            )
                        )
                    }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        MarkdownBottomBarRecyclerViewAdapter.ORDERED_LIST -> {
            onResult(wrapWithMarkdown(textFieldValue, "1. ", ""))
        }

        MarkdownBottomBarRecyclerViewAdapter.UNORDERED_LIST -> {
            onResult(wrapWithMarkdown(textFieldValue, "*. ", ""))
        }

        MarkdownBottomBarRecyclerViewAdapter.SPOILER -> {
            onResult(wrapWithMarkdown(textFieldValue, ">!", "!<"))
        }

        MarkdownBottomBarRecyclerViewAdapter.QUOTE -> {
            onResult(wrapWithMarkdown(textFieldValue, "> ", "\n\n"))
        }

        MarkdownBottomBarRecyclerViewAdapter.CODE_BLOCK -> {
            onResult(wrapWithMarkdown(textFieldValue, "```\n", "\n```\n"))
        }
    }
}

private fun wrapWithMarkdown(
    textFieldValue: TextFieldValue,
    delimiter: String
): TextFieldValue {
    return wrapWithMarkdown(textFieldValue, delimiter, delimiter)
}

private fun wrapWithMarkdown(
    textFieldValue: TextFieldValue,
    openDelimiter: String,
    closeDelimiter: String
): TextFieldValue {
    val range = textFieldValue.getValidSelectionRange()
    return if (range.last != range.first) {
        val currentSelection = textFieldValue.text.subSequence(range.first, range.last).toString()
        textFieldValue.copy(
            text = textFieldValue.text.replaceRange(
                range.first,
                range.last,
                "$openDelimiter$currentSelection$closeDelimiter"
            ),
            selection = TextRange(range.last + openDelimiter.length + closeDelimiter.length)
        )
    } else {
        textFieldValue.copy(
            text = textFieldValue.text.replaceRange(
                range.first, range.last, "$openDelimiter$closeDelimiter"
            ),
            selection = TextRange(range.first + openDelimiter.length)
        )
    }
}