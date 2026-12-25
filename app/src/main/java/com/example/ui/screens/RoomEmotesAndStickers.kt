package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.RoomEmoteCatalog
import com.example.data.RoomPhotoEncoder
import com.example.data.RoomSeatEmoteSpec
import com.example.data.RoomStickerPrefs
import com.example.data.UserStickerItem
import com.example.data.ZyroMascotCatalog
import com.example.data.ZyroMascotSticker
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.StarYellow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Original ZYRO mascot sticker character drawn cleanly with Compose Canvas. */
@Composable
fun ZyroMascotStickerArt(
    sticker: ZyroMascotSticker,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val c1 = Color(sticker.colorPrimary)
    val c2 = Color(sticker.colorSecondary)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(c1.copy(0.28f), c2.copy(0.18f))))
            .border(1.dp, c1.copy(0.6f), RoundedCornerShape(16.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.56f
            val r = w * 0.34f

            // Glow halo
            drawCircle(c1.copy(0.25f), radius = r * 1.25f, center = Offset(cx, cy))
            // Cat/Fox-like ZYRO mascot ears
            val leftEar = Path().apply {
                moveTo(cx - r * 0.78f, cy - r * 0.35f)
                lineTo(cx - r * 0.85f, cy - r * 1.15f)
                lineTo(cx - r * 0.15f, cy - r * 0.85f)
                close()
            }
            val rightEar = Path().apply {
                moveTo(cx + r * 0.78f, cy - r * 0.35f)
                lineTo(cx + r * 0.85f, cy - r * 1.15f)
                lineTo(cx + r * 0.15f, cy - r * 0.85f)
                close()
            }
            drawPath(leftEar, Brush.linearGradient(listOf(c1, c2)))
            drawPath(rightEar, Brush.linearGradient(listOf(c1, c2)))

            // Head
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White.copy(0.9f), c1, c2), center = Offset(cx - r * 0.25f, cy - r * 0.3f), radius = r * 1.4f),
                radius = r,
                center = Offset(cx, cy)
            )
            // Visor / cheeks
            drawOval(Color(0xFF130D2B).copy(0.88f), topLeft = Offset(cx - r * 0.68f, cy - r * 0.28f), size = Size(r * 1.36f, r * 0.54f))

            // Expressions
            when (sticker.expression) {
                "LOVE" -> {
                    drawCircle(RoseQuartz, r * 0.15f, Offset(cx - r * 0.28f, cy - r * 0.02f))
                    drawCircle(RoseQuartz, r * 0.15f, Offset(cx + r * 0.28f, cy - r * 0.02f))
                }
                "COOL" -> {
                    drawRect(ElectricCyan, Offset(cx - r * 0.54f, cy - r * 0.12f), Size(r * 0.45f, r * 0.18f))
                    drawRect(ElectricCyan, Offset(cx + r * 0.09f, cy - r * 0.12f), Size(r * 0.45f, r * 0.18f))
                }
                "CROWN" -> {
                    val crown = Path().apply {
                        moveTo(cx - r * 0.42f, cy - r * 0.9f)
                        lineTo(cx - r * 0.3f, cy - r * 1.32f)
                        lineTo(cx, cy - r * 1.05f)
                        lineTo(cx + r * 0.3f, cy - r * 1.32f)
                        lineTo(cx + r * 0.42f, cy - r * 0.9f)
                        close()
                    }
                    drawPath(crown, StarYellow)
                    drawCircle(StarYellow, r * 0.11f, Offset(cx - r * 0.28f, cy - r * 0.02f))
                    drawCircle(StarYellow, r * 0.11f, Offset(cx + r * 0.28f, cy - r * 0.02f))
                }
                "DJ" -> {
                    drawArc(StarYellow, 180f, 180f, false, Offset(cx - r * 1.05f, cy - r * 0.95f), Size(r * 2.1f, r * 1.6f), style = Stroke(w * 0.08f, cap = StrokeCap.Round))
                    drawCircle(EmeraldPulse, r * 0.12f, Offset(cx - r * 0.28f, cy - r * 0.02f))
                    drawCircle(EmeraldPulse, r * 0.12f, Offset(cx + r * 0.28f, cy - r * 0.02f))
                }
                else -> {
                    drawCircle(Color.White, r * 0.11f, Offset(cx - r * 0.28f, cy - r * 0.03f))
                    drawCircle(Color.White, r * 0.11f, Offset(cx + r * 0.28f, cy - r * 0.03f))
                }
            }
            // Smile
            drawArc(
                color = StarYellow,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.28f, cy + r * 0.22f),
                size = Size(r * 0.56f, r * 0.32f),
                style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
            )
        }
        Text(sticker.label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomEmoteAndStickerSheet(
    initialTab: Int = 0, // 0=ZYRO Live Emotes/Mini, 1=Emoji, 2=My Stickers, 3=ZYRO Mascots
    isSeatedOrOwner: Boolean,
    userStickers: List<UserStickerItem>,
    onSendSeatEmote: (RoomSeatEmoteSpec) -> Unit,
    onSendMiniAction: (actionKey: String) -> Unit,
    onSendEmoji: (String) -> Unit,
    onSendMascotSticker: (ZyroMascotSticker) -> Unit,
    onSendCustomSticker: (UserStickerItem) -> Unit,
    onSaveUserSticker: (label: String, base64: String) -> Unit,
    onReorderUserStickers: (List<UserStickerItem>) -> Unit,
    onDeleteUserSticker: (String) -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit,
    onSendLiveEmoji: (ZyroLiveEmojiDef) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var selectedCategory by remember { mutableStateOf(ZyroEmojiCategory.LOVE) }
    var recentEmojis by remember { mutableStateOf(RoomStickerPrefs.getRecentEmojis(context)) }
    var manageMode by remember { mutableStateOf(false) }
    val liveEmojiClock = rememberZyroEmojiClock()

    val stickerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    RoomPhotoEncoder.encodeUriToBase64Jpeg(context, uri, maxDimension = 320, maxBytes = 90_000)
                }
                res.onSuccess { b64 ->
                    onSaveUserSticker("Sticker ${userStickers.size + 1}", b64)
                }.onFailure {
                    onToast(it.message ?: "Could not add sticker.")
                }
            }
        }
    }

    val allEmojis = remember {
        listOf(
            "😀", "😂", "🥹", "😍", "😘", "😎", "🤩", "🥳",
            "👏", "🙏", "🔥", "💖", "💎", "👑", "✨", "🎉",
            "🎧", "🎤", "🎵", "🌹", "🦋", "🌟", "💯", "🫶",
            "😉", "🤗", "😴", "😭", "🤯", "🤝", "🚀", "🏆"
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF171033),
        modifier = Modifier.testTag("room_emote_sticker_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = Color(0xFF23174E),
                contentColor = StarYellow,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(positions[activeTab]), color = StarYellow)
                },
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                listOf("Emotes", "Emoji", "My Stickers", "Mascots").forEachIndexed { idx, label ->
                    Tab(selected = activeTab == idx, onClick = { activeTab = idx }) {
                        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.padding(vertical = 10.dp))
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    // Live Animated Cute ZYRO VIP Emojis (Love Arrow, Hi Wave, Flying Kiss, Dance, Moods...)
                    if (!isSeatedOrOwner) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                            Text("Sit on a seat to play live reactions over your own DP.", color = ChampagneGold, fontSize = 11.sp)
                        }
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(ZyroEmojiCategory.entries, key = { it.name }) { cat ->
                            val selected = selectedCategory == cat
                            val catColor = when (cat) {
                                ZyroEmojiCategory.LOVE -> Color(0xFFFB4B7C)
                                ZyroEmojiCategory.ACTIONS -> Color(0xFF10B981)
                                ZyroEmojiCategory.MOODS -> Color(0xFFF59E0B)
                                ZyroEmojiCategory.CELEBRATE -> Color(0xFFFB923C)
                                ZyroEmojiCategory.VIBE -> Color(0xFFA855F7)
                                ZyroEmojiCategory.CHAT -> Color(0xFFF472B6)
                            }
                            Surface(
                                color = if (selected) catColor else Color(0xFF281B52),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .border(1.dp, if (selected) Color(0xFFFFE066) else Color.White.copy(0.14f), RoundedCornerShape(50))
                                    .clickable { selectedCategory = cat }
                                    .testTag("emote_cat_${cat.name}")
                            ) {
                                Text(
                                    cat.label,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    val filteredLive = remember(selectedCategory) {
                        ZyroLiveEmojis.catalog.filter { it.category == selectedCategory }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 228.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredLive, key = { it.id }) { def ->
                            val accent = Color(def.accentHex)
                            Surface(
                                color = Color(0xFF24153F),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, accent.copy(if (isSeatedOrOwner) 0.72f else 0.30f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (!isSeatedOrOwner) {
                                            onToast("Sit on a seat first to show live reactions on your DP.")
                                        } else {
                                            onSendLiveEmoji(def)
                                            onDismiss()
                                        }
                                    }
                                    .testTag("zyro_live_emote_${def.id}")
                            ) {
                                Column(
                                    Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    ZyroCuteVectorEmoji(
                                        def = def,
                                        t = (liveEmojiClock + (def.id.hashCode().and(7) / 8f)) % 1f,
                                        size = 46.dp
                                    )
                                    Text(
                                        def.label,
                                        color = Color(0xFFFFF3E0),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    Text("Mini Actions (0 coins · synced for everyone)", color = StarYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RoomEmoteCatalog.miniActions, key = { it.first }) { (key, label, emoji) ->
                            Surface(
                                color = Color(0xFF2B1D61),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, ElectricCyan.copy(0.5f), RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSendMiniAction(key)
                                        onDismiss()
                                    }
                            ) {
                                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(emoji, fontSize = 16.sp)
                                    Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (recentEmojis.isNotEmpty()) {
                        Text("Recently Used", color = Color.White.copy(0.75f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(recentEmojis, key = { "rec_$it" }) { em ->
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF2A1D5C))
                                        .clickable {
                                            recentEmojis = RoomStickerPrefs.pushRecentEmoji(context, em)
                                            onSendEmoji(em)
                                            onDismiss()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(em, fontSize = 24.sp)
                                }
                            }
                        }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(8),
                        modifier = Modifier.fillMaxWidth().height(210.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(allEmojis, key = { it }) { em ->
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        recentEmojis = RoomStickerPrefs.pushRecentEmoji(context, em)
                                        onSendEmoji(em)
                                        onDismiss()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(em, fontSize = 24.sp)
                            }
                        }
                    }
                }
                2 -> {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Saved to your account (${userStickers.size})", color = Color.White.copy(0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = if (manageMode) StarYellow else Color(0xFF2C1E63),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { manageMode = !manageMode }.testTag("sticker_manage_toggle")
                            ) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "Manage stickers", tint = if (manageMode) Color(0xFF1B103A) else Color.White, modifier = Modifier.size(14.dp))
                                    Text(if (manageMode) "Done" else "Manage", color = if (manageMode) Color(0xFF1B103A) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                color = EmeraldPulse,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        stickerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .testTag("sticker_add_btn")
                            ) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Add, contentDescription = "Add sticker", tint = Color(0xFF0A2419), modifier = Modifier.size(15.dp))
                                    Text("Add", color = Color(0xFF0A2419), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                    if (userStickers.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                            Text("Tap + Add to save your own stickers from gallery.", color = Color.White.copy(0.65f), fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(userStickers, key = { _, it -> it.id }) { idx, stk ->
                                val bmp = remember(stk.dataBase64) { RoomPhotoEncoder.decodeBase64ToBitmap(stk.dataBase64) }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF281B57))
                                        .clickable(enabled = !manageMode) {
                                            onSendCustomSticker(stk)
                                            onDismiss()
                                        }
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = stk.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(58.dp).clip(RoundedCornerShape(10.dp))
                                            )
                                        } else {
                                            Box(Modifier.size(58.dp).background(Color.DarkGray, RoundedCornerShape(10.dp)))
                                        }
                                        if (manageMode) {
                                            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                                                if (idx > 0) {
                                                    IconButton(onClick = {
                                                        val list = userStickers.toMutableList()
                                                        val item = list.removeAt(idx)
                                                        list.add(idx - 1, item)
                                                        onReorderUserStickers(list)
                                                    }, modifier = Modifier.size(26.dp)) {
                                                        Icon(Icons.Default.ArrowBack, contentDescription = "Move left", tint = ElectricCyan, modifier = Modifier.size(14.dp))
                                                    }
                                                }
                                                if (idx < userStickers.lastIndex) {
                                                    IconButton(onClick = {
                                                        val list = userStickers.toMutableList()
                                                        val item = list.removeAt(idx)
                                                        list.add(idx + 1, item)
                                                        onReorderUserStickers(list)
                                                    }, modifier = Modifier.size(26.dp)) {
                                                        Icon(Icons.Default.ArrowForward, contentDescription = "Move right", tint = ElectricCyan, modifier = Modifier.size(14.dp))
                                                    }
                                                }
                                                IconButton(onClick = { onDeleteUserSticker(stk.id) }, modifier = Modifier.size(26.dp)) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete sticker", tint = RoseQuartz, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    // ZYRO Mascot Packs
                    Text("Original ZYRO Mascot Sticker Packs", color = StarYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ZyroMascotCatalog.stickers, key = { it.id }) { mascot ->
                            ZyroMascotStickerArt(
                                sticker = mascot,
                                size = 50.dp,
                                modifier = Modifier.clickable {
                                    onSendMascotSticker(mascot)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoomChatPhotoPreviewDialog(
    dataBase64: String,
    onSend: (caption: String) -> Unit,
    onDismiss: () -> Unit
) {
    val bmp = remember(dataBase64) { RoomPhotoEncoder.decodeBase64ToBitmap(dataBase64) }
    var caption by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = Color(0xFF171033),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(0.9f).border(1.dp, StarYellow.copy(0.6f), RoundedCornerShape(22.dp))
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Preview Photo", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Color.White) }
                }
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Selected photo preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp).clip(RoundedCornerShape(14.dp)).background(Color.Black)
                    )
                }
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text("Add caption (optional)", color = Color.White.copy(0.55f), fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = ElectricCyan, unfocusedBorderColor = Color.White.copy(0.25f)),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSend(caption) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse),
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("send_photo_confirm_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color(0xFF0A2419))
                    Spacer(Modifier.width(6.dp))
                    Text("Send Compressed Photo", color = Color(0xFF0A2419), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun RoomChatPhotoViewerDialog(
    senderName: String,
    caption: String,
    dataBase64: String,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onReport: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    val bmp = remember(dataBase64) { RoomPhotoEncoder.decodeBase64ToBitmap(dataBase64) }
    var showReportBox by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xEE070412)).padding(14.dp)) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(senderName, color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        if (caption.isNotBlank()) Text(caption, color = Color.White.copy(0.85f), fontSize = 12.sp, maxLines = 2)
                    }
                    Row {
                        IconButton(onClick = { showReportBox = !showReportBox }) {
                            Icon(Icons.Default.Flag, contentDescription = "Report photo", tint = ChampagneGold)
                        }
                        if (canDelete) {
                            IconButton(onClick = { onDelete(); onDismiss() }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete photo", tint = RoseQuartz)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close photo", tint = Color.White)
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (bmp != null) {
                        Image(bitmap = bmp.asImageBitmap(), contentDescription = caption, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                    } else {
                        Text("Photo unavailable", color = Color.White.copy(0.7f))
                    }
                }
                if (showReportBox) {
                    Surface(color = Color(0xFF1F1445), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = reportReason,
                                onValueChange = { reportReason = it },
                                placeholder = { Text("Reason for report", color = Color.White.copy(0.55f), fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onReport(reportReason); showReportBox = false; onDismiss() },
                                colors = ButtonDefaults.buttonColors(containerColor = RoseQuartz),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("Report", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
