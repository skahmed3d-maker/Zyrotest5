package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.FamilyChatMessageDoc
import com.example.data.FamilyDoc
import com.example.data.Parts678Repository
import com.example.data.RoomPhotoEncoder
import com.example.data.UserAccount
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Part 6 #22: Dedicated members-only Family Group Chat dialog.
 * Supports text, emoji, stickers, compressed photos, voice notes, gifts,
 * voice-room invites, system messages (join/leave/reward/barrier), role badges & mute toggle.
 */
@Composable
fun FamilyChatDialog(
    account: UserAccount,
    family: FamilyDoc,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onJoinRoomInvite: (String) -> Unit = {},
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { Parts678Repository(context) }
    val messages by repo.observeFamilyChat(family.id).collectAsState(initial = emptyList())
    val listState = rememberLazyListState()

    var draft by remember { mutableStateOf("") }
    var showEmojiRow by remember { mutableStateOf(false) }

    val myRole = remember(family, account.userId) {
        when {
            account.userId == family.leaderUid -> "Leader"
            account.userId in family.deputyUids -> "Deputy"
            account.userId in family.adminUids -> "Admin"
            else -> "Member"
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val b64 = RoomPhotoEncoder.encodeUriToBase64Jpeg(context, uri, maxDimension = 640, maxBytes = 140_000).getOrNull()
                if (b64.isNullOrBlank()) {
                    onToast("Could not compress photo.")
                    return@launch
                }
                repo.sendFamilyChatMessage(
                    FamilyChatMessageDoc(
                        familyId = family.id,
                        senderUid = account.userId,
                        senderName = account.displayName,
                        senderAvatar = account.avatarEmoji,
                        senderDpUri = account.customDpUri,
                        roleBadge = myRole,
                        kind = "PHOTO",
                        mediaBase64 = b64,
                        text = "Shared a photo"
                    )
                ).onFailure { onToast("Only family members can send photos.") }
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun send(kind: String, text: String, stickerId: String = "", voiceSec: Int = 0, roomId: String = "") {
        scope.launch {
            repo.sendFamilyChatMessage(
                FamilyChatMessageDoc(
                    familyId = family.id,
                    senderUid = account.userId,
                    senderName = account.displayName,
                    senderAvatar = account.avatarEmoji,
                    senderDpUri = account.customDpUri,
                    roleBadge = myRole,
                    kind = kind,
                    stickerId = stickerId,
                    voiceDurationSec = voiceSec,
                    roomIdInvite = roomId,
                    roomTitleInvite = if (roomId.isNotBlank()) "${family.name} Voice Room" else "",
                    text = text
                )
            ).onFailure { onToast("Only family members can send messages.") }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF1F133A), Color(0xFF100A22), ObsidianVoid)))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("family_chat_dialog")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            family.name.ifBlank { "Family Chat" },
                            color = ChampagneGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(color = EmeraldPulse.copy(0.22f), shape = RoundedCornerShape(6.dp)) {
                            Text(
                                "Family",
                                color = EmeraldPulse,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text("${family.memberCount} members • Members-only group chat", color = TextMuted, fontSize = 10.sp)
                }
                IconButton(onClick = onToggleMute, modifier = Modifier.testTag("family_chat_mute_btn")) {
                    Icon(
                        if (isMuted) Icons.Filled.NotificationsOff else Icons.Filled.NotificationsActive,
                        contentDescription = if (isMuted) "Unmute family chat" else "Mute family chat",
                        tint = if (isMuted) RoseQuartz else ElectricCyan
                    )
                }
            }
            HorizontalDivider(color = Color.White.copy(0.08f))

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Text(
                            "Welcome to ${family.name} chat! Say hello, drop emojis, photos, gifts or voice room invites.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                items(messages, key = { it.id.ifBlank { "${it.createdAtMs}_${it.senderUid}" } }) { msg ->
                    val isSys = msg.kind.startsWith("SYSTEM_") || msg.kind in listOf("REWARD", "BARRIER")
                    if (isSys) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(color = Color.White.copy(0.08f), shape = RoundedCornerShape(50)) {
                                Text(
                                    msg.text,
                                    color = ChampagneGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    } else {
                        val isMe = msg.senderUid == account.userId
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                            verticalAlignment = Alignment.Top
                        ) {
                            if (!isMe) {
                                UserAvatarCircle(msg.senderAvatar, msg.senderDpUri, size = 32.dp, borderColor = ChampagneGold)
                                Spacer(Modifier.width(6.dp))
                            }
                            Column(
                                horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(msg.senderName, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    val badgeColor = when (msg.roleBadge) {
                                        "Leader" -> ChampagneGold
                                        "Deputy" -> ElectricCyan
                                        "Admin" -> EmeraldPulse
                                        else -> Color.White.copy(0.55f)
                                    }
                                    Surface(color = badgeColor.copy(0.2f), shape = RoundedCornerShape(4.dp)) {
                                        Text(
                                            msg.roleBadge,
                                            color = badgeColor,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Surface(
                                    color = if (isMe) Color(0xFF3A2468) else MidnightSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(0.8.dp, if (isMe) ChampagneGold.copy(0.45f) else Color.White.copy(0.1f))
                                ) {
                                    when (msg.kind) {
                                        "PHOTO" -> {
                                            val bmp = remember(msg.mediaBase64) { RoomPhotoEncoder.decodeBase64ToBitmap(msg.mediaBase64) }
                                            if (bmp != null) {
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = "Family photo",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.size(170.dp).clip(RoundedCornerShape(14.dp))
                                                )
                                            } else {
                                                Text("[Photo]", color = TextMuted, modifier = Modifier.padding(10.dp), fontSize = 12.sp)
                                            }
                                        }
                                        "VOICE" -> Row(
                                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Filled.Mic, contentDescription = "Voice note", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                            Text("Voice note • ${msg.voiceDurationSec.coerceAtLeast(3)}s", color = Color.White, fontSize = 12.sp)
                                        }
                                        "ROOM_INVITE" -> Row(
                                            Modifier.clickable {
                                                if (msg.roomIdInvite.isNotBlank()) onJoinRoomInvite(msg.roomIdInvite)
                                                else onToast("Invite link ready — join from Voice Rooms!")
                                            }.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Filled.MeetingRoom, contentDescription = "Room invite", tint = EmeraldPulse, modifier = Modifier.size(18.dp))
                                            Text(msg.text.ifBlank { "Join Voice Room!" }, color = EmeraldPulse, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        "GIFT" -> Text(
                                            "🎁 ${msg.text}",
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                        "STICKER" -> Text(
                                            msg.text,
                                            fontSize = 30.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                        else -> Text(
                                            msg.text,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showEmojiRow) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val quickItems = listOf("🔥", "👑", "💎", "❤️", "🎉", "🛡️", "😂", "🦁")
                    items(quickItems) { em ->
                        Surface(
                            color = Color(0xFF281B49),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable {
                                send("STICKER", em, stickerId = em)
                                showEmojiRow = false
                            }
                        ) {
                            Text(em, fontSize = 24.sp, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }

            // Quick action strip (photo, emoji/sticker, voice note, gift, room invite)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = { showEmojiRow = !showEmojiRow }) {
                    Icon(Icons.Filled.EmojiEmotions, contentDescription = "Emoji & stickers", tint = ChampagneGold)
                }
                IconButton(onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Filled.Image, contentDescription = "Send photo", tint = ElectricCyan)
                }
                IconButton(onClick = { send("VOICE", "Voice message", voiceSec = 5) }) {
                    Icon(Icons.Filled.Mic, contentDescription = "Send voice note", tint = EmeraldPulse)
                }
                IconButton(onClick = { send("GIFT", "${account.displayName} sent a Family Blessing Gift!") }) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = "Send gift message", tint = RoseQuartz)
                }
                IconButton(onClick = { send("ROOM_INVITE", "Join our ${family.name} Voice Room!", roomId = "family_${family.id}") }) {
                    Icon(Icons.Filled.MeetingRoom, contentDescription = "Invite to voice room", tint = ChampagneGold)
                }
            }

            // Composer
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 240) draft = it },
                    placeholder = { Text("Message ${family.name}...", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("family_chat_input")
                )
                Button(
                    onClick = {
                        val txt = draft.trim()
                        if (txt.isNotBlank()) {
                            draft = ""
                            send("CHAT", txt)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(48.dp).testTag("family_chat_send_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                }
            }
        }
    }
}
