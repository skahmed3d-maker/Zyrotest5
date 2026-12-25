package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.GiftCatalogItem
import com.example.data.ShopCatalogEntry
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.RoseQuartz

object CinematicVisualAssets {

    @DrawableRes
    fun shopBoutiqueBannerRes(): Int = R.drawable.img_shop_boutique_banner_1797768111186

    @DrawableRes
    fun eventZyroWorldBannerRes(): Int = R.drawable.img_event_zyro_world_1797783246881

    /**
     * Resolves a photorealistic 3D studio photograph drawable for ANY gift ID/name
     * so Gift Drawer, Combo button, Gift Wall, Shop, and Live Gift Overlays always
     * show realistic cinematic photo artwork instead of emojis or flat cartoons.
     */
    @DrawableRes
    fun resolveGiftDrawableByKey(id: String, name: String): Int {
        val key = "$id $name".lowercase()
        return when {
            "dragon" in key ->
                R.drawable.img_gift_imperial_dragon_1797936932728
            "phoenix" in key ->
                R.drawable.img_gift_golden_phoenix_1797936934099
            "wolf" in key || "flame" in key || "ember" in key || "fire" in key ->
                R.drawable.img_gift_flame_wolf_1797851781406
            "eagle" in key || "falcon" in key || "wings" in key || "feather" in key || "bird" in key ->
                R.drawable.img_gift_golden_eagle_1797851690718
            "rocket" in key || "ufo" in key || "mirage" in key || "meteor" in key || "planet" in key || "space" in key || "galaxy" in key || "universe" in key ->
                R.drawable.img_gift_galaxy_rocket_1797851691562
            "superbike" in key || "bike" in key || "moto" in key || "scooter" in key || "helm" in key || "boot" in key || "visor" in key || "cricket" in key ->
                R.drawable.img_gift_superbike_1797851691970
            "family" in key || "crest" in key || "shield" in key || "honor" in key || "clan" in key || "banner" in key || "guard" in key || "outlaw" in key || "sphinx" in key || "watch" in key || "token" in key || "trophy" in key || "emblem" in key || "scarf" in key || "board" in key || "fan" in key || "megaphone" in key || "scroll" in key ->
                R.drawable.img_family_crest_royal_1797851692582
            "balloon" in key ->
                R.drawable.img_gift_balloons_1797799977107
            "firework" in key || "cracker" in key || "celebrat" in key || "spark" in key || "blast" in key || "confetti" in key ->
                R.drawable.img_gift_fireworks_1797799976461
            "summer" in key || "sundae" in key || "ice cream" in key || "peach" in key || "mango" in key || "dessert" in key || "watermelon" in key || "lemon" in key || "fruit" in key || "cake" in key ->
                R.drawable.img_gift_summer_sundae_1797823914881
            "lollipop" in key || "candy" in key || "sweet" in key || "boba" in key || "chocolate" in key || ("pop" in key && "heart" !in key) ->
                R.drawable.img_gift_lollipop_1797799976805
            "imperial" in key && "jet" in key ->
                R.drawable.img_gift_imperial_private_jet_1797936933186
            "jet" in key || "plane" in key || "aircraft" in key || "flight" in key ->
                R.drawable.img_gift_private_jet_1797799976929
            "heart" in key || "kiss" in key || "finger_heart" in key || "love u" in key || "crush" in key || "valentine" in key || "pillow" in key ->
                R.drawable.img_gift_heart_1797799977398
            "kettle" in key || "tea" in key || "chai" in key || "coffee" in key || "latte" in key || "lamp" in key || "potion" in key || "perfume" in key || "scent" in key || "bottle" in key || "fizz" in key ->
                R.drawable.img_gift_love_kettle_1797783245298
            "chest" in key || "box" in key || "crate" in key || "lucky" in key || "treasure" in key || "packet" in key || "tbox" in key || "egg" in key || "supply" in key || "card" in key || "invite" in key || "music" in key || "thumbs" in key ->
                R.drawable.img_shop_advance_chest_1797783246213
            "yacht" in key || "ferry" in key || "boat" in key || "ship" in key ->
                R.drawable.img_gift_luxury_yacht_1797783248120
            "car" in key || "coupe" in key || "hyper" in key || "ferrari" in key ->
                R.drawable.img_gift_hypercar_fx_1797768113126
            "palace" in key || "castle" in key || "villa" in key || "throne" in key || "carriage" in key || "empire" in key || "royal" in key ->
                R.drawable.img_gift_palace_fx_1797768111132
            "rose" in key || "bouquet" in key || "flower" in key || "sakura" in key || "cherry" in key || "love" in key || "lipstick" in key || "letter" in key || "blossom" in key ->
                R.drawable.img_gift_royal_rose_1797783246969
            "ruby" in key || "crown" in key || "imperial" in key || "sovereign" in key ->
                R.drawable.img_ring_ruby_crown_1797768109643
            "world" in key || "globe" in key || "nebula" in key || "moon" in key || "aurora" in key || "star" in key || "orb" in key || "superstar" in key || "fate" in key || "marble" in key ->
                R.drawable.img_event_zyro_world_1797783246881
            "ring" in key || "diamond" in key || "crystal" in key || "opal" in key || "band" in key || "halo" in key ->
                R.drawable.img_ring_diamond_1797768111409
            else -> R.drawable.img_shop_advance_chest_1797783246213
        }
    }

    /**
     * Resolves a photorealistic 3D drawable for shop rings, chests, rides, backgrounds,
     * frames, Family Shop items, and luxury items so every card renders like a real studio render.
     */
    @DrawableRes
    fun shopItemDrawable(item: ShopCatalogEntry): Int? {
        val key = "${item.id} ${item.section} ${item.name}".lowercase()
        return when {
            "dragon" in key ->
                R.drawable.img_gift_imperial_dragon_1797936932728
            "phoenix" in key ->
                R.drawable.img_gift_golden_phoenix_1797936934099
            "wolf" in key || "flame" in key || "fire" in key ->
                R.drawable.img_gift_flame_wolf_1797851781406
            "eagle" in key || "falcon" in key || "wings" in key || "feather" in key ->
                R.drawable.img_gift_golden_eagle_1797851690718
            "rocket" in key || "ufo" in key || "space" in key || "planet" in key ->
                R.drawable.img_gift_galaxy_rocket_1797851691562
            "superbike" in key || "bike" in key || "moto" in key || "scooter" in key ->
                R.drawable.img_gift_superbike_1797851691970
            "family" in key || "crest" in key || "shield" in key || "clan" in key || "honor" in key || "token" in key || "guard" in key ->
                R.drawable.img_family_crest_royal_1797851692582
            "balloon" in key -> R.drawable.img_gift_balloons_1797799977107
            "firework" in key || "cracker" in key -> R.drawable.img_gift_fireworks_1797799976461
            "summer" in key || "sundae" in key || "ice cream" in key || "peach" in key || "mango" in key || "dessert" in key ->
                R.drawable.img_gift_summer_sundae_1797823914881
            "lollipop" in key || "candy" in key -> R.drawable.img_gift_lollipop_1797799976805
            "jet" in key || "plane" in key || "aircraft" in key -> R.drawable.img_gift_private_jet_1797799976929
            "chest" in key || "box" in key || "packet" in key || "supply" in key || "logbook" in key || "scroll" in key || "rename" in key ->
                R.drawable.img_shop_advance_chest_1797783246213
            "kettle" in key || "tea" in key || "boba" in key || "bottle" in key || "wish" in key ->
                R.drawable.img_gift_love_kettle_1797783245298
            "yacht" in key || "ferry" in key || "boat" in key ->
                R.drawable.img_gift_luxury_yacht_1797783248120
            item.section.contains("Ring", ignoreCase = true) -> {
                if (listOf("ruby", "cherry", "rose", "heart", "love", "sunset", "crimson", "blossom", "amber", "imperial").any { it in key }) {
                    R.drawable.img_ring_ruby_crown_1797768109643
                } else {
                    R.drawable.img_ring_diamond_1797768111409
                }
            }
            "car" in key || "coupe" in key || "hyper" in key || "photon" in key -> {
                R.drawable.img_gift_hypercar_fx_1797768113126
            }
            "palace" in key || "castle" in key || "carriage" in key || "royal" in key || "empire" in key || "sovereign" in key || "crown" in key -> {
                R.drawable.img_gift_palace_fx_1797768111132
            }
            "heart" in key -> R.drawable.img_gift_heart_1797799977398
            "rose" in key || "flower" in key || "love" in key || "kiss" in key || "cherry" in key -> {
                R.drawable.img_gift_royal_rose_1797783246969
            }
            item.section.equals("Room Background", ignoreCase = true) -> when {
                "lion" in key || "crimson" in key || "ember" in key -> R.drawable.img_room_bg_crimson_lion_1797823917097
                "nebula" in key || "star" in key || "galaxy" in key -> R.drawable.img_room_lv8_nebula
                "corridor" in key || "club" in key || "stage" in key -> R.drawable.img_room_lv7_corridor
                "palace" in key || "royal" in key || "gold" in key -> R.drawable.img_room_lv6_palace
                "gaming" in key || "cyber" in key || "arena" in key -> R.drawable.img_room_bg_gaming
                else -> R.drawable.img_room_bg_royal
            }
            item.section.equals("Entrance Effects", ignoreCase = true) -> when {
                "car" in key || "charge" in key || "hyper" in key || "cyber" in key -> R.drawable.img_gift_hypercar_fx_1797768113126
                "bike" in key || "moto" in key -> R.drawable.img_gift_superbike_1797851691970
                "rocket" in key || "galaxy" in key -> R.drawable.img_gift_galaxy_rocket_1797851691562
                "eagle" in key || "falcon" in key -> R.drawable.img_gift_golden_eagle_1797851690718
                "palace" in key || "royal" in key || "dragon" in key -> R.drawable.img_gift_palace_fx_1797768111132
                else -> R.drawable.img_event_zyro_world_1797783246881
            }
            item.section.equals("Frames", ignoreCase = true) || item.section.equals("Family Frame", ignoreCase = true) -> {
                if (listOf("family", "clan", "honor", "shield", "emerald").any { it in key }) {
                    R.drawable.img_family_crest_royal_1797851692582
                } else if (listOf("ruby", "fire", "tiger", "rose", "crimson").any { it in key }) {
                    R.drawable.img_ring_ruby_crown_1797768109643
                } else {
                    R.drawable.img_ring_diamond_1797768111409
                }
            }
            item.section.equals("Profile Effects", ignoreCase = true) -> R.drawable.img_gift_galaxy_rocket_1797851691562
            "wedding" in key || "cp" in key || "couple" in key -> R.drawable.img_cp_hall
            else -> resolveGiftDrawableByKey(item.id, item.name)
        }
    }

    /**
     * Resolves a photorealistic 3D centerpiece drawable for Level 1–4 live gifts.
     */
    @DrawableRes
    fun giftCenterpieceDrawable(gift: GiftCatalogItem, theme: GiftVisualTheme): Int {
        return resolveGiftDrawableByKey(gift.id, gift.name)
    }

    fun rarityColor(tag: String, price: Long): Color {
        val upper = tag.uppercase()
        return when {
            "MYTHIC" in upper || "LEGEND" in upper || "TOP 1" in upper || price >= 200_000L -> Color(0xFFFFD166)
            "LUXURY" in upper || "VIP" in upper || "ENDORSE" in upper || price >= 50_000L -> Color(0xFFF59E0B)
            "EPIC" in upper || "RARE" in upper || "BROADCAST" in upper || price >= 10_000L -> Color(0xFFC084FC)
            "HOT" in upper || "EVENT" in upper -> RoseQuartz
            "FAMILY" in upper -> EmeraldPulse
            "NEW" in upper || price in 1..1_500L -> ElectricCyan
            else -> ChampagneGold
        }
    }
}

@Composable
fun RealisticGiftVisual(
    giftId: String,
    giftName: String,
    size: Dp = 44.dp,
    selected: Boolean = false,
    accent: Color = ElectricCyan,
    modifier: Modifier = Modifier
) {
    val key = "$giftId $giftName".lowercase()
    if ("red packet" in key || giftId.startsWith("rp_")) {
        RealisticRedPacketEmblem(size = size, modifier = modifier)
        return
    }
    val resolvedDrawable = exactFlagshipGiftDrawableOrNull(giftId)
        ?: CinematicVisualAssets.resolveGiftDrawableByKey(giftId, giftName)
    val context = LocalContext.current
    val decodePx = if (size >= 96.dp) 512 else 256
    val cornerRadius = (size.value * 0.24f).coerceIn(8f, 24f).dp
    val borderColor = if (selected) accent else accent.copy(alpha = 0.50f)
    val tintAccent = remember(giftId) {
        val h = kotlin.math.abs(giftId.hashCode())
        listOf(
            Color(0x00000000),
            Color(0x1638BDF8),
            Color(0x16F59E0B),
            Color(0x16EC4899),
            Color(0x16A855F7),
            Color(0x1610B981)
        )[h % 6]
    }
    Box(
        modifier = modifier
            .size(size)
            .background(
                Brush.radialGradient(
                    listOf(
                        accent.copy(alpha = if (selected) 0.48f else 0.24f),
                        Color.Transparent
                    )
                ),
                RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.94f)
                .clip(RoundedCornerShape(cornerRadius))
                .border(
                    width = if (selected) 1.7.dp else 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            borderColor,
                            Color.White.copy(alpha = if (selected) 0.78f else 0.34f),
                            borderColor.copy(alpha = 0.65f)
                        )
                    ),
                    shape = RoundedCornerShape(cornerRadius)
                )
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(resolvedDrawable)
                    .size(decodePx)
                    .crossfade(false)
                    .build(),
                contentDescription = giftName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle per-item studio sheen / color-grade rim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.14f),
                                tintAccent,
                                Color.Black.copy(alpha = 0.22f)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun RealisticShopItemDocVisual(
    itemId: String,
    name: String,
    size: Dp = 52.dp,
    accent: Color = ChampagneGold,
    modifier: Modifier = Modifier
) {
    val resolvedDrawable = exactFlagshipGiftDrawableOrNull(itemId)
        ?: CinematicVisualAssets.resolveGiftDrawableByKey(itemId, name)
    val context = LocalContext.current
    val decodePx = if (size >= 96.dp) 512 else 256
    Box(
        modifier = modifier
            .size(size)
            .background(
                Brush.radialGradient(listOf(accent.copy(alpha = 0.32f), Color.Transparent)),
                RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.92f)
                .clip(RoundedCornerShape(13.dp))
                .border(
                    1.3.dp,
                    Brush.linearGradient(listOf(accent, Color.White.copy(alpha = 0.65f), accent.copy(alpha = 0.6f))),
                    RoundedCornerShape(13.dp)
                )
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(resolvedDrawable)
                    .size(decodePx)
                    .crossfade(false)
                    .build(),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun RealisticFamilyCrestImage(
    size: Dp = 56.dp,
    accent: Color = ChampagneGold,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val decodePx = if (size >= 96.dp) 512 else 256
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape((size.value * 0.26f).dp))
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(accent, Color.White.copy(alpha = 0.72f), EmeraldPulse)),
                RoundedCornerShape((size.value * 0.26f).dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(R.drawable.img_family_crest_royal_1797851692582)
                .size(decodePx)
                .crossfade(false)
                .build(),
            contentDescription = "Family royal crest",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Glossy 3D crimson & embossed gold-foil Red Packet emblem used across global banners,
 * bottom-corner countdown timers, rain drops, and gift tiles (no flat emoji text).
 */
@Composable
fun RealisticRedPacketEmblem(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val envW = w * 0.74f
            val envH = h * 0.90f
            val left = (w - envW) / 2f
            val top = (h - envH) / 2f
            val corner = envW * 0.16f

            // Soft gold aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x66FFD166), Color.Transparent),
                    center = Offset(w / 2f, h / 2f),
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = Offset(w / 2f, h / 2f)
            )
            // Deep crimson metallic body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFF3B30), Color(0xFFDC2626), Color(0xFF7F1D1D))
                ),
                topLeft = Offset(left, top),
                size = Size(envW, envH),
                cornerRadius = CornerRadius(corner, corner)
            )
            // Glossy top envelope flap arc
            val flapPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(left, top + corner)
                lineTo(left, top + envH * 0.34f)
                quadraticTo(w / 2f, top + envH * 0.58f, left + envW, top + envH * 0.34f)
                lineTo(left + envW, top + corner)
                close()
            }
            drawPath(
                flapPath,
                brush = Brush.verticalGradient(listOf(Color(0xFFFF5F57), Color(0xFFB91C1C)))
            )
            drawPath(
                flapPath,
                color = Color(0xFFFCD34D).copy(alpha = 0.85f),
                style = Stroke(width = (w * 0.032f).coerceAtLeast(1.2f))
            )
            // Outer gold foil trim
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFFFFF3B0), Color(0xFFF59E0B), Color(0xFFFFD166))),
                topLeft = Offset(left, top),
                size = Size(envW, envH),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = (w * 0.038f).coerceAtLeast(1.4f))
            )
            // 3D embossed gold coin seal at center
            val coinR = envW * 0.24f
            val coinCy = top + envH * 0.45f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFFBEB), Color(0xFFFACC15), Color(0xFFB45309)),
                    center = Offset(w / 2f - coinR * 0.22f, coinCy - coinR * 0.22f),
                    radius = coinR * 1.3f
                ),
                radius = coinR,
                center = Offset(w / 2f, coinCy)
            )
            drawRect(
                color = Color(0xFF92400E),
                topLeft = Offset(w / 2f - coinR * 0.28f, coinCy - coinR * 0.28f),
                size = Size(coinR * 0.56f, coinR * 0.56f),
                style = Stroke(width = (w * 0.028f).coerceAtLeast(1f))
            )
        }
    }
}

@Composable
fun CinematicShopItemVisual(
    item: ShopCatalogEntry,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val accent = CinematicVisualAssets.rarityColor(item.tag, item.price)
    val isRingItem = item.section.contains("Ring", ignoreCase = true) ||
        item.id.startsWith("wed_") || item.id.startsWith("sng_")
    if (isRingItem) {
        val ringDrawable = exactFlagshipGiftDrawableOrNull(item.id)
            ?: if (item.price >= 50_000L) R.drawable.ring_celestial_diamond_1797857578043
            else R.drawable.ring_simple_silver_1797857576137
        val ringCtx = LocalContext.current
        Box(
            modifier = modifier
                .size(size)
                .background(
                    Brush.radialGradient(listOf(accent.copy(alpha = 0.36f), Color.Transparent)),
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(ringCtx)
                    .data(ringDrawable)
                    .size(if (size >= 96.dp) 512 else 256)
                    .crossfade(false)
                    .build(),
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size * 0.90f)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        width = if (item.price >= 99_999L) 2.dp else 1.3.dp,
                        brush = Brush.linearGradient(
                            listOf(accent, Color.White.copy(alpha = 0.78f), accent.copy(alpha = 0.65f))
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
            )
        }
        return
    }
    val isTokenItem = item.section.equals("Token", ignoreCase = true) || item.id.startsWith("tok_")
    if (isTokenItem) {
        Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
            RealisticGiftVisual(
                giftId = item.id,
                giftName = item.name,
                size = size * 0.94f,
                selected = item.price >= 50_000L,
                accent = accent
            )
            if (item.price >= 150_000L) {
                Surface(
                    color = Color(0xCC0D0A22),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, accent),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(1.dp)
                ) {
                    Text("✦", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 3.dp))
                }
            }
        }
        return
    }

    val isRedPacketShopItem = item.section.equals("Red Packets", ignoreCase = true) ||
        item.section.equals("Red Packet Cover", ignoreCase = true)
    if (isRedPacketShopItem) {
        Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
            RealisticRedPacketEmblem(size = size * 0.94f)
        }
        return
    }

    val drawableRes = CinematicVisualAssets.shopItemDrawable(item)
        ?: CinematicVisualAssets.resolveGiftDrawableByKey(item.id, item.name)
    val isRound = item.section.contains("Frame", ignoreCase = true)

    val context = LocalContext.current
    val decodePx = if (size >= 96.dp) 512 else 256
    Box(
        modifier = modifier
            .size(size)
            .background(
                Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.34f), Color.Transparent)
                ),
                shape = if (isRound) CircleShape else RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(drawableRes)
                .size(decodePx)
                .crossfade(false)
                .build(),
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.88f)
                .clip(if (isRound) CircleShape else RoundedCornerShape(14.dp))
                .border(
                    width = if (item.price >= 50_000L) 2.dp else 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(accent, Color.White.copy(alpha = 0.7f), accent.copy(alpha = 0.6f))
                    ),
                    shape = if (isRound) CircleShape else RoundedCornerShape(14.dp)
                )
        )
        if (item.price >= 150_000L) {
            Surface(
                color = Color(0xCC0D0A22),
                shape = CircleShape,
                border = BorderStroke(1.dp, accent),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
            ) {
                Text("✦", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 3.dp))
            }
        }
    }
}
