package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GoogleSignInButton
import com.example.data.ZyroCatalog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VelvetSlate

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    configNotice: String? = null
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoNote by remember { mutableStateOf<String?>(null) }
    var showPhoneOtpDialog by remember { mutableStateOf(false) }
    val authContext = androidx.compose.ui.platform.LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0618),
                        Color(0xFF170B34),
                        Color(0xFF0F0824),
                        Color(0xFF070412)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Ambient cinematic volumetric gold & sapphire glows
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(340.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFF6B21A8).copy(alpha = 0.28f),
                            Color(0xFFD4AF37).copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(260.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            ElectricCyan.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Luxury 3D Metallic VIP ZYRO Crest with Halo Ring
            Box(
                modifier = Modifier
                    .size(204.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                ChampagneGold.copy(alpha = 0.38f),
                                ElectricCyan.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(182.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E0A45))
                        .border(
                            width = 2.4.dp,
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color(0xFFF6E27A),
                                    Color(0xFF38BDF8),
                                    Color(0xFFD4AF37),
                                    Color(0xFF7C3AED),
                                    Color(0xFFF6E27A)
                                )
                            ),
                            shape = CircleShape
                        )
                ) {
                    val previewPainter = if (androidx.compose.ui.platform.LocalInspectionMode.current) {
                        androidx.compose.ui.res.painterResource(R.drawable.img_zyro_vip_logo_1798190663934)
                    } else null
                    AsyncImage(
                        model = remember(authContext) {
                            coil.request.ImageRequest.Builder(authContext)
                                .data(R.drawable.img_zyro_vip_logo_1798190663934)
                                .size(546)
                                .crossfade(true)
                                .build()
                        },
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentDescription = "ZYRO VIP 3D luxury crest logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "ROYAL VOICE LOUNGES  •  ARENA  •  COMMUNITY",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFFF6E27A),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Translucent Royal-Glass Sign-In Panel
            Surface(
                color = Color(0xFF1A1036).copy(alpha = 0.86f),
                shape = RoundedCornerShape(28.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFFF6E27A).copy(alpha = 0.55f),
                            ElectricCyan.copy(alpha = 0.35f),
                            Color(0xFF7C3AED).copy(alpha = 0.45f)
                        )
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Enter the Lounge",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Sign in to sync your unique ZYRO ID, VIP status, Guard rankings, and rooms.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC5B9E8),
                        textAlign = TextAlign.Center
                    )

                    if (configNotice != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Color(0xFF281952),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = configNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    GoogleSignInButton(
                        onAuthSuccess = {
                            errorMessage = null
                            onAuthSuccess()
                        },
                        onAuthError = { errorMessage = it },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                infoNote = null
                                errorMessage = null
                                com.example.data.onFacebookSignInClicked(
                                    context = authContext,
                                    onAuthSuccess = {
                                        errorMessage = null
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg -> infoNote = msg }
                                )
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1877F2).copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("facebook_auth_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                Icons.Filled.Public,
                                contentDescription = "Facebook",
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Facebook", maxLines = 1, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = {
                                errorMessage = null
                                infoNote = null
                                showPhoneOtpDialog = true
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF25D366).copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("phone_otp_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                Icons.Filled.PhoneAndroid,
                                contentDescription = "Phone / WhatsApp OTP",
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Phone / WA", maxLines = 1, color = Color.White)
                        }
                    }

                    if (infoNote != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Color(0xFF281952),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = infoNote!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrustChip(Icons.Filled.VerifiedUser, "Verified IDs")
                TrustChip(Icons.Filled.Lock, "Encrypted")
                TrustChip(Icons.Filled.AutoAwesome, "Fair Play")
            }
        }
    }

    if (showPhoneOtpDialog) {
        var phoneInput by remember { mutableStateOf("+92") }
        var otpCode by remember { mutableStateOf("") }
        var verificationId by remember { mutableStateOf<String?>(null) }
        var resendToken by remember {
            mutableStateOf<com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken?>(null)
        }
        var resendCooldownSec by remember { mutableStateOf(0) }
        var otpStatus by remember { mutableStateOf<String?>(null) }
        var otpIsError by remember { mutableStateOf(false) }
        var isSending by remember { mutableStateOf(false) }

        androidx.compose.runtime.LaunchedEffect(resendCooldownSec) {
            if (resendCooldownSec > 0) {
                kotlinx.coroutines.delay(1000L)
                resendCooldownSec -= 1
            }
        }

        fun requestOtp(useResendToken: Boolean) {
            isSending = true
            otpIsError = false
            otpStatus = if (useResendToken) "Resending verification code..." else "Sending verification code..."
            com.example.data.startFirebasePhoneOtp(
                context = authContext,
                phoneNumber = phoneInput,
                resendToken = if (useResendToken) resendToken else null,
                onCodeSent = { id ->
                    isSending = false
                    verificationId = id
                    resendCooldownSec = 60
                    otpIsError = false
                    otpStatus = "OTP sent! Enter the 6-digit code received."
                },
                onCodeSentWithToken = { _, token ->
                    resendToken = token
                },
                onCodeAutoRetrievalTimeout = {
                    if (verificationId != null) {
                        otpIsError = false
                        otpStatus = "Auto-retrieval timed out. Enter the 6-digit SMS code manually or resend."
                    }
                },
                onAutoVerified = {
                    isSending = false
                    showPhoneOtpDialog = false
                    onAuthSuccess()
                },
                onError = { msg ->
                    isSending = false
                    otpIsError = true
                    otpStatus = msg
                }
            )
        }

        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPhoneOtpDialog = false },
            containerColor = MidnightSurface,
            title = {
                Text("Phone / WhatsApp Sign-In", color = ChampagneGold, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Enter your mobile/WhatsApp number with country code. Real OTP is sent via Firebase Phone Auth (WhatsApp Business API OTP needs Meta Business keys on your backend).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { next ->
                            if (next.length <= 18) phoneInput = next
                        },
                        enabled = verificationId == null && !isSending,
                        label = { Text("Phone Number (+92...)") },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("phone_otp_number_input")
                    )
                    if (verificationId != null) {
                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { next ->
                                val digits = next.filter { it.isDigit() }
                                if (digits.length <= 6) otpCode = digits
                            },
                            enabled = !isSending,
                            label = { Text("6-Digit OTP Code") },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("phone_otp_code_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.TextButton(
                                enabled = !isSending,
                                onClick = {
                                    verificationId = null
                                    otpCode = ""
                                    resendToken = null
                                    resendCooldownSec = 0
                                    otpStatus = null
                                    otpIsError = false
                                },
                                modifier = Modifier.testTag("phone_otp_change_number_button")
                            ) {
                                Text("Change Number", color = TextSecondary)
                            }
                            androidx.compose.material3.TextButton(
                                enabled = !isSending && resendCooldownSec == 0,
                                onClick = { requestOtp(useResendToken = true) },
                                modifier = Modifier.testTag("phone_otp_resend_button")
                            ) {
                                Text(
                                    if (resendCooldownSec > 0) "Resend (${resendCooldownSec}s)" else "Resend OTP",
                                    color = if (resendCooldownSec == 0) ChampagneGold else TextMuted
                                )
                            }
                        }
                    }
                    if (!otpStatus.isNullOrBlank()) {
                        Text(
                            otpStatus!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (otpIsError) RoseQuartz else ElectricCyan
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSending,
                    onClick = {
                        val vId = verificationId
                        if (vId == null) {
                            requestOtp(useResendToken = false)
                        } else {
                            isSending = true
                            otpIsError = false
                            otpStatus = "Verifying OTP..."
                            com.example.data.verifyFirebasePhoneOtp(
                                verificationId = vId,
                                code = otpCode,
                                onSuccess = {
                                    isSending = false
                                    showPhoneOtpDialog = false
                                    onAuthSuccess()
                                },
                                onError = { msg ->
                                    isSending = false
                                    otpIsError = true
                                    otpStatus = msg
                                }
                            )
                        }
                    },
                    modifier = Modifier.testTag("phone_otp_submit_button")
                ) {
                    Text(if (verificationId == null) "Send OTP" else "Verify & Sign In")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showPhoneOtpDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TrustChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = label, tint = Color(0xFFF6E27A).copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFB3A6D6))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingProfileScreen(
    suggestedName: String,
    onCreateProfile: (displayName: String, style: String, avatar: String, bio: String, gender: String, country: String, customDpUri: String) -> Unit
) {
    var displayName by remember { mutableStateOf(suggestedName.ifBlank { "" }) }
    var selectedStyle by remember { mutableStateOf("ROYAL_GOLD") }
    var selectedAvatar by remember { mutableStateOf("👑") }
    var gender by remember { mutableStateOf("Male") }
    var country by remember { mutableStateOf("Pakistan") }
    var customDpUri by remember { mutableStateOf("") }
    var pendingCropUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var bio by remember { mutableStateOf("New to ZYRO — say salam in Voice Rooms!") }

    val photoPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingCropUri = uri
        }
    }

    pendingCropUri?.let { cropUri ->
        CropDpDialog(
            sourceUri = cropUri,
            onCancel = { pendingCropUri = null },
            onConfirmDataUrl = { dataUrl ->
                pendingCropUri = null
                customDpUri = dataUrl
            }
        )
    }

    val fieldColors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = Color(0xFF6B5C99),
        focusedLabelColor = ChampagneGold,
        unfocusedLabelColor = Color(0xFFD9CEF5),
        cursorColor = ChampagneGold,
        focusedContainerColor = Color(0xFF1B1336).copy(alpha = 0.92f),
        unfocusedContainerColor = Color(0xFF16102C).copy(alpha = 0.85f)
    )
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = Color(0xFF241A45),
        labelColor = Color(0xFFF3EEFF),
        selectedContainerColor = ChampagneGold,
        selectedLabelColor = ObsidianVoid
    )
    val chipBorder = FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = false,
        borderColor = Color(0xFF7B6BB0).copy(alpha = 0.65f),
        selectedBorderColor = ChampagneGold,
        borderWidth = 1.dp,
        selectedBorderWidth = 1.5.dp
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF2A1458),
                        Color(0xFF1E1344),
                        Color(0xFF0E2046),
                        Color(0xFF160E2E)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Colorful ambient aurora glows (top & bottom)
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopEnd)
                .background(
                    Brush.radialGradient(
                        listOf(RoseQuartz.copy(alpha = 0.34f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.BottomStart)
                .background(
                    Brush.radialGradient(
                        listOf(ElectricCyan.copy(alpha = 0.28f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.BottomEnd)
                .background(
                    Brush.radialGradient(
                        listOf(RoyalViolet.copy(alpha = 0.38f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
        ) {
            // Clear Top Header with Edit Profile badge
            Surface(
                color = Color(0xFF140D2B).copy(alpha = 0.88f),
                border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Edit & Create Profile",
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampagneGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Customize your ZYRO identity",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD5CCF0)
                        )
                    }
                    Surface(
                        color = ElectricCyan.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                photoPicker.launch(
                                    androidx.activity.result.PickVisualMediaRequest(
                                        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                            .testTag("onboarding_header_edit_dp_btn")
                    ) {
                        Text(
                            text = if (customDpUri.isBlank()) "Edit DP" else "Change DP",
                            color = ElectricCyan,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Set your DP photo or avatar, name, gender, region, and bio. A unique ZYRO ID & Star badge are assigned automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE4DDF9),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Live Identity Preview Card
                Surface(
                    color = Color(0xFF1A1236).copy(alpha = 0.94f),
                    shape = MaterialTheme.shapes.extraLarge,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.72f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatarCircle(avatarEmoji = selectedAvatar, customDpUri = customDpUri, size = 64.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = ZyroCatalog.formatStyledName(
                                    displayName.ifBlank { "Your Name" },
                                    selectedStyle
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (selectedStyle == "CYBER_CYAN") ElectricCyan else ChampagneGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            StarBadgePill(0L, showCharmPoints = true)
                            Text(
                                text = "$gender · $country · 100 Starter Gold",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD5CCF0)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.75f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ElectricCyan.copy(alpha = 0.12f),
                        contentColor = ElectricCyan
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("onboarding_pick_dp_button")
                ) {
                    Text(
                        if (customDpUri.isBlank()) "📷 Upload Custom DP Photo (Gallery)" else "✅ DP Photo Selected — Tap to Change",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { if (it.length <= 40) displayName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_name_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    "Select Gender",
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ZyroCatalog.genderChoices.forEach { g ->
                        val isSelected = gender == g
                        FilterChip(
                            selected = isSelected,
                            onClick = { gender = g },
                            colors = chipColors,
                            border = if (isSelected) FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = true,
                                selectedBorderColor = ChampagneGold,
                                selectedBorderWidth = 1.5.dp
                            ) else chipBorder,
                            label = { Text(g, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    "Region",
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ZyroCatalog.countryChoices.forEach { c ->
                        val isSelected = country == c
                        FilterChip(
                            selected = isSelected,
                            onClick = { country = c },
                            colors = chipColors,
                            border = if (isSelected) FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = true,
                                selectedBorderColor = ChampagneGold,
                                selectedBorderWidth = 1.5.dp
                            ) else chipBorder,
                            label = { Text(c, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Choose Avatar Emoji",
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ZyroCatalog.avatarChoices.forEach { emoji ->
                        val chosen = selectedAvatar == emoji && customDpUri.isBlank()
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (chosen) ChampagneGold.copy(alpha = 0.28f) else Color(0xFF241B44))
                                .border(
                                    width = if (chosen) 2.2.dp else 1.dp,
                                    color = if (chosen) ChampagneGold else Color(0xFF6B5C99),
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedAvatar = emoji
                                    customDpUri = ""
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 22.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Stylish Name Format",
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ZyroCatalog.stylishNameStyles.forEach { (key, label) ->
                        val isSelected = selectedStyle == key
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedStyle = key },
                            colors = chipColors,
                            border = if (isSelected) FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = true,
                                selectedBorderColor = ChampagneGold,
                                selectedBorderWidth = 1.5.dp
                            ) else chipBorder,
                            label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = bio,
                    onValueChange = { if (it.length <= 240) bio = it },
                    label = { Text("Short Bio") },
                    maxLines = 3,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = { onCreateProfile(displayName, selectedStyle, selectedAvatar, bio, gender, country, customDpUri) },
                    enabled = displayName.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = Color(0xFF433863),
                        disabledContentColor = Color(0xFFB8AECF)
                    ),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("create_profile_button")
                ) {
                    Text(
                        "Confirm & Create Account",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}
