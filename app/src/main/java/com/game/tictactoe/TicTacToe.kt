package com.game.tictactoe

import kotlin.random.Random

enum class Player {
    X, O;

    val other: Player get() = if (this == X) O else X
}

enum class Mode(val label: String) {
    CPU_EASY("🤖 Easy"),
    CPU_HARD("🧠 Hard"),
    TWO_PLAYERS("👥 2 Players");

    val vsCpu: Boolean get() = this != TWO_PLAYERS
}

/** The result of a finished round. [line] is empty for a draw. */
data class Outcome(val winner: Player?, val line: List<Int> = emptyList()) {
    val isDraw: Boolean get() = winner == null
}

/** Pure game rules and AI, with no Android code, so they can be unit tested. */
object TicTacToe {

    val LINES: List<List<Int>> = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // rows
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // columns
        listOf(0, 4, 8), listOf(2, 4, 6),                   // diagonals
    )

    fun emptyBoard(): List<Player?> = List(9) { null }

    /** Returns the outcome if the round is over, or null if it is still going. */
    fun outcome(cells: List<Player?>): Outcome? {
        for (line in LINES) {
            val p = cells[line[0]] ?: continue
            if (cells[line[1]] == p && cells[line[2]] == p) return Outcome(p, line)
        }
        return if (cells.all { it != null }) Outcome(null) else null
    }

    fun freeCells(cells: List<Player?>): List<Int> = cells.indices.filter { cells[it] == null }

    fun play(cells: List<Player?>, index: Int, player: Player): List<Player?> {
        require(cells[index] == null) { "Cell $index is taken" }
        return cells.toMutableList().also { it[index] = player }
    }

    /** The CPU's move for [mode]: Hard never loses, Easy makes mistakes half the time. */
    fun cpuMove(cells: List<Player?>, cpu: Player, mode: Mode, random: Random = Random.Default): Int {
        val free = freeCells(cells)
        require(free.isNotEmpty()) { "Board is full" }
        if (mode == Mode.CPU_EASY && random.nextFloat() < 0.5f) return free.random(random)
        return bestMove(cells, cpu, random)
    }

    /** Perfect play with minimax. Among equally good moves it picks one at random. */
    fun bestMove(cells: List<Player?>, player: Player, random: Random = Random.Default): Int {
        val scored = freeCells(cells).map { i ->
            i to minimax(play(cells, i, player), player, current = player.other, depth = 1)
        }
        val best = scored.maxOf { it.second }
        return scored.filter { it.second == best }.map { it.first }.random(random)
    }

    /** Score from [me]'s point of view: quicker wins and slower losses score better. */
    private fun minimax(cells: List<Player?>, me: Player, current: Player, depth: Int): Int {
        outcome(cells)?.let { o ->
            return when (o.winner) {
                null -> 0
                me -> 10 - depth
                else -> depth - 10
            }
        }
        val scores = freeCells(cells).map { i ->
            minimax(play(cells, i, current), me, current.other, depth + 1)
        }
        return if (current == me) scores.max() else scores.min()
    }
}
