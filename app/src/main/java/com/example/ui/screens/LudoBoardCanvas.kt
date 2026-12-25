package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.LudoRules
import com.example.data.LudoSeat
import kotlin.math.hypot

fun ludoColorForName(name: String): Color = when (name) {
    "RED" -> Color(0xFFE53935)
    "GREEN" -> Color(0xFF2E9E5B)
    "YELLOW" -> Color(0xFFF2B705)
    "BLUE" -> Color(0xFF2575FC)
    else -> Color(0xFF7B61FF)
}

@Composable
fun LudoBoardCanvas(
    seats: List<LudoSeat>,
    myUid: String,
    highlightedTokens: Set<Int>,
    onTokenTap: (tokenIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "ludo_pulse")
    val pulse by inf.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse),
        label = "token_glow"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(seats, myUid, highlightedTokens) {
                detectTapGestures { tap ->
                    if (highlightedTokens.isEmpty()) return@detectTapGestures
                    val mySeat = seats.firstOrNull { it.uid == myUid } ?: return@detectTapGestures
                    val cell = size.width / 15f
                    var bestIdx = -1
                    var bestDist = cell * 1.15f
                    highlightedTokens.forEach { tokenIdx ->
                        val prog = mySeat.tokens.getOrElse(tokenIdx) { -1 }
                        val (cxGrid, cyGrid) = LudoRules.cellCenterForProgress(mySeat.color, tokenIdx, prog)
                        val px = cxGrid * cell
                        val py = cyGrid * cell
                        val d = hypot(tap.x - px, tap.y - py)
                        if (d < bestDist) {
                            bestDist = d
                            bestIdx = tokenIdx
                        }
                    }
                    if (bestIdx in 0..3) {
                        onTokenTap(bestIdx)
                    }
                }
            }
    ) {
        val w = size.width
        val cell = w / 15f

        // ZYRO royal dark-purple & gold outer frame background
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF28194E), Color(0xFF170F30))),
            size = Size(w, w),
            cornerRadius = CornerRadius(cell * 0.5f, cell * 0.5f)
        )
        // White inner classic board base
        drawRect(color = Color(0xFFF7F4FF), topLeft = Offset(0f, 0f), size = Size(w, w))

        // 1) Draw 4 home yards
        fun drawYard(col: Int, row: Int, color: Color) {
            val left = col * cell
            val top = row * cell
            drawRect(color = color, topLeft = Offset(left, top), size = Size(6 * cell, 6 * cell))
            drawRoundRect(
                color = Color(0xFFFFFCF5),
                topLeft = Offset(left + 0.9f * cell, top + 0.9f * cell),
                size = Size(4.2f * cell, 4.2f * cell),
                cornerRadius = CornerRadius(cell * 0.45f, cell * 0.45f)
            )
            // 4 resting circles inside yard
            listOf(1.9f to 1.9f, 4.1f to 1.9f, 1.9f to 4.1f, 4.1f to 4.1f).forEach { (ox, oy) ->
                drawCircle(
                    color = color.copy(alpha = 0.28f),
                    radius = cell * 0.52f,
                    center = Offset(left + ox * cell, top + oy * cell)
                )
                drawCircle(
                    color = color,
                    radius = cell * 0.52f,
                    center = Offset(left + ox * cell, top + oy * cell),
                    style = Stroke(width = cell * 0.08f)
                )
            }
        }
        drawYard(0, 0, ludoColorForName("RED"))
        drawYard(9, 0, ludoColorForName("GREEN"))
        drawYard(9, 9, ludoColorForName("YELLOW"))
        drawYard(0, 9, ludoColorForName("BLUE"))

        // 2) Colored home columns + start squares
        LudoRules.HOME_COLUMN_COORDS.forEach { (colorName, cells) ->
            val col = ludoColorForName(colorName)
            cells.forEach { (r, c) ->
                drawRect(color = col.copy(alpha = 0.85f), topLeft = Offset(c * cell, r * cell), size = Size(cell, cell))
            }
            val startGlobal = LudoRules.START_OFFSETS[colorName] ?: 0
            val (sr, sc) = LudoRules.OUTER_TRACK_COORDS[startGlobal]
            drawRect(color = col, topLeft = Offset(sc * cell, sr * cell), size = Size(cell, cell))
        }

        // 3) Grid lines across all track squares
        LudoRules.OUTER_TRACK_COORDS.forEachIndexed { gi, (r, c) ->
            val isSafe = gi in LudoRules.SAFE_GLOBAL_INDICES
            drawRect(
                color = Color(0xFF281C4B).copy(alpha = 0.3f),
                topLeft = Offset(c * cell, r * cell),
                size = Size(cell, cell),
                style = Stroke(width = 1.2f)
            )
            if (isSafe && gi !in LudoRules.START_OFFSETS.values) {
                // Draw subtle gold star on safe star squares
                val cx = (c + 0.5f) * cell
                val cy = (r + 0.5f) * cell
                drawCircle(color = Color(0xFFFFD166).copy(alpha = 0.45f), radius = cell * 0.36f, center = Offset(cx, cy))
                val starPath = Path().apply {
                    moveTo(cx, cy - cell * 0.28f)
                    lineTo(cx + cell * 0.1f, cy - cell * 0.08f)
                    lineTo(cx + cell * 0.28f, cy)
                    lineTo(cx + cell * 0.1f, cy + cell * 0.08f)
                    lineTo(cx, cy + cell * 0.28f)
                    lineTo(cx - cell * 0.1f, cy + cell * 0.08f)
                    lineTo(cx - cell * 0.28f, cy)
                    lineTo(cx - cell * 0.1f, cy - cell * 0.08f)
                    close()
                }
                drawPath(starPath, color = Color(0xFFC58900))
            }
        }
        LudoRules.HOME_COLUMN_COORDS.values.flatten().forEach { (r, c) ->
            drawRect(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(c * cell, r * cell),
                size = Size(cell, cell),
                style = Stroke(width = 1.2f)
            )
        }

        // 4) Center Home Triangles (ZYRO Crown Goal)
        val cx = 7.5f * cell
        val cy = 7.5f * cell
        val x0 = 6f * cell
        val x1 = 9f * cell
        val y0 = 6f * cell
        val y1 = 9f * cell
        drawPath(Path().apply { moveTo(x0, y0); lineTo(cx, cy); lineTo(x0, y1); close() }, ludoColorForName("RED"))
        drawPath(Path().apply { moveTo(x0, y0); lineTo(x1, y0); lineTo(cx, cy); close() }, ludoColorForName("GREEN"))
        drawPath(Path().apply { moveTo(x1, y0); lineTo(x1, y1); lineTo(cx, cy); close() }, ludoColorForName("YELLOW"))
        drawPath(Path().apply { moveTo(x0, y1); lineTo(cx, cy); lineTo(x1, y1); close() }, ludoColorForName("BLUE"))
        drawCircle(color = Color(0xFFFFD166), radius = cell * 0.48f, center = Offset(cx, cy))
        drawCircle(color = Color(0xFF231347), radius = cell * 0.34f, center = Offset(cx, cy))

        // 5) Draw all player tokens (stack slightly offset if sharing a cell)
        val grouped = mutableMapOf<Pair<Int, Int>, MutableList<Triple<LudoSeat, Int, Int>>>()
        seats.forEach { seat ->
            seat.tokens.forEachIndexed { idx, prog ->
                val (gx, gy) = LudoRules.cellCenterForProgress(seat.color, idx, prog)
                val bucket = (gx * 2).toInt() to (gy * 2).toInt()
                grouped.getOrPut(bucket) { mutableListOf() }.add(Triple(seat, idx, prog))
            }
        }
        grouped.values.forEach { stack ->
            stack.forEachIndexed { stackPos, (seat, tokenIdx, prog) ->
                val (gx, gy) = LudoRules.cellCenterForProgress(seat.color, tokenIdx, prog)
                val spread = if (stack.size > 1) cell * 0.16f else 0f
                val dx = when (stackPos % 4) {
                    0 -> -spread
                    1 -> spread
                    2 -> -spread
                    else -> spread
                }
                val dy = when (stackPos % 4) {
                    0, 1 -> -spread * 0.6f
                    else -> spread * 0.6f
                }
                val px = gx * cell + dx
                val py = gy * cell + dy
                val baseColor = ludoColorForName(seat.color)
                val isMovable = seat.uid == myUid && tokenIdx in highlightedTokens
                val r = if (stack.size > 1) cell * 0.30f else cell * 0.36f

                if (isMovable) {
                    drawCircle(
                        color = Color(0xFFFFF176).copy(alpha = 0.85f),
                        radius = r * pulse * 1.25f,
                        center = Offset(px, py)
                    )
                }
                // Drop shadow
                drawCircle(color = Color.Black.copy(alpha = 0.32f), radius = r, center = Offset(px, py + 2.5f))
                // Token body
                drawCircle(color = baseColor, radius = r, center = Offset(px, py))
                // Crisp white/gold rim
                drawCircle(
                    color = if (isMovable) Color(0xFFFFE57F) else Color.White,
                    radius = r,
                    center = Offset(px, py),
                    style = Stroke(width = if (isMovable) 3.5f else 2.2f)
                )
                // Inner shine dot
                drawCircle(color = Color.White.copy(alpha = 0.72f), radius = r * 0.32f, center = Offset(px - r * 0.18f, py - r * 0.18f))
            }
        }

        // Gold outer border
        drawRect(
            color = Color(0xFFD4AF37),
            topLeft = Offset(0f, 0f),
            size = Size(w, w),
            style = Stroke(width = 4f)
        )
    }
}
