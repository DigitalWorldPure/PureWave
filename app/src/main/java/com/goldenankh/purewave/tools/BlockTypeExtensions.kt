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
import com.goldenankh.domain.model.visualprogramming.BlockType
import com.goldenankh.purewave.R

val BlockType.titleId: Int
    @StringRes
    get() = when(this) {
        BlockType.OUTPUT -> R.string.block_type_output
        BlockType.RECTANGLE_WAVE -> R.string.block_type_rectangle_wave
        BlockType.SINE_WAVE -> R.string.block_type_sine_wave
        BlockType.TRIANGLE_WAVE -> R.string.block_type_triangle_wave
        BlockType.CUSTOM_WAVE -> R.string.block_type_custom_wave
        BlockType.NOISE_WAVE -> R.string.block_type_noise_wave
        BlockType.WAVE_FROM_FILE -> R.string.block_type_wave_from_file
        BlockType.WAVE_GENERATOR -> R.string.block_type_wave_generator
        BlockType.APPLY_KEYS -> R.string.block_type_apply_keys
        BlockType.FLOAT -> R.string.block_type_float
        BlockType.PERCENT -> R.string.block_type_percent
        BlockType.DURATION -> R.string.block_type_duration
        BlockType.KEYS -> R.string.block_type_keys
        BlockType.CURVE -> R.string.block_type_curve
        BlockType.SPEED_BY_PERCENT -> R.string.block_type_speed_by_percent
        BlockType.SPEED_BY_CURVE -> R.string.block_type_speed_by_curve
        BlockType.FREQUENCY_MODULATION -> R.string.block_type_frequency_modulation
    }