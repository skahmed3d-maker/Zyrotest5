package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ZyroGameCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ObsidianVoid

/**
 * Resolves the dedicated photorealistic 3D CGI velvet-stage render for every Home Page game.
 */
@DrawableRes
fun gameBannerDrawableFor(gameId: String): Int = when (gameId) {
    "shadow_clue" -> R.drawable.img_game_who_is_spy_1797936932468
    "star_deck" -> R.drawable.img_game_star_deck_1797937567992
    "royal_ludo" -> R.drawable.img_game_royal_ludo_1797937569642
    "sky_draw" -> R.drawable.img_game_sky_draw_1797937571644
    "echo_mic" -> R.drawable.img_game_echo_mic_1797937570153
    "crown_grid" -> R.drawable.img_game_crown_grid_1797937587360
    "marble_vault" -> R.drawable.img_game_marble_vault_1797937589324
    else -> R.drawable.img_game_who_is_spy_1797936932468
}

/**
 * Glossy 3D squircle pedestal button for Home quick actions (Ranking / Tasks / Shop / Friends).
 * Built with outer metallic gold rim, inner radial depth, top curved specular sheen, and drop shadow.
 */
@Composable
fun HomeOrbButton3D(
    label: String,
    gradientTop: Color,
    gradientBottom: Color,
    glowColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("home_orb_${label.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    ambientColor = glowColor,
                    spotColor = glowColor
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFFFF3C4),
                            ChampagneGold,
                            Color(0xFF92400E)
                        )
                    )
                )
                .padding(2.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(gradientTop, gradientBottom)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.55f),
                        radius = w * 0.62f
                    ),
                    radius = w * 0.62f,
                    center = Offset(w * 0.5f, h * 0.55f)
                )
                drawOval(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.36f), Color.Transparent)
                    ),
                    topLeft = Offset(w * 0.12f, h * 0.05f),
                    size = Size(w * 0.76f, h * 0.34f)
                )
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.32f),
                    topLeft = Offset(0f, h * 0.85f),
                    size = Size(w, h * 0.18f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
            }
            icon()
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFF8FAFC)
        )
    }
}

/**
 * Full-bleed 3D VIP hero banner for the live multiplayer Who is the Spy game.
 */
@Composable
fun FeaturedSpyHeroCard3D(
    featuredGame: ZyroGameCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = EmeraldPulse.copy(alpha = 0.5f),
                spotColor = Color(0xFF7C3AED).copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF581C87))
                )
            )
            .border(
                width = 1.8.dp,
                brush = Brush.linearGradient(
                    listOf(EmeraldPulse, ChampagneGold.copy(alpha = 0.9f), Color(0xFFA855F7))
                ),
                shape = shape
            )
            .clickable { onClick() }
            .testTag("home_featured_game_card")
    ) {
        Image(
            painter = painterResource(id = gameBannerDrawableFor(featuredGame.id)),
            contentDescription = "${featuredGame.name} 3D arena artwork",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xE60B0720),
                        0.50f to Color(0xBD150D33),
                        0.78f to Color(0x220B0720),
                        1.0f to Color(0x00000000)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .background(
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent))
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp, end = 128.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                color = EmeraldPulse,
                shape = RoundedCornerShape(50),
                shadowElevation = 4.dp
            ) {
                Text(
                    "LIVE MULTIPLAYER",
                    color = ObsidianVoid,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
            Text(
                featuredGame.name,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Black
            )
            Text(
                featuredGame.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Full-bleed photorealistic 3D CGI VIP game card matching Who is the Spy's flagship look.
 * Uses smooth left-to-right scrim blending so text is razor-sharp while the 3D render shines.
 */
@Composable
fun VipGameCard3D(
    gameCard: ZyroGameCard,
    isLive: Boolean,
    isWide: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val startCol = Color(gameCard.colorStartHex)
    val endCol = Color(gameCard.colorEndHex)
    val deepScrim = Color(0xFF090616)

    Box(
        modifier = modifier
            .height(if (isWide) 118.dp else 112.dp)
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = startCol.copy(alpha = 0.55f),
                spotColor = endCol.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(startCol, endCol, deepScrim))
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        if (isLive) EmeraldPulse else ChampagneGold.copy(alpha = 0.92f),
                        Color.White.copy(alpha = 0.35f),
                        endCol.copy(alpha = 0.85f)
                    )
                ),
                shape = shape
            )
            .clickable { onClick() }
            .testTag("home_game_${gameCard.id}")
    ) {
        Image(
            painter = painterResource(id = gameBannerDrawableFor(gameCard.id)),
            contentDescription = "${gameCard.name} 3D VIP artwork",
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterEnd,
            modifier = Modifier.fillMaxSize()
        )
        // Smooth velvet scrim so text pops and any artwork split-edge dissolves seamlessly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to deepScrim.copy(alpha = if (isWide) 0.92f else 0.88f),
                        0.42f to deepScrim.copy(alpha = if (isWide) 0.72f else 0.58f),
                        0.68f to deepScrim.copy(alpha = 0.14f),
                        1.0f to Color.Transparent
                    )
                )
        )
        // Subtle bottom vignette + top glass reflection rim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.15f),
                        0.20f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.52f)
                    )
                )
        )

        // Status pill top-left
        Surface(
            color = if (isLive) EmeraldPulse else Color(0xCC0A0716),
            shape = RoundedCornerShape(50),
            border = if (isLive) null else BorderStroke(0.9.dp, ChampagneGold.copy(alpha = 0.75f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Text(
                if (isLive) "LIVE" else "Coming Soon",
                style = MaterialTheme.typography.labelSmall,
                color = if (isLive) ObsidianVoid else ChampagneGold,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp),
                fontSize = 9.sp
            )
        }

        // Title (+ tagline when displayed full-width) bottom-left
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 11.dp, end = if (isWide) 140.dp else 56.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                gameCard.name,
                style = if (isWide) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Black,
                maxLines = if (isWide) 1 else 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )
            if (isWide) {
                Text(
                    gameCard.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
