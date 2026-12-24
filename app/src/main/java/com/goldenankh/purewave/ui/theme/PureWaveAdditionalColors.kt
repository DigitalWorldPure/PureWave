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

package com.goldenankh.purewave.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class PureWaveAdditionalColors (
    val trackHeaderBorderColor: Color,
    val trackHeaderBackgroundColor: Color,
    val playbackIndicatorColor: Color,
    val playbackDotColor: Color,
    val logoGradientTopColor: Color,
    val logoGradientBottomColor: Color,
    val dropIndicatorColor: Color,
    val dropIndicatorBorderColor: Color,
    val scaleBorderColor: Color,
    val drawerDividerColor: Color,
    val visualProgramBackground: Color
)

fun defaultAdditionalColors() = PureWaveAdditionalColors(
    trackHeaderBorderColor = Color.Black,
    logoGradientTopColor = LogoGradientTopColor,
    logoGradientBottomColor = LogoGradientBottomColor,
    trackHeaderBackgroundColor = Color.Unspecified,
    playbackIndicatorColor = Color.Unspecified,
    playbackDotColor = Color.Unspecified,
    dropIndicatorColor = Color.Unspecified,
    dropIndicatorBorderColor = Color.Unspecified,
    scaleBorderColor = Color.Unspecified,
    drawerDividerColor = Color.White,
    visualProgramBackground = Color.Unspecified
)