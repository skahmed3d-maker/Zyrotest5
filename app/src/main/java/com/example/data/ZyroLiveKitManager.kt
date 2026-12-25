package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import io.livekit.android.AudioOptions
import io.livekit.android.AudioType
import io.livekit.android.ConnectOptions
import io.livekit.android.LiveKit
import io.livekit.android.LiveKitOverrides
import io.livekit.android.RoomOptions
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import io.livekit.android.room.Room
import io.livekit.android.room.participant.AudioTrackPublishDefaults
import io.livekit.android.room.track.LocalAudioTrackOptions
import io.livekit.android.room.track.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class VoiceConnectionState {
    IDLE,
    CONNECTING,
    CONNECTED,
    TOKEN_PENDING,
    ERROR
}

data class VoiceRoomStatus(
    val state: VoiceConnectionState = VoiceConnectionState.IDLE,
    val roomId: String = "",
    val detail: String = "",
    val remoteParticipantCount: Int = 0,
    val remoteAudioTrackCount: Int = 0
)

/**
 * App-level singleton managing real-time LiveKit Cloud voice audio inside ZYRO Voice Rooms.
 * Survives screen navigation, room minimize, onPause, and onStop.
 * Only disconnects on explicit Leave, close, kick, logout, or app swipe-away (onTaskRemoved).
 *
 * SECURITY: Never embeds LIVEKIT_API_KEY or LIVEKIT_API_SECRET inside the APK.
 * Requests a short-lived room access token via POST to the configured token server
 * with header `Authorization: Bearer <Firebase Auth ID token>`.
 * On HTTP 401, automatically refreshes the Firebase ID token and retries once.
 */
class ZyroLiveKitManager private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val managerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private var activeRoom: Room? = null
    private var roomEventsJob: Job? = null
    @Volatile private var connectedRoomId: String = ""
    @Volatile private var activeRoomTitle: String = ""
    @Volatile private var connectGeneration: Int = 0
    @Volatile private var desiredMicEnabled: Boolean = false
    @Volatile private var desiredSpeakerEnabled: Boolean = true
    @Volatile private var desiredHighQualityAudio: Boolean = false
    @Volatile private var connectedHighQualityAudio: Boolean = false
    @Volatile private var savedAudioMode: Int = AudioManager.MODE_NORMAL
    private var audioFocusRequest: AudioFocusRequest? = null
    private var audioFocusRequestIsHq: Boolean? = null

    private val _status = MutableStateFlow(VoiceRoomStatus())
    val status: StateFlow<VoiceRoomStatus> = _status.asStateFlow()

    /** Single source of truth for microphone state across room screen, minimize, and notification. */
    private val _micEnabled = MutableStateFlow(false)
    val micEnabled: StateFlow<Boolean> = _micEnabled.asStateFlow()

    private val _speakerEnabled = MutableStateFlow(true)
    val speakerEnabled: StateFlow<Boolean> = _speakerEnabled.asStateFlow()

    /** True ONLY in Advanced Rooms when High Quality (Media stream) mode is active. */
    private val _highQualityAudio = MutableStateFlow(false)
    val highQualityAudio: StateFlow<Boolean> = _highQualityAudio.asStateFlow()

    private val _roomTitle = MutableStateFlow("")
    val roomTitle: StateFlow<String> = _roomTitle.asStateFlow()

    /** Emitted when the user taps "Leave" in the persistent foreground notification. */
    private val _leaveRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val leaveRequests: SharedFlow<Unit> = _leaveRequests.asSharedFlow()

    fun requestLeaveFromNotification() {
        _leaveRequests.tryEmit(Unit)
    }

    fun currentRoomTitle(): String = activeRoomTitle

    fun currentRoomId(): String = connectedRoomId.ifBlank { _status.value.roomId }

    fun updateRoomTitle(title: String) {
        val clean = title.trim()
        if (clean.isNotBlank()) {
            activeRoomTitle = clean
            _roomTitle.value = clean
        }
    }

    suspend fun connectRoom(
        roomId: String,
        roomTitle: String = "",
        userName: String,
        livekitUrl: String,
        tokenServerUrl: String,
        highQualityAudio: Boolean = false,
        forceReconnect: Boolean = false
    ) {
        if (roomId.isBlank()) return
        if (roomTitle.isNotBlank()) {
            activeRoomTitle = roomTitle.trim()
            _roomTitle.value = activeRoomTitle
        }
        val audioModeChanged = connectedRoomId == roomId && connectedHighQualityAudio != highQualityAudio
        desiredHighQualityAudio = highQualityAudio
        _highQualityAudio.value = highQualityAudio
        // Keep existing live connection untouched when already connected to this same room
        // with the same audio mode (e.g., returning from minimized room or recomposing after backgrounding).
        if (!forceReconnect &&
            !audioModeChanged &&
            connectedRoomId == roomId &&
            activeRoom != null &&
            _status.value.state == VoiceConnectionState.CONNECTED
        ) {
            return
        }
        // Switching to a different room resets mic to OFF so we never leak audio into a new room.
        val isSameRoom = connectedRoomId == roomId || _status.value.roomId == roomId
        val myGen = nextGenerationAndRelease(resetMic = !isSameRoom)

        val cleanTokenUrl = tokenServerUrl.trim().ifBlank { DEFAULT_TOKEN_SERVER_URL }
        val cleanLkUrl = livekitUrl.trim().ifBlank { DEFAULT_LIVEKIT_URL }
        if (!cleanLkUrl.startsWith("wss://", ignoreCase = true) && !cleanLkUrl.startsWith("https://", ignoreCase = true)) {
            _status.value = VoiceRoomStatus(VoiceConnectionState.ERROR, roomId, "Invalid LiveKit URL")
            return
        }
        if (!cleanTokenUrl.startsWith("https://", ignoreCase = true)) {
            _status.value = VoiceRoomStatus(
                VoiceConnectionState.TOKEN_PENDING,
                roomId,
                "Invalid LiveKit token server URL (HTTPS required)"
            )
            return
        }

        _status.value = VoiceRoomStatus(VoiceConnectionState.CONNECTING, roomId, "Connecting voice…")

        val tokenResult = fetchRoomTokenWithRefresh(
            endpoint = cleanTokenUrl,
            roomId = roomId,
            userName = userName,
            initialForceRefresh = forceReconnect
        )

        if (myGen != connectGeneration) return

        val (serverUrl, accessToken) = tokenResult.getOrElse { err ->
            val msg = err.message.orEmpty()
            val pending = msg.contains("LIVEKIT_SECRETS_MISSING", true) ||
                msg.contains("404", true) ||
                msg.contains("503", true) ||
                msg.contains("Not Found", true)
            _status.value = VoiceRoomStatus(
                state = if (pending) VoiceConnectionState.TOKEN_PENDING else VoiceConnectionState.ERROR,
                roomId = roomId,
                detail = if (pending) "Token server unavailable ($msg)"
                else msg.take(140).ifBlank { "Voice connection failed" }
            )
            return
        }

        var createdRoom: Room? = null
        try {
            val resolvedUrl = serverUrl.ifBlank { cleanLkUrl }
            configureVoiceAudioRouting(active = true, speakerOn = desiredSpeakerEnabled, highQuality = highQualityAudio)
            val lkRoomOptions = if (highQualityAudio) {
                RoomOptions(
                    audioTrackCaptureDefaults = LocalAudioTrackOptions(
                        noiseSuppression = false,
                        echoCancellation = true,
                        autoGainControl = false,
                        highPassFilter = false,
                        typingNoiseDetection = false
                    ),
                    audioTrackPublishDefaults = AudioTrackPublishDefaults(
                        audioBitrate = 64_000,
                        dtx = false,
                        red = true
                    )
                )
            } else {
                RoomOptions(
                    audioTrackCaptureDefaults = LocalAudioTrackOptions(
                        noiseSuppression = true,
                        echoCancellation = true,
                        autoGainControl = true,
                        highPassFilter = true,
                        typingNoiseDetection = true
                    ),
                    audioTrackPublishDefaults = AudioTrackPublishDefaults(
                        audioBitrate = 24_000,
                        dtx = true,
                        red = true
                    )
                )
            }
            val lkOverrides = LiveKitOverrides(
                audioOptions = AudioOptions(
                    audioOutputType = if (highQualityAudio) AudioType.MediaAudioType() else AudioType.CallAudioType()
                )
            )
            val lkRoom = LiveKit.create(
                appContext = appContext,
                options = lkRoomOptions,
                overrides = lkOverrides
            )
            createdRoom = lkRoom
            observeRoomEvents(lkRoom, roomId, myGen)
            withContext(Dispatchers.Main) {
                lkRoom.connect(
                    url = resolvedUrl,
                    token = accessToken,
                    options = ConnectOptions(autoSubscribe = true)
                )
            }
            if (myGen != connectGeneration) {
                runCatching { lkRoom.disconnect() }
                runCatching { lkRoom.release() }
                return
            }
            activeRoom = lkRoom
            connectedRoomId = roomId
            connectedHighQualityAudio = highQualityAudio
            applySpeakerEnabled(desiredSpeakerEnabled)
            // Always honor the single source-of-truth desiredMicEnabled (never force ON).
            runCatching {
                withContext(Dispatchers.Main) {
                    lkRoom.localParticipant.setMicrophoneEnabled(desiredMicEnabled)
                }
            }
            updateConnectedStatus(lkRoom, roomId, if (highQualityAudio) "High quality mode (Media)" else "Connected (Call mode)")
            VoiceRoomForegroundService.refreshNotificationIfRunning(appContext)
            Log.d("ZyroLiveKit", "Connected to LiveKit room $roomId at $resolvedUrl (mic=$desiredMicEnabled, hq=$highQualityAudio)")
        } catch (e: Exception) {
            Log.e("ZyroLiveKit", "LiveKit connect failed", e)
            runCatching { createdRoom?.disconnect() }
            runCatching { createdRoom?.release() }
            if (myGen == connectGeneration) {
                activeRoom = null
                connectedRoomId = ""
                configureVoiceAudioRouting(active = false, speakerOn = true)
                _status.value = VoiceRoomStatus(
                    VoiceConnectionState.ERROR,
                    roomId,
                    e.message?.take(96).orEmpty().ifBlank { "LiveKit connect failed" }
                )
            }
        }
    }

    private fun observeRoomEvents(lkRoom: Room, roomId: String, myGen: Int) {
        roomEventsJob?.cancel()
        roomEventsJob = managerScope.launch {
            runCatching {
                lkRoom.events.collect { event ->
                    if (myGen != connectGeneration) return@collect
                    when (event) {
                        is RoomEvent.Reconnecting -> {
                            _status.value = _status.value.copy(
                                state = VoiceConnectionState.CONNECTING,
                                roomId = roomId,
                                detail = "Reconnecting…"
                            )
                        }
                        is RoomEvent.Reconnected -> {
                            applySpeakerEnabled(desiredSpeakerEnabled)
                            updateConnectedStatus(lkRoom, roomId, if (desiredHighQualityAudio) "High quality mode (Media)" else "Connected (Call mode)")
                        }
                        is RoomEvent.Disconnected -> {
                            val reason = event.error?.message?.take(80).orEmpty().ifBlank { "Disconnected" }
                            _status.value = VoiceRoomStatus(
                                state = VoiceConnectionState.ERROR,
                                roomId = roomId,
                                detail = reason
                            )
                            VoiceRoomForegroundService.refreshNotificationIfRunning(appContext)
                        }
                        is RoomEvent.ParticipantConnected,
                        is RoomEvent.ParticipantDisconnected,
                        is RoomEvent.TrackUnsubscribed -> {
                            updateConnectedStatus(lkRoom, roomId, if (desiredHighQualityAudio) "High quality mode (Media)" else "Connected (Call mode)")
                        }
                        is RoomEvent.TrackSubscribed -> {
                            if (event.track.kind == Track.Kind.AUDIO) {
                                configureVoiceAudioRouting(active = true, speakerOn = desiredSpeakerEnabled, highQuality = desiredHighQualityAudio)
                            }
                            updateConnectedStatus(lkRoom, roomId, if (desiredHighQualityAudio) "High quality mode (Media)" else "Connected (Call mode)")
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun updateConnectedStatus(lkRoom: Room, roomId: String, detail: String) {
        val remoteCount = lkRoom.remoteParticipants.size
        val remoteAudioCount = lkRoom.remoteParticipants.values.sumOf { participant ->
            participant.audioTrackPublications.count { (pub, _) -> pub.subscribed }
        }
        _status.value = VoiceRoomStatus(
            state = VoiceConnectionState.CONNECTED,
            roomId = roomId,
            detail = detail,
            remoteParticipantCount = remoteCount,
            remoteAudioTrackCount = remoteAudioCount
        )
    }

    suspend fun setMicrophoneEnabled(enabled: Boolean): Boolean {
        desiredMicEnabled = enabled
        _micEnabled.value = enabled
        VoiceRoomForegroundService.refreshNotificationIfRunning(appContext)
        val room = activeRoom ?: return false
        if (_status.value.state != VoiceConnectionState.CONNECTED) return false
        return try {
            if (enabled) {
                configureVoiceAudioRouting(active = true, speakerOn = desiredSpeakerEnabled, highQuality = desiredHighQualityAudio)
            }
            withContext(Dispatchers.Main) {
                room.localParticipant.setMicrophoneEnabled(enabled)
            }
        } catch (e: Exception) {
            Log.e("ZyroLiveKit", "setMicrophoneEnabled($enabled) failed", e)
            _status.value = _status.value.copy(detail = e.message?.take(80) ?: "Mic error")
            false
        }
    }

    fun setSpeakerOutputEnabled(enabled: Boolean) {
        desiredSpeakerEnabled = enabled
        _speakerEnabled.value = enabled
        applySpeakerEnabled(enabled)
    }

    private fun configureVoiceAudioRouting(active: Boolean, speakerOn: Boolean, highQuality: Boolean = desiredHighQualityAudio) {
        runCatching {
            val am = audioManager ?: return@runCatching
            if (active) {
                requestVoiceAudioFocus(am, highQuality)
                if (highQuality) {
                    // Media stream mode: crisp sweet audio + hardware volume keys control Media volume.
                    if (am.mode == AudioManager.MODE_IN_COMMUNICATION) {
                        am.mode = AudioManager.MODE_NORMAL
                    }
                    @Suppress("DEPRECATION")
                    am.isSpeakerphoneOn = false
                    if (speakerOn) {
                        ensureAudibleStreamVolume(am, AudioManager.STREAM_MUSIC)
                    }
                } else {
                    // Voice call mode: standard communication mic + hardware volume keys control Call volume.
                    if (am.mode != AudioManager.MODE_IN_COMMUNICATION) {
                        savedAudioMode = am.mode
                        am.mode = AudioManager.MODE_IN_COMMUNICATION
                    }
                    @Suppress("DEPRECATION")
                    am.isSpeakerphoneOn = speakerOn
                    if (speakerOn) {
                        ensureAudibleStreamVolume(am, AudioManager.STREAM_VOICE_CALL)
                    }
                }
            } else {
                abandonVoiceAudioFocus(am)
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = false
                am.mode = savedAudioMode.takeIf { it != AudioManager.MODE_IN_COMMUNICATION }
                    ?: AudioManager.MODE_NORMAL
            }
        }
    }

    private fun requestVoiceAudioFocus(am: AudioManager, highQuality: Boolean) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (audioFocusRequest == null || audioFocusRequestIsHq != highQuality) {
                    audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                    val attrs = AudioAttributes.Builder()
                        .setUsage(if (highQuality) AudioAttributes.USAGE_MEDIA else AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .setContentType(if (highQuality) AudioAttributes.CONTENT_TYPE_MUSIC else AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                    val focusGain = if (highQuality) AudioManager.AUDIOFOCUS_GAIN else AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE
                    audioFocusRequest = AudioFocusRequest.Builder(focusGain)
                        .setAudioAttributes(attrs)
                        .setAcceptsDelayedFocusGain(true)
                        .setOnAudioFocusChangeListener { /* LiveKit handles track rendering */ }
                        .build()
                    audioFocusRequestIsHq = highQuality
                }
                audioFocusRequest?.let { am.requestAudioFocus(it) }
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    null,
                    if (highQuality) AudioManager.STREAM_MUSIC else AudioManager.STREAM_VOICE_CALL,
                    if (highQuality) AudioManager.AUDIOFOCUS_GAIN else AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE
                )
            }
        }
    }

    private fun abandonVoiceAudioFocus(am: AudioManager) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
                audioFocusRequestIsHq = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
    }

    private fun ensureAudibleStreamVolume(am: AudioManager, streamType: Int) {
        runCatching {
            am.adjustStreamVolume(streamType, AudioManager.ADJUST_UNMUTE, 0)
            val maxVol = am.getStreamMaxVolume(streamType)
            val curVol = am.getStreamVolume(streamType)
            val minTarget = if (streamType == AudioManager.STREAM_MUSIC) {
                (maxVol * 0.45f).toInt().coerceAtLeast(1)
            } else {
                (maxVol * 0.75f).toInt().coerceAtLeast(1)
            }
            if (maxVol > 0 && curVol < minTarget) {
                am.setStreamVolume(streamType, minTarget, 0)
            }
        }
    }

    private fun applySpeakerEnabled(enabled: Boolean) {
        runCatching {
            val am = audioManager ?: return@runCatching
            val streamType = if (desiredHighQualityAudio) AudioManager.STREAM_MUSIC else AudioManager.STREAM_VOICE_CALL
            if (!desiredHighQualityAudio) {
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = enabled
            } else {
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = false
            }
            if (!enabled) {
                am.adjustStreamVolume(streamType, AudioManager.ADJUST_MUTE, 0)
            } else {
                ensureAudibleStreamVolume(am, streamType)
            }
        }
    }

    fun disconnect() {
        nextGenerationAndRelease(resetMic = true)
        activeRoomTitle = ""
        _roomTitle.value = ""
        desiredHighQualityAudio = false
        connectedHighQualityAudio = false
        _highQualityAudio.value = false
        desiredSpeakerEnabled = true
        _speakerEnabled.value = true
        applySpeakerEnabled(true)
        configureVoiceAudioRouting(active = false, speakerOn = true, highQuality = false)
        _status.value = VoiceRoomStatus(VoiceConnectionState.IDLE)
        VoiceRoomForegroundService.stop(appContext)
    }

    private fun nextGenerationAndRelease(resetMic: Boolean): Int {
        connectGeneration += 1
        roomEventsJob?.cancel()
        roomEventsJob = null
        if (resetMic) {
            desiredMicEnabled = false
            _micEnabled.value = false
        }
        val old = activeRoom
        activeRoom = null
        connectedRoomId = ""
        if (old != null) {
            runCatching { old.disconnect() }
            runCatching { old.release() }
        }
        return connectGeneration
    }

    /**
     * Fetches a short-lived LiveKit token using the signed-in user's Firebase ID token.
     * On HTTP 401, automatically force-refreshes the Firebase ID token and retries once.
     */
    private suspend fun fetchRoomTokenWithRefresh(
        endpoint: String,
        roomId: String,
        userName: String,
        initialForceRefresh: Boolean
    ): Result<Pair<String, String>> {
        val firstAttempt = fetchRoomTokenOnce(
            endpoint = endpoint,
            roomId = roomId,
            userName = userName,
            forceRefreshToken = initialForceRefresh
        )
        val firstError = firstAttempt.exceptionOrNull()
        val is401 = firstError is TokenHttpException && firstError.code == 401
        if (firstAttempt.isSuccess || !is401 || initialForceRefresh) {
            return if (is401) {
                Result.failure(
                    IllegalStateException(
                        "HTTP 401 Unauthorized — Sign out & back in, or check zyro-token Worker project ID (gen-lang-client-0095983112) & LiveKit secrets."
                    )
                )
            } else {
                firstAttempt
            }
        }
        Log.w("ZyroLiveKit", "Voice token returned 401 — force-refreshing Firebase ID token and retrying once.")
        val retryAttempt = fetchRoomTokenOnce(
            endpoint = endpoint,
            roomId = roomId,
            userName = userName,
            forceRefreshToken = true
        )
        val retryErr = retryAttempt.exceptionOrNull()
        if (retryErr is TokenHttpException && retryErr.code == 401) {
            return Result.failure(
                IllegalStateException(
                    "HTTP 401 Unauthorized after token refresh — Verify zyro-token Worker FIREBASE_PROJECT_ID matches gen-lang-client-0095983112 & LiveKit keys."
                )
            )
        }
        return retryAttempt
    }

    private class TokenHttpException(val code: Int, message: String) : IllegalStateException(message)

    private suspend fun fetchRoomTokenOnce(
        endpoint: String,
        roomId: String,
        userName: String,
        forceRefreshToken: Boolean
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        try {
            val user = FirebaseAuth.getInstance().currentUser
                ?: return@withContext Result.failure(IllegalStateException("Sign in required for voice."))
            val idToken = user.getIdToken(forceRefreshToken).await().token
                ?: return@withContext Result.failure(IllegalStateException("Auth token unavailable. Please sign in again."))

            val jsonBody = JSONObject().apply {
                put("room", roomId)
                put("name", userName)
            }.toString()

            val request = Request.Builder()
                .url(endpoint)
                .header("Authorization", "Bearer $idToken")
                .header("Content-Type", "application/json")
                .post(jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val errText = runCatching { JSONObject(raw).optString("error") }.getOrDefault("")
                        .ifBlank { "HTTP ${resp.code}" }
                    Log.w("ZyroLiveKit", "Token request failed: code=${resp.code} body=${raw.take(120)}")
                    return@withContext Result.failure(TokenHttpException(resp.code, errText))
                }
                val parsed = JSONObject(raw)
                val token = parsed.optString("token")
                val url = parsed.optString("url")
                if (token.isBlank()) {
                    return@withContext Result.failure(IllegalStateException("Empty LiveKit token returned."))
                }
                Result.success(url to token)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val DEFAULT_LIVEKIT_URL = "wss://zyro-awv091qv.livekit.cloud"
        const val DEFAULT_TOKEN_SERVER_URL = "https://zyro-token.skahmed3d.workers.dev"

        @Volatile
        private var instance: ZyroLiveKitManager? = null

        fun getInstance(context: Context): ZyroLiveKitManager {
            return instance ?: synchronized(this) {
                instance ?: ZyroLiveKitManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
