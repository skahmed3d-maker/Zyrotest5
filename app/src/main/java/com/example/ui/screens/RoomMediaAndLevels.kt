package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GuardRecord
import com.example.data.RoomDoc
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.StarYellow

/**
 * Background-safe Room music controller backed by RoomMusicService so audio
 * continues when the room is minimized OR when the app goes to the background.
 */
class RoomAudioPlayer {
    fun playLocalUri(context: android.content.Context, uri: Uri, title: String = "Phone Song", onError: (String) -> Unit = {}) {
        runCatching {
            com.example.data.RoomMusicService.playLocal(context, uri, title)
        }.onFailure { onError(it.message ?: "Failed to play local audio file.") }
    }

    fun playStreamUrl(context: android.content.Context, url: String, title: String = "Live Stream", onError: (String) -> Unit = {}) {
        runCatching {
            com.example.data.RoomMusicService.playStream(context, url, title)
        }.onFailure { onError(it.message ?: "Invalid stream URL.") }
    }

    fun pause(context: android.content.Context) {
        com.example.data.RoomMusicService.pause(context)
    }

    fun resume(context: android.content.Context) {
        com.example.data.RoomMusicService.resume(context)
    }

    fun stop(context: android.content.Context) {
        com.example.data.RoomMusicService.stop(context)
    }
}

@Composable
fun RoomMusicPickerDialog(
    room: RoomDoc,
    audioPlayer: RoomAudioPlayer,
    onUpdateRoomMusic: (playing: Boolean, title: String, streamUrl: String) -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var streamUrlInput by remember(room.musicStreamUrl) { mutableStateOf(room.musicStreamUrl) }
    var trackName by remember(room.musicTitle) { mutableStateOf(room.musicTitle.ifBlank { "No Song Selected" }) }
    var localOnlyActive by remember { mutableStateOf(com.example.data.RoomMusicService.isLocalPlayback && com.example.data.RoomMusicService.isPlayingState) }
    var localPlayingUi by remember { mutableStateOf(com.example.data.RoomMusicService.isLocalPlayback && com.example.data.RoomMusicService.isPlayingState) }
    var musicVolume by remember { mutableFloatStateOf(com.example.data.RoomMusicService.currentVolumeSetting) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            var fileName = "Phone Song"
            runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) fileName = cursor.getString(idx) ?: fileName
                    }
                }
            }
            trackName = fileName.take(48)
            localOnlyActive = true
            localPlayingUi = true
            audioPlayer.playLocalUri(context, uri, trackName) { err -> onToast(err) }
            onToast("Playing locally on this device only. Paste an HTTPS link below to share with the room.")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .border(1.5.dp, Brush.linearGradient(listOf(StarYellow.copy(0.75f), ElectricCyan.copy(0.6f))), RoundedCornerShape(26.dp))
                .testTag("room_music_picker_dialog"),
            color = Color(0xFF1A123A),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF311B69), Color(0xFF1B123D))))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = StarYellow)
                        Text("Room Music Player", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close music picker", tint = Color.White)
                    }
                }

                // Now Playing Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF281B59),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                when {
                                    localOnlyActive && localPlayingUi -> "LOCAL ONLY · PLAYING (THIS PHONE)"
                                    localOnlyActive -> "LOCAL ONLY · PAUSED"
                                    room.musicPlaying && room.musicStreamUrl.isNotBlank() -> "SHARED IN ROOM · PLAYING"
                                    room.musicPlaying -> "PLAYING"
                                    else -> "PAUSED"
                                },
                                color = if (room.musicPlaying || (localOnlyActive && localPlayingUi)) EmeraldPulse else StarYellow,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                trackName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    if (localOnlyActive) {
                                        if (localPlayingUi) {
                                            audioPlayer.pause(context)
                                            localPlayingUi = false
                                        } else {
                                            audioPlayer.resume(context)
                                            localPlayingUi = true
                                        }
                                    } else if (room.musicPlaying) {
                                        audioPlayer.pause(context)
                                        onUpdateRoomMusic(false, trackName, room.musicStreamUrl)
                                    } else if (room.musicStreamUrl.isNotBlank()) {
                                        audioPlayer.playStreamUrl(context, room.musicStreamUrl, trackName) { onToast(it) }
                                        onUpdateRoomMusic(true, trackName, room.musicStreamUrl)
                                    } else {
                                        onToast("Paste an HTTPS audio link to share music with the room.")
                                    }
                                },
                                modifier = Modifier.testTag("music_toggle_play_btn")
                            ) {
                                Icon(
                                    if (room.musicPlaying || (localOnlyActive && localPlayingUi)) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (room.musicPlaying || (localOnlyActive && localPlayingUi)) "Pause" else "Play",
                                    tint = StarYellow
                                )
                            }
                            IconButton(
                                onClick = {
                                    localOnlyActive = false
                                    localPlayingUi = false
                                    audioPlayer.stop(context)
                                    onUpdateRoomMusic(false, "No Song Selected", "")
                                },
                                modifier = Modifier.testTag("music_stop_btn")
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = "Stop", tint = RoseQuartz)
                            }
                        }
                    }
                }

                // Room Music Volume Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Music volume",
                        tint = StarYellow,
                        modifier = Modifier.size(18.dp)
                    )
                    Slider(
                        value = musicVolume,
                        onValueChange = { v ->
                            musicVolume = v
                            com.example.data.RoomMusicService.setVolume(context, v)
                        },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = StarYellow,
                            activeTrackColor = ElectricCyan,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.weight(1f).testTag("music_volume_slider")
                    )
                    Text(
                        "${(musicVolume * 100).toInt()}%",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Pick from phone gallery/storage
                Button(
                    onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pick_phone_song_btn"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pick Song from Phone (Local Only)", fontWeight = FontWeight.Bold)
                }
                Text(
                    "Local phone songs play on this device only (cloud audio upload / LiveKit track publishing not configured yet). Paste an HTTPS audio link below so everyone in the room hears the same song.",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )

                // Online audio stream URL
                OutlinedTextField(
                    value = streamUrlInput,
                    onValueChange = { streamUrlInput = it },
                    label = { Text("Online Audio Stream URL (https://...mp3)", color = Color.White.copy(0.75f)) },
                    leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, tint = ElectricCyan) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = Color.White.copy(0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("music_stream_url_input")
                )

                Button(
                    onClick = {
                        val clean = streamUrlInput.trim()
                        if (!clean.startsWith("https://", ignoreCase = true) && !clean.startsWith("http://", ignoreCase = true)) {
                            onToast("Enter a valid https:// audio link.")
                        } else {
                            localOnlyActive = false
                            trackName = clean.substringAfterLast("/").ifBlank { "Live Stream" }.take(40)
                            audioPlayer.playStreamUrl(context, clean, trackName) { err -> onToast(err) }
                            onUpdateRoomMusic(true, trackName, clean)
                            onToast("Streaming in sync for everyone in the room: $trackName")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("play_stream_url_btn"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Play Online Audio URL", color = Color(0xFF0E162B), fontWeight = FontWeight.ExtraBold)
                }

                // Quick interactive tabs matching WePlay Music Order view
                var selectedMusicTab by remember { mutableStateOf("Favorite") }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Favorite", "Shared", "Recent").forEach { mTab ->
                        val active = selectedMusicTab == mTab
                        Surface(
                            color = if (active) ChampagneGold else Color(0xFF281B59),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedMusicTab = mTab }
                        ) {
                            Text(
                                mTab,
                                color = if (active) Color(0xFF1A1238) else StarYellow,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 7.dp)
                            )
                        }
                    }
                }

                // Quick moods filtered by active tab
                val shownPresets = when (selectedMusicTab) {
                    "Shared" -> ZyroCatalog.musicPresets.drop(2).ifEmpty { ZyroCatalog.musicPresets.take(2) }
                    "Recent" -> listOf(room.musicTitle.ifBlank { "Lo-Fi Starlight" } to room.musicStreamUrl) + ZyroCatalog.musicPresets.take(1)
                    else -> ZyroCatalog.musicPresets.take(2)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    shownPresets.take(2).forEach { (preset, url) ->
                        OutlinedButton(
                            onClick = {
                                val cleanUrl = url.trim()
                                if (cleanUrl.startsWith("https://", true) || cleanUrl.startsWith("http://", true)) {
                                    localOnlyActive = false
                                    trackName = preset
                                    streamUrlInput = cleanUrl
                                    audioPlayer.playStreamUrl(context, cleanUrl, preset) { onToast(it) }
                                    onUpdateRoomMusic(true, preset, cleanUrl)
                                    onToast("Streaming for room: $preset")
                                } else {
                                    onToast("Paste an HTTPS MP3/stream link to share audio across all phones.")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text(preset, color = StarYellow, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
            }
        }
    }
}

@Composable
fun RoomLevelUpCongratsDialog(
    newLevel: Int,
    onApplyUnlockedBg: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val unlockedBgs = remember(newLevel) {
        ZyroCatalog.roomBgStyles.filter { ZyroCatalog.requiredLevelForBg(it.first) == newLevel }
    }
    val adminSlots = remember(newLevel) { ZyroCatalog.adminSlotsForLevel(newLevel) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(28.dp))
                .border(2.dp, Brush.linearGradient(listOf(StarYellow, RoseQuartz, ElectricCyan)), RoundedCornerShape(28.dp))
                .testTag("room_level_up_dialog"),
            color = Color(0xFF1D123D),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF471F85), Color(0xFF22134A))))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("🎉👑🎉", fontSize = 42.sp)
                Text(
                    "Congratulations!",
                    color = StarYellow,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Room Level $newLevel Unlocked!",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF2E1A61),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("🛡️ Admin Slots now: $adminSlots", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (unlockedBgs.isNotEmpty()) {
                            unlockedBgs.forEach { (_, label) ->
                                Text("✨ Unlocked BG: $label", color = StarYellow, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        } else {
                            Text("🔥 Room prestige & entrance aura boosted!", color = EmeraldPulse, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                if (unlockedBgs.isNotEmpty()) {
                    val first = unlockedBgs.first()
                    Button(
                        onClick = { onApplyUnlockedBg(first.first) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("apply_unlocked_bg_btn")
                    ) {
                        Text("Apply ${first.second}", color = Color(0xFF1B1033), fontWeight = FontWeight.ExtraBold)
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("close_level_up_btn")
                ) { Text("Awesome!", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun GuardLeaderboardDialog(
    targetName: String,
    targetUid: String,
    isSelf: Boolean,
    guards: List<GuardRecord>,
    onProtect: () -> Unit,
    onTapGuard: (GuardRecord) -> Unit = {},
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 580.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(1.5.dp, Brush.linearGradient(listOf(StarYellow.copy(0.85f), RoseQuartz.copy(0.6f))), RoundedCornerShape(28.dp))
                .testTag("guard_leaderboard_dialog"),
            color = Color(0xFF191136),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF341D6B), Color(0xFF1A1138))))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = StarYellow)
                        Column {
                            Text("Top 100 Guards", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Text("Protecting $targetName", color = StarYellow, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close guards", tint = Color.White)
                    }
                }

                // STRICT: Only OTHER users can protect you!
                if (!isSelf && targetUid.isNotBlank()) {
                    Button(
                        onClick = onProtect,
                        colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("guard_protect_other_btn"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Protect $targetName (+30 Guard Charm)", fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Surface(
                        color = Color(0xFF2B1C58),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Other users protect you or send gifts to rank here • 1 Charm = 5 Gold value.",
                            color = Color.White.copy(0.84f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Luxury Gold / Silver / Bronze 3-Crest Guard Podium
                val podiumEntries = remember(guards) {
                    guards.take(3).map { g ->
                        PodiumEntry(
                            id = g.id.ifBlank { g.senderUid },
                            name = g.senderName,
                            avatarEmoji = g.senderAvatar.ifBlank { "🛡️" },
                            scoreText = "${g.totalCharm} Charm"
                        )
                    }
                }
                MetallicPodiumRow(
                    entries = podiumEntries,
                    onTapEntry = { entry ->
                        guards.firstOrNull { (it.id.ifBlank { it.senderUid }) == entry.id }?.let(onTapGuard)
                    }
                )

                if (guards.size <= 3) {
                    Text(
                        if (guards.isEmpty()) "Gifts & Guard protection from friends will fill #1 – #100."
                        else "Showing Top ${guards.size} Guards • Ranks #4 – #100 appear below as supporters join.",
                        color = Color.White.copy(0.68f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
                    ) {
                        itemsIndexed(guards.drop(3), key = { _, g -> g.id.ifBlank { g.senderUid } }) { index, g ->
                            val rank = index + 4
                            Surface(
                                color = Color(0xFF24184A),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onTapGuard(g) }
                                    .testTag("guard_row_${g.senderUid}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        "#$rank",
                                        color = Color.White.copy(0.75f),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.width(32.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(RoyalViolet, RoseQuartz))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(g.senderAvatar.ifBlank { "🛡️" }, fontSize = 18.sp)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(g.senderName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "🎁 ${g.giftCharm} Gift  •  🛡️ ${g.protectCharm} Protect",
                                            color = Color.White.copy(0.72f),
                                            fontSize = 11.sp
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${g.totalCharm}", color = StarYellow, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                        Text("Charm", color = ElectricCyan, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
