/*
The MIT License

Copyright (c) 2026 DigitalWorldPure

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.
 */

package com.goldenankh.purewave.ui.components.overwritetextfield

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

@Composable
fun OverwriteTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    maxLength: Int,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    removeLeadingZeros: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            onValueChange(
                processOverwrite(
                    oldValue = value,
                    newValue = newValue,
                    maxLength = maxLength,
                    removeLeadingZeros = removeLeadingZeros
                )
            )
        },
        modifier = modifier,
        label = label,
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        )
    )
}

private fun processOverwrite(
    oldValue: TextFieldValue,
    newValue: TextFieldValue,
    maxLength: Int,
    removeLeadingZeros: Boolean = false
): TextFieldValue {
    val oldText = oldValue.text
    val newText = newValue.text.filter(Char::isDigit)

    // If length is available use standard text writing
    if (newText.length <= maxLength) {
        val normalizedText = if (removeLeadingZeros) {
            newText.trimStart('0').ifEmpty { "" }
        } else {
            newText
        }
        return newValue.copy(
            text = normalizedText,
            selection = TextRange(
                newValue.selection.start.coerceIn(0, newText.length),
                newValue.selection.end.coerceIn(0, newText.length)
            )
        )
    }

    // If the field is not filled, restrict paste text
    if (oldText.length < maxLength) {
        val text = newText.take(maxLength)

        return TextFieldValue(
            text = text,
            selection = TextRange(
                newValue.selection.start.coerceIn(0, text.length)
            )
        )
    }

    // Finding changed part between old and new text
    var prefix = 0

    while (
        prefix < oldText.length &&
        prefix < newText.length &&
        oldText[prefix] == newText[prefix]
    ) {
        prefix++
    }

    var suffix = 0

    while (
        suffix < oldText.length - prefix &&
        suffix < newText.length - prefix &&
        oldText[oldText.lastIndex - suffix] ==
        newText[newText.lastIndex - suffix]
    ) {
        suffix++
    }

    val removedCount = oldText.length - prefix - suffix
    val inserted = newText.substring(
        prefix,
        newText.length - suffix
    )

    // Selected part replaced by standard method
    if (removedCount > 0) {
        val text = newText.take(maxLength)

        return TextFieldValue(
            text = text,
            selection = TextRange(
                newValue.selection.start.coerceIn(0, text.length)
            )
        )
    }

    // Insert by overwriting
    val overwriteCount = minOf(
        inserted.length,
        oldText.length - prefix
    )

    if (overwriteCount <= 0) {
        return oldValue
    }

    val text = buildString {
        append(oldText.take(prefix))
        append(inserted.take(overwriteCount))
        append(oldText.drop(prefix + overwriteCount))
    }

    return TextFieldValue(
        text = text,
        selection = TextRange(prefix + overwriteCount)
    )
}
