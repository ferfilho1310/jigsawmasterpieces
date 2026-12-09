package com.games.jigsawmasterpieces.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleStateTest {

    private val grid = GridSize(5, 4)
    private val fresh = PuzzleState.create(grid, seed = 7L)

    @Test
    fun trayStartsWithAllPiecesShuffledDeterministically() {
        assertEquals(20, fresh.tray().size)
        assertEquals((0 until 20).toSet(), fresh.tray().toSet())
        assertEquals(fresh.tray(), PuzzleState.create(grid, seed = 7L).tray())
        assertTrue(fresh.tray() != (0 until 20).toList())
    }

    @Test
    fun dropNearTargetSnaps() {
        val index = grid.index(2, 1)
        val (tx, ty) = fresh.targetCenter(index)
        val next = fresh.tryPlace(index, tx + 0.4f / grid.cols, ty - 0.4f / grid.rows)
        assertNotNull(next)
        assertTrue(next!!.isPlaced(index))
        assertFalse(index in next.tray())
        assertEquals(1, next.placedCount)
    }

    @Test
    fun dropFarAwayReturnsToTray() {
        val index = grid.index(2, 1)
        val (tx, ty) = fresh.targetCenter(index)
        assertNull(fresh.tryPlace(index, tx + 0.5f / grid.cols, ty))
        assertNull(fresh.tryPlace(index, tx, ty + 0.6f / grid.rows))
    }

    @Test
    fun cannotPlaceTwiceOrInvalid() {
        val (tx, ty) = fresh.targetCenter(0)
        val once = fresh.tryPlace(0, tx, ty)!!
        assertNull(once.tryPlace(0, tx, ty))
        assertNull(fresh.tryPlace(99, 0.5f, 0.5f))
    }

    @Test
    fun filtersSplitEdgesAndMiddle() {
        val edges = fresh.tray(TrayFilter.EDGES)
        val middle = fresh.tray(TrayFilter.MIDDLE)
        assertEquals(14, edges.size)
        assertEquals(6, middle.size)
        assertTrue(edges.all { grid.isEdge(it) })
        assertTrue(middle.none { grid.isEdge(it) })
    }

    @Test
    fun completesWhenAllPlaced() {
        var state = fresh
        for (i in 0 until grid.count) {
            assertFalse(state.isComplete)
            state = state.place(i)
        }
        assertTrue(state.isComplete)
        assertEquals(1f, state.progress, 0f)
        assertNull(state.hintPiece(TrayFilter.ALL))
    }

    @Test
    fun hintRespectsFilterAndFallsBack() {
        val hint = fresh.hintPiece(TrayFilter.MIDDLE)!!
        assertFalse(grid.isEdge(hint))
        var state = fresh
        fresh.tray(TrayFilter.MIDDLE).forEach { state = state.place(it) }
        val fallback = state.hintPiece(TrayFilter.MIDDLE)!!
        assertTrue(grid.isEdge(fallback))
    }

    @Test
    fun restoringIgnoresInvalidIndexes() {
        val state = PuzzleState.create(grid, 7L, setOf(1, 2, 500, -1))
        assertEquals(setOf(1, 2), state.placed)
    }

    @Test
    fun seedIsStableAndDiffersByLevel() {
        val a = PuzzleState.seedFor("starry_night", PieceCountLevel.EASY)
        assertEquals(a, PuzzleState.seedFor("starry_night", PieceCountLevel.EASY))
        assertTrue(a != PuzzleState.seedFor("starry_night", PieceCountLevel.MEDIUM))
    }

    @Test
    fun codecRoundTrip() {
        for (count in listOf(4, 99, 108, 500, 513)) {
            val placed = (0 until count).filter { it % 3 == 0 || it == count - 1 }.toSet()
            val text = PlacedCodec.encode(placed, count)
            assertEquals((count + 3) / 4, text.length)
            assertEquals(placed, PlacedCodec.decode(text, count))
        }
        assertEquals(emptySet<Int>(), PlacedCodec.decode(PlacedCodec.encode(emptySet(), 99), 99))
    }

    @Test
    fun codecRejectsGarbage() {
        assertEquals(emptySet<Int>(), PlacedCodec.decode(null, 10))
        assertEquals(emptySet<Int>(), PlacedCodec.decode("zz", 8))
        assertEquals(emptySet<Int>(), PlacedCodec.decode("fff", 8))
        // bit além da contagem (10 peças: o último nibble só pode usar 2 bits)
        assertEquals(emptySet<Int>(), PlacedCodec.decode("00f", 10))
    }
}
