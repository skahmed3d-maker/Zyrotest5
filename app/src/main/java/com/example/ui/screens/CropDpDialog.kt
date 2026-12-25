package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

/**
 * Part 9 #26 & #27: Interactive circular DP crop dialog (drag & pinch-zoom).
 * Outputs a compact JPEG data URL (`data:image/jpeg;base64,...`, <= ~35KB / ~48K chars)
 * so every user on every phone sees the cropped DP directly from Firestore.
 */
@Composable
fun CropDpDialog(
    sourceUri: Uri,
    onCancel: () -> Unit,
    onConfirmDataUrl: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember(sourceUri) { mutableStateOf<Bitmap?>(null) }
    var loadError by remember(sourceUri) { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    var scale by remember(sourceUri) { mutableFloatStateOf(1f) }
    var offsetX by remember(sourceUri) { mutableFloatStateOf(0f) }
    var offsetY by remember(sourceUri) { mutableFloatStateOf(0f) }
    var boxSize by remember { mutableStateOf(IntSize(1, 1)) }

    LaunchedEffect(sourceUri) {
        val loaded = withContext(Dispatchers.IO) {
            decodeSampledBitmapForCrop(context, sourceUri, maxDim = 960)
        }
        if (loaded != null) {
            sourceBitmap = loaded
        } else {
            loadError = "Unable to open selected image."
        }
    }

    Dialog(
        onDismissRequest = { if (!saving) onCancel() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .testTag("crop_dp_dialog")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Position Your DP",
                            color = ChampagneGold,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "Drag & pinch to fit inside the circle",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(
                        enabled = !saving,
                        onClick = {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        },
                        modifier = Modifier.testTag("crop_dp_reset_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset crop", tint = ElectricCyan)
                    }
                    IconButton(
                        enabled = !saving,
                        onClick = onCancel,
                        modifier = Modifier.testTag("crop_dp_close_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel crop", tint = TextPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(ObsidianVoid)
                        .onSizeChanged { boxSize = it }
                        .pointerInput(sourceBitmap) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 4f)
                                val maxPanX = (boxSize.width * (nextScale - 1f)) * 0.6f + boxSize.width * 0.25f
                                val maxPanY = (boxSize.height * (nextScale - 1f)) * 0.6f + boxSize.height * 0.25f
                                scale = nextScale
                                offsetX = (offsetX + pan.x).coerceIn(-maxPanX, maxPanX)
                                offsetY = (offsetY + pan.y).coerceIn(-maxPanY, maxPanY)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = sourceBitmap
                    when {
                        loadError != null -> {
                            Text(loadError!!, color = Color(0xFFFF6B8A), fontSize = 13.sp)
                        }
                        bmp == null -> {
                            CircularProgressIndicator(color = ChampagneGold, modifier = Modifier.size(32.dp))
                        }
                        else -> {
                            Image(
                                bitmap = remember(bmp) { bmp.asImageBitmap() },
                                contentDescription = "Crop preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        translationX = offsetX
                                        translationY = offsetY
                                    }
                            )
                            // Dark scrim with transparent circular cutout
                            ComposeCanvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            ) {
                                val radius = min(size.width, size.height) * 0.42f
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val scrimPath = Path().apply {
                                    fillType = PathFillType.EvenOdd
                                    addRect(Rect(0f, 0f, size.width, size.height))
                                    addOval(Rect(center = center, radius = radius))
                                }
                                drawPath(path = scrimPath, color = Color.Black.copy(alpha = 0.62f))
                                drawCircle(
                                    color = ChampagneGold,
                                    radius = radius,
                                    center = center,
                                    style = Stroke(width = 2.5.dp.toPx()),
                                    blendMode = BlendMode.SrcOver
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        enabled = !saving,
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("crop_dp_cancel_btn")
                    ) {
                        Text("Cancel", color = TextPrimary)
                    }
                    Button(
                        enabled = !saving && sourceBitmap != null,
                        onClick = {
                            val bmp = sourceBitmap ?: return@Button
                            saving = true
                            scope.launch {
                                val encoded = withContext(Dispatchers.Default) {
                                    cropBitmapAndEncodeDataUrl(
                                        source = bmp,
                                        viewWidth = boxSize.width.toFloat().coerceAtLeast(1f),
                                        viewHeight = boxSize.height.toFloat().coerceAtLeast(1f),
                                        userScale = scale,
                                        offsetX = offsetX,
                                        offsetY = offsetY
                                    )
                                }
                                saving = false
                                if (encoded.isNotBlank()) {
                                    onConfirmDataUrl(encoded)
                                } else {
                                    loadError = "Could not compress photo."
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("crop_dp_confirm_btn")
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                color = ObsidianVoid,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(Icons.Default.Check, contentDescription = "Confirm crop", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Confirm", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

private fun decodeSampledBitmapForCrop(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sample = 1
        while (origW / sample > maxDim * 2 || origH / sample > maxDim * 2) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }.getOrNull()
}

private fun cropBitmapAndEncodeDataUrl(
    source: Bitmap,
    viewWidth: Float,
    viewHeight: Float,
    userScale: Float,
    offsetX: Float,
    offsetY: Float
): String {
    val outSize = 208
    val target = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(target)

    // Replicate ContentScale.Crop base transform inside the preview box
    val baseScale = max(viewWidth / source.width.toFloat(), viewHeight / source.height.toFloat())
    val totalScale = baseScale * userScale

    val circleRadius = min(viewWidth, viewHeight) * 0.42f
    val circleDiameter = (circleRadius * 2f).coerceAtLeast(1f)
    val mapToOut = outSize.toFloat() / circleDiameter

    val matrix = Matrix().apply {
        // Center bitmap at origin
        postTranslate(-source.width / 2f, -source.height / 2f)
        // Apply ContentScale.Crop * user zoom
        postScale(totalScale, totalScale)
        // Apply user drag offset
        postTranslate(offsetX, offsetY)
        // Scale circular crop region into [0..outSize]
        postScale(mapToOut, mapToOut)
        postTranslate(outSize / 2f, outSize / 2f)
    }

    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawColor(android.graphics.Color.BLACK)
    canvas.drawBitmap(source, matrix, paint)

    // Keep encoded JPEG data URL comfortably under ~48KB Base64 (<= 65536 rule limit)
    val maxRawBytes = 36_000
    var quality = 82
    var bytes: ByteArray
    do {
        val baos = ByteArrayOutputStream()
        target.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        bytes = baos.toByteArray()
        quality -= 10
    } while (bytes.size > maxRawBytes && quality >= 32)

    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
    return "data:image/jpeg;base64,$b64"
}
