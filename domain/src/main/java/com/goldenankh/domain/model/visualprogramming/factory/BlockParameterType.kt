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

package com.goldenankh.domain.model.visualprogramming.factory

sealed interface BlockParameterType {
    data object SineWaveIcon: BlockParameterType
    data object RectangleWaveIcon: BlockParameterType
    data object TriangleWaveIcon: BlockParameterType
    data object CustomWaveIcon: BlockParameterType
    data object NoiseWaveIcon: BlockParameterType

    data class PercentComponent(override val key: String): BlockParameterWithValue
    data class FloatComponent(override val key: String): BlockParameterWithValue
    data class DurationComponent(override val key: String): BlockParameterWithValue
    data class KeysComponent(override val key: String): BlockParameterWithValue
    data class CurveComponent(override val key: String): BlockParameterWithValue
}

sealed interface BlockParameterWithValue: BlockParameterType {
    val key: String
}