package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameCatalogItem
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.StarYellow
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun GameResourceDownloadDialog(
    game: GameCatalogItem,
    onReady: () -> Unit,
    onDismiss: () -> Unit
) {
    var progress by remember(game.id) { mutableFloatStateOf(0f) }
    val totalMb = remember(game.id) {
        when (game.id) {
            "mimic", "mic_grab" -> 18.4f
            "ludo" -> 12.6f
            "jakaro", "my_card" -> 15.2f
            "spy", "werewolf" -> 21.8f
            "pizza_sim", "delivery" -> 24.5f
            "petrol_sim" -> 19.7f
            else -> 16.0f
        }
    }
    val smoothProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(160),
        label = "game_dl_progress"
    )
    var stageLabel by remember { mutableStateOf("Connecting to ZYRO game server...") }

    LaunchedEffect(game.id) {
        val steps = listOf(
            0.14f to "Fetching ${game.name} audio & sprite pack...",
            0.34f to "Downloading interactive assets...",
            0.58f to "Unpacking game board & rules...",
            0.82f to "Verifying package checksum...",
            0.96f to "Launching room engine...",
            1.0f to "Ready! Starting ${game.name}..."
        )
        for ((target, label) in steps) {
            stageLabel = label
            progress = target
            delay(260L)
        }
        delay(240L)
        onReady()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(28.dp))
                .border(
                    1.5.dp,
                    Brush.linearGradient(listOf(StarYellow.copy(0.75f), ElectricCyan.copy(0.6f))),
                    RoundedCornerShape(28.dp)
                )
                .testTag("game_download_dialog"),
            color = Color(0xFF1A1238),
            shape = RoundedCornerShape(28.dp)
        ) {
            Box(
                modifier = Modifier.background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2E1A61), Color(0xFF1A1238), Color(0xFF120C2B))
                    )
                )
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .testTag("close_game_download")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cancel download", tint = Color.White.copy(0.8f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(listOf(RoyalViolet, RoseQuartz))
                            )
                            .border(2.dp, StarYellow.copy(0.75f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(game.emoji, fontSize = 42.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        game.name,
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Downloading Game Resources",
                        color = StarYellow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${String.format(java.util.Locale.US, "%.1f", totalMb * smoothProgress)} / ${String.format(java.util.Locale.US, "%.1f", totalMb)} MB",
                            color = Color.White.copy(0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${(smoothProgress * 100).toInt()}%",
                            color = ElectricCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { smoothProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = StarYellow,
                        trackColor = Color.White.copy(0.16f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stageLabel,
                        color = Color.White.copy(0.72f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun PlayableMiniGameDialog(
    game: GameCatalogItem,
    onDismiss: () -> Unit,
    onWinReward: (String, Long) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(28.dp))
                .border(
                    1.5.dp,
                    Brush.linearGradient(listOf(StarYellow.copy(0.8f), RoseQuartz.copy(0.6f))),
                    RoundedCornerShape(28.dp)
                )
                .testTag("playable_game_dialog"),
            color = Color(0xFF171033),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF2D1962), Color(0xFF19113B), Color(0xFF120C29))
                        )
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(RoyalViolet, ElectricCyan))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(game.emoji, fontSize = 24.sp)
                        }
                        Column {
                            Text(game.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Text("LIVE MINI-GAME • ${game.genre}", color = StarYellow, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_playable_game")) {
                        Icon(Icons.Default.Close, contentDescription = "Close game", tint = Color.White)
                    }
                }

                when (game.id) {
                    "mimic", "mic_grab" -> MimicKingMiniGame(game.name, onWinReward)
                    "ludo" -> LudoMiniGame(onWinReward)
                    "spy" -> SpyMiniGame(onWinReward)
                    "delivery", "pizza_sim" -> FoodRushMiniGame(game.name, onWinReward)
                    "jakaro", "my_card" -> CardDuelMiniGame(game.name, onWinReward)
                    "petrol_sim" -> PetrolPumpMiniGame(onWinReward)
                    "werewolf" -> SpaceWerewolfMiniGame(onWinReward)
                    else -> LudoMiniGame(onWinReward)
                }
            }
        }
    }
}

@Composable
private fun MimicKingMiniGame(title: String, onWinReward: (String, Long) -> Unit) {
    val prompts = remember {
        listOf(
            "Sing 1 line like a superstar in slow motion!",
            "Laugh like a cartoon villain for 3 seconds!",
            "Say 'ZYRO Party Tonight!' in a dramatic movie trailer voice!",
            "Mimic a racing car passing at top speed!",
            "Whisper a secret birthday wish with huge energy!"
        )
    }
    var round by remember { mutableIntStateOf(1) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var prompt by remember { mutableStateOf(prompts.first()) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(running, secondsLeft) {
        if (running && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
            if (secondsLeft == 0) {
                running = false
                val earned = Random.nextInt(75, 100)
                score += earned
                if (round >= 3) {
                    finished = true
                } else {
                    round += 1
                    prompt = prompts[round % prompts.size]
                }
            }
        }
    }

    GamePanelBox {
        Text("Round $round / 3 • Score: $score ⭐", color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            if (finished) "🏆 Show Complete! Final Score: $score" else "🎤 Prompt: $prompt",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(if (running) RoseQuartz else RoyalViolet)
                .border(3.dp, StarYellow, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Mic, contentDescription = "Mimic mic", tint = Color.White, modifier = Modifier.size(30.dp))
                Text(if (running) "${secondsLeft}s" else "READY", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        if (finished) {
            Button(
                onClick = {
                    onWinReward("$title Winner", 35L)
                    round = 1; score = 0; finished = false; prompt = prompts.first()
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse),
                modifier = Modifier.fillMaxWidth().testTag("mimic_claim_btn")
            ) { Text("Claim +35G & Play Again", fontWeight = FontWeight.Bold) }
        } else {
            Button(
                onClick = { if (!running) { secondsLeft = 4; running = true } },
                colors = ButtonDefaults.buttonColors(containerColor = if (running) Color(0xFF4A3B7A) else RoseQuartz),
                modifier = Modifier.fillMaxWidth().testTag("mimic_start_btn")
            ) { Text(if (running) "Performing..." else "Start 4s Mimic Round", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun LudoMiniGame(onWinReward: (String, Long) -> Unit) {
    var playerPos by remember { mutableIntStateOf(0) }
    var botPos by remember { mutableIntStateOf(0) }
    var lastDice by remember { mutableIntStateOf(1) }
    var status by remember { mutableStateOf("Roll the dice to reach Tile 20 first!") }
    val goal = 20
    val winner = when {
        playerPos >= goal -> "YOU"
        botPos >= goal -> "BOT"
        else -> null
    }

    GamePanelBox {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("🧑 You: $playerPos / $goal", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("🤖 Rival: $botPos / $goal", color = RoseQuartz, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (playerPos.toFloat() / goal).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)),
            color = ElectricCyan,
            trackColor = Color.White.copy(0.16f)
        )
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (botPos.toFloat() / goal).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)),
            color = RoseQuartz,
            trackColor = Color.White.copy(0.16f)
        )
        Spacer(Modifier.height(14.dp))
        val diceFace = listOf("⚀", "⚁", "⚂", "⚃", "⚄", "⚅")[lastDice - 1]
        Text(diceFace, fontSize = 54.sp, color = StarYellow)
        Text(status, color = Color.White.copy(0.9f), fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        if (winner == null) {
            Button(
                onClick = {
                    val roll = Random.nextInt(1, 7)
                    lastDice = roll
                    playerPos = (playerPos + roll).coerceAtMost(goal)
                    if (playerPos >= goal) {
                        status = "🎉 You reached Home first!"
                        onWinReward("Ludo Victory", 40L)
                    } else {
                        val botRoll = Random.nextInt(1, 6)
                        botPos = (botPos + botRoll).coerceAtMost(goal)
                        status = if (botPos >= goal) "Rival finished first! Try rematch." else "You rolled $roll • Rival rolled $botRoll"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                modifier = Modifier.fillMaxWidth().testTag("ludo_roll_btn")
            ) { Text("🎲 Roll Dice", color = Color(0xFF1A1238), fontWeight = FontWeight.ExtraBold) }
        } else {
            Button(
                onClick = { playerPos = 0; botPos = 0; lastDice = 1; status = "New match started!" },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse),
                modifier = Modifier.fillMaxWidth().testTag("ludo_reset_btn")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (winner == "YOU") "Won +40G! Play Again" else "Rematch Ludo", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SpyMiniGame(onWinReward: (String, Long) -> Unit) {
    val wordPairs = remember {
        listOf(
            Triple("Mango", "Papaya", listOf("Zara", "Ali", "Hamza", "Noor")),
            Triple("Guitar", "Violin", listOf("Bilal", "Ayesha", "Omar", "Hina")),
            Triple("Coffee", "Tea", listOf("Usman", "Sana", "Tariq", "Maha"))
        )
    }
    var roundIdx by remember { mutableIntStateOf(0) }
    var revealWord by remember { mutableStateOf(false) }
    var spyIdx by remember(roundIdx) { mutableIntStateOf(Random.nextInt(0, 4)) }
    var resultText by remember { mutableStateOf("") }
    val (citizenWord, spyWord, players) = wordPairs[roundIdx % wordPairs.size]

    GamePanelBox {
        Text(
            if (revealWord) "Your Secret Word: $citizenWord (Spy has '$spyWord')" else "Tap below to reveal your secret word card",
            color = StarYellow,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { revealWord = !revealWord },
            modifier = Modifier.testTag("spy_reveal_btn")
        ) { Text(if (revealWord) "Hide Card" else "Reveal Word Card", color = Color.White) }
        Spacer(Modifier.height(12.dp))
        Text("Vote who is the Spy:", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            players.forEachIndexed { idx, name ->
                val isSpyHint = idx == spyIdx
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (isSpyHint) {
                                resultText = "✅ Correct! $name was the Spy! +30G"
                                onWinReward("Spy Catcher", 30L)
                            } else {
                                resultText = "❌ Nope! $name was innocent. Spy was ${players[spyIdx]}."
                            }
                        }
                        .testTag("spy_vote_$idx"),
                    color = Color(0xFF392770),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🕵️", fontSize = 20.sp)
                        Text(name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (resultText.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(resultText, color = EmeraldPulse, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { roundIdx += 1; resultText = ""; revealWord = false },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet)
            ) { Text("Next Spy Round") }
        }
    }
}

@Composable
private fun FoodRushMiniGame(title: String, onWinReward: (String, Long) -> Unit) {
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(10) }
    var playing by remember { mutableStateOf(false) }
    var activeSlot by remember { mutableIntStateOf(0) }
    val foods = remember { listOf("🍕", "🍔", "🍟", "🌮") }

    LaunchedEffect(playing, timeLeft) {
        if (playing && timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
            if (timeLeft == 0) {
                playing = false
                if (score >= 8) onWinReward("$title Rush", 35L)
            }
        }
    }

    GamePanelBox {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Orders: $score", color = StarYellow, fontWeight = FontWeight.ExtraBold)
            Text("Time: ${timeLeft}s", color = if (timeLeft <= 3) RoseQuartz else ElectricCyan, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            foods.forEachIndexed { idx, emoji ->
                val hot = playing && idx == activeSlot
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(74.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (hot) RoseQuartz else Color(0xFF2B1F56))
                        .border(2.dp, if (hot) StarYellow else Color.White.copy(0.18f), RoundedCornerShape(16.dp))
                        .clickable(enabled = playing) {
                            if (idx == activeSlot) {
                                score += 1
                                activeSlot = Random.nextInt(0, foods.size)
                            }
                        }
                        .testTag("food_slot_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = if (hot) 34.sp else 24.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (!playing) {
            Button(
                onClick = { score = 0; timeLeft = 10; activeSlot = Random.nextInt(0, 4); playing = true },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                modifier = Modifier.fillMaxWidth().testTag("food_start_btn")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF1A1238))
                Text(if (score > 0) "Served $score! Play Again" else "Start 10s Food Rush (8+ = +35G)", color = Color(0xFF1A1238), fontWeight = FontWeight.ExtraBold)
            }
        } else {
            Text("Tap the glowing food order as fast as possible!", color = Color.White.copy(0.8f), fontSize = 12.sp)
        }
    }
}

@Composable
private fun CardDuelMiniGame(title: String, onWinReward: (String, Long) -> Unit) {
    val ranks = remember { listOf("2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A") }
    val suits = remember { listOf("♠️", "♥️", "♦️", "♣️") }
    var yourCard by remember { mutableStateOf("?") }
    var botCard by remember { mutableStateOf("?") }
    var outcome by remember { mutableStateOf("Draw a card to beat the Rival!") }
    var wins by remember { mutableIntStateOf(0) }

    GamePanelBox {
        Text("Wins: $wins • $title Arena", color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            CardTile("YOU", yourCard, ElectricCyan)
            Text("VS", color = StarYellow, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.align(Alignment.CenterVertically))
            CardTile("RIVAL", botCard, RoseQuartz)
        }
        Spacer(Modifier.height(12.dp))
        Text(outcome, color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                val pIdx = Random.nextInt(ranks.size)
                val bIdx = Random.nextInt(ranks.size)
                yourCard = "${ranks[pIdx]}${suits.random()}"
                botCard = "${ranks[bIdx]}${suits.random()}"
                when {
                    pIdx > bIdx -> {
                        wins += 1
                        outcome = "🎉 You won the duel! +25G"
                        onWinReward("$title Win", 25L)
                    }
                    pIdx < bIdx -> outcome = "Rival won this round. Draw again!"
                    else -> outcome = "Draw tie! Go again!"
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet),
            modifier = Modifier.fillMaxWidth().testTag("card_draw_btn")
        ) { Text("🃏 Draw Card", fontWeight = FontWeight.ExtraBold) }
    }
}

@Composable
private fun CardTile(label: String, value: String, accent: Color) {
    Surface(
        modifier = Modifier
            .size(width = 92.dp, height = 112.dp)
            .border(2.dp, accent, RoundedCornerShape(16.dp)),
        color = Color(0xFF281C54),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun PetrolPumpMiniGame(onWinReward: (String, Long) -> Unit) {
    var target by remember { mutableIntStateOf(Random.nextInt(15, 45)) }
    var filled by remember { mutableFloatStateOf(0f) }
    var filling by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("Stop the pump right on ${target}.0 L!") }

    LaunchedEffect(filling) {
        while (filling) {
            delay(65L)
            filled += 0.8f
            if (filled >= 55f) {
                filling = false
                msg = "Overflow! Try again."
            }
        }
    }

    GamePanelBox {
        Text("Target: $target.0 Liters", color = StarYellow, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        Text(
            "${String.format(java.util.Locale.US, "%.1f", filled)} L",
            color = ElectricCyan,
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (filled / 55f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(999.dp)),
            color = if (abs(filled - target) <= 1.5f) EmeraldPulse else ChampagneGold,
            trackColor = Color.White.copy(0.16f)
        )
        Spacer(Modifier.height(10.dp))
        Text(msg, color = Color.White, fontSize = 12.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (!filling) {
                        filled = 0f; filling = true; msg = "Filling... tap STOP at $target.0 L!"
                    } else {
                        filling = false
                        val diff = abs(filled - target)
                        if (diff <= 1.6f) {
                            msg = "⛽ Perfect fill! +35G bonus!"
                            onWinReward("Petrol Pump Ace", 35L)
                        } else {
                            msg = "Off by ${String.format(java.util.Locale.US, "%.1f", diff)} L. Retry!"
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = if (filling) RoseQuartz else EmeraldPulse),
                modifier = Modifier.weight(1f).testTag("petrol_action_btn")
            ) { Text(if (filling) "STOP" else "START PUMP", fontWeight = FontWeight.ExtraBold) }
            OutlinedButton(
                onClick = {
                    filling = false; filled = 0f; target = Random.nextInt(15, 45); msg = "New car! Target $target.0 L"
                }
            ) { Text("Next", color = Color.White) }
        }
    }
}

@Composable
private fun SpaceWerewolfMiniGame(onWinReward: (String, Long) -> Unit) {
    val crew = remember { listOf("Nova", "Kira", "Zayn", "Rami") }
    var impostorIdx by remember { mutableIntStateOf(Random.nextInt(crew.size)) }
    var phase by remember { mutableStateOf("Scan cabins & eject the impostor!") }
    val checked = remember { mutableStateListOf<Int>() }

    GamePanelBox {
        Text("🚀 Station Security Scan", color = StarYellow, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(phase, color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            crew.forEachIndexed { idx, name ->
                val isChecked = idx in checked
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (idx == impostorIdx) {
                                phase = "🎉 Impostor $name ejected! Crew saved (+35G)!"
                                onWinReward("Space Werewolf Win", 35L)
                                impostorIdx = Random.nextInt(crew.size)
                                checked.clear()
                            } else {
                                if (!isChecked) checked.add(idx)
                                phase = "$name is clear. Check another cabin!"
                            }
                        }
                        .testTag("werewolf_vote_$idx"),
                    color = if (isChecked) EmeraldPulse.copy(alpha = 0.3f) else Color(0xFF312266),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isChecked) "✅" else "🧑‍🚀", fontSize = 22.sp)
                        Text(name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun GamePanelBox(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(0.16f), RoundedCornerShape(20.dp)),
        color = Color(0xFF211748),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}
