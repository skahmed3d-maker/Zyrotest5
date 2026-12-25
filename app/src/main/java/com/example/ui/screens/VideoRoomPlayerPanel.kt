package com.example.ui.screens

import android.annotation.SuppressLint
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.RoomDoc
import com.example.data.RoomVideoEntry
import com.example.data.YouTubeLinkParser
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow

@Composable
fun VideoRoomPlayerPanel(
    room: RoomDoc,
    canControlVideo: Boolean,
    onAddVideo: (title: String, url: String) -> Unit,
    onUpdatePlayback: (
        queue: List<RoomVideoEntry>?,
        currentIndex: Int?,
        playing: Boolean?,
        positionMs: Long?
    ) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val queue = remember(room.videoQueueEntries) { RoomVideoEntry.parseList(room.videoQueueEntries) }
    val activeIdx = room.videoCurrentIndex.coerceIn(0, (queue.size - 1).coerceAtLeast(0))
    val activeVideo = queue.getOrNull(activeIdx)

    var localPreviewUri by remember { mutableStateOf<Uri?>(null) }
    var localPreviewName by remember { mutableStateOf("") }
    var urlInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    var showAddForm by remember { mutableStateOf(false) }
    var showYouTubeBrowser by remember { mutableStateOf(false) }
    var showQueueDialog by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var embedError by remember(activeVideo?.id) { mutableStateOf<String?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            var sizeBytes = 0L
            var displayName = "Gallery Video"
            runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val nIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sIdx = c.getColumnIndex(OpenableColumns.SIZE)
                        if (nIdx >= 0) displayName = c.getString(nIdx) ?: displayName
                        if (sIdx >= 0) sizeBytes = c.getLong(sIdx)
                    }
                }
            }
            if (sizeBytes > 25L * 1024L * 1024L) {
                onToast("Video limit is 25 MB. Choose a smaller clip.")
            } else {
                localPreviewUri = uri
                localPreviewName = displayName.take(40)
                onToast("Playing locally in ExoPlayer. Cloud upload to share gallery videos requires Firebase Storage (Blaze plan).")
            }
        }
    }

    if (showYouTubeBrowser) {
        InAppYouTubeBrowserDialog(
            title = "YouTube Video Room",
            addButtonLabel = "Add to List",
            initialUrl = "https://m.youtube.com",
            onSelectYouTubeVideo = { ytTitle, ytUrl ->
                onAddVideo(ytTitle, ytUrl)
                showYouTubeBrowser = false
                onToast("Added \"$ytTitle\" to list — tap it below to play!")
            },
            onDismiss = { showYouTubeBrowser = false }
        )
    }

    fun skipNext() {
        if (queue.isEmpty()) return
        val nextIdx = (activeIdx + 1) % queue.size
        if (canControlVideo) {
            onUpdatePlayback(null, nextIdx, true, 0L)
        }
    }

    @Composable
    fun PlayerViewport(viewportModifier: Modifier) {
        Box(
            modifier = viewportModifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0A0618))
                .border(1.5.dp, Brush.linearGradient(listOf(RoseQuartz.copy(0.65f), ElectricCyan.copy(0.55f))), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            val ytId = if (localPreviewUri == null) activeVideo?.youtubeId else null
            when {
                localPreviewUri != null -> {
                    ExoVideoPlayerView(
                        mediaUri = localPreviewUri!!,
                        shouldPlay = true,
                        seekPositionMs = 0L,
                        onEnded = { localPreviewUri = null },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                ytId != null -> {
                    YouTubeIFrameWebView(
                        videoId = ytId,
                        shouldPlay = room.videoPlaying,
                        seekSeconds = (room.videoPositionMs / 1000L).toInt(),
                        onEnded = { if (canControlVideo) skipNext() },
                        onEmbedBlocked = { msg ->
                            embedError = msg
                            onToast(msg)
                            if (canControlVideo && queue.size > 1) skipNext()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                activeVideo != null -> {
                    ExoVideoPlayerView(
                        mediaUri = Uri.parse(activeVideo.url),
                        shouldPlay = room.videoPlaying,
                        seekPositionMs = room.videoPositionMs,
                        onEnded = { if (canControlVideo) skipNext() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .padding(16.dp)
                            .clickable(enabled = canControlVideo) { showYouTubeBrowser = true }
                    ) {
                        Icon(Icons.Default.LiveTv, contentDescription = null, tint = Color(0xFFFF4D6D), modifier = Modifier.size(36.dp))
                        Text("Tap to Open YouTube Inside Room", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        Text(
                            if (canControlVideo) "Search any video or movie, tap Add to List & go back to play from your list!"
                            else "Host can add any YouTube video or movie here.",
                            color = Color.White.copy(0.68f),
                            fontSize = 10.sp
                        )
                        if (canControlVideo) {
                            Surface(
                                color = Color(0xFFDC2626),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clickable { showYouTubeBrowser = true }
                                    .testTag("video_open_youtube_empty_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    Text("Open YouTube", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
            if (embedError != null) {
                Surface(color = Color(0xE03B0A1D), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, RoseQuartz.copy(0.6f)), modifier = Modifier.align(Alignment.TopCenter).padding(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(embedError!!, color = Color.White, fontSize = 10.sp, maxLines = 2, modifier = Modifier.weight(1f, fill = false))
                        activeVideo?.let { vid ->
                            Surface(
                                color = Color(0xFFDC2626),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.clickable {
                                    runCatching {
                                        val intent = android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            Uri.parse(vid.url.ifBlank { "https://www.youtube.com/watch?v=${vid.youtubeId}" })
                                        )
                                        context.startActivity(intent)
                                    }
                                }
                            ) {
                                Text("Open YouTube", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }
            if (localPreviewUri != null) {
                Surface(color = Color(0xCC1B103A), shape = RoundedCornerShape(10.dp), modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text("Local preview: $localPreviewName", color = StarYellow, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        IconButton(onClick = { localPreviewUri = null }, modifier = Modifier.size(20.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close preview", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
            Surface(
                color = Color(0xBB1E1142),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, StarYellow.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .minimumInteractiveComponentSize()
                    .clickable { showQueueDialog = true }
                    .testTag("video_overlay_playlist_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.VideoLibrary, contentDescription = "Open playlist", tint = StarYellow, modifier = Modifier.size(13.dp))
                    Text(
                        "List (${queue.size})",
                        color = StarYellow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            IconButton(
                onClick = { isFullscreen = !isFullscreen },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .background(Color(0x99000000), RoundedCornerShape(50))
                    .testTag("video_fullscreen_btn")
            ) {
                Icon(
                    if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    contentDescription = "Toggle fullscreen",
                    tint = Color.White
                )
            }
        }
    }

    if (isFullscreen) {
        Dialog(onDismissRequest = { isFullscreen = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().background(Color.Black).padding(12.dp)) {
                PlayerViewport(Modifier.fillMaxSize())
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        PlayerViewport(Modifier.fillMaxWidth().height(148.dp))

        // Compact Controls Bar — never expands inline over seats or chat!
        Surface(color = Color(0xCC1B123C), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        activeVideo?.title ?: if (localPreviewUri != null) localPreviewName else "Video Theater",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (activeVideo != null) "${activeVideo.type} · ${queue.size} queued" else "Voice stays live · Tap List",
                        color = Color.White.copy(0.65f),
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(
                        color = Color(0xFF332066),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { showQueueDialog = true }
                            .testTag("video_queue_chip_btn")
                    ) {
                        Text(
                            "List (${queue.size})",
                            color = StarYellow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (canControlVideo) {
                        Surface(
                            color = Color(0xFFDC2626),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showYouTubeBrowser = true }
                                .testTag("video_open_youtube_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Open YouTube", tint = Color.White, modifier = Modifier.size(12.dp))
                                Text("YT", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                        IconButton(onClick = {
                            if (activeVideo != null) onUpdatePlayback(null, activeIdx, !room.videoPlaying, room.videoPositionMs)
                        }, modifier = Modifier.testTag("video_play_pause_btn")) {
                            Icon(if (room.videoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause video", tint = StarYellow, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { skipNext() }, modifier = Modifier.testTag("video_next_btn")) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next video", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { showAddForm = true; showQueueDialog = true }, modifier = Modifier.testTag("video_add_toggle_btn")) {
                            Icon(Icons.Default.Add, contentDescription = "Add video", tint = ElectricCyan, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        if (showQueueDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showQueueDialog = false },
                containerColor = Color(0xFF1D133D),
                title = { Text("Video Queue (${queue.size})", color = StarYellow, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (queue.isEmpty()) {
                            Text("No videos in queue yet.", color = Color.White.copy(0.7f), fontSize = 12.sp)
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth().height(210.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                itemsIndexed(queue, key = { i, it -> "${it.id}_$i" }) { idx, item ->
                                    val current = idx == activeIdx
                                    Surface(
                                        color = if (current) Color(0xFF3B2475) else Color(0xAA140D2A),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, if (current) StarYellow.copy(0.6f) else Color.White.copy(0.14f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = canControlVideo) {
                                                onUpdatePlayback(null, idx, true, 0L)
                                                showQueueDialog = false
                                            }
                                    ) {
                                        Row(
                                            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "${if (current) "▶ " else ""}${item.title}",
                                                color = if (current) StarYellow else Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (canControlVideo) {
                                                IconButton(
                                                    onClick = {
                                                        val next = queue.toMutableList().apply { removeAt(idx) }
                                                        val nextIdx = activeIdx.coerceAtMost((next.size - 1).coerceAtLeast(0))
                                                        onUpdatePlayback(next, nextIdx, if (next.isEmpty()) false else room.videoPlaying, 0L)
                                                    }
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Remove video", tint = RoseQuartz, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (canControlVideo) {
                            if (showAddForm) {
                                Surface(color = Color(0xFF140D2A), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(
                                            value = titleInput,
                                            onValueChange = { titleInput = it },
                                            placeholder = { Text("Video title (optional)", color = Color.White.copy(0.5f), fontSize = 11.sp) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = StarYellow, unfocusedBorderColor = Color.White.copy(0.25f)),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = urlInput,
                                            onValueChange = { urlInput = it },
                                            placeholder = { Text("YouTube or HTTPS .mp4 URL", color = Color.White.copy(0.5f), fontSize = 11.sp) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = ElectricCyan, unfocusedBorderColor = Color.White.copy(0.25f)),
                                            modifier = Modifier.fillMaxWidth().testTag("video_url_input")
                                        )
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Button(
                                                onClick = {
                                                    onAddVideo(titleInput, urlInput)
                                                    titleInput = ""; urlInput = ""; showAddForm = false
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f).height(44.dp).testTag("video_add_queue_btn")
                                            ) {
                                                Text("Add Link", color = Color(0xFF0A1D2F), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                            Button(
                                                onClick = { videoPicker.launch(arrayOf("video/*")) },
                                                colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.height(44.dp).testTag("video_pick_gallery_btn")
                                            ) {
                                                Icon(Icons.Default.VideoLibrary, contentDescription = "Pick gallery video", modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Gallery", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        showQueueDialog = false
                                        showYouTubeBrowser = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("video_add_more_btn")
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("YouTube", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { showAddForm = !showAddForm },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF332066), contentColor = ElectricCyan),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(if (showAddForm) "Hide URL" else "+ Link", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = { showQueueDialog = false; showAddForm = false }) {
                        Text("Close", color = ElectricCyan)
                    }
                }
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppYouTubeBrowserDialog(
    title: String = "YouTube",
    addButtonLabel: String = "Add to Playlist",
    initialUrl: String = "https://m.youtube.com",
    onSelectYouTubeVideo: (videoTitle: String, videoUrl: String) -> Unit,
    onDismiss: () -> Unit
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember { mutableStateOf(initialUrl) }
    var currentTitle by remember { mutableStateOf("YouTube") }
    val currentVideoId = remember(currentUrl) { YouTubeLinkParser.extractVideoId(currentUrl) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F0F12))
        ) {
            Surface(color = Color(0xFF1A1038), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            val wv = webViewRef
                            if (wv != null && wv.canGoBack()) {
                                wv.goBack()
                            } else {
                                onDismiss()
                            }
                        },
                        modifier = Modifier.testTag("yt_browser_back_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Back to room", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            if (currentVideoId != null) currentTitle.removeSuffix(" - YouTube").trim() else "Search & open a video, then tap $addButtonLabel",
                            color = if (currentVideoId != null) EmeraldPulse else Color.White.copy(0.65f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = {
                            val activeUrl = webViewRef?.url?.takeIf { it.isNotBlank() } ?: currentUrl
                            val activeTitle = (webViewRef?.title ?: currentTitle)
                                .removeSuffix(" - YouTube")
                                .trim()
                                .ifBlank { "YouTube Video" }
                            if (YouTubeLinkParser.extractVideoId(activeUrl) != null) {
                                onSelectYouTubeVideo(activeTitle, activeUrl)
                            }
                        },
                        enabled = currentVideoId != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            disabledContainerColor = Color(0xFF334155)
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp).testTag("yt_browser_add_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(addButtonLabel, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }

            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        webChromeClient = object : WebChromeClient() {
                            override fun onReceivedTitle(view: WebView?, titleText: String?) {
                                if (!titleText.isNullOrBlank()) currentTitle = titleText
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: android.webkit.WebResourceRequest?
                            ): Boolean {
                                val u = request?.url ?: return true
                                val scheme = u.scheme?.lowercase().orEmpty()
                                val host = u.host?.lowercase().orEmpty()
                                if (scheme == "http" || scheme == "https") {
                                    // Keep YouTube navigation strictly inside the app WebView
                                    return false
                                }
                                return !host.contains("youtube")
                            }

                            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                                super.doUpdateVisitedHistory(view, url, isReload)
                                if (!url.isNullOrBlank()) currentUrl = url
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                if (!url.isNullOrBlank()) currentUrl = url
                                view?.title?.takeIf { it.isNotBlank() }?.let { currentTitle = it }
                            }
                        }
                        loadUrl(initialUrl)
                        webViewRef = this
                    }
                },
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeIFrameWebView(
    videoId: String,
    shouldPlay: Boolean,
    seekSeconds: Int,
    onEnded: () -> Unit,
    onEmbedBlocked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val webViewRef = remember { mutableStateOf<WebView?>(null) }
    val html = remember(videoId) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <meta name="referrer" content="strict-origin-when-cross-origin">
          <style>
            html, body { margin:0; padding:0; background:#000; width:100%; height:100%; overflow:hidden; }
            #player, iframe { width:100%; height:100%; border:0; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script src="https://www.youtube.com/iframe_api"></script>
          <script>
            var player;
            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                videoId: '$videoId',
                host: 'https://www.youtube-nocookie.com',
                playerVars: {
                  'autoplay': ${if (shouldPlay) 1 else 0},
                  'controls': 1,
                  'playsinline': 1,
                  'rel': 0,
                  'modestbranding': 1,
                  'enablejsapi': 1,
                  'origin': 'https://www.youtube-nocookie.com',
                  'widget_referrer': 'https://www.youtube.com',
                  'start': $seekSeconds
                },
                events: {
                  'onReady': function(e) {
                    if (${if (shouldPlay) "true" else "false"}) { try { e.target.playVideo(); } catch(_) {} }
                  },
                  'onStateChange': function(e) {
                    if (e.data === YT.PlayerState.ENDED && window.ZyroYt) {
                      window.ZyroYt.onEnded();
                    }
                  },
                  'onError': function(e) {
                    if (window.ZyroYt) {
                      window.ZyroYt.onError(e.data);
                    }
                  }
                }
              });
            }
            window.zyroSetPlaying = function(play) {
              if (!player || !player.playVideo) return;
              try { if (play) player.playVideo(); else player.pauseVideo(); } catch(_) {}
            };
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    LaunchedEffect(shouldPlay) {
        webViewRef.value?.evaluateJavascript("window.zyroSetPlaying(${if (shouldPlay) "true" else "false"});", null)
    }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun onEnded() {
                        post { onEnded() }
                    }

                    @JavascriptInterface
                    fun onError(code: Int) {
                        post {
                            val msg = when (code) {
                                101, 150, 152, 153 -> "Video restricted from in-app embed ($code) — tap Open YouTube."
                                else -> "YouTube playback error ($code)."
                            }
                            onEmbedBlocked(msg)
                        }
                    }
                }, "ZyroYt")
                loadDataWithBaseURL("https://www.youtube-nocookie.com", html, "text/html", "utf-8", "https://www.youtube.com")
                webViewRef.value = this
            }
        },
        update = { wv ->
            if (wv.tag != videoId) {
                wv.tag = videoId
                wv.loadDataWithBaseURL("https://www.youtube-nocookie.com", html, "text/html", "utf-8", "https://www.youtube.com")
            }
        },
        modifier = modifier
    )

    DisposableEffect(Unit) {
        onDispose {
            webViewRef.value?.apply {
                stopLoading()
                destroy()
            }
            webViewRef.value = null
        }
    }
}

@Composable
private fun ExoVideoPlayerView(
    mediaUri: Uri,
    shouldPlay: Boolean,
    seekPositionMs: Long,
    onEnded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val player = remember(context) {
        ExoPlayer.Builder(context).build()
    }

    LaunchedEffect(mediaUri) {
        player.setMediaItem(MediaItem.fromUri(mediaUri))
        player.prepare()
        if (seekPositionMs > 1000L) player.seekTo(seekPositionMs)
        player.playWhenReady = shouldPlay
    }

    LaunchedEffect(shouldPlay) {
        player.playWhenReady = shouldPlay
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) onEnded()
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = true
                this.player = player
            }
        },
        update = { pv ->
            if (pv.player !== player) pv.player = player
        },
        modifier = modifier
    )
}
