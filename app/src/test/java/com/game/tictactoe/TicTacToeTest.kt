package com.game.tictactoe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TicTacToeTest {

    private val X = Player.X
    private val O = Player.O
    private val n: Player? = null

    @Test
    fun `detects a row, a column and a diagonal`() {
        assertEquals(Outcome(X, listOf(0, 1, 2)), TicTacToe.outcome(listOf(X, X, X, O, O, n, n, n, n)))
        assertEquals(Outcome(O, listOf(2, 5, 8)), TicTacToe.outcome(listOf(X, X, O, n, X, O, n, n, O)))
        assertEquals(Outcome(X, listOf(0, 4, 8)), TicTacToe.outcome(listOf(X, O, n, O, X, n, n, n, X)))
    }

    @Test
    fun `full board without a line is a draw`() {
        val o = TicTacToe.outcome(listOf(X, O, X, X, O, O, O, X, X))!!
        assertTrue(o.isDraw)
    }

    @Test
    fun `game in progress has no outcome`() {
        assertNull(TicTacToe.outcome(listOf(X, n, n, n, O, n, n, n, n)))
    }

    @Test
    fun `cpu takes the winning move`() {
        // O can win at 5 (3,4,5).
        val cells = listOf(X, X, n, O, O, n, X, n, n)
        assertEquals(5, TicTacToe.bestMove(cells, O))
    }

    @Test
    fun `cpu blocks the opponent`() {
        // X threatens 0,1,2.
        val cells = listOf(X, X, n, n, O, n, n, n, n)
        assertEquals(2, TicTacToe.bestMove(cells, O))
    }

    @Test
    fun `cannot play on a taken cell`() {
        val cells = TicTacToe.play(TicTacToe.emptyBoard(), 4, X)
        assertNotEquals(4, TicTacToe.bestMove(cells, O))
    }

    /** Tries every possible human game against Hard mode: the CPU must never lose. */
    @Test
    fun `hard cpu never loses`() {
        for (humanStarts in listOf(true, false)) {
            var games = 0
            fun explore(cells: List<Player?>, humanTurn: Boolean) {
                val o = TicTacToe.outcome(cells)
                if (o != null) {
                    assertNotEquals("Human beat the CPU: $cells", X, o.winner)
                    games++
                    return
                }
                if (humanTurn) {
                    TicTacToe.freeCells(cells).forEach { explore(TicTacToe.play(cells, it, X), false) }
                } else {
                    val move = TicTacToe.cpuMove(cells, O, Mode.CPU_HARD, Random(games))
                    explore(TicTacToe.play(cells, move, O), true)
                }
            }
            explore(TicTacToe.emptyBoard(), humanStarts)
            assertTrue(games > 0)
        }
    }
}
