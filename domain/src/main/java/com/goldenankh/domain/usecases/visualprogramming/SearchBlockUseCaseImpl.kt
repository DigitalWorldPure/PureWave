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

package com.goldenankh.domain.usecases.visualprogramming

import com.goldenankh.domain.model.visualprogramming.factory.BlockCatalog
import com.goldenankh.domain.model.visualprogramming.provider.BlockNameProvider
import com.goldenankh.domain.model.visualprogramming.provider.GroupNameProvider
import com.goldenankh.domain.model.visualprogramming.factory.BlockFactory
import javax.inject.Inject

class SearchBlockUseCaseImpl @Inject constructor(
    private val groupNameProvider: GroupNameProvider,
    private val blockNameProvider: BlockNameProvider,
    private val catalog: BlockCatalog
): SearchBlockUseCase {
    override suspend fun search(query: String): Map<String, List<BlockFactory>> = catalog.userBlocks
        .filter { query.isBlank() || blockNameProvider.getName(it.definition.type).contains(query, ignoreCase = true) || groupNameProvider.getName(it.definition.group).contains(query, ignoreCase = true) }
        .groupBy { groupNameProvider.getName(it.definition.group) }
}