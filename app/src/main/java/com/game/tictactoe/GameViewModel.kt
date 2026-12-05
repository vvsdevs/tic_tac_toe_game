package com.game.tictactoe

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Against the CPU the human is always X and the CPU is O. */
class GameViewModel : ViewModel() {

    var mode by mutableStateOf(Mode.CPU_HARD)
        private set

    var cells by mutableStateOf(TicTacToe.emptyBoard())
        private set

    var turn by mutableStateOf(Player.X)
        private set

    var outcome by mutableStateOf<Outcome?>(null)
        private set

    var isCpuThinking by mutableStateOf(false)
        private set

    var xWins by mutableIntStateOf(0)
        private set
    var oWins by mutableIntStateOf(0)
        private set
    var draws by mutableIntStateOf(0)
        private set

    /** Who opens the round; it swaps every round so both sides get to start. */
    private var starter = Player.X
    private var cpuJob: Job? = null

    fun onCellClick(index: Int) {
        if (outcome != null || isCpuThinking || cells[index] != null) return
        if (mode.vsCpu && turn == CPU) return
        place(index)
        if (outcome == null && mode.vsCpu) playCpu()
    }

    fun nextRound() {
        cpuJob?.cancel()
        isCpuThinking = false
        cells = TicTacToe.emptyBoard()
        outcome = null
        starter = starter.other
        turn = starter
        if (mode.vsCpu && turn == CPU) playCpu()
    }

    fun selectMode(newMode: Mode) {
        if (newMode == mode) return
        mode = newMode
        resetScores()
    }

    fun resetScores() {
        xWins = 0; oWins = 0; draws = 0
        starter = Player.O // nextRound() swaps it, so X opens
        nextRound()
    }

    private fun place(index: Int) {
        cells = TicTacToe.play(cells, index, turn)
        val result = TicTacToe.outcome(cells)
        if (result == null) {
            turn = turn.other
            return
        }
        outcome = result
        when (result.winner) {
            Player.X -> xWins++
            Player.O -> oWins++
            null -> draws++
        }
    }

    private fun playCpu() {
        isCpuThinking = true
        cpuJob = viewModelScope.launch {
            delay(550) // a short "thinking" pause feels more natural
            val move = TicTacToe.cpuMove(cells, CPU, mode)
            isCpuThinking = false
            place(move)
        }
    }

    companion object {
        val CPU = Player.O
    }
}
