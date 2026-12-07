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

package com.goldenankh.data.repository

import com.goldenankh.data.entity.RGBColorEntity
import com.goldenankh.data.entity.SampleEntity
import com.goldenankh.domain.model.common.RGBColor
import com.goldenankh.domain.model.sample.Sample
import com.goldenankh.domain.model.sample.SampleIcon

internal fun SampleEntity.toDomain() = Sample(
    id = id,
    name = name,
    icon = SampleIcon.fromStorageValue(icon),
    color = with(color) { RGBColor(r, g, b) },
    program = program,
    durationSeconds = durationSeconds
)

internal fun Sample.toEntity() = SampleEntity(
    id = id,
    name = name,
    icon = icon?.id,
    color = with(color) { RGBColorEntity (r, g, b) },
    program = program,
    durationSeconds = durationSeconds
)