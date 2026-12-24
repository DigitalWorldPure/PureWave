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

package com.goldenankh.purewave.ui.components.duration

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import com.goldenankh.purewave.ui.components.overwritetextfield.OverwriteTextField


private data class DurationParts(
    val minutes: TextFieldValue = TextFieldValue("0"),
    val seconds: TextFieldValue = TextFieldValue("00"),
    val milliseconds: TextFieldValue = TextFieldValue("000")
)

@Composable
fun DurationTextField(
    value: Long,
    onValueChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    var parts by remember {
        mutableStateOf(decodeDuration(value))
    }

    LaunchedEffect(value) {
        if (encodeDuration(parts) != value) {
            parts = decodeDuration(value)
        }
    }

    fun update(newParts: DurationParts) {
        parts = newParts
        encodeDuration(newParts)?.let(onValueChange)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OverwriteTextField(
            value = parts.minutes,
            onValueChange = {
                update(parts.copy(minutes = it))
            },
            maxLength = 15,
            modifier = Modifier.weight(1f),
            label = { Text("min") },
            isError = isError,
            removeLeadingZeros = true
        )

        Text(" : ")

        OverwriteTextField(
            value = parts.seconds,
            onValueChange = {
                update(parts.copy(seconds = it))
            },
            maxLength = 2,
            modifier = Modifier.weight(1f),
            label = { Text("sec") },
            isError = isError ||
                    (parts.seconds.text.toIntOrNull() ?: 0) > 59
        )

        Text(" : ")

        OverwriteTextField(
            value = parts.milliseconds,
            onValueChange = {
                update(parts.copy(milliseconds = it))
            },
            maxLength = 3,
            modifier = Modifier.weight(1f),
            label = { Text("ms") },
            isError = isError
        )
    }
}

private fun decodeDuration(value: Long): DurationParts {
    if (value < 0L) return DurationParts()

    return DurationParts(
        minutes = TextFieldValue(
            (value / 100_000L).toString()
        ),
        seconds = TextFieldValue(
            ((value / 1_000L) % 100L).toString().padStart(2, '0')
        ),
        milliseconds = TextFieldValue(
            (value % 1_000L).toString().padStart(3, '0')
        )
    )
}

private fun encodeDuration(parts: DurationParts): Long? {
    val minutes = parts.minutes.text.toLongOrNull() ?: return null
    val seconds = parts.seconds.text.toLongOrNull() ?: return null
    val milliseconds = parts.milliseconds.text.toLongOrNull() ?: return null

    if (seconds !in 0L..59L || milliseconds !in 0L..999L) {
        return null
    }

    val remainder = seconds * 1_000L + milliseconds

    if (minutes > (Long.MAX_VALUE - remainder) / 100_000L) {
        return null
    }

    return minutes * 100_000L + remainder
}
