package ml.docilealligator.infinityforreddit.utils

import android.app.Activity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import ml.docilealligator.infinityforreddit.adapters.MarkdownBottomBarRecyclerViewAdapter
import ml.docilealligator.infinityforreddit.extensions.getValidSelectionRange

fun bindEditTextWithItemClickListener(
    activity: Activity,
    textFieldValue: TextFieldValue,
    item: Int
): TextFieldValue {
    when (item) {
        MarkdownBottomBarRecyclerViewAdapter.BOLD -> {
            return wrapWithMarkdown(textFieldValue, "**")
        }

        MarkdownBottomBarRecyclerViewAdapter.ITALIC -> {
            return wrapWithMarkdown(textFieldValue, "*")
        }

        /*MarkdownBottomBarRecyclerViewAdapter.LINK -> {
            val dialogView: View =
                activity.getLayoutInflater().inflate(R.layout.dialog_insert_link, null)
            val textEditText =
                dialogView.findViewById<TextInputEditText?>(R.id.edit_text_insert_link_dialog)
            val linkEditText =
                dialogView.findViewById<TextInputEditText?>(R.id.edit_link_insert_link_dialog)

            val start = Math.max(textFieldValue.getSelectionStart(), 0)
            val end = Math.max(textFieldValue.getSelectionEnd(), 0)
            if (end != start) {
                val currentSelection: String? =
                    textFieldValue.text.subSequence(start, end).toString()
                textEditText.setText(currentSelection)
            }

            MaterialAlertDialogBuilder(activity, R.style.MaterialAlertDialogTheme)
                .setTitle(R.string.insert_link)
                .setView(dialogView)
                .setPositiveButton(
                    R.string.ok,
                    DialogInterface.OnClickListener { editTextDialogInterface: DialogInterface?, i1: Int ->
                        var text = textEditText.text.toString()
                        val link = linkEditText.text.toString()
                        if (text == "") {
                            text = link
                        }
                        textFieldValue.text.replace(
                            min(start, end),
                            max(start, end),
                            "[" + text + "](" + link + ")",
                            0,
                            "[]()".length + text.length + link.length
                        )
                    })
                .setNegativeButton(R.string.cancel, null)
                .show()
        }*/

        MarkdownBottomBarRecyclerViewAdapter.STRIKE_THROUGH -> {
            return wrapWithMarkdown(textFieldValue, "~~")
        }

        MarkdownBottomBarRecyclerViewAdapter.SUPERSCRIPT -> {
            return wrapWithMarkdown(textFieldValue, "^(", ")")
        }

        /*MarkdownBottomBarRecyclerViewAdapter.HEADER -> {
            val dialogView: View =
                activity.getLayoutInflater().inflate(R.layout.dialog_select_header, null)
            val seekBar = dialogView.findViewById<Slider?>(R.id.seek_bar_dialog_select_header)
            MaterialAlertDialogBuilder(activity, R.style.MaterialAlertDialogTheme)
                .setTitle(R.string.select_header_size)
                .setView(dialogView)
                .setPositiveButton(
                    R.string.ok,
                    DialogInterface.OnClickListener { editTextDialogInterface: DialogInterface?, i1: Int ->
                        val start = Math.max(textFieldValue.getSelectionStart(), 0)
                        val end = Math.max(textFieldValue.getSelectionEnd(), 0)
                        val hashTags: String?
                        when (seekBar.getValue().toInt()) {
                            1 -> hashTags = "# "
                            2 -> hashTags = "## "
                            3 -> hashTags = "### "
                            4 -> hashTags = "#### "
                            5 -> hashTags = "##### "
                            else -> hashTags = "###### "
                        }
                        if (end != start) {
                            val currentSelection =
                                textFieldValue.text.subSequence(start, end).toString()
                            textFieldValue.text.replace(
                                min(start, end),
                                max(start, end),
                                hashTags + currentSelection,
                                0,
                                hashTags.length + currentSelection.length
                            )
                        } else {
                            textFieldValue.text.replace(
                                start, end,
                                hashTags, 0, hashTags.length
                            )
                        }
                    })
                .setNegativeButton(R.string.cancel, null)
                .show()
        }*/

        MarkdownBottomBarRecyclerViewAdapter.ORDERED_LIST -> {
            return wrapWithMarkdown(textFieldValue, "1. ", "")
        }

        MarkdownBottomBarRecyclerViewAdapter.UNORDERED_LIST -> {
            return wrapWithMarkdown(textFieldValue, "*. ", "")
        }

        MarkdownBottomBarRecyclerViewAdapter.SPOILER -> {
            return wrapWithMarkdown(textFieldValue, ">!", "!<")
        }

        MarkdownBottomBarRecyclerViewAdapter.QUOTE -> {
            return wrapWithMarkdown(textFieldValue, "> ", "\n\n")
        }

        MarkdownBottomBarRecyclerViewAdapter.CODE_BLOCK -> {
            return wrapWithMarkdown(textFieldValue, "```\n", "\n```\n")
        }
    }

    return textFieldValue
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