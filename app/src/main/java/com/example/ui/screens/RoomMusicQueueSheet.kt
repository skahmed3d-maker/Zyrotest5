package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.RoomDoc
import com.example.data.RoomMusicFavoritePrefs
import com.example.data.RoomMusicService
import com.example.data.RoomSongEntry
import com.example.data.YouTubeLinkParser
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import kotlinx.coroutines.delay

@Composable
fun RoomSpinningMusicDisc(
    songTitle: String,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "music_disc")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (isPlaying) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disc_angle"
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, if (isPlaying) StarYellow.copy(0.75f) else Color.White.copy(0.25f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("room_spinning_music_disc"),
        color = Color(0xCC160F30),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .rotate(if (isPlaying) angle else 0f)
                    .clip(CircleShape)
                    .background(Brush.sweepGradient(listOf(Color(0xFF1F1F2E), Color(0xFF3E2D6B), Color(0xFF12121F), Color(0xFF2B2250)))),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(22.dp)) {
                    drawCircle(Color.White.copy(0.16f), radius = size.minDimension * 0.36f)
                    drawCircle(StarYellow, radius = size.minDimension * 0.16f)
                    drawLine(
                        Color.White.copy(0.35f),
                        Offset(size.width * 0.5f, 0f),
                        Offset(size.width * 0.5f, size.height * 0.28f),
                        strokeWidth = 1.5f
                    )
                }
            }
            Text(
                text = songTitle.ifBlank { "No Songs" },
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(84.dp)
            )
        }
    }
}

@Composable
private fun MiniEqualizerBars(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "eq")
    val b1 by inf.animateFloat(0.25f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1")
    val b2 by inf.animateFloat(0.9f, 0.2f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "b2")
    val b3 by inf.animateFloat(0.35f, 0.95f, infiniteRepeatable(tween(360), RepeatMode.Reverse), label = "b3")
    Row(
        modifier = modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(b1, b2, b3).forEach { frac ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(frac.coerceIn(0.2f, 1f))
                    .clip(RoundedCornerShape(2.dp))
                    .background(EmeraldPulse)
            )
        }
    }
}

@Composable
fun RoomMusicQueueDialog(
    room: RoomDoc,
    isSeatedOrOwner: Boolean,
    canControlMusic: Boolean,
    audioPlayer: RoomAudioPlayer,
    onAddSongToQueue: (title: String, artist: String, streamUrl: String) -> Unit,
    onUpdateQueueState: (
        queue: List<RoomSongEntry>?,
        currentIndex: Int?,
        playing: Boolean?,
        repeatMode: String?,
        volume: Float?,
        positionMs: Long?
    ) -> Unit,
    onUpdateQueueMode: (mode: String) -> Unit = {},
    onQueueAuditAction: (action: String, detail: String) -> Unit = { _, _ -> },
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val queue = remember(room.musicQueueEntries) { RoomSongEntry.parseList(room.musicQueueEntries) }
    val activeIdx = room.musicCurrentIndex.coerceIn(0, (queue.size - 1).coerceAtLeast(0))
    val activeSong = queue.getOrNull(activeIdx)
    val activeQueueMode = if (room.musicQueueMode == "MANUAL") "MANUAL" else "AUTO"

    var mainTab by remember { mutableIntStateOf(0) } // 0=Queue, 1=Picker
    var pickerTab by remember { mutableIntStateOf(1) } // 0=Favorite, 1=Shared, 2=Recent
    var searchQuery by remember { mutableStateOf("") }
    var newTitle by remember { mutableStateOf("") }
    var newArtist by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }
    var favorites by remember { mutableStateOf(RoomMusicFavoritePrefs.getFavorites(context)) }
    var recents by remember { mutableStateOf(RoomMusicFavoritePrefs.getRecent(context)) }
    var localSongs by remember { mutableStateOf(RoomMusicFavoritePrefs.getLocalPhoneSongs(context)) }
    var showYtSongBrowser by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var activeLocalOrYtSong by remember { mutableStateOf<RoomSongEntry?>(null) }
    var activeLocalOrYtPlaying by remember { mutableStateOf(false) }
    var volumeSlider by remember(room.musicVolume) { mutableFloatStateOf(room.musicVolume.toFloat().coerceIn(0f, 1f)) }
    var progressMs by remember(room.musicStreamUrl, room.musicPlaying, activeLocalOrYtSong?.id, activeLocalOrYtPlaying) { mutableLongStateOf(0L) }

    val combinedQueue = remember(queue, localSongs) { queue + localSongs }
    val activePlayingNow = room.musicPlaying || activeLocalOrYtPlaying

    LaunchedEffect(activePlayingNow, room.musicStreamUrl, activeLocalOrYtSong?.id) {
        if (!activePlayingNow) return@LaunchedEffect
        val start = System.currentTimeMillis()
        while (true) {
            progressMs = (System.currentTimeMillis() - start).coerceAtLeast(0L)
            delay(1000L)
        }
    }

    androidx.compose.runtime.DisposableEffect(canControlMusic, activeQueueMode, room.musicRepeatMode, queue.size, activeIdx) {
        val shouldAutoAdvance = activeQueueMode == "AUTO" && room.musicRepeatMode != "ONE" && queue.isNotEmpty()
        RoomMusicService.autoAdvanceEnabled = shouldAutoAdvance
        RoomMusicService.onTrackCompleted = if (canControlMusic && shouldAutoAdvance) {
            {
                val nextIdx = if (activeIdx + 1 < queue.size) activeIdx + 1 else if (room.musicRepeatMode == "ALL") 0 else -1
                if (nextIdx in queue.indices) {
                    onUpdateQueueState(null, nextIdx, true, null, null, 0L)
                    onQueueAuditAction("AUTO_NEXT", "Auto-advanced to ${queue[nextIdx].title}")
                } else {
                    onUpdateQueueState(null, null, false, null, null, 0L)
                }
            }
        } else null
        onDispose {
            RoomMusicService.onTrackCompleted = null
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            var fileName = "Phone Song"
            runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) fileName = c.getString(idx) ?: fileName
                    }
                }
            }
            val cleanTitle = fileName.substringBeforeLast(".").ifBlank { "Phone Song" }.take(48)
            val localEntry = RoomSongEntry(
                id = "loc_${System.currentTimeMillis()}",
                title = cleanTitle,
                artist = "Phone Audio",
                streamUrl = uri.toString(),
                uploaderUid = "local_phone",
                uploaderName = "Phone"
            )
            localSongs = RoomMusicFavoritePrefs.addLocalPhoneSong(context, localEntry)
            mainTab = 0
            onToast("Added \"$cleanTitle\" to playlist — tap Play when ready!")
        }
    }

    if (showYtSongBrowser) {
        InAppYouTubeBrowserDialog(
            title = "Order Song from YouTube",
            addButtonLabel = "Order Song",
            initialUrl = "https://m.youtube.com/results?search_query=songs",
            onSelectYouTubeVideo = { ytTitle, ytUrl ->
                if (!isSeatedOrOwner) {
                    onToast("Take a seat to add a song.")
                } else {
                    onAddSongToQueue(ytTitle, "YouTube Audio", ytUrl)
                    val ytEntry = RoomSongEntry(
                        id = "yt_${System.currentTimeMillis()}",
                        title = ytTitle,
                        artist = "YouTube Audio",
                        streamUrl = ytUrl,
                        uploaderUid = "youtube",
                        uploaderName = "YouTube"
                    )
                    RoomMusicFavoritePrefs.recordRecent(context, ytEntry)
                    recents = RoomMusicFavoritePrefs.getRecent(context)
                    mainTab = 0
                    onToast("Ordered \"$ytTitle\" — tap Play in Queue when ready!")
                }
                showYtSongBrowser = false
            },
            onDismiss = { showYtSongBrowser = false }
        )
    }

    val sharedPresets = remember {
        listOf(
            RoomSongEntry("sh_1", "Lo-Fi Starlight", "ZYRO Radio", "https://stream.zeno.fm/0r0xa792kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_2", "Chillhop Midnight", "ZYRO Vibes", "https://stream.zeno.fm/f3wvbbqmdg8uv", "system", "ZYRO"),
            RoomSongEntry("sh_3", "Ambient Galaxy", "ZYRO Lounge", "https://stream.zeno.fm/yn65fsaurfhvv", "system", "ZYRO"),
            RoomSongEntry("sh_4", "Desi Lo-Fi Chill", "Bollywood Beats", "https://stream.zeno.fm/2x83a7z3kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_5", "Hindi Acoustic Hits", "Desi Unplugged", "https://stream.zeno.fm/f9q7b6w2kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_6", "Bollywood Retro 90s", "Evergreen Hits", "https://stream.zeno.fm/8m42r8u9kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_7", "Punjabi Drive Mix", "Bhangra Radio", "https://stream.zeno.fm/q2k8t5v4kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_8", "Sufi Soul Nights", "Qawwali & Sufi", "https://stream.zeno.fm/c3p6m2x7kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_9", "Smooth Jazz Café", "Late Night Jazz", "https://stream.zeno.fm/9r58h3d1kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_10", "Acoustic Sunset", "Guitar Radio", "https://stream.zeno.fm/e6w4n7s2kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_11", "Soft Piano Dreams", "Classical Chill", "https://stream.zeno.fm/k7z1d9q3kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_12", "Synthwave Neon", "80s Retrowave", "https://stream.zeno.fm/m4t8p6c5kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_13", "EDM Festival Live", "Club Beats", "https://stream.zeno.fm/r5v3g8n9kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_14", "Deep House Lounge", "Sunset Ibiza", "https://stream.zeno.fm/b1x7f2k4kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_15", "Hip-Hop & R&B Flow", "Urban Pulse", "https://stream.zeno.fm/w8q2j4m6kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_16", "Global Pop Hits", "Top Charts", "https://stream.zeno.fm/y3n5c7r1kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_17", "Rain & Study Beats", "Focus Radio", "https://stream.zeno.fm/d9k4v1b8kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_18", "Tropical Summer", "Island Vibes", "https://stream.zeno.fm/g6s2w9p3kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_19", "Arabic Oud & Chill", "Desert Lounge", "https://stream.zeno.fm/p4f7l3t8kwzuv", "system", "ZYRO"),
            RoomSongEntry("sh_20", "Workout Energy", "Gym Power Mix", "https://stream.zeno.fm/h2c9q5y7kwzuv", "system", "ZYRO")
        )
    }

    val pickerList = remember(pickerTab, searchQuery, favorites, recents, combinedQueue) {
        val base = when (pickerTab) {
            0 -> (combinedQueue + sharedPresets + recents).distinctBy { it.songKey }.filter { it.songKey in favorites }
            2 -> recents
            else -> (combinedQueue + sharedPresets).distinctBy { it.songKey }
        }
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) base else base.filter {
            it.title.lowercase().contains(q) || it.artist.lowercase().contains(q) || it.uploaderName.lowercase().contains(q)
        }
    }

    fun formatTime(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        return "%d:%02d".format(totalSec / 60L, totalSec % 60L)
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, Brush.linearGradient(listOf(StarYellow.copy(0.75f), ElectricCyan.copy(0.6f))), RoundedCornerShape(24.dp))
                .testTag("room_music_queue_dialog"),
            color = Color(0xFF171033),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF2B185A), Color(0xFF130D29))))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, tint = StarYellow)
                        Text(
                            "Room Music (${queue.size}/${RoomSongEntry.MAX_QUEUE_SIZE})",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Surface(
                            color = if (activeQueueMode == "AUTO") EmeraldPulse.copy(0.2f) else ChampagneGold.copy(0.2f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .border(1.dp, if (activeQueueMode == "AUTO") EmeraldPulse.copy(0.6f) else ChampagneGold.copy(0.6f), RoundedCornerShape(50))
                                .clickable {
                                    if (canControlMusic) {
                                        val nextMode = if (activeQueueMode == "AUTO") "MANUAL" else "AUTO"
                                        onUpdateQueueMode(nextMode)
                                        onQueueAuditAction("MUSIC_MODE", "Switched queue mode to $nextMode")
                                    } else {
                                        onToast("Only the Owner or Admin can control room playback.")
                                    }
                                }
                                .testTag("music_queue_mode_pill")
                        ) {
                            Text(
                                activeQueueMode,
                                color = if (activeQueueMode == "AUTO") EmeraldPulse else ChampagneGold,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close music list", tint = Color.White)
                    }
                }

                TabRow(
                    selectedTabIndex = mainTab,
                    containerColor = Color(0xFF22154A),
                    contentColor = StarYellow,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(positions[mainTab]),
                            color = StarYellow
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(selected = mainTab == 0, onClick = { mainTab = 0 }, modifier = Modifier.testTag("music_tab_queue")) {
                        Text("Queue (${combinedQueue.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp))
                    }
                    Tab(selected = mainTab == 1, onClick = { mainTab = 1 }, modifier = Modifier.testTag("music_tab_picker")) {
                        Text("Order Songs", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp))
                    }
                }

                if (mainTab == 0) {
                    if (canControlMusic && combinedQueue.isNotEmpty()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (activeQueueMode == "AUTO") "Mode: Auto Next" else "Mode: Manual Select",
                                color = Color.White.copy(0.75f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = ElectricCyan.copy(0.18f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { audioPickerLauncher.launch(arrayOf("audio/*")) }
                                        .testTag("music_queue_add_phone_btn")
                                ) {
                                    Row(Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.AudioFile, contentDescription = "Add song from phone", tint = ElectricCyan, modifier = Modifier.size(15.dp))
                                        Text("+ Phone", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(
                                    color = RoseQuartz.copy(0.2f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { showClearConfirm = true }
                                        .testTag("music_clear_list_btn")
                                ) {
                                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear list", tint = RoseQuartz, modifier = Modifier.size(16.dp))
                                        Text("Clear List", color = RoseQuartz, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    if (combinedQueue.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White.copy(0.35f), modifier = Modifier.size(36.dp))
                                Text("No song ordered", color = Color.White.copy(0.85f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (isSeatedOrOwner) "Pick a song from Favorites, Shared, Recent, YouTube, or Phone." else "Take a seat to add a song.",
                                    color = Color.White.copy(0.55f),
                                    fontSize = 11.sp
                                )
                                Button(
                                    onClick = { mainTab = 1 },
                                    colors = ButtonDefaults.buttonColors(containerColor = StarYellow, contentColor = Color(0xFF1A1038)),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(48.dp).testTag("music_choose_song_btn")
                                ) {
                                    Text("Choose", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 14.dp))
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(combinedQueue, key = { idx, it -> "${it.id}_$idx" }) { idx, song ->
                                val isLocalPhoneSong = song.uploaderUid == "local_phone" || song.streamUrl.startsWith("content://")
                                val ytId = YouTubeLinkParser.extractVideoId(song.streamUrl)
                                val isYtSong = ytId != null
                                val isCurrent = if (activeLocalOrYtSong != null) {
                                    activeLocalOrYtSong?.id == song.id
                                } else {
                                    !isLocalPhoneSong && idx == activeIdx && room.musicPlaying
                                }
                                val isFav = song.songKey in favorites
                                val playThisSong: () -> Unit = {
                                    RoomMusicFavoritePrefs.recordRecent(context, song)
                                    recents = RoomMusicFavoritePrefs.getRecent(context)
                                    when {
                                        isLocalPhoneSong -> {
                                            if (canControlMusic) onUpdateQueueState(null, null, false, null, null, null)
                                            activeLocalOrYtSong = song
                                            activeLocalOrYtPlaying = true
                                            audioPlayer.playLocalUri(context, Uri.parse(song.streamUrl), song.title) { onToast(it) }
                                        }
                                        isYtSong -> {
                                            audioPlayer.stop(context)
                                            if (canControlMusic) onUpdateQueueState(null, idx.coerceAtMost((queue.size - 1).coerceAtLeast(0)), false, null, null, null)
                                            activeLocalOrYtSong = song
                                            activeLocalOrYtPlaying = true
                                        }
                                        else -> {
                                            activeLocalOrYtSong = null
                                            activeLocalOrYtPlaying = false
                                            audioPlayer.playStreamUrl(context, song.streamUrl, song.title) { onToast(it) }
                                            if (canControlMusic) onUpdateQueueState(null, idx.coerceAtMost((queue.size - 1).coerceAtLeast(0)), true, null, null, 0L)
                                        }
                                    }
                                }
                                Surface(
                                    color = if (isCurrent) Color(0xFF392370) else Color(0xFF211644),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, if (isCurrent) StarYellow.copy(0.7f) else Color.White.copy(0.08f), RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (canControlMusic || isLocalPhoneSong) playThisSong()
                                            else onToast("Only the Owner or Admin can control room playback.")
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            "#${idx + 1}",
                                            color = if (isCurrent) StarYellow else Color.White.copy(0.6f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.width(24.dp)
                                        )
                                        if (song.uploaderDpUri.isNotBlank()) {
                                            AsyncImage(
                                                model = song.uploaderDpUri,
                                                contentDescription = song.uploaderName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(34.dp).clip(CircleShape)
                                            )
                                        } else {
                                            Box(
                                                Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isYtSong) Color(0xFFDC2626) else if (isLocalPhoneSong) Color(0xFF0284C7) else Color(0xFF4A3188)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    if (isYtSong) "YT" else if (isLocalPhoneSong) "♪" else song.uploaderName.take(1).uppercase(),
                                                    color = Color.White,
                                                    fontSize = if (isYtSong) 10.sp else 13.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                if (isCurrent && (room.musicPlaying || activeLocalOrYtPlaying)) MiniEqualizerBars()
                                                Text(
                                                    song.title,
                                                    color = if (isCurrent) StarYellow else Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                "${song.artist} · ${if (isLocalPhoneSong) "Phone" else if (isYtSong) "YouTube" else "added by ${song.uploaderName}"}",
                                                color = Color.White.copy(0.68f),
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(onClick = { favorites = RoomMusicFavoritePrefs.toggleFavorite(context, song.songKey) }) {
                                            Icon(
                                                if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Favorite song",
                                                tint = if (isFav) RoseQuartz else Color.White.copy(0.6f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        if (canControlMusic || isLocalPhoneSong) {
                                            if (canControlMusic && !isLocalPhoneSong && idx < queue.size && idx > 0) {
                                                IconButton(onClick = {
                                                    val next = queue.toMutableList()
                                                    val item = next.removeAt(idx)
                                                    next.add(idx - 1, item)
                                                    val nextIdx = when (activeIdx) {
                                                        idx -> idx - 1
                                                        idx - 1 -> idx
                                                        else -> activeIdx
                                                    }
                                                    onUpdateQueueState(next, nextIdx, null, null, null, null)
                                                    onQueueAuditAction("MUSIC_REORDER", "Moved \"${song.title}\" up to #${idx}")
                                                }) {
                                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Move up", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            if (canControlMusic && !isLocalPhoneSong && idx < queue.size - 1) {
                                                IconButton(onClick = {
                                                    val next = queue.toMutableList()
                                                    val item = next.removeAt(idx)
                                                    next.add(idx + 1, item)
                                                    val nextIdx = when (activeIdx) {
                                                        idx -> idx + 1
                                                        idx + 1 -> idx
                                                        else -> activeIdx
                                                    }
                                                    onUpdateQueueState(next, nextIdx, null, null, null, null)
                                                    onQueueAuditAction("MUSIC_REORDER", "Moved \"${song.title}\" down to #${idx + 2}")
                                                }) {
                                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Move down", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            IconButton(onClick = playThisSong) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = "Play this song", tint = EmeraldPulse)
                                            }
                                            IconButton(onClick = {
                                                if (isLocalPhoneSong) {
                                                    if (activeLocalOrYtSong?.id == song.id) {
                                                        audioPlayer.stop(context)
                                                        activeLocalOrYtSong = null
                                                        activeLocalOrYtPlaying = false
                                                    }
                                                    localSongs = RoomMusicFavoritePrefs.removeLocalPhoneSong(context, song.id)
                                                } else if (idx < queue.size) {
                                                    val next = queue.toMutableList().apply { removeAt(idx) }
                                                    val nextIdx = if (idx < activeIdx) activeIdx - 1 else activeIdx.coerceAtMost((next.size - 1).coerceAtLeast(0))
                                                    onUpdateQueueState(next, nextIdx, if (next.isEmpty()) false else room.musicPlaying, null, null, null)
                                                    onQueueAuditAction("MUSIC_REMOVE", "Removed \"${song.title}\"")
                                                }
                                            }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remove song", tint = RoseQuartz, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Song Picker
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Enter a singer's name/song's title", color = Color.White.copy(0.5f), fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricCyan) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = ElectricCyan, unfocusedBorderColor = Color.White.copy(0.25f)),
                            modifier = Modifier.weight(1f).testTag("music_search_input")
                        )
                        Button(
                            onClick = { showYtSongBrowser = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.height(50.dp).testTag("music_order_youtube_btn")
                        ) {
                            Text("YouTube", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Favorite", "Shared", "Recent").forEachIndexed { idx, label ->
                            val sel = pickerTab == idx
                            Surface(
                                color = if (sel) StarYellow else Color(0xFF281A55),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { pickerTab = idx }
                            ) {
                                Text(
                                    label,
                                    color = if (sel) Color(0xFF1A1038) else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    maxLines = 1,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 150.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(pickerList, key = { i, it -> "pk_${it.songKey}_$i" }) { _, song ->
                            val isFav = song.songKey in favorites
                            Surface(color = Color(0xFF221647), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text(song.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${song.artist} · uploaded by ${song.uploaderName}", color = Color.White.copy(0.65f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { favorites = RoomMusicFavoritePrefs.toggleFavorite(context, song.songKey) }) {
                                        Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Toggle favorite", tint = if (isFav) RoseQuartz else Color.White.copy(0.6f), modifier = Modifier.size(18.dp))
                                    }
                                    Button(
                                        onClick = {
                                            if (!isSeatedOrOwner) {
                                                onToast("Take a seat to add a song.")
                                            } else {
                                                RoomMusicFavoritePrefs.recordRecent(context, song)
                                                recents = RoomMusicFavoritePrefs.getRecent(context)
                                                onAddSongToQueue(song.title, song.artist, song.streamUrl)
                                                mainTab = 0
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (isSeatedOrOwner) EmeraldPulse else Color.Gray),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp).testTag("order_song_btn")
                                    ) {
                                        Text("Order", color = Color(0xFF0A1F18), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Order custom URL
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!isSeatedOrOwner) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                                Text("Take a seat to add a song.", color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = newTitle,
                                onValueChange = { newTitle = it },
                                placeholder = { Text("Song name", color = Color.White.copy(0.5f), fontSize = 11.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = StarYellow, unfocusedBorderColor = Color.White.copy(0.25f)),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newArtist,
                                onValueChange = { newArtist = it },
                                placeholder = { Text("Singer", color = Color.White.copy(0.5f), fontSize = 11.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = StarYellow, unfocusedBorderColor = Color.White.copy(0.25f)),
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                        OutlinedTextField(
                            value = newUrl,
                            onValueChange = { newUrl = it },
                            placeholder = { Text("https://... direct audio / MP3 stream URL", color = Color.White.copy(0.5f), fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = ElectricCyan, unfocusedBorderColor = Color.White.copy(0.25f)),
                            modifier = Modifier.fillMaxWidth().testTag("music_custom_url_input")
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (!isSeatedOrOwner) {
                                        onToast("Take a seat to add a song.")
                                    } else {
                                        onAddSongToQueue(newTitle, newArtist, newUrl)
                                        newTitle = ""; newArtist = ""; newUrl = ""
                                        mainTab = 0
                                    }
                                },
                                enabled = isSeatedOrOwner,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                modifier = Modifier.weight(1f).height(44.dp).testTag("music_add_custom_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Add to Room List", color = Color(0xFF0A1B2E), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Button(
                                onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz),
                                modifier = Modifier.height(44.dp).testTag("music_pick_local_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.AudioFile, contentDescription = "Pick phone audio", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Phone", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Embedded compact YouTube audio player when a YouTube song is playing from queue
                val activeYtId = activeLocalOrYtSong?.streamUrl?.let { YouTubeLinkParser.extractVideoId(it) }
                if (activeYtId != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFDC2626).copy(0.75f), RoundedCornerShape(12.dp))
                    ) {
                        YouTubeIFrameWebView(
                            videoId = activeYtId,
                            shouldPlay = activeLocalOrYtPlaying,
                            seekSeconds = 0,
                            onEnded = { activeLocalOrYtPlaying = false },
                            onEmbedBlocked = { msg -> onToast(msg); activeLocalOrYtPlaying = false },
                            modifier = Modifier.fillMaxWidth().height(78.dp)
                        )
                    }
                }

                // Bottom Control Bar (Role-gated!)
                Surface(color = Color(0xFF1E1342), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = if (activePlayingNow) EmeraldPulse else StarYellow, modifier = Modifier.size(16.dp))
                                Text(
                                    activeLocalOrYtSong?.title ?: activeSong?.title ?: room.musicTitle.ifBlank { "No Songs" },
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(formatTime(progressMs), color = StarYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        if (canControlMusic || activeLocalOrYtSong != null) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                                IconButton(onClick = {
                                    val nextMode = when (room.musicRepeatMode) {
                                        "LOOP" -> "ONE"
                                        "ONE" -> "SHUFFLE"
                                        else -> "LOOP"
                                    }
                                    onUpdateQueueState(null, null, null, nextMode, null, null)
                                }, modifier = Modifier.testTag("music_repeat_btn")) {
                                    Icon(
                                        when (room.musicRepeatMode) {
                                            "ONE" -> Icons.Default.RepeatOne
                                            "SHUFFLE" -> Icons.Default.Shuffle
                                            else -> Icons.Default.Repeat
                                        },
                                        contentDescription = "Repeat mode ${room.musicRepeatMode}",
                                        tint = ElectricCyan
                                    )
                                }
                                IconButton(onClick = {
                                    val localOrYt = activeLocalOrYtSong
                                    if (localOrYt != null) {
                                        val isYt = YouTubeLinkParser.extractVideoId(localOrYt.streamUrl) != null
                                        if (activeLocalOrYtPlaying) {
                                            if (!isYt) audioPlayer.pause(context)
                                            activeLocalOrYtPlaying = false
                                        } else {
                                            if (!isYt) audioPlayer.resume(context)
                                            activeLocalOrYtPlaying = true
                                        }
                                    } else if (room.musicPlaying) {
                                        audioPlayer.pause(context)
                                        onUpdateQueueState(null, null, false, null, null, null)
                                    } else {
                                        val target = activeSong
                                        when {
                                            target != null && YouTubeLinkParser.extractVideoId(target.streamUrl) != null -> {
                                                activeLocalOrYtSong = target
                                                activeLocalOrYtPlaying = true
                                            }
                                            target != null && target.streamUrl.isNotBlank() -> {
                                                audioPlayer.playStreamUrl(context, target.streamUrl, target.title) { onToast(it) }
                                                onUpdateQueueState(null, activeIdx, true, null, null, null)
                                            }
                                            room.musicStreamUrl.isNotBlank() -> {
                                                audioPlayer.playStreamUrl(context, room.musicStreamUrl, room.musicTitle) { onToast(it) }
                                                onUpdateQueueState(null, null, true, null, null, null)
                                            }
                                            localSongs.isNotEmpty() -> {
                                                val first = localSongs.first()
                                                activeLocalOrYtSong = first
                                                activeLocalOrYtPlaying = true
                                                audioPlayer.playLocalUri(context, Uri.parse(first.streamUrl), first.title) { onToast(it) }
                                            }
                                            else -> onToast("Order a song first!")
                                        }
                                    }
                                }, modifier = Modifier.testTag("music_bottom_play_pause_btn")) {
                                    Icon(if (activePlayingNow) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause", tint = StarYellow)
                                }
                                IconButton(onClick = {
                                    if (combinedQueue.isNotEmpty()) {
                                        val curGlobalIdx = activeLocalOrYtSong?.let { s -> combinedQueue.indexOfFirst { it.id == s.id } } ?: activeIdx
                                        val nextIdx = if (room.musicRepeatMode == "SHUFFLE" && combinedQueue.size > 1) {
                                            ((curGlobalIdx + 1)..combinedQueue.lastIndex).randomOrNull() ?: 0
                                        } else {
                                            (curGlobalIdx + 1) % combinedQueue.size
                                        }
                                        val nextSong = combinedQueue[nextIdx]
                                        val isLocal = nextSong.uploaderUid == "local_phone" || nextSong.streamUrl.startsWith("content://")
                                        val isYt = YouTubeLinkParser.extractVideoId(nextSong.streamUrl) != null
                                        if (isLocal) {
                                            activeLocalOrYtSong = nextSong
                                            activeLocalOrYtPlaying = true
                                            audioPlayer.playLocalUri(context, Uri.parse(nextSong.streamUrl), nextSong.title) { onToast(it) }
                                        } else if (isYt) {
                                            audioPlayer.stop(context)
                                            activeLocalOrYtSong = nextSong
                                            activeLocalOrYtPlaying = true
                                        } else {
                                            activeLocalOrYtSong = null
                                            activeLocalOrYtPlaying = false
                                            audioPlayer.playStreamUrl(context, nextSong.streamUrl, nextSong.title) { onToast(it) }
                                            if (canControlMusic) {
                                                onUpdateQueueState(null, nextIdx.coerceAtMost((queue.size - 1).coerceAtLeast(0)), true, null, null, 0L)
                                                onQueueAuditAction("MUSIC_SKIP", "Skipped to \"${nextSong.title}\"")
                                            }
                                        }
                                    }
                                }, modifier = Modifier.testTag("music_next_btn")) {
                                    Icon(Icons.Default.SkipNext, contentDescription = "Next song", tint = Color.White)
                                }
                                IconButton(onClick = {
                                    audioPlayer.stop(context)
                                    activeLocalOrYtSong = null
                                    activeLocalOrYtPlaying = false
                                    if (canControlMusic) onUpdateQueueState(null, activeIdx, false, null, null, 0L)
                                }, modifier = Modifier.testTag("music_bottom_stop_btn")) {
                                    Icon(Icons.Default.Stop, contentDescription = "Stop", tint = RoseQuartz)
                                }
                            }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Volume", tint = StarYellow, modifier = Modifier.size(16.dp))
                                Slider(
                                    value = volumeSlider,
                                    onValueChange = {
                                        volumeSlider = it
                                        RoomMusicService.setVolume(context, it)
                                    },
                                    onValueChangeFinished = {
                                        onUpdateQueueState(null, null, null, null, volumeSlider, null)
                                    },
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(thumbColor = StarYellow, activeTrackColor = ElectricCyan, inactiveTrackColor = Color.White.copy(0.22f)),
                                    modifier = Modifier.weight(1f).testTag("music_room_volume_slider")
                                )
                                Text("${(volumeSlider * 100).toInt()}%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToast("Only the Owner or Admin can control room playback.") }
                                    .padding(vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White.copy(0.6f), modifier = Modifier.size(13.dp))
                                Text("Only the Owner or Admin can control room playback.", color = Color.White.copy(0.75f), fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = Color(0xFF1E1340),
            title = { Text("Clear Room Queue?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will stop playback and remove all ${combinedQueue.size} song(s) from the waiting list.",
                    color = Color.White.copy(0.85f),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        audioPlayer.stop(context)
                        activeLocalOrYtSong = null
                        activeLocalOrYtPlaying = false
                        localSongs.forEach { RoomMusicFavoritePrefs.removeLocalPhoneSong(context, it.id) }
                        localSongs = emptyList()
                        onUpdateQueueState(emptyList(), 0, false, null, null, 0L)
                        onQueueAuditAction("MUSIC_CLEAR", "Cleared room music queue")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz, contentColor = Color.White)
                ) { Text("Clear All", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = Color.White.copy(0.8f))
                }
            }
        )
    }
}
