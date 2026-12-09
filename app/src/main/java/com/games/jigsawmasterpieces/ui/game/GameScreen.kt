package com.games.jigsawmasterpieces.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import com.games.jigsawmasterpieces.ui.components.FloatingIconButton
import com.games.jigsawmasterpieces.ui.components.FloatingPill
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.games.jigsawmasterpieces.R
import com.games.jigsawmasterpieces.core.PieceCountLevel
import com.games.jigsawmasterpieces.core.PuzzleState
import com.games.jigsawmasterpieces.core.TrayFilter
import com.games.jigsawmasterpieces.data.Artwork
import com.games.jigsawmasterpieces.ui.components.GlyphButton
import com.games.jigsawmasterpieces.ui.components.SelectChip
import com.games.jigsawmasterpieces.ui.components.labelRes
import com.games.jigsawmasterpieces.ui.components.text
import com.games.jigsawmasterpieces.ui.theme.BoardBed
import com.games.jigsawmasterpieces.ui.theme.Felt
import com.games.jigsawmasterpieces.ui.theme.LocalPalette
import com.games.jigsawmasterpieces.ui.theme.Gallery
import com.games.jigsawmasterpieces.ui.theme.Gold
import com.games.jigsawmasterpieces.ui.theme.Muted
import com.games.jigsawmasterpieces.ui.theme.Night
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private const val MAX_ZOOM = 5f

/**
 * Zoom e deslocamento do tabuleiro. Tudo é derivado do tamanho da área, do [zoom] e do [pan]
 * (deslocamento a partir do tabuleiro centralizado): ponto na área = offset + ponto no tabuleiro × scale.
 */
@Stable
class BoardTransform(private val boardW: Int, private val boardH: Int) {
    var zoom by mutableFloatStateOf(1f)
        private set
    var pan by mutableStateOf(Offset.Zero)
        private set

    fun fit(area: Size): Float = min(area.width * 0.96f / boardW, area.height * 0.96f / boardH)

    fun scale(area: Size): Float = fit(area) * zoom

    fun offset(area: Size): Offset = centered(area, scale(area)) + pan

    fun toBoard(pointInArea: Offset, area: Size): Offset = (pointInArea - offset(area)) / scale(area)

    fun gesture(centroid: Offset, panChange: Offset, zoomChange: Float, area: Size) {
        if (area.width <= 0f || area.height <= 0f) return
        val newZoom = (zoom * zoomChange).coerceIn(1f, MAX_ZOOM)
        val k = newZoom / zoom
        val oldOffset = offset(area)
        val newOffset = centroid - (centroid - oldOffset) * k + panChange
        zoom = newZoom
        pan = clampPan(newOffset - centered(area, scale(area)), area)
    }

    fun reset() {
        zoom = 1f
        pan = Offset.Zero
    }

    private fun centered(area: Size, scale: Float): Offset =
        Offset((area.width - boardW * scale) / 2f, (area.height - boardH * scale) / 2f)

    private fun clampPan(p: Offset, area: Size): Offset {
        val s = scale(area)
        val maxX = max(0f, (boardW * s - area.width) / 2f)
        val maxY = max(0f, (boardH * s - area.height) / 2f)
        return Offset(p.x.coerceIn(-maxX, maxX), p.y.coerceIn(-maxY, maxY))
    }
}

private data class DragState(val index: Int, val rootPosition: Offset)

@Composable
fun GameScreen(
    artwork: Artwork,
    level: PieceCountLevel,
    ui: GameUiState,
    onBack: () -> Unit,
    onDrop: (index: Int, centerX: Float, centerY: Float) -> Boolean,
    onHint: () -> Unit,
    onFilter: (TrayFilter) -> Unit,
    onToggleGuide: () -> Unit,
    onNextLevel: (() -> Unit)?,
    onGallery: () -> Unit,
    modifier: Modifier = Modifier,
    detailQuestion: String? = null,
    detailAnswer: String? = null,
    roomName: String? = null,
    unlockedTitle: String? = null,
    onDetailTap: (x: Float, y: Float) -> Unit = { _, _ -> },
    onDetailSkip: () -> Unit = {},
    onDetailContinue: () -> Unit = {},
) {
    val board = ui.board
    val puzzle = ui.puzzle
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current

    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var areaOrigin by remember { mutableStateOf(Offset.Zero) }
    var areaSize by remember { mutableStateOf(IntSize.Zero) }
    val transform = remember(board) { board?.let { BoardTransform(it.width, it.height) } }
    var drag by remember { mutableStateOf<DragState?>(null) }
    var peek by remember { mutableStateOf(false) }

    // A peça flutuante fica acima do dedo para continuar visível.
    val minFloatingCellPx = with(density) { 40.dp.toPx() }
    val liftGapPx = with(density) { 28.dp.toPx() }
    fun areaSizeF() = Size(areaSize.width.toFloat(), areaSize.height.toFloat())
    fun floatingScale(): Float {
        val b = board ?: return 1f
        val t = transform ?: return 1f
        return max(t.scale(areaSizeF()), minFloatingCellPx / b.cellWidth)
    }
    fun floatingCenter(state: DragState): Offset {
        val b = board ?: return state.rootPosition
        val h = b.cellHeight * floatingScale()
        return state.rootPosition - Offset(0f, h / 2f + liftGapPx)
    }

    fun finishDrag(state: DragState) {
        drag = null
        val b = board ?: return
        val t = transform ?: return
        val center = floatingCenter(state) - areaOrigin
        if (center.x < 0f || center.y < 0f || center.x > areaSize.width || center.y > areaSize.height) return
        val p = t.toBoard(center, areaSizeF())
        if (onDrop(state.index, p.x / b.width, p.y / b.height)) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Contornos dos encaixes só no Fácil e no Médio.
    val showOutlines = level.ordinal <= PieceCountLevel.MEDIUM.ordinal

    val levelLabel = stringResource(level.labelRes()) + " · " +
        stringResource(R.string.pieces_count, puzzle?.total ?: level.nominal)

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(Night)
            .onGloballyPositioned { rootOrigin = it.positionInRoot() },
    ) {
        // Deitado: bandeja na lateral direita. Em pé: bandeja embaixo.
        val landscape = maxWidth > maxHeight

        // Sem barra no topo: o tabuleiro ocupa a tela toda e os controles flutuam por cima,
        // dentro da área segura (barra de status, recorte da câmera e barra de navegação).
        // Deitado, a altura limita o tabuleiro e a imagem ocupa a altura toda: botões no topo
        // cobririam a obra. Por isso, deitado, eles vão para um trilho próprio à esquerda.
        val safe = if (landscape) {
            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Bottom)
        } else {
            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        }
        val boardArea: @Composable (Modifier) -> Unit = { areaModifier ->
            Box(areaModifier.background(Felt)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(safe)
                        .onGloballyPositioned {
                            areaOrigin = it.positionInRoot()
                            areaSize = it.size
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        ui.failed -> FloatingPill { Text(stringResource(R.string.load_failed)) }
                        board == null || puzzle == null || transform == null -> LoadingPieces()
                        else -> PuzzleBoard(
                            board = board,
                            puzzle = puzzle,
                            transform = transform,
                            showGuide = ui.showGuide,
                            showOutlines = showOutlines,
                            peek = peek,
                            lastPlaced = ui.lastPlaced,
                            placeTick = ui.placeTick,
                        )
                    }
                }
                GameControls(
                    modifier = Modifier.fillMaxSize().windowInsetsPadding(safe).padding(6.dp),
                    title = artwork.title.text(),
                    subtitle = levelLabel,
                    hints = ui.hintsAvailable,
                    showGuide = ui.showGuide,
                    enabled = board != null && !ui.completed,
                    showButtons = !landscape,
                    onBack = onBack,
                    onToggleGuide = onToggleGuide,
                    onPeek = { peek = it },
                    onHint = onHint,
                )
            }
        }

        val tray: @Composable (Boolean) -> Unit = { vertical ->
            if (board != null && puzzle != null) {
                Tray(
                    board = board,
                    puzzle = puzzle,
                    filter = ui.filter,
                    draggingIndex = drag?.index,
                    vertical = vertical,
                    onFilter = onFilter,
                    onDragStart = { index, pos -> drag = DragState(index, pos) },
                    onDragMove = { pos -> drag = drag?.copy(rootPosition = pos) },
                    onDragEnd = { drag?.let(::finishDrag) },
                    onDragCancel = { drag = null },
                )
            }
        }

        Column(Modifier.fillMaxSize()) {
            if (landscape) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    ControlRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(Felt)
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical),
                            )
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        hints = ui.hintsAvailable,
                        showGuide = ui.showGuide,
                        enabled = board != null && !ui.completed,
                        onBack = onBack,
                        onToggleGuide = onToggleGuide,
                        onPeek = { peek = it },
                        onHint = onHint,
                    )
                    boardArea(Modifier.weight(1f).fillMaxHeight())
                    tray(true)
                }
            } else {
                boardArea(Modifier.weight(1f).fillMaxWidth())
                tray(false)
            }
        }

        val current = drag
        if (current != null && board != null) {
            val piece = board.pieces[current.index]
            val s = floatingScale()
            val center = floatingCenter(current) - rootOrigin
            Canvas(Modifier.fillMaxSize()) {
                // posição do canto do bitmap para que o centro da célula fique em [center]
                val cellCenterInBitmapX = (board.grid.col(current.index) + 0.5f) * board.cellWidth - piece.x
                val cellCenterInBitmapY = (board.grid.row(current.index) + 0.5f) * board.cellHeight - piece.y
                translate(center.x - cellCenterInBitmapX * s, center.y - cellCenterInBitmapY * s) {
                    scale(s, s, pivot = Offset.Zero) {
                        drawImage(
                            piece.bitmap,
                            topLeft = Offset(4f / s, 6f / s),
                            alpha = 0.35f,
                            colorFilter = ColorFilter.tint(Color.Black, BlendMode.SrcIn),
                        )
                        drawImage(piece.bitmap)
                    }
                }
            }
        }

        if (board != null && ui.completed) {
            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(700)
                visible = true
            }
            AnimatedVisibility(visible = visible, enter = fadeIn(tween(500))) {
                if (ui.phase == GamePhase.DETAIL && ui.detail != null && detailQuestion != null) {
                    DetailChallengeOverlay(
                        image = board.full,
                        question = detailQuestion,
                        answer = detailAnswer.orEmpty(),
                        detail = ui.detail,
                        state = ui.detailState,
                        onTap = onDetailTap,
                        onSkip = onDetailSkip,
                        onContinue = onDetailContinue,
                    )
                } else {
                    VictoryOverlay(
                        artwork = artwork,
                        image = board.full,
                        nextLevel = level.next,
                        onNextLevel = onNextLevel,
                        onGallery = onGallery,
                        victory = ui.victory,
                        roomName = roomName,
                        unlockedTitle = unlockedTitle,
                    )
                }
            }
        }
    }
}

/**
 * Controles flutuantes da partida: voltar no canto superior esquerdo; imagem guia, ver a obra
 * e dica no canto superior direito. O nome da obra aparece numa pílula por alguns segundos ao abrir.
 */
@Composable
private fun GameControls(
    modifier: Modifier,
    title: String,
    subtitle: String,
    hints: Int,
    showGuide: Boolean,
    enabled: Boolean,
    showButtons: Boolean,
    onBack: () -> Unit,
    onToggleGuide: () -> Unit,
    onPeek: (Boolean) -> Unit,
    onHint: () -> Unit,
) {
    var showTitle by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(3500)
        showTitle = false
    }
    Box(modifier) {
        if (showButtons) {
            FloatingIconButton("←", stringResource(R.string.back), Modifier.align(Alignment.TopStart), onClick = onBack)
        }
        AnimatedVisibility(
            visible = showTitle,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(600)),
            modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = if (showButtons) 60.dp else 0.dp, vertical = 4.dp),
        ) {
            FloatingPill {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, style = MaterialTheme.typography.labelMedium, color = Muted, maxLines = 1)
                }
            }
        }
        if (enabled && showButtons) {
            Row(Modifier.align(Alignment.TopEnd), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                ToolButtons(hints, showGuide, onToggleGuide, onPeek, onHint)
            }
        }
    }
}

/** Deitado: trilho à esquerda com voltar no topo e as ferramentas no meio, fora da área da obra. */
@Composable
private fun ControlRail(
    modifier: Modifier,
    hints: Int,
    showGuide: Boolean,
    enabled: Boolean,
    onBack: () -> Unit,
    onToggleGuide: () -> Unit,
    onPeek: (Boolean) -> Unit,
    onHint: () -> Unit,
) {
    Box(modifier) {
        FloatingIconButton("←", stringResource(R.string.back), Modifier.align(Alignment.TopCenter), onClick = onBack)
        if (enabled) {
            Column(
                Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ToolButtons(hints, showGuide, onToggleGuide, onPeek, onHint)
            }
        }
    }
}

@Composable
private fun ToolButtons(
    hints: Int,
    showGuide: Boolean,
    onToggleGuide: () -> Unit,
    onPeek: (Boolean) -> Unit,
    onHint: () -> Unit,
) {
    FloatingIconButton("▦", stringResource(R.string.guide), highlighted = showGuide, onClick = onToggleGuide)
    FloatingIconButton("👁", stringResource(R.string.peek), onHold = onPeek)
    FloatingIconButton("💡", stringResource(R.string.hint), badge = hints.toString(), onClick = onHint)
}

@Composable
private fun LoadingPieces() {
    FloatingPill {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(color = Gold, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.loading_pieces))
        }
    }
}

@Composable
private fun PuzzleBoard(
    board: BoardAssets,
    puzzle: PuzzleState,
    transform: BoardTransform,
    showGuide: Boolean,
    showOutlines: Boolean,
    peek: Boolean,
    lastPlaced: Int?,
    placeTick: Int,
) {
    val glow = remember { Animatable(0f) }
    LaunchedEffect(placeTick) {
        if (placeTick > 0) {
            glow.snapTo(1f)
            glow.animateTo(0f, tween(900))
        }
    }
    // cores lidas fora do Canvas (o bloco de desenho não é @Composable)
    val bedColor = BoardBed
    val glowColor = Gold
    val isDark = LocalPalette.current.isDark
    val shadowAlpha = if (isDark) 0.35f else 0.18f
    val outlineColor = if (isDark) Color.White.copy(alpha = 0.32f) else Color(0xFF5A4A35).copy(alpha = 0.38f)
    val outlineWidthPx = with(LocalDensity.current) { 1.2.dp.toPx() }
    Canvas(
        Modifier
            .fillMaxSize()
            .pointerInput(transform) {
                detectTransformGestures { centroid, pan, zoomChange, _ ->
                    transform.gesture(centroid, pan, zoomChange, Size(size.width.toFloat(), size.height.toFloat()))
                }
            }
            .pointerInput(transform) {
                detectTapGestures(onDoubleTap = { transform.reset() })
            },
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val s = transform.scale(size)
        val origin = transform.offset(size)
        translate(origin.x, origin.y) {
            scale(s, s, pivot = Offset.Zero) {
                val boardSize = Size(board.width.toFloat(), board.height.toFloat())
                // sombra e "cama" do tabuleiro
                drawRect(Color.Black.copy(alpha = shadowAlpha), topLeft = Offset(6f / s, 8f / s), size = boardSize)
                drawRect(bedColor, size = boardSize)
                if (showGuide) drawImage(board.full, alpha = 0.30f)
                // contornos desenhados antes das peças: as encaixadas cobrem o próprio contorno
                if (showOutlines) drawPath(board.outlines, color = outlineColor, style = Stroke(width = outlineWidthPx / s))

                for (index in puzzle.placed) {
                    val piece = board.pieces[index]
                    drawImage(piece.bitmap, topLeft = Offset(piece.x.toFloat(), piece.y.toFloat()))
                }

                val glowAlpha = glow.value
                if (lastPlaced != null && glowAlpha > 0f) {
                    drawRect(
                        color = glowColor.copy(alpha = glowAlpha),
                        topLeft = Offset(board.grid.col(lastPlaced) * board.cellWidth, board.grid.row(lastPlaced) * board.cellHeight),
                        size = Size(board.cellWidth, board.cellHeight),
                        style = Stroke(width = 3.dp.toPx() / s),
                    )
                }
                if (peek) drawImage(board.full)
            }
        }
    }
}

@Composable
private fun Tray(
    board: BoardAssets,
    puzzle: PuzzleState,
    filter: TrayFilter,
    draggingIndex: Int?,
    vertical: Boolean,
    onFilter: (TrayFilter) -> Unit,
    onDragStart: (index: Int, rootPosition: Offset) -> Unit,
    onDragMove: (rootPosition: Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
) {
    val pieces = remember(puzzle, filter) { puzzle.tray(filter) }
    val listState = rememberLazyListState()
    if (vertical) {
        // Bandeja lateral: arrastar para o lado tira a peça; para cima/baixo rola.
        Column(
            Modifier
                .width(132.dp)
                .fillMaxHeight()
                .background(Gallery)
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                stringResource(R.string.progress_count, puzzle.placedCount, puzzle.total),
                style = MaterialTheme.typography.labelLarge,
                color = Gold,
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
            )
            SelectChip(stringResource(R.string.filter_all), filter == TrayFilter.ALL, { onFilter(TrayFilter.ALL) }, Modifier.fillMaxWidth())
            SelectChip(stringResource(R.string.filter_edges), filter == TrayFilter.EDGES, { onFilter(TrayFilter.EDGES) }, Modifier.fillMaxWidth())
            SelectChip(stringResource(R.string.filter_middle), filter == TrayFilter.MIDDLE, { onFilter(TrayFilter.MIDDLE) }, Modifier.fillMaxWidth())
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(pieces, key = { it }) { index ->
                    TrayPiece(
                        piece = board.pieces[index],
                        hidden = index == draggingIndex,
                        pullHorizontally = true,
                        onDragStart = { pos -> onDragStart(index, pos) },
                        onDragMove = onDragMove,
                        onDragEnd = onDragEnd,
                        onDragCancel = onDragCancel,
                    )
                }
            }
        }
        return
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(Gallery)
            .navigationBarsPadding()
            .padding(top = 8.dp, bottom = 6.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SelectChip(stringResource(R.string.filter_all), filter == TrayFilter.ALL, { onFilter(TrayFilter.ALL) })
            SelectChip(stringResource(R.string.filter_edges), filter == TrayFilter.EDGES, { onFilter(TrayFilter.EDGES) })
            SelectChip(stringResource(R.string.filter_middle), filter == TrayFilter.MIDDLE, { onFilter(TrayFilter.MIDDLE) })
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.progress_count, puzzle.placedCount, puzzle.total),
                style = MaterialTheme.typography.labelLarge,
                color = Gold,
            )
        }
        Spacer(Modifier.height(6.dp))
        LazyRow(
            state = listState,
            modifier = Modifier.fillMaxWidth().height(88.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(pieces, key = { it }) { index ->
                TrayPiece(
                    piece = board.pieces[index],
                    hidden = index == draggingIndex,
                    pullHorizontally = false,
                    onDragStart = { pos -> onDragStart(index, pos) },
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel,
                )
            }
        }
        Text(
            stringResource(R.string.tray_tip),
            style = MaterialTheme.typography.labelMedium,
            color = Muted,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}

/**
 * Peça na bandeja. Bandeja embaixo: arrastar para cima tira a peça e para os lados rola.
 * Bandeja lateral ([pullHorizontally]): arrastar para o lado tira a peça e para cima/baixo rola.
 */
@Composable
private fun TrayPiece(
    piece: PieceImage,
    hidden: Boolean,
    pullHorizontally: Boolean,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
) {
    val coordinates = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val start by rememberUpdatedState(onDragStart)
    val move by rememberUpdatedState(onDragMove)
    val end by rememberUpdatedState(onDragEnd)
    val cancel by rememberUpdatedState(onDragCancel)

    Canvas(
        Modifier
            .size(80.dp)
            .onGloballyPositioned { coordinates[0] = it }
            .pointerInput(piece.index) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val slop = viewConfiguration.touchSlop
                    var total = Offset.Zero
                    var dragging = false
                    var finished = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                if (dragging) {
                                    end()
                                    finished = true
                                }
                                break
                            }
                            if (!dragging) {
                                total += change.positionChange()
                                if (total.getDistance() > slop) {
                                    // na direção de "puxar" tira a peça; na outra deixa a lista rolar
                                    val pulling = if (pullHorizontally) abs(total.x) > abs(total.y) else abs(total.y) > abs(total.x)
                                    if (pulling) {
                                        val c = coordinates[0] ?: break
                                        dragging = true
                                        change.consume()
                                        start(c.localToRoot(change.position))
                                    } else {
                                        break
                                    }
                                }
                            } else {
                                change.consume()
                                val c = coordinates[0] ?: break
                                move(c.localToRoot(change.position))
                            }
                        }
                    } finally {
                        if (dragging && !finished) cancel()
                    }
                }
            },
    ) {
        if (hidden) return@Canvas
        val bw = piece.bitmap.width.toFloat()
        val bh = piece.bitmap.height.toFloat()
        val fitScale = min(size.width / bw, size.height / bh) * 0.92f
        val dx = (size.width - bw * fitScale) / 2f
        val dy = (size.height - bh * fitScale) / 2f
        drawImage(
            image = piece.bitmap,
            dstOffset = IntOffset(dx.toInt(), dy.toInt()),
            dstSize = IntSize((bw * fitScale).toInt(), (bh * fitScale).toInt()),
        )
    }
}
