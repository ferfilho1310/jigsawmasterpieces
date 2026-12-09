package com.games.jigsawmasterpieces.core

import com.games.jigsawmasterpieces.core.PieceCountLevel.EASY
import com.games.jigsawmasterpieces.core.PieceCountLevel.EXPERT
import com.games.jigsawmasterpieces.core.PieceCountLevel.HARD
import com.games.jigsawmasterpieces.core.PieceCountLevel.MASTER
import com.games.jigsawmasterpieces.core.PieceCountLevel.MEDIUM
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuseumTest {

    @Test
    fun frameFollowsBestLevel() {
        assertNull(Frame.of(emptySet()))
        assertEquals(Frame.WOOD, Frame.of(setOf(EASY)))
        assertEquals(Frame.SILVER, Frame.of(setOf(EASY, HARD)))
        assertEquals(Frame.GOLD, Frame.of(setOf(EXPERT)))
        assertEquals(Frame.MASTERPIECE, Frame.of(setOf(MEDIUM, MASTER)))
    }

    @Test
    fun upgradeOnlyWhenBetter() {
        assertEquals(Frame.WOOD, Frame.upgrade(emptySet(), EASY))
        assertEquals(Frame.SILVER, Frame.upgrade(setOf(EASY), HARD))
        assertNull(Frame.upgrade(setOf(HARD), EASY))
        assertNull(Frame.upgrade(setOf(HARD), HARD))
    }

    private val museum = listOf(
        "japan" to listOf("wave", "fuji", "plum"),
        "space" to listOf("moon", "sun"),
    )

    @Test
    fun roomsCountFramedArtworks() {
        val done = mapOf("wave" to setOf(EASY), "fuji" to setOf(MASTER), "moon" to setOf(MEDIUM), "sun" to setOf(EASY))
        val rooms = MuseumRules.rooms(museum) { done[it].orEmpty() }
        assertEquals(RoomProgress("japan", 3, 2), rooms[0])
        assertEquals(1, rooms[0].missing)
        assertFalse(rooms[0].isComplete)
        assertTrue(rooms[1].isComplete)
    }

    @Test
    fun roomCompletedOnlyByTheLastFirstFrame() {
        val before = mapOf("wave" to setOf(EASY), "fuji" to setOf(EASY))
        assertEquals("japan", MuseumRules.roomCompletedBy("plum", museum) { before[it].orEmpty() })
        // replaying an already framed artwork doesn't complete anything again
        val all = before + ("plum" to setOf(EASY))
        assertNull(MuseumRules.roomCompletedBy("plum", museum) { all[it].orEmpty() })
        // still missing another one
        assertNull(MuseumRules.roomCompletedBy("moon", museum) { before[it].orEmpty() })
        assertNull(MuseumRules.roomCompletedBy("unknown", museum) { before[it].orEmpty() })
    }
}

class DailyPuzzleTest {

    private val ids = (1..80).map { "art$it" }

    @Test
    fun sameDaySamePick() {
        assertEquals(DailyPuzzle.artworkFor(ids, 20_000), DailyPuzzle.artworkFor(ids, 20_000))
    }

    @Test
    fun neverRepeatsWithinThirtyDays() {
        for (size in listOf(80, 61, 45, 25, 10)) {
            val list = ids.take(size)
            val window = minOf(DailyPuzzle.REPEAT_WINDOW, size / 3)
            val days = (19_000L until 19_000L + size * 6)
            val picks = days.map { DailyPuzzle.artworkFor(list, it) }
            for (i in picks.indices) {
                val recent = picks.subList(maxOf(0, i - window), i)
                assertFalse("size=$size day=$i ${picks[i]}", picks[i] in recent)
            }
        }
    }

    @Test
    fun everyArtworkAppearsOncePerCycle() {
        val start = 20_000L - Math.floorMod(20_000L, 80L)
        val cycle = (start until start + 80).map { DailyPuzzle.artworkFor(ids, it) }
        assertEquals(ids.toSet(), cycle.toSet())
    }

    @Test
    fun sizeByWeekday() {
        assertEquals(EASY, DailyPuzzle.levelFor(1))
        assertEquals(EASY, DailyPuzzle.levelFor(2))
        assertEquals(MEDIUM, DailyPuzzle.levelFor(3))
        assertEquals(MEDIUM, DailyPuzzle.levelFor(4))
        assertEquals(HARD, DailyPuzzle.levelFor(5))
        assertEquals(EXPERT, DailyPuzzle.levelFor(6))
        assertEquals(EXPERT, DailyPuzzle.levelFor(7))
        assertNull(DailyPuzzle.pick(emptyList(), 1, 1))
        assertNotNull(DailyPuzzle.pick(ids, 1, 1))
    }

    @Test
    fun streakGrowsResetsAndRewards() {
        var s = Streak()
        assertEquals(0, s.shown(100))
        s = s.onDailyCompleted(100)
        assertEquals(1, s.current)
        assertEquals(s, s.onDailyCompleted(100))
        val two = s.onDailyCompleted(101)
        val three = two.onDailyCompleted(102)
        assertEquals(3, three.current)
        assertEquals(2, Streak.rewardFor(two, three))
        assertEquals(0, Streak.rewardFor(three, three))
        assertEquals(3, three.shown(103))
        assertEquals(0, three.shown(104))
        assertEquals(1, three.onDailyCompleted(105).current)
        assertTrue(three.completedToday(102))
    }
}

class DetailChallengeTest {

    @Test
    fun hitUsesRealDistance() {
        val d = Detail(0.5f, 0.5f, 0.05f)
        // imagem 2000x1000: raio = 50 px
        assertTrue(d.isHit(0.5f + 40f / 2000f, 0.5f, 2000f, 1000f))
        assertFalse(d.isHit(0.5f + 60f / 2000f, 0.5f, 2000f, 1000f))
        assertTrue(d.isHit(0.5f, 0.5f + 40f / 1000f, 2000f, 1000f))
        assertFalse(d.isHit(0.5f, 0.5f + 60f / 1000f, 2000f, 1000f))
    }

    @Test
    fun cropMapping() {
        val d = Detail(0.6f, 0.5f, 0.05f)
        val c = d.inCrop(0.2f, 0f, 1f, 1f)!!
        assertEquals(0.5f, c.x, 1e-5f)
        assertEquals(0.5f, c.y, 1e-5f)
        assertEquals(0.05f / 0.8f, c.radius, 1e-5f)
        assertNull(d.inCrop(0.7f, 0f, 1f, 1f))
    }

    @Test
    fun threeAttemptsThenReveal() {
        var s = DetailChallengeState()
        s = s.tap(false, 0.1f, 0.1f)
        s = s.tap(false, 0.2f, 0.2f)
        assertEquals(1, s.attemptsLeft)
        assertFalse(s.finished)
        s = s.tap(false, 0.3f, 0.3f)
        assertTrue(s.revealed)
        assertFalse(s.solved)
        assertEquals(s, s.tap(true, 0.5f, 0.5f))
        assertTrue(DetailChallengeState().tap(true, 0f, 0f).solved)
        assertTrue(DetailChallengeState().skip().revealed)
    }
}

class ReminderTest {
    private val h = ReminderSchedule.HOUR
    private val d = ReminderSchedule.DAY
    private val brt = -3 * h // America/Sao_Paulo

    /** Meia-noite local de um dia qualquer, em UTC. */
    private val localMidnight = 20_000 * d - brt

    @Test
    fun firstReminderTwelveHoursLaterInsideWindow() {
        val lastOpen = localMidnight + 8 * h // 8h local → 20h local
        assertEquals(lastOpen + 12 * h, ReminderSchedule.nextFireAt(lastOpen, 0, brt))
    }

    @Test
    fun lateNightIsPushedToNineAm() {
        val lastOpen = localMidnight + 14 * h // 14h → 2h do dia seguinte → 9h
        assertEquals(localMidnight + d + 9 * h, ReminderSchedule.nextFireAt(lastOpen, 0, brt))
        val evening = localMidnight + 10 * h // 10h → 22h → 9h do dia seguinte
        assertEquals(localMidnight + d + 9 * h, ReminderSchedule.nextFireAt(evening, 0, brt))
    }

    @Test
    fun backsOffAndStops() {
        val t = localMidnight + 10 * h
        assertEquals(t + d, ReminderSchedule.nextFireAt(t, 1, brt))
        assertEquals(t + 3 * d, ReminderSchedule.nextFireAt(t, 2, brt))
        assertEquals(t + 7 * d, ReminderSchedule.nextFireAt(t, 3, brt))
        assertNull(ReminderSchedule.nextFireAt(t, 4, brt))
    }

    @Test
    fun messagePriority() {
        val rooms = listOf(RoomProgress("japan", 9, 7), RoomProgress("space", 8, 8))
        assertEquals(
            ReminderMessage.Unfinished("starry", 64, 36),
            ReminderMessage.choose(UnfinishedGame("starry", 64, 36), "wave", false, rooms, 3),
        )
        assertEquals(
            ReminderMessage.Daily("wave"),
            ReminderMessage.choose(UnfinishedGame("starry", 10, 90), "wave", false, rooms, 3),
        )
        assertEquals(ReminderMessage.RoomAlmostDone("japan", 2), ReminderMessage.choose(null, "wave", true, rooms, 3))
        assertEquals(ReminderMessage.KeepStreak(3), ReminderMessage.choose(null, null, true, listOf(RoomProgress("a", 9, 1)), 3))
        assertEquals(ReminderMessage.Generic, ReminderMessage.choose(null, null, true, emptyList(), 0))
    }

    @Test
    fun hintSourceAndPrompt() {
        assertEquals(HintSource.FREE, HintSource.choose(1, 5))
        assertEquals(HintSource.BANK, HintSource.choose(0, 5))
        assertEquals(HintSource.AD, HintSource.choose(0, 0))
        assertFalse(NotificationPrompt.shouldAsk(0, 0, false))
        assertTrue(NotificationPrompt.shouldAsk(1, 0, false))
        assertFalse(NotificationPrompt.shouldAsk(3, 1, false))
        assertTrue(NotificationPrompt.shouldAsk(5, 1, false))
        assertFalse(NotificationPrompt.shouldAsk(9, 2, false))
        assertFalse(NotificationPrompt.shouldAsk(9, 0, true))
    }
}
