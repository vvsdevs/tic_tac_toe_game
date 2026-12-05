package com.game.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.game.tictactoe.ui.theme.Gold
import com.game.tictactoe.ui.theme.Indigo
import com.game.tictactoe.ui.theme.Mint
import com.game.tictactoe.ui.theme.Night
import com.game.tictactoe.ui.theme.OColor
import com.game.tictactoe.ui.theme.Pink
import com.game.tictactoe.ui.theme.Sky
import com.game.tictactoe.ui.theme.TicTacToeTheme
import com.game.tictactoe.ui.theme.Violet
import com.game.tictactoe.ui.theme.XColor
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            TicTacToeTheme {
                TicTacToeApp()
            }
        }
    }
}

private val AccentBrush = Brush.linearGradient(listOf(Sky, Violet, Pink))

private fun Player.color() = if (this == Player.X) XColor else OColor

private fun playerName(p: Player, mode: Mode) = when {
    !mode.vsCpu -> "PLAYER ${p.name}"
    p == Player.X -> "YOU"
    else -> "CPU"
}

@Composable
fun TicTacToeApp(vm: GameViewModel = viewModel()) {
    val haptics = LocalHapticFeedback.current
    val marks = vm.cells.count { it != null }
    LaunchedEffect(marks) {
        if (marks > 0) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    val outcome = vm.outcome
    LaunchedEffect(outcome) {
        if (outcome != null) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Header()
            Spacer(Modifier.height(14.dp))
            ModeSelector(vm.mode, vm::selectMode)
            Spacer(Modifier.height(12.dp))
            Scoreboard(
                mode = vm.mode,
                xWins = vm.xWins,
                oWins = vm.oWins,
                draws = vm.draws,
                active = if (outcome == null) vm.turn else null
            )
            Spacer(Modifier.height(12.dp))
            StatusPill(statusText(vm))
            Spacer(Modifier.height(12.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val side = minOf(maxWidth, maxHeight, 440.dp)
                Board(
                    cells = vm.cells,
                    outcome = outcome,
                    enabled = outcome == null && !vm.isCpuThinking &&
                        !(vm.mode.vsCpu && vm.turn == GameViewModel.CPU),
                    onCellClick = vm::onCellClick,
                    modifier = Modifier.size(side)
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GradientButton(
                    text = if (outcome != null) "▶  Next Round" else "↻  Restart Round",
                    onClick = vm::nextRound,
                    modifier = Modifier.weight(1.3f)
                )
                GlassButton("Reset Score", vm::resetScores, Modifier.weight(1f))
            }
        }

        val celebrate = outcome?.winner != null &&
            (!vm.mode.vsCpu || outcome.winner == Player.X)
        if (celebrate) Confetti(key = vm.xWins + vm.oWins)
    }
}

private fun statusText(vm: GameViewModel): String {
    val o = vm.outcome
    val mode = vm.mode
    return when {
        o == null && vm.isCpuThinking -> "🤖 CPU is thinking…"
        o == null && mode.vsCpu -> "👉 Your turn: tap a square"
        o == null -> "👉 Player ${vm.turn.name}'s turn"
        o.isDraw && mode == Mode.CPU_HARD -> "🤝 Draw! Hard CPU can't be beaten 😉"
        o.isDraw -> "🤝 It's a draw!"
        mode.vsCpu && o.winner == Player.X -> "🎉 You win this round!"
        mode.vsCpu -> "🤖 CPU wins this round"
        else -> "🏆 Player ${o.winner!!.name} wins!"
    }
}

// ---------------------------------------------------------------- background

@Composable
private fun AnimatedBackground() {
    val t by rememberInfiniteTransition(label = "bg").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "bgPhase"
    )
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(Night, Indigo, Night)))
        val a = (t * 2 * PI).toFloat()
        val blobs = listOf(
            Triple(Sky, Offset(0.15f + 0.08f * sin(a), 0.2f), 0.5f),
            Triple(Pink, Offset(0.9f, 0.6f + 0.08f * sin(a + 2f)), 0.45f),
            Triple(Violet, Offset(0.35f + 0.1f * sin(a + 4f), 0.95f), 0.45f),
        )
        for ((color, center, r) in blobs) {
            val c = Offset(size.width * center.x, size.height * center.y)
            val radius = size.minDimension * r
            drawCircle(
                brush = Brush.radialGradient(listOf(color.copy(alpha = 0.3f), Color.Transparent), c, radius),
                radius = radius,
                center = c
            )
        }
    }
}

// ---------------------------------------------------------------- top section

@Composable
private fun Header() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Tic ", color = XColor, fontSize = 30.sp, fontWeight = FontWeight.Black)
            Text("Tac ", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
            Text("Toe", color = OColor, fontSize = 30.sp, fontWeight = FontWeight.Black)
        }
        Text(
            text = "Get three in a row to win",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp
        )
    }
}

private fun Modifier.glass(shape: RoundedCornerShape = RoundedCornerShape(18.dp)) = this
    .clip(shape)
    .background(Color.White.copy(alpha = 0.08f))
    .border(1.dp, Color.White.copy(alpha = 0.15f), shape)

@Composable
private fun ModeSelector(current: Mode, onSelect: (Mode) -> Unit) {
    Row(
        modifier = Modifier
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .glass(RoundedCornerShape(50))
            .padding(4.dp)
    ) {
        Mode.entries.forEach { m ->
            val selected = m == current
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .then(if (selected) Modifier.background(AccentBrush) else Modifier)
                    .clickable(role = Role.Tab) { onSelect(m) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = m.label,
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun Scoreboard(mode: Mode, xWins: Int, oWins: Int, draws: Int, active: Player?) {
    Row(
        modifier = Modifier
            .widthIn(max = 440.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PlayerTile(Player.X, playerName(Player.X, mode), xWins, active == Player.X, Modifier.weight(1f))
        DrawTile(draws, Modifier.weight(0.8f))
        PlayerTile(Player.O, playerName(Player.O, mode), oWins, active == Player.O, Modifier.weight(1f))
    }
}

@Composable
private fun PlayerTile(player: Player, name: String, score: Int, isActive: Boolean, modifier: Modifier) {
    val color = player.color()
    val border by animateColorAsState(
        if (isActive) color else Color.White.copy(alpha = 0.15f), label = "tileBorder"
    )
    val bg by animateColorAsState(
        if (isActive) color.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f), label = "tileBg"
    )
    val scale by animateFloatAsState(if (isActive) 1.04f else 1f, label = "tileScale")
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(bg)
            .border(if (isActive) 2.dp else 1.dp, border, shape)
            .padding(vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MarkIcon(player, Modifier.size(14.dp))
            Spacer(Modifier.size(6.dp))
            Text(name, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, letterSpacing = 1.2.sp)
        }
        Text(score.toString(), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DrawTile(draws: Int, modifier: Modifier) {
    Column(
        modifier = modifier
            .glass()
            .padding(vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("DRAWS", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, letterSpacing = 1.2.sp)
        Text(draws.toString(), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StatusPill(text: String) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut())
        },
        label = "status",
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    ) { value ->
        Text(
            text = value,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .glass(RoundedCornerShape(50))
                .padding(horizontal = 18.dp, vertical = 8.dp)
        )
    }
}

// ---------------------------------------------------------------- the board

@Composable
private fun Board(
    cells: List<Player?>,
    outcome: Outcome?,
    enabled: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .glass(RoundedCornerShape(28.dp))
            .padding(14.dp)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            val inset = size.minDimension * 0.03f
            val c = Color.White.copy(alpha = 0.18f)
            for (k in 1..2) {
                val x = size.width * k / 3f
                val y = size.height * k / 3f
                drawLine(c, Offset(x, inset), Offset(x, size.height - inset), stroke, StrokeCap.Round)
                drawLine(c, Offset(inset, y), Offset(size.width - inset, y), stroke, StrokeCap.Round)
            }
        }

        Column(Modifier.fillMaxSize()) {
            for (r in 0 until 3) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0 until 3) {
                        val index = r * 3 + c
                        val dimmed = outcome != null && (outcome.isDraw || index !in outcome.line)
                        Cell(
                            player = cells[index],
                            row = r,
                            column = c,
                            dimmed = dimmed,
                            enabled = enabled && cells[index] == null,
                            onClick = { onCellClick(index) },
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            }
        }

        if (outcome != null && !outcome.isDraw) {
            WinLine(outcome)
        }
    }
}

@Composable
private fun Cell(
    player: Player?,
    row: Int,
    column: Int,
    dimmed: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember(player) { Animatable(0f) }
    LaunchedEffect(player) {
        if (player != null) progress.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
    }
    val alpha by animateFloatAsState(if (dimmed) 0.3f else 1f, tween(400), label = "dim")

    Box(
        modifier = modifier
            .padding(6.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = "Row ${row + 1}, column ${column + 1}, " +
                    (player?.name ?: "empty")
            }
    ) {
        if (player != null) {
            Canvas(Modifier.fillMaxSize().padding(14.dp)) {
                drawMark(player, progress.value, alpha)
            }
        }
    }
}

/** Draws X as two strokes and O as a sweeping ring, [p] from 0 to 1. */
private fun DrawScope.drawMark(player: Player, p: Float, alpha: Float = 1f) {
    val color = player.color().copy(alpha = alpha)
    val w = size.minDimension * 0.13f
    val glow = color.copy(alpha = 0.25f * alpha)
    if (player == Player.X) {
        val first = (p * 2f).coerceIn(0f, 1f)
        val second = ((p - 0.5f) * 2f).coerceIn(0f, 1f)
        val a1 = Offset(0f, 0f)
        val b1 = Offset(size.width, size.height)
        val a2 = Offset(size.width, 0f)
        val b2 = Offset(0f, size.height)
        fun lerp(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
        if (first > 0f) {
            drawLine(glow, a1, lerp(a1, b1, first), w * 2f, StrokeCap.Round)
            drawLine(color, a1, lerp(a1, b1, first), w, StrokeCap.Round)
        }
        if (second > 0f) {
            drawLine(glow, a2, lerp(a2, b2, second), w * 2f, StrokeCap.Round)
            drawLine(color, a2, lerp(a2, b2, second), w, StrokeCap.Round)
        }
    } else {
        val inset = w / 2
        val arcSize = Size(size.width - w, size.height - w)
        val topLeft = Offset(inset, inset)
        drawArc(glow, -90f, 360f * p, false, topLeft, arcSize, style = Stroke(w * 2f, cap = StrokeCap.Round))
        drawArc(color, -90f, 360f * p, false, topLeft, arcSize, style = Stroke(w, cap = StrokeCap.Round))
    }
}

/** Small static mark used in the scoreboard. */
@Composable
private fun MarkIcon(player: Player, modifier: Modifier = Modifier) {
    Canvas(modifier) { drawMark(player, 1f) }
}

@Composable
private fun WinLine(outcome: Outcome) {
    val progress = remember(outcome) { Animatable(0f) }
    LaunchedEffect(outcome) {
        progress.animateTo(1f, tween(450, delayMillis = 300, easing = FastOutSlowInEasing))
    }
    val color = outcome.winner!!.color()
    Canvas(Modifier.fillMaxSize()) {
        val cell = size.width / 3f
        fun center(i: Int) = Offset((i % 3 + 0.5f) * cell, (i / 3 + 0.5f) * cell)
        val a = center(outcome.line.first())
        val b = center(outcome.line.last())
        // Stretch the line a little past the outer marks.
        val dx = (b.x - a.x) * 0.18f
        val dy = (b.y - a.y) * 0.18f
        val start = Offset(a.x - dx, a.y - dy)
        val end = Offset(b.x + dx, b.y + dy)
        val tip = Offset(start.x + (end.x - start.x) * progress.value, start.y + (end.y - start.y) * progress.value)
        val w = cell * 0.09f
        drawLine(color.copy(alpha = 0.3f), start, tip, w * 2.6f, StrokeCap.Round)
        drawLine(Color.White, start, tip, w, StrokeCap.Round)
    }
}

// ---------------------------------------------------------------- buttons + confetti

@Composable
private fun GradientButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(AccentBrush)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun GlassButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .glass(RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

private class Piece(val x: Float, val speed: Float, val delay: Float, val size: Float, val color: Color, val spin: Float)

/** One burst of falling confetti; touches pass straight through it. */
@Composable
private fun Confetti(key: Int) {
    val pieces = remember(key) {
        val colors = listOf(Sky, Pink, Gold, Mint, Violet, Color.White)
        List(80) {
            Piece(
                x = Random.nextFloat(),
                speed = 0.8f + Random.nextFloat() * 0.6f,
                delay = Random.nextFloat() * 0.3f,
                size = 7f + Random.nextFloat() * 10f,
                color = colors.random(),
                spin = Random.nextFloat() * 360f
            )
        }
    }
    val t = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { t.animateTo(1f, tween(2800, easing = LinearEasing)) }
    Canvas(Modifier.fillMaxSize()) {
        for (p in pieces) {
            val progress = ((t.value - p.delay) * p.speed).coerceAtLeast(0f)
            if (progress <= 0f || progress >= 1.1f) continue
            val y = -30f + progress * (size.height + 60f)
            val x = size.width * p.x + sin((progress * 8f + p.x * 10f).toDouble()).toFloat() * 30f
            rotate(p.spin + progress * 720f, pivot = Offset(x, y)) {
                drawRect(p.color, Offset(x - p.size / 2, y - p.size / 4), Size(p.size, p.size / 2))
            }
        }
    }
}
