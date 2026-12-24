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

package com.goldenankh.purewave.ui.components.visualprogramming

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.layout.LazyLayout
import androidx.compose.foundation.lazy.layout.LazyLayoutItemProvider
import androidx.compose.runtime.*
import androidx.compose.runtime.withFrameNanos
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.goldenankh.domain.model.visualprogramming.PortAnchor
import com.goldenankh.domain.model.visualprogramming.PortDirection
import com.goldenankh.domain.model.visualprogramming.factory.BlockFactory
import com.goldenankh.purewave.ui.components.uistate.samples.VisualProgrammingUiState
import com.goldenankh.purewave.ui.theme.PureWaveTheme
import com.goldenankh.purewave.viewmodel.samples.VisualProgrammingViewModelImpl
import kotlin.math.max
import kotlin.math.roundToInt
import com.goldenankh.purewave.ui.tools.detectZoomGestures
import com.goldenankh.purewave.viewmodel.samples.VisualProgrammingViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalFoundationApi::class)
@Composable
@Suppress("DEPRECATION")
fun VisualProgrammingGraph(
    modifier: Modifier = Modifier,
    viewModel: VisualProgrammingViewModel = hiltViewModel<VisualProgrammingViewModelImpl>()
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val uiState by viewModel.uiState.collectAsState()
    val blocks = uiState.blocks
    val connections = uiState.connections
    val groups = uiState.groups
    var addDialogAt by remember { mutableStateOf<Offset?>(null) }
    var search by remember { mutableStateOf("") }
    var draggingBlockId by remember { mutableStateOf<String?>(null) }
    var dragPointer by remember { mutableStateOf<Offset?>(null) }
    var wireDragPointer by remember { mutableStateOf<Offset?>(null) }
    var viewportCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var draft by remember { mutableStateOf<Offset?>(null) }
    var draftSource by remember { mutableStateOf<PortAnchor?>(null) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var scrollX by remember { mutableFloatStateOf(0f) }
    var scrollY by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }

    val maxScrollX = (Parameters.WORLD_WIDTH_DP * density * zoom - viewportSize.width).coerceAtLeast(0f)
    val maxScrollY = (Parameters.WORLD_HEIGHT_DP * density * zoom - viewportSize.height).coerceAtLeast(0f)
    val scroll2DState = rememberScrollable2DState { delta ->
        val oldX = scrollX
        val oldY = scrollY
        scrollX = (oldX - delta.x).coerceIn(0f, maxScrollX)
        scrollY = (oldY - delta.y).coerceIn(0f, maxScrollY)
        Offset(oldX - scrollX, oldY - scrollY)
    }

    val anchors = remember(blocks) { blocks.flatMap { block ->
        val inputs = block.definition.inputs.mapIndexed { index, port ->
            PortAnchor(block.id, port, block.position + Offset(Parameters.PORT_SIZE / 2, Parameters.HEADER_HEIGHT + index * Parameters.PORT_ROW_HEIGHT + Parameters.PORT_ROW_HEIGHT / 2))
        }
        val outputs = block.definition.outputs.mapIndexed { index, port ->
            val parameter = block.definition.parameters.getOrNull(index)
            val portRowHeight = if (parameter == null) Parameters.PORT_ROW_HEIGHT else Parameters.PORT_PARAMETER_ROW_HEIGHT
            PortAnchor(block.id, port, block.position + Offset(Parameters.NODE_WIDTH - Parameters.PORT_SIZE / 2, Parameters.HEADER_HEIGHT + index * portRowHeight + portRowHeight / 2))
        }
        inputs + outputs
    } }

    // Automatically scroll the workspace while dragging either a block or a wire.
    // The dragged object is compensated in world coordinates so it stays under the stationary pointer.
    LaunchedEffect(draggingBlockId, draftSource, zoom, viewportSize) {
        var previousFrame = 0L
        while (draggingBlockId != null || draftSource != null) {
            var frameTime = 0L
            withFrameNanos { frameTime = it }

            val blockId = draggingBlockId
            val pointer = if (blockId != null) dragPointer else wireDragPointer
            if (pointer == null || viewportSize == IntSize.Zero) continue

            val deltaSeconds = if (previousFrame == 0L) 0f
            else ((frameTime - previousFrame) / 1_000_000_000f).coerceAtMost(0.05f)
            previousFrame = frameTime

            val oldX = scrollX
            val oldY = scrollY
            val newX = (oldX + edgeVelocity(pointer.x, viewportSize.width, density) * deltaSeconds).coerceIn(0f, maxScrollX)
            val newY = (oldY + edgeVelocity(pointer.y, viewportSize.height, density) * deltaSeconds).coerceIn(0f, maxScrollY)

            if (newX != oldX || newY != oldY) {
                scrollX = newX
                scrollY = newY
                val scale = density * zoom
                val worldCompensation = Offset((newX - oldX) / scale, (newY - oldY) / scale)
                if (blockId != null) {
                    viewModel.moveBlockBy(blockId, worldCompensation)
                } else {
                    draft = (draft ?: draftSource?.position ?: Offset.Zero) + worldCompensation
                }
            }
        }
    }

    fun finishWire(position: Offset) {
        // A wire always starts at an OUTPUT and ends at an INPUT.
        val source = draftSource ?: return
        val target = anchors
            .asSequence()
            .filter { it.port.direction == PortDirection.INPUT }
            .minByOrNull { (it.position - position).getDistance() }

        if (target != null &&
            target.port.connectionType == source.port.connectionType &&
            target.blockId != source.blockId &&
            (target.position - position).getDistance() <= 38f
        ) {
            // One incoming connection per input. Reconnecting replaces the old one.
            viewModel.connect(source, target)
        }
        if (target?.blockId != source.blockId) {
            draft = null
            draftSource = null
        }
    }

    fun removeInputConnection(blockId: String, portId: String) {
        viewModel.removeInputConnection(blockId, portId)
    }

    val itemProvider = remember(blocks, connections, draftSource) {
        object : LazyLayoutItemProvider {
            override val itemCount: Int get() = blocks.size
            override fun getKey(index: Int): Any = blocks[index].id
            override fun getIndex(key: Any): Int = blocks.indexOfFirst { it.id == key }
            override fun getContentType(index: Int): Any = blocks[index].definition.type

            @Composable
            override fun Item(index: Int, key: Any) {
                val block = blocks[index]
                val incoming = connections.asSequence().filter { it.toBlockId == block.id }.map { it.toBlockId to it.toPortId }.toSet()
                val outgoing = connections.asSequence().filter { it.fromBlockId == block.id }.map { it.fromBlockId to it.fromPortId }.toSet()
                ProgramBlock(
                    block = block,
                    incoming = incoming,
                    outgoing = outgoing,
                    onValueChange = { keyName, value ->
                        viewModel.updateBlockValue(block.id, keyName, value)
                    },
                    onBlockDragStart = { rootPosition ->
                        draggingBlockId = block.id
                        dragPointer = rootPosition - (viewportCoordinates?.localToRoot(Offset.Zero) ?: Offset.Zero)
                    },
                    onBlockDrag = { delta ->
                        viewModel.moveBlockBy(block.id, Offset(delta.x / density, delta.y / density))
                    },
                    onBlockDragPointer = { rootPosition ->
                        dragPointer = rootPosition - (viewportCoordinates?.localToRoot(Offset.Zero) ?: Offset.Zero)
                    },
                    onBlockDragEnd = {
                        if (draggingBlockId == block.id) {
                            draggingBlockId = null
                            dragPointer = null
                        }
                    },
                    onDelete = { viewModel.removeBlock(block.id) },
                    onPinDragStart = { port ->
                        val anchor = anchors.firstOrNull {
                            it.blockId == block.id && it.port.id == port.id &&
                                    it.port.direction == PortDirection.OUTPUT
                        }
                        if (anchor != null) {
                            draftSource = anchor
                            draft = anchor.position
                            wireDragPointer = null
                            runCatching {
                                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                                vibrator.vibrate(VibrationEffect.createOneShot(35, 70))
                            }
                        }
                    },
                    onPinDrag = { delta, rootPosition ->
                        // Pointer deltas are screen pixels; graph coordinates are dp.
                        draft = (draft ?: block.position) + Offset(delta.x / density, delta.y / density)
                        wireDragPointer = rootPosition - (viewportCoordinates?.localToRoot(Offset.Zero) ?: Offset.Zero)
                    },
                    onPinDragEnd = {
                        finishWire(draft ?: Offset.Zero)
                        wireDragPointer = null
                    },
                    onPinDragCancel = {
                        draft = null
                        draftSource = null
                        wireDragPointer = null
                    },
                    onInputPinClick = { port -> removeInputConnection(block.id, port.id) },
                    modifier = Modifier
                )
            }
        }
    }

    Column(modifier
        .fillMaxSize()
        .background(PureWaveTheme.additionalColors.visualProgramBackground)) {
        Box(
            Modifier
                .fillMaxSize()
                .onSizeChanged { viewportSize = it }
                .onGloballyPositioned { viewportCoordinates = it }
                .scrollable2D(scroll2DState)
                .pointerInput(Unit) {
                    detectZoomGestures { centroid, pan, zoomChange, _ ->
                        val oldZoom = zoom
                        val newZoom = (oldZoom * zoomChange).coerceIn(0.35f, 2.5f)

                        val ratio = newZoom / oldZoom

                        scrollX = ((scrollX + centroid.x) * ratio - centroid.x - pan.x)
                            .coerceIn(
                                0f,
                                (Parameters.WORLD_WIDTH_DP * density * newZoom - viewportSize.width)
                                    .coerceAtLeast(0f)
                            )

                        scrollY = ((scrollY + centroid.y) * ratio - centroid.y - pan.y)
                            .coerceIn(
                                0f,
                                (Parameters.WORLD_HEIGHT_DP * density * newZoom - viewportSize.height)
                                    .coerceAtLeast(0f)
                            )

                        zoom = newZoom
                    }
                }
        ) {
            val linkColor = PureWaveTheme.colorScheme.onBackground
            val invalidLinkColor = PureWaveTheme.colorScheme.error
            Canvas(Modifier
                .fillMaxSize()
                .pointerInput(scrollX, scrollY, zoom) {
                    detectTapGestures { point ->
                        val world = Offset(
                            (point.x + scrollX) / (density * zoom),
                            (point.y + scrollY) / (density * zoom)
                        )
                        addDialogAt = world
                        search = ""
                    }
                }) {
                val step = 32.dp.toPx() * zoom
                val offsetX = scrollX % step
                val offsetY = scrollY % step
                var x = -offsetX
                while (x < size.width) {
                    var y = -offsetY
                    while (y < size.height) {
                        drawCircle(Color(0xFFCCCCCC), radius = 1.6.dp.toPx() * zoom, center = Offset(x, y))
                        y += step
                    }
                    x += step
                }
                fun toScreen(point: Offset) = Offset(point.x * density * zoom - scrollX, point.y * density * zoom - scrollY)
                connections.forEach { connection ->
                    val from = anchors.firstOrNull { it.blockId == connection.fromBlockId && it.port.id == connection.fromPortId }?.position
                    val to = anchors.firstOrNull { it.blockId == connection.toBlockId && it.port.id == connection.toPortId }?.position
                    if (from != null && to != null) {
                        val fromScreen = toScreen(from)
                        val toScreen = toScreen(to)
                        val path = Path().apply { moveTo(fromScreen.x, fromScreen.y); cubicTo(fromScreen.x + 100.dp.toPx() * zoom, fromScreen.y, toScreen.x - 100.dp.toPx() * zoom, toScreen.y, toScreen.x, toScreen.y) }
                        drawPath(path, linkColor, style = Stroke(width = 1.5.dp.toPx() * zoom))
                        val direction = (toScreen - Offset(toScreen.x - 100.dp.toPx() * zoom, toScreen.y)).let { if (it.getDistance() == 0f) Offset(1f, 0f) else it / it.getDistance() }
                        val arrowLength = 9.dp.toPx() * zoom
                        val arrowWidth = 5.dp.toPx() * zoom
                        val base = toScreen - direction * arrowLength
                        val normal = Offset(-direction.y, direction.x)
                        val arrow = Path().apply {
                            moveTo(toScreen.x, toScreen.y)
                            lineTo(base.x + normal.x * arrowWidth, base.y + normal.y * arrowWidth)
                            lineTo(base.x - normal.x * arrowWidth, base.y - normal.y * arrowWidth)
                            close()
                        }
                        drawPath(arrow, linkColor)
                    }
                }
                val current = draft
                val source = draftSource
                if (current != null && source != null) {
                    val a = toScreen(source.position)
                    val b = toScreen(current)
                    val nearestInput = anchors.filter { it.port.direction == PortDirection.INPUT }.minByOrNull { (it.position - current).getDistance() }
                    val valid = nearestInput != null && nearestInput.port.connectionType == source.port.connectionType && nearestInput.blockId != source.blockId && (nearestInput.position - current).getDistance() < 38f
                    val path = Path().apply { moveTo(a.x, a.y); cubicTo(a.x + 90.dp.toPx() * zoom, a.y, b.x - 90.dp.toPx() * zoom, b.y, b.x, b.y) }
                    val lineColor = if (valid) linkColor else invalidLinkColor
                    drawPath(path, lineColor, style = Stroke(width = 2.dp.toPx() * zoom))
                    val direction = (b - Offset(b.x - 90.dp.toPx() * zoom, b.y)).let { if (it.getDistance() == 0f) Offset(1f, 0f) else it / it.getDistance() }
                    val arrowLength = 10.dp.toPx() * zoom
                    val arrowWidth = 5.dp.toPx() * zoom
                    val base = b - direction * arrowLength
                    val normal = Offset(-direction.y, direction.x)
                    val arrow = Path().apply {
                        moveTo(b.x, b.y)
                        lineTo(base.x + normal.x * arrowWidth, base.y + normal.y * arrowWidth)
                        lineTo(base.x - normal.x * arrowWidth, base.y - normal.y * arrowWidth)
                        close()
                    }
                    drawPath(arrow, lineColor)
                }
            }

            LazyLayout(
                itemProvider = { itemProvider },
                modifier = Modifier.fillMaxSize(),
                measurePolicy = { constraints ->
                    val width = constraints.maxWidth
                    val height = constraints.maxHeight
                    val viewportLeft = scrollX
                    val viewportTop = scrollY
                    val right = viewportLeft + width
                    val bottom = viewportTop + height

                    // Keep the block participating in the active gesture composed,
                    // even after autoscroll moves it outside the viewport.
                    val activeBlockId = draftSource?.blockId ?: draggingBlockId

                    val visible = blocks.indices.filter { index ->
                        val b = blocks[index]
                        val isActiveBlock = b.id == activeBlockId
                        val leftPx = b.position.x * density * zoom
                        val topPx = b.position.y * density * zoom
                        val blockHeightPx = (Parameters.HEADER_HEIGHT + max(1, max(b.definition.inputs.size, b.definition.outputs.size)) * Parameters.PORT_ROW_HEIGHT + b.definition.parameters.size * 34f) * density * zoom
                        isActiveBlock || (
                                leftPx + Parameters.NODE_WIDTH * density * zoom >= viewportLeft &&
                                        leftPx <= right &&
                                        topPx + blockHeightPx >= viewportTop &&
                                        topPx <= bottom
                                )
                    }
                    val placeables = visible.map { index ->
                        val block = blocks[index]
                        val measured = measure(index, Constraints(maxWidth = (Parameters.NODE_WIDTH * density).roundToInt(), minWidth = (Parameters.NODE_WIDTH * density).roundToInt()))
                        Triple(block, measured, index)
                    }
                    layout(width, height) {
                        placeables.forEach { (block, measured, _) ->
                            measured.forEach { placeable ->
                                placeable.placeWithLayer((block.position.x * density * zoom - scrollX).roundToInt(), (block.position.y * density * zoom - scrollY).roundToInt()) {
                                    scaleX = zoom
                                    scaleY = zoom
                                    transformOrigin = TransformOrigin(0f, 0f)
                                }
                            }
                        }
                    }
                }
            )
        }
    }

    addDialogAt?.let { position ->
        BlockPickerDialog(query = search,
            groups = groups,
            onQueryChange = {
                viewModel.search(it)
                search = it
            },
            onDismiss = {
                addDialogAt = null
                viewModel.resetSearch()
            },
            onPick = {
                viewModel.addBlock(it, position)
                addDialogAt = null
                viewModel.resetSearch()
            }
        )
    }
}

fun edgeVelocity(position: Float, size: Int, density: Float): Float {
    val edgeSize = 56f * density
    val maxSpeed = 900f * density
    return when {
        position < edgeSize -> -maxSpeed * ((edgeSize - position) / edgeSize).coerceIn(
            0f,
            1f
        )

        position > size - edgeSize -> maxSpeed * ((position - (size - edgeSize)) / edgeSize).coerceIn(
            0f,
            1f
        )

        else -> 0f
    }
}

@Preview
@Composable
private fun VisualProgrammingGraphPreview() {
    PureWaveTheme {
        VisualProgrammingGraph(
            viewModel = object : VisualProgrammingViewModel {
                override val uiState: StateFlow<VisualProgrammingUiState>
                    get() = MutableStateFlow(VisualProgrammingUiState())

                override fun addBlock(
                    factory: BlockFactory,
                    position: Offset
                ) {
                }

                override fun updateBlockValue(
                    blockId: String,
                    key: String,
                    value: String
                ) {
                }

                override fun removeBlock(blockId: String) {}

                override fun moveBlockBy(
                    blockId: String,
                    delta: Offset
                ) {
                }

                override fun connect(
                    source: PortAnchor,
                    target: PortAnchor
                ) {
                }

                override fun removeInputConnection(blockId: String, portId: String) {}

                override fun search(query: String) {}

                override fun resetSearch() {}
            }
        )
    }
}