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

package com.goldenankh.purewave.ui.components.numeric

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.RoundingMode

@Composable
fun NumericValueField(value: String, onChange: (String) -> Unit, suffix: String, allowDecimal: Boolean, formatTwoDecimals: Boolean = false) {
    Row(Modifier.border(1.dp, Color(0xFF999999), RoundedCornerShape(14.dp)).padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(
            value = value,
            onValueChange = { raw ->
                val normalized = raw.replace(',', '.')
                val filtered = buildString {
                    normalized.forEachIndexed { index, char ->
                        when {
                            char.isDigit() -> append(char)
                            allowDecimal && char == '.' && !contains('.') -> append(char)
                            char == '-' && index == 0 -> append(char)
                        }
                    }
                }
                val dot = filtered.indexOf('.')
                val limited = if (allowDecimal && dot >= 0) filtered.take(dot + 3) else filtered
                onChange(limited)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = Color.Black),
            modifier = Modifier.widthIn(min = 16.dp, max = 54.dp).then(
                if (formatTwoDecimals) Modifier.onFocusChanged { state ->
                    if (!state.isFocused) value.toBigDecimalOrNull()?.let { number -> onChange(number.setScale(2, RoundingMode.HALF_UP).toPlainString()) }
                } else Modifier
            )
        )
        if (suffix.isNotEmpty()) Text(" $suffix", fontSize = 11.sp)
    }
}