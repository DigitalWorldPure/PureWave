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

package com.goldenankh.purewave.ui.components.uistate.samples

import com.goldenankh.domain.model.visualprogramming.GraphBlock
import com.goldenankh.domain.model.visualprogramming.GraphConnection
import com.goldenankh.domain.model.visualprogramming.factory.BlockCatalog
import com.goldenankh.domain.model.visualprogramming.factory.BlockFactory

data class VisualProgrammingUiState(
    val blocks: List<GraphBlock> = listOf(
        BlockCatalog.initialOutput.create("output-0", 90f, 190f)
    ),
    val connections: List<GraphConnection> = emptyList(),
    val groups: Map<String, List<BlockFactory>> = mapOf()
)