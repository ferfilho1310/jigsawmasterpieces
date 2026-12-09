package com.games.jigsawmasterpieces.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.roundToInt

class PieceShapeTest {

    private val grid = GridSize(7, 5)
    private val layout = PuzzleLayout(grid, seed = 42L)
    private val w = 100f
    private val h = 80f

    @Test
    fun bordersAreFlatAndInnerSidesAreTabs() {
        for (i in 0 until grid.count) {
            val s = layout.sidesOf(i)
            val c = grid.col(i)
            val r = grid.row(i)
            assertEquals(r == 0, s.top.type == 0)
            assertEquals(r == grid.rows - 1, s.bottom.type == 0)
            assertEquals(c == 0, s.left.type == 0)
            assertEquals(c == grid.cols - 1, s.right.type == 0)
        }
    }

    @Test
    fun neighboursAreComplementary() {
        for (r in 0 until grid.rows) for (c in 0 until grid.cols) {
            val s = layout.sidesOf(grid.index(c, r))
            if (c + 1 < grid.cols) {
                val n = layout.sidesOf(grid.index(c + 1, r))
                assertEquals(-s.right.type, n.left.type)
                assertEquals(-s.right.jitter, n.left.jitter, 0f)
            }
            if (r + 1 < grid.rows) {
                val n = layout.sidesOf(grid.index(c, r + 1))
                assertEquals(-s.bottom.type, n.top.type)
                assertEquals(-s.bottom.jitter, n.top.jitter, 0f)
            }
        }
    }

    @Test
    fun sameSeedSameLayout() {
        val other = PuzzleLayout(grid, seed = 42L)
        for (i in 0 until grid.count) assertEquals(layout.sidesOf(i), other.sidesOf(i))
    }

    @Test
    fun outlineStartsAndEndsAtOriginAndStaysInsideMargin() {
        val m = PieceOutline.MARGIN * minOf(w, h)
        for (i in 0 until grid.count) {
            val ops = PieceOutline.build(layout.sidesOf(i), w, h)
            assertEquals(PathOp.MoveTo(0f, 0f), ops.first())
            assertEquals(PathOp.Close, ops.last())
            val end = ops[ops.size - 2]
            val (ex, ey) = endPoint(end)
            assertEquals(0f, ex, 0.001f)
            assertEquals(0f, ey, 0.001f)
            for (p in allPoints(ops)) {
                assertTrue("x fora da margem: $p", p.first >= -m && p.first <= w + m)
                assertTrue("y fora da margem: $p", p.second >= -m && p.second <= h + m)
            }
        }
    }

    @Test
    fun sharedEdgesProduceTheSameCurve() {
        for (r in 0 until grid.rows) for (c in 0 until grid.cols) {
            if (c + 1 < grid.cols) {
                val a = sidePoints(grid.index(c, r), side = 1)
                val b = sidePoints(grid.index(c + 1, r), side = 3)
                assertEquals("vertical r=$r c=$c", a, b)
            }
            if (r + 1 < grid.rows) {
                val a = sidePoints(grid.index(c, r), side = 2)
                val b = sidePoints(grid.index(c, r + 1), side = 0)
                assertEquals("horizontal r=$r c=$c", a, b)
            }
        }
    }

    /** Pontos (em coordenadas globais, arredondados) de um lado: 0 topo, 1 direita, 2 baixo, 3 esquerda. */
    private fun sidePoints(index: Int, side: Int): Set<Pair<Int, Int>> {
        val ops = PieceOutline.build(layout.sidesOf(index), w, h)
        val ox = grid.col(index) * w
        val oy = grid.row(index) * h
        val sideOps = splitSides(ops)[side]
        return sideOps.flatMap { opPoints(it) }
            .map { ((it.first + ox) * 100).roundToInt() to ((it.second + oy) * 100).roundToInt() }
            .toSet()
            .let { pts ->
                // cada lado inclui o ponto final, mas não o inicial; adiciona o inicial para comparar os dois sentidos
                pts + sideStart(index, side).let { (x, y) -> ((x + ox) * 100).roundToInt() to ((y + oy) * 100).roundToInt() }
            }
    }

    private fun sideStart(index: Int, side: Int): Pair<Float, Float> = when (side) {
        0 -> 0f to 0f
        1 -> w to 0f
        2 -> w to h
        else -> 0f to h
    }

    private fun splitSides(ops: List<PathOp>): List<List<PathOp>> {
        val body = ops.drop(1).dropLast(1)
        val result = mutableListOf<List<PathOp>>()
        var i = 0
        repeat(4) {
            if (body[i] is PathOp.LineTo) {
                result += listOf(body[i]); i += 1
            } else {
                result += body.subList(i, i + 4); i += 4
            }
        }
        assertEquals(body.size, i)
        return result
    }

    private fun opPoints(op: PathOp): List<Pair<Float, Float>> = when (op) {
        is PathOp.MoveTo -> listOf(op.x to op.y)
        is PathOp.LineTo -> listOf(op.x to op.y)
        is PathOp.CubicTo -> listOf(op.x1 to op.y1, op.x2 to op.y2, op.x to op.y)
        PathOp.Close -> emptyList()
    }

    private fun allPoints(ops: List<PathOp>) = ops.flatMap { opPoints(it) }

    private fun endPoint(op: PathOp): Pair<Float, Float> = opPoints(op).last()

    @Test
    fun tabsReallyStickOut() {
        val tabSide = PieceSides(Side(1, 0f), Side.FLAT, Side.FLAT, Side.FLAT)
        val ops = PieceOutline.build(tabSide, w, h)
        val minY = allPoints(ops).minOf { it.second }
        assertTrue(abs(minY + PieceOutline.TAB_DEPTH * minOf(w, h)) < 0.01f)
    }
}
