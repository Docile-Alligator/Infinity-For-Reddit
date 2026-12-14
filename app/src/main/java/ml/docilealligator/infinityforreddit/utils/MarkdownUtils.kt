package ml.docilealligator.infinityforreddit.utils

import android.R.attr.end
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
import ml.docilealligator.infinityforreddit.extensions.getSelectionEnd
import ml.docilealligator.infinityforreddit.extensions.getSelectionStart
import ml.docilealligator.infinityforreddit.extensions.getValidSelectionRange
import kotlin.math.max
import kotlin.math.min

fun bindEditTextWithItemClickListener(
    activity: Activity,
    textFieldValue: TextFieldValue,
    item: Int
): TextFieldValue {
    when (item) {
        MarkdownBottomBarRecyclerViewAdapter.BOLD -> {
            /*val range = textFieldValue.getValidSelectionRange()
            return if (range.last != range.first) {
                val currentSelection = textFieldValue.text.subSequence(range.first, range.last).toString()
                textFieldValue.copy(
                    text = textFieldValue.text.replaceRange(
                        range.first,
                        range.last,
                        "**$currentSelection**"
                    ),
                    selection = TextRange(range.last + "****".length)
                )
            } else {
                textFieldValue.copy(
                    text = textFieldValue.text.replaceRange(
                        range.first, range.last, "****"
                    ),
                    selection = TextRange(range.first + "**".length)
                )
            }*/
            return wrapWithMarkdown(activity, textFieldValue, "**")
        }

        MarkdownBottomBarRecyclerViewAdapter.ITALIC -> {
            /*val start = Math.max(textFieldValue.getSelectionStart(), 0)
            val end = Math.max(textFieldValue.getSelectionEnd(), 0)
            if (end != start) {
                val currentSelection = textFieldValue.text.subSequence(start, end).toString()
                textFieldValue.text.replace(
                    min(start, end), max(start, end),
                    "*" + currentSelection + "*", 0, "**".length + currentSelection.length
                )
            } else {
                textFieldValue.text.replace(
                    start, end,
                    "**", 0, "**".length
                )
                textFieldValue.setSelection(start + "*".length)
            }*/
            return wrapWithMarkdown(activity, textFieldValue, "*")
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
        }

        MarkdownBottomBarRecyclerViewAdapter.STRIKE_THROUGH -> {
            val start = Math.max(textFieldValue.getSelectionStart(), 0)
            val end = Math.max(textFieldValue.getSelectionEnd(), 0)
            if (end != start) {
                val currentSelection = textFieldValue.text.subSequence(start, end).toString()
                textFieldValue.text.replace(
                    min(start, end), max(start, end),
                    "~~" + currentSelection + "~~", 0, "~~~~".length + currentSelection.length
                )
            } else {
                textFieldValue.text.replace(
                    start, end,
                    "~~~~", 0, "~~~~".length
                )
                textFieldValue.setSelection(start + "~~".length)
            }
        }

        MarkdownBottomBarRecyclerViewAdapter.SUPERSCRIPT -> {
            val start = Math.max(textFieldValue.getSelectionStart(), 0)
            val end = Math.max(textFieldValue.getSelectionEnd(), 0)
            if (end != start) {
                val currentSelection = textFieldValue.text.subSequence(start, end).toString()
                textFieldValue.text.replace(
                    min(start, end), max(start, end),
                    "^(" + currentSelection + ")", 0, "^()".length + currentSelection.length
                )
            } else {
                textFieldValue.text.replace(
                    start, end,
                    "^()", 0, "^()".length
                )
                textFieldValue.setSelection(start + "^(".length)
            }
        }

        MarkdownBottomBarRecyclerViewAdapter.HEADER -> {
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
        }

        MarkdownBottomBarRecyclerViewAdapter.ORDERED_LIST -> {
            val start = Math.max(textFieldValue.getSelectionStart(), 0)
            val end = Math.max(textFieldValue.getSelectionEnd(), 0)
            if (end != start) {
                val currentSelection = textFieldValue.text.subSequence(start, end).toString()
                textFieldValue.text.replace(
                    min(start, end), max(start, end),
                    "1. " + currentSelection, 0, "1. ".length + currentSelection.length
                )
            } else {
                textFieldValue.text.replace(
                    start, end,
                    "1. ", 0, "1. ".length
                )
            }
        }

        MarkdownBottomBarRecyclerViewAdapter.UNORDERED_LIST -> {
            val start = Math.max(textFieldValue.getSelectionStart(), 0)
            val end = Math.max(textFieldValue.getSelectionEnd(), 0)
            if (end != start) {
                val currentSelection = textFieldValue.text.subSequence(start, end).toString()
                textFieldValue.text.replace(
                    min(start, end), max(start, end),
                    "* " + currentSelection, 0, "* ".length + currentSelection.length
                )
            } else {
                textFieldValue.text.replace(
                    start, end,
                    "* ", 0, "* ".length
                )
            }
        }

        MarkdownBottomBarRecyclerViewAdapter.SPOILER -> {
            val start = Math.max(textFieldValue.getSelectionStart(), 0)
            val end = Math.max(textFieldValue.getSelectionEnd(), 0)
            if (end != start) {
                val currentSelection = textFieldValue.text.subSequence(start, end).toString()
                textFieldValue.text.replace(
                    min(start, end), max(start, end),
                    ">!" + currentSelection + "!<", 0, ">!!<".length + currentSelection.length
                )
            } else {
                textFieldValue.text.replace(
                    start, end,
                    ">!!<", 0, ">!!<".length
                )
                textFieldValue.setSelection(start + ">!".length)
            }
        }

        MarkdownBottomBarRecyclerViewAdapter.QUOTE -> {
            val start = Math.max(textFieldValue.getSelectionStart(), 0)
            val end = Math.max(textFieldValue.getSelectionEnd(), 0)
            if (end != start) {
                val currentSelection = textFieldValue.text.subSequence(start, end).toString()
                textFieldValue.text.replace(
                    min(start, end), max(start, end),
                    "> " + currentSelection + "\n\n", 0, "> \n\n".length + currentSelection.length
                )
            } else {
                textFieldValue.text.replace(
                    start, end,
                    "> \n\n", 0, "> \n\n".length
                )
                textFieldValue.setSelection(start + "> ".length)
            }
        }

        MarkdownBottomBarRecyclerViewAdapter.CODE_BLOCK -> {
            val start = Math.max(textFieldValue.getSelectionStart(), 0)
            val end = Math.max(textFieldValue.getSelectionEnd(), 0)
            if (end != start) {
                val currentSelection = textFieldValue.text.subSequence(start, end).toString()
                textFieldValue.text.replace(
                    min(start, end),
                    max(start, end),
                    "```\n" + currentSelection + "\n```\n",
                    0,
                    "```\n\n```\n".length + currentSelection.length
                )
            } else {
                textFieldValue.text.replace(
                    start, end,
                    "```\n\n```\n", 0, "```\n\n```\n".length
                )
                textFieldValue.setSelection(start + "```\n".length)
            }
        }*/
    }

    return textFieldValue
}

private fun wrapWithMarkdown(
    activity: Activity,
    textFieldValue: TextFieldValue,
    syntax: String
): TextFieldValue {
    val range = textFieldValue.getValidSelectionRange()
    return if (range.last != range.first) {
        val currentSelection = textFieldValue.text.subSequence(range.first, range.last).toString()
        textFieldValue.copy(
            text = textFieldValue.text.replaceRange(
                range.first,
                range.last,
                "$syntax$currentSelection$syntax"
            ),
            selection = TextRange(range.last + syntax.length * 2)
        )
    } else {
        textFieldValue.copy(
            text = textFieldValue.text.replaceRange(
                range.first, range.last, "$syntax$syntax"
            ),
            selection = TextRange(range.first + syntax.length)
        )
    }
}