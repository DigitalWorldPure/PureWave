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

import com.goldenankh.domain.model.visualprogramming.BlockDefinition
import com.goldenankh.domain.model.visualprogramming.BlockGroup
import com.goldenankh.domain.model.visualprogramming.BlockType
import com.goldenankh.domain.model.visualprogramming.PortDefinition
import com.goldenankh.domain.model.visualprogramming.PortConnectionType
import com.goldenankh.domain.model.visualprogramming.PortConnectionType.*
import com.goldenankh.domain.model.visualprogramming.PortDirection.*
import com.goldenankh.domain.model.visualprogramming.PortType
import com.goldenankh.domain.model.visualprogramming.factory.BlockParameterType.*
import javax.inject.Inject

class BlockCatalogImpl @Inject constructor(): BlockCatalog {
    private fun input(id: String, type: PortType, connectionType: PortConnectionType) = PortDefinition(id, type, connectionType, INPUT)
    private fun output(id: String, type: PortType, connectionType: PortConnectionType) = PortDefinition(id, type, connectionType, OUTPUT)

    private val factories: List<BlockFactory> = listOf(
        DefinitionFactory(BlockDefinition(BlockType.OUTPUT, BlockGroup.SYSTEM, inputs = listOf(input("wave", PortType.WAVE, WAVE), input("duration", PortType.DURATION, DURATION)), isProtected = true)),
        DefinitionFactory(BlockDefinition(BlockType.RECTANGLE_WAVE, BlockGroup.SOURCE_WAVES, outputs = listOf(output("wave", PortType.WAVE, SOURCE_WAVE)), parameters = listOf(RectangleWaveIcon))),
        DefinitionFactory(BlockDefinition(BlockType.SINE_WAVE, BlockGroup.SOURCE_WAVES, outputs = listOf(output("wave", PortType.WAVE, SOURCE_WAVE)), parameters = listOf(SineWaveIcon))),
        DefinitionFactory(BlockDefinition(BlockType.TRIANGLE_WAVE, BlockGroup.SOURCE_WAVES, outputs = listOf(output("wave", PortType.WAVE, SOURCE_WAVE)), parameters = listOf(TriangleWaveIcon))),
        DefinitionFactory(BlockDefinition(BlockType.CUSTOM_WAVE, BlockGroup.SOURCE_WAVES, outputs = listOf(output("wave", PortType.WAVE, SOURCE_WAVE)), parameters = listOf(CustomWaveIcon))),
        DefinitionFactory(BlockDefinition(BlockType.NOISE_WAVE, BlockGroup.SOURCE_WAVES, outputs = listOf(output("wave", PortType.WAVE, SOURCE_WAVE)), parameters = listOf(NoiseWaveIcon))),
        DefinitionFactory(BlockDefinition(BlockType.WAVE_FROM_FILE, BlockGroup.SOURCE_WAVES, outputs = listOf(output("wave", PortType.WAVE, SOURCE_WAVE)))),
        DefinitionFactory(BlockDefinition(BlockType.WAVE_GENERATOR, BlockGroup.GENERATORS, inputs = listOf(input("source", PortType.WAVE, SOURCE_WAVE), input("amplitude", PortType.INITIAL_AMPLITUDE, PERCENT)), outputs = listOf(output("wave", PortType.WAVE, WAVE)))),
        DefinitionFactory(BlockDefinition(BlockType.APPLY_KEYS, BlockGroup.WAVE_EFFECTS, inputs = listOf(input("wave", PortType.WAVE, WAVE), input("keys", PortType.KEYS, KEYS)), outputs = listOf(output("wave", PortType.WAVE, WAVE), output("duration", PortType.DURATION, FLOAT)))),
        DefinitionFactory(BlockDefinition(BlockType.FLOAT, BlockGroup.VALUES, outputs = listOf(output("value", PortType.FLOAT, FLOAT)), parameters = listOf(FloatComponent("float")))),
        DefinitionFactory(BlockDefinition(BlockType.PERCENT, BlockGroup.VALUES, outputs = listOf(output("value", PortType.PERCENT, PERCENT)), parameters = listOf(PercentComponent("percent")))),
        DefinitionFactory(BlockDefinition(BlockType.DURATION, BlockGroup.VALUES, outputs = listOf(output("value", PortType.DURATION, DURATION)), parameters = listOf(DurationComponent("duration")))),
        DefinitionFactory(BlockDefinition(BlockType.KEYS, BlockGroup.VALUES, outputs = listOf(output("value", PortType.KEYS, KEYS)), parameters = listOf(KeysComponent("Keys")))),
        DefinitionFactory(BlockDefinition(BlockType.CURVE, BlockGroup.VALUES, outputs = listOf(output("value", PortType.CURVE, CURVE)), parameters = listOf(CurveComponent("Curve")))),
        DefinitionFactory(BlockDefinition(BlockType.SPEED_BY_PERCENT, BlockGroup.WAVE_EFFECTS, inputs = listOf(input("wave", PortType.WAVE, WAVE), input("percent", PortType.PERCENT, PERCENT)), outputs = listOf(output("wave_out", PortType.WAVE, WAVE)))),
        DefinitionFactory(BlockDefinition(BlockType.FREQUENCY_MODULATION, BlockGroup.WAVE_EFFECTS, inputs = listOf(input("carrier", PortType.WAVE, WAVE), input("modulator", PortType.MODULATION_WAVE, WAVE)), outputs = listOf(output("wave", PortType.WAVE, WAVE)))),
        DefinitionFactory(BlockDefinition(BlockType.SPEED_BY_CURVE, BlockGroup.WAVE_EFFECTS, inputs = listOf(input("wave", PortType.WAVE, WAVE), input("curve", PortType.CURVE, CURVE)), outputs = listOf(output("wave", PortType.WAVE, WAVE))))
    )

    // Blocks that a user can add to the graph
    override val userBlocks: List<BlockFactory> = factories.filterNot { it.definition.isProtected }
    // An output that is already added by default
    override val initialOutput: BlockFactory = factories.first { it.definition.type == BlockType.OUTPUT }
}