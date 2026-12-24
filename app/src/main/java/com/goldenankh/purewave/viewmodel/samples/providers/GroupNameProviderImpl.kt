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

package com.goldenankh.purewave.viewmodel.samples.providers

import android.content.Context
import com.goldenankh.domain.model.visualprogramming.BlockGroup
import com.goldenankh.domain.model.visualprogramming.provider.GroupNameProvider
import com.goldenankh.purewave.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class GroupNameProviderImpl @Inject constructor(
    @ApplicationContext private val context: Context
): GroupNameProvider {
    override fun getName(group: BlockGroup): String =
        context.getString(when(group) {
            BlockGroup.SYSTEM -> R.string.block_group_system
            BlockGroup.SOURCE_WAVES -> R.string.block_group_source_waves
            BlockGroup.GENERATORS -> R.string.block_group_generators
            BlockGroup.WAVE_EFFECTS -> R.string.block_group_wave_effects
            BlockGroup.VALUES -> R.string.block_group_values
        })

}