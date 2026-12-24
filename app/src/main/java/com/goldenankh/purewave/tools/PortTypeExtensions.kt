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

package com.goldenankh.purewave.tools

import androidx.annotation.StringRes
import com.goldenankh.domain.model.visualprogramming.PortType.*
import com.goldenankh.domain.model.visualprogramming.PortType
import com.goldenankh.purewave.R

val PortType.titleId: Int
    @StringRes
    get() = when(this) {
        WAVE -> R.string.wave
        KEYS -> R.string.keys
        PERCENT -> R.string.percent
        DURATION -> R.string.duration
        FLOAT -> R.string.float_res
        CURVE -> R.string.curve_res
        INITIAL_AMPLITUDE -> R.string.initial_amplitude
        MODULATION_WAVE -> R.string.modulation_wave
    }