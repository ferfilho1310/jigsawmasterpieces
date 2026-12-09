package com.games.jigsawmasterpieces.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class GridPlannerTest {

    private val aspects = listOf(0.6f, 0.75f, 0.8f, 1f, 4f / 3f, 1.5f, 1.8f, 2f)

    @Test
    fun everyLevelStaysWithinTenPercentOfNominal() {
        for (aspect in aspects) for (level in PieceCountLevel.entries) {
            val grid = GridPlanner.plan(level.nominal, aspect)
            val error = abs(grid.count - level.nominal).toFloat() / level.nominal
            assertTrue("aspect=$aspect level=${level.nominal} grid=$grid", error <= 0.10f)
        }
    }

    @Test
    fun piecesStayCloseToSquare() {
        for (aspect in aspects) for (level in PieceCountLevel.entries) {
            val grid = GridPlanner.plan(level.nominal, aspect)
            val pieceAspect = aspect * grid.rows / grid.cols
            assertTrue("aspect=$aspect level=${level.nominal} piece=$pieceAspect", pieceAspect in 0.8f..1.25f)
        }
    }

    @Test
    fun squareImageWithHundredPiecesIsTenByTen() {
        assertEquals(GridSize(10, 10), GridPlanner.plan(100, 1f))
    }

    @Test
    fun countsGrowWithLevel() {
        for (aspect in aspects) {
            val counts = PieceCountLevel.entries.map { GridPlanner.plan(it.nominal, aspect).count }
            assertEquals(counts.sorted(), counts)
        }
    }

    @Test
    fun edgeDetection() {
        val grid = GridSize(4, 3)
        assertTrue(grid.isEdge(0))
        assertTrue(grid.isEdge(11))
        assertEquals(false, grid.isEdge(grid.index(1, 1)))
        assertEquals(10, (0 until grid.count).count { grid.isEdge(it) })
    }

    @Test
    fun nextLevel() {
        assertEquals(PieceCountLevel.MEDIUM, PieceCountLevel.EASY.next)
        assertEquals(null, PieceCountLevel.MASTER.next)
    }
}
