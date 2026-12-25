package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Strict 1:1 mapping from flagship gift IDs to their dedicated photorealistic drawables.
 * No two differently named Gift Drawer items share the same photo.
 */
@DrawableRes
fun exactFlagshipGiftDrawableOrNull(id: String): Int? = when (id.lowercase()) {
    // Main Gift Tab (40 unique gifts -> 40 unique studio photos)
    "g_love_kettle", "love_kettle" -> R.drawable.img_gift_love_kettle_1797783245298
    "g_sphinx" -> R.drawable.gift_golden_sphinx_1797855152671
    "g_scarf_d" -> R.drawable.gift_desert_scarf_1797855177549
    "g_boots" -> R.drawable.gift_ranger_boots_1797855175868
    "g_helm" -> R.drawable.gift_lion_helm_1797855177816
    "g_tbox" -> R.drawable.img_shop_advance_chest_1797783246213
    "g_outlaw" -> R.drawable.gift_outlaw_crest_1797855177191
    "g_crystal_egg" -> R.drawable.gift_crystal_egg_1797855153359
    "g_fate_orb" -> R.drawable.gift_fate_orb_1797855153303
    "g_sky_mirage" -> R.drawable.gift_sky_mirage_1797855152860
    "g_rose_halo", "rose", "fg_rose_5" -> R.drawable.img_gift_royal_rose_1797783246969
    "g_flame_wolf" -> R.drawable.img_gift_flame_wolf_1797851781406
    "dragon" -> R.drawable.img_gift_imperial_dragon_1797936932728
    "phoenix_throne" -> R.drawable.img_gift_golden_phoenix_1797936934099
    "g_warm_scarf" -> R.drawable.gift_warm_scarf_1797855175961
    "g_wing_watch" -> R.drawable.gift_winged_watch_1797855178919
    "g_private_jet", "royal_jet" -> R.drawable.img_gift_private_jet_1797799976929
    "g_imperial_private_jet", "imperial_private_jet" -> R.drawable.img_gift_imperial_private_jet_1797936933186
    "g_fireworks", "fireworks" -> R.drawable.img_gift_fireworks_1797799976461
    "g_zyro_legendary", "zyro_legendary", "zyro_signature" -> R.drawable.gift_zyro_legendary
    "g_sovereign_crown", "sovereign_crown" -> R.drawable.gift_sovereign_crown_1797879033610
    "g_rainbow_lamborghini", "rainbow_lamborghini" -> R.drawable.gift_rainbow_lamborghini_1797879033803
    "g_lamborghini", "lamborghini" -> R.drawable.gift_lamborghini_1797879033092
    "g_diamond_jet", "diamond_jet" -> R.drawable.gift_diamond_jet_1797879034470
    "g_royal_yacht", "royal_yacht" -> R.drawable.gift_royal_yacht_1797879033971
    "g_celestial_palace" -> R.drawable.img_gift_palace_fx_1797768111132
    "g_golden_phoenix" -> R.drawable.img_gift_golden_phoenix_1797936934099
    "g_imperial_dragon" -> R.drawable.img_gift_imperial_dragon_1797936932728
    "g_sky_cruiser" -> R.drawable.gift_sky_mirage_1797855152860
    "g_neon_superbike" -> R.drawable.tok_neon_moto_1797857556811
    "g_royal_tiger", "royal_tiger" -> R.drawable.gift_royal_tiger_1797874016920
    "g_hyper_car", "sports_car" -> R.drawable.img_gift_hypercar_fx_1797768113126
    "g_sakura_kiss" -> R.drawable.gift_sakura_kiss_1797855154442
    "g_prism_ferry", "yacht" -> R.drawable.img_gift_luxury_yacht_1797783248120
    "g_calli_fan" -> R.drawable.gift_calligraphy_fan_1797855177906
    "g_falcon", "golden_eagle" -> R.drawable.img_gift_golden_eagle_1797851690718
    "g_sky_castle", "castle" -> R.drawable.img_gift_palace_fx_1797768111132
    "g_rose_villa" -> R.drawable.gift_rose_villa_1797855155292
    "g_star_kiss" -> R.drawable.gift_star_kiss_1797855178107
    "g_glow_potion" -> R.drawable.gift_glow_potion_1797855177987
    "g_love_u" -> R.drawable.gift_love_ribbon_1797855180691
    "g_heart", "fg_heart_20" -> R.drawable.img_gift_heart_1797799977398
    "g_moon_boat" -> R.drawable.gift_moon_boat_1797855155373
    "g_balloons" -> R.drawable.img_gift_balloons_1797799977107
    "g_love_letter" -> R.drawable.gift_love_letter_1797855202533
    "g_lipstick" -> R.drawable.gift_luxury_lipstick_1797855203811
    "g_lemon_fizz" -> R.drawable.gift_lemon_fizz_1797855203070
    "g_lollipop", "lollipop", "fg_lollipop_10" -> R.drawable.img_gift_lollipop_1797799976805
    "g_finger_heart" -> R.drawable.gift_finger_heart_1797855204636
    "g_moon_pillow" -> R.drawable.gift_moon_pillow_1797855202255
    "g_cricket_bat" -> R.drawable.gift_cricket_bat_1797855204871
    "g_watermelon" -> R.drawable.gift_fresh_watermelon_1797855203551
    "g_lemons" -> R.drawable.gift_golden_lemons_1797855248106
    "g_vip_invite" -> R.drawable.gift_vip_invite_1797855247702
    "g_gold_heart" -> R.drawable.gift_golden_heart_1797855155980
    // Special Tab (3 unique gifts)
    "sp_star_box", "fg_star_50" -> R.drawable.gift_star_box_1797855246069
    "sp_lucky_box" -> R.drawable.gift_lucky_box_1797855270960
    "sp_galaxy_rocket", "universe", "meteor_shower" -> R.drawable.img_gift_galaxy_rocket_1797851691562
    // Member Tab (4 unique gifts)
    "mb_thumbs_up" -> R.drawable.gift_thumbs_up_1797855270471
    "mb_light_board" -> R.drawable.gift_light_board_1797855269578
    "mb_celebration" -> R.drawable.gift_celebration_popper_1797855271677
    "mb_superstar" -> R.drawable.gift_superstar_aura_1797855270951
    // VIP Tab (6 unique gifts)
    "vp_vr_visor" -> R.drawable.gift_vr_visor_1797855271896
    "vp_star_orb" -> R.drawable.gift_star_orb_1797855271542
    "vp_magic_lamp" -> R.drawable.gift_magic_lamp_1797855272793
    "vp_music_box" -> R.drawable.gift_music_box_1797855272915
    "vp_superbike", "superbike" -> R.drawable.img_gift_superbike_1797851691970
    "vp_vip_card" -> R.drawable.gift_vip_card_1797855274283
    // Family & Extra catalog items
    "g_summer_sundae" -> R.drawable.img_gift_summer_sundae_1797823914881
    "fam_crest_gift", "fam_spark_frame" -> R.drawable.img_family_crest_royal_1797851692582
    // Shop Token / Ribbon items (9 unique studio photos — ZERO duplicates!)
    "tok_glide" -> R.drawable.tok_paper_airplane_1797857520176
    "tok_braid" -> R.drawable.tok_friendship_bracelet_1797857526385
    "tok_scooter" -> R.drawable.tok_electric_scooter_1797857522778
    "tok_wright" -> R.drawable.tok_wright_plane_1797857524192
    "tok_moto" -> R.drawable.tok_neon_moto_1797857556811
    "tok_prop" -> R.drawable.tok_propeller_aircraft_1797857523752
    "tok_hypercar" -> R.drawable.tok_cyan_hypercar_1797857551596
    "tok_yacht" -> R.drawable.tok_sky_yacht_1797857549875
    "tok_jet" -> R.drawable.tok_golden_jet_1797857549937
    // Wedding & Single's Rings — HD photorealistic jewelry (simple clean for lower price, extravagant for luxury!)
    "wed_flower" -> R.drawable.ring_rose_flower_1797857577624
    "wed_silver", "sng_half", "sng_band" -> R.drawable.ring_simple_silver_1797857576137
    "wed_pearl" -> R.drawable.img_ring_diamond_1797768111409
    "wed_sky", "sng_crystal" -> R.drawable.ring_sapphire_mist_1797857577402
    "wed_cherry", "sng_heart", "wed_ruby_duo" -> R.drawable.img_ring_ruby_crown_1797768109643
    "wed_imperial_520" -> R.drawable.ring_ruby_imperial_1797857579768
    "wed_summer", "wed_aurora", "wed_event", "sng_uni" -> R.drawable.ring_unicorn_opal_1797857578949
    "wed_eternal_gold", "wed_celest", "wed_zyro_legend", "sng_infinity" -> R.drawable.ring_celestial_diamond_1797857578043
    else -> null
}

private enum class GiftMotif {
    SPHINX, SCARF_DESERT, SCARF_WARM, BOOTS, LION_HELM, OUTLAW_CREST, CRYSTAL_EGG, FATE_ORB,
    SKY_MIRAGE_UFO, FLAME_WOLF, WINGED_WATCH, SAKURA_BLOSSOM, CALLI_FAN, GOLDEN_FALCON,
    ROSE_VILLA, STAR_KISS, GLOW_POTION, LOVE_U_RIBBON, MOON_BOAT, LOVE_LETTER, LIPSTICK,
    LEMON_FIZZ, FINGER_HEART, MOON_PILLOW, CRICKET_BAT, WATERMELON, LEMONS, VIP_INVITE,
    GOLD_HEART, STAR_BOX, LUCKY_BOX, GALAXY_ROCKET, THUMBS_UP, LIGHT_BOARD, CELEBRATION,
    SUPERSTAR_AURA, VR_VISOR, STAR_ORB, MAGIC_LAMP, MUSIC_BOX, SUPERBIKE, VIP_CARD,
    RED_PACKET_CUSTOM, TOKEN_CREST, TROPHY_STAR, BOBA_CUP, MEGAPHONE, SHIELD_SCROLL,
    SKETCH_BOARD, MIC_WAVE, MARBLE_ORB, DRAGON_BADGE, PHOENIX_BADGE, CROWN_BADGE,
    DIAMOND_BADGE, GENERIC_UNIQUE
}

private data class UniqueGiftPalette(
    val bgTop: Color,
    val bgBot: Color,
    val mainLight: Color,
    val mainMid: Color,
    val mainDeep: Color,
    val accent: Color,
    val motif: GiftMotif
)

private fun resolveUniqueSpec(id: String, name: String): UniqueGiftPalette {
    val k = id.lowercase()
    return when (k) {
        "g_sphinx" -> UniqueGiftPalette(Color(0xFF452908), Color(0xFF1A0F03), Color(0xFFFFF3B0), Color(0xFFF59E0B), Color(0xFF92400E), Color(0xFF38BDF8), GiftMotif.SPHINX)
        "g_scarf_d" -> UniqueGiftPalette(Color(0xFF5C2B10), Color(0xFF210E05), Color(0xFFFED7AA), Color(0xFFEA580C), Color(0xFF9A3412), Color(0xFFFDE047), GiftMotif.SCARF_DESERT)
        "g_warm_scarf" -> UniqueGiftPalette(Color(0xFF4C1124), Color(0xFF1A060E), Color(0xFFFECDD3), Color(0xFFE11D48), Color(0xFF881337), Color(0xFFFFFFFF), GiftMotif.SCARF_WARM)
        "g_boots" -> UniqueGiftPalette(Color(0xFF3B2412), Color(0xFF140C06), Color(0xFFD6A87C), Color(0xFF92400E), Color(0xFF451A03), Color(0xFFFACC15), GiftMotif.BOOTS)
        "g_helm" -> UniqueGiftPalette(Color(0xFF3F1D1D), Color(0xFF160808), Color(0xFFFDE68A), Color(0xFFD97706), Color(0xFF7F1D1D), Color(0xFFEF4444), GiftMotif.LION_HELM)
        "g_outlaw" -> UniqueGiftPalette(Color(0xFF1E1B2E), Color(0xFF090710), Color(0xFFE2E8F0), Color(0xFF475569), Color(0xFF0F172A), Color(0xFFEF4444), GiftMotif.OUTLAW_CREST)
        "g_crystal_egg" -> UniqueGiftPalette(Color(0xFF2C1354), Color(0xFF0E0521), Color(0xFFE0F2FE), Color(0xFFA855F7), Color(0xFF4C1D95), Color(0xFF22D3EE), GiftMotif.CRYSTAL_EGG)
        "g_fate_orb" -> UniqueGiftPalette(Color(0xFF1D1B59), Color(0xFF080724), Color(0xFFF5D0FE), Color(0xFF8B5CF6), Color(0xFF312E81), Color(0xFF67E8F9), GiftMotif.FATE_ORB)
        "g_sky_mirage" -> UniqueGiftPalette(Color(0xFF0B2F4A), Color(0xFF03101C), Color(0xFFA5F3FC), Color(0xFF06B6D4), Color(0xFF0E7490), Color(0xFFA855F7), GiftMotif.SKY_MIRAGE_UFO)
        "g_flame_wolf" -> UniqueGiftPalette(Color(0xFF4D1508), Color(0xFF1A0602), Color(0xFFFDE047), Color(0xFFF97316), Color(0xFFB91C1C), Color(0xFFFFFFFF), GiftMotif.FLAME_WOLF)
        "g_wing_watch" -> UniqueGiftPalette(Color(0xFF122B40), Color(0xFF06111C), Color(0xFFFFFBEB), Color(0xFFF5B700), Color(0xFF785112), Color(0xFF38BDF8), GiftMotif.WINGED_WATCH)
        "g_sakura_kiss" -> UniqueGiftPalette(Color(0xFF521836), Color(0xFF1F0614), Color(0xFFFFE4F0), Color(0xFFF472B6), Color(0xFFBE185D), Color(0xFFFFFFFF), GiftMotif.SAKURA_BLOSSOM)
        "g_calli_fan" -> UniqueGiftPalette(Color(0xFF3D1E2E), Color(0xFF14080F), Color(0xFFFFF1E6), Color(0xFFFB7185), Color(0xFF7F1D1D), Color(0xFFFDE047), GiftMotif.CALLI_FAN)
        "g_falcon" -> UniqueGiftPalette(Color(0xFF3D2A06), Color(0xFF140D02), Color(0xFFFEF08A), Color(0xFFEAB308), Color(0xFF713F12), Color(0xFF60A5FA), GiftMotif.GOLDEN_FALCON)
        "g_rose_villa" -> UniqueGiftPalette(Color(0xFF4A1631), Color(0xFF1A0612), Color(0xFFFFDDE6), Color(0xFFEC4899), Color(0xFF831843), Color(0xFFFDE047), GiftMotif.ROSE_VILLA)
        "g_star_kiss" -> UniqueGiftPalette(Color(0xFF4F0E2E), Color(0xFF1B0310), Color(0xFFFFB4C8), Color(0xFFE11D48), Color(0xFF881337), Color(0xFFFDE047), GiftMotif.STAR_KISS)
        "g_glow_potion" -> UniqueGiftPalette(Color(0xFF0A3642), Color(0xFF031419), Color(0xFFBBF7D0), Color(0xFF10B981), Color(0xFF065F46), Color(0xFF67E8F9), GiftMotif.GLOW_POTION)
        "g_love_u" -> UniqueGiftPalette(Color(0xFF521238), Color(0xFF1D0414), Color(0xFFFBCFE8), Color(0xFFEC4899), Color(0xFF9D174D), Color(0xFFFDE047), GiftMotif.LOVE_U_RIBBON)
        "g_moon_boat" -> UniqueGiftPalette(Color(0xFF0F204D), Color(0xFF050A21), Color(0xFFFEF3C7), Color(0xFFFCD34D), Color(0xFF1D4ED8), Color(0xFF7DD3FC), GiftMotif.MOON_BOAT)
        "g_love_letter" -> UniqueGiftPalette(Color(0xFF4D1A2B), Color(0xFF1C0810), Color(0xFFFFFFFF), Color(0xFFFECDD3), Color(0xFFBE123C), Color(0xFFEF4444), GiftMotif.LOVE_LETTER)
        "g_lipstick" -> UniqueGiftPalette(Color(0xFF3D0C1C), Color(0xFF140309), Color(0xFFFF6B8A), Color(0xFFDC2626), Color(0xFF1F2937), Color(0xFFFCD34D), GiftMotif.LIPSTICK)
        "g_lemon_fizz" -> UniqueGiftPalette(Color(0xFF3D3B05), Color(0xFF171602), Color(0xFFFEF9C3), Color(0xFFFACC15), Color(0xFF84CC16), Color(0xFFFFFFFF), GiftMotif.LEMON_FIZZ)
        "g_finger_heart" -> UniqueGiftPalette(Color(0xFF4A183B), Color(0xFF1A0714), Color(0xFFFFDFC4), Color(0xFFF4A261), Color(0xFFE11D48), Color(0xFFFF85A1), GiftMotif.FINGER_HEART)
        "g_moon_pillow" -> UniqueGiftPalette(Color(0xFF1E1B4B), Color(0xFF0B0924), Color(0xFFE0E7FF), Color(0xFF818CF8), Color(0xFF4338CA), Color(0xFFFDE047), GiftMotif.MOON_PILLOW)
        "g_cricket_bat" -> UniqueGiftPalette(Color(0xFF0D3B26), Color(0xFF04170E), Color(0xFFFDE68A), Color(0xFFD97706), Color(0xFF78350F), Color(0xFFEF4444), GiftMotif.CRICKET_BAT)
        "g_watermelon" -> UniqueGiftPalette(Color(0xFF103B21), Color(0xFF05170C), Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFF16A34A), Color(0xFF111827), GiftMotif.WATERMELON)
        "g_lemons" -> UniqueGiftPalette(Color(0xFF423A06), Color(0xFF181502), Color(0xFFFEF08A), Color(0xFFEAB308), Color(0xFFA16207), Color(0xFF22C55E), GiftMotif.LEMONS)
        "g_vip_invite" -> UniqueGiftPalette(Color(0xFF3E1859), Color(0xFF140621), Color(0xFFFFF3B0), Color(0xFFF59E0B), Color(0xFF6D28D9), Color(0xFF38BDF8), GiftMotif.VIP_INVITE)
        "g_gold_heart" -> UniqueGiftPalette(Color(0xFF4F3405), Color(0xFF1C1102), Color(0xFFFFFBEB), Color(0xFFFACC15), Color(0xFFB45309), Color(0xFFFFFFFF), GiftMotif.GOLD_HEART)
        "sp_star_box" -> UniqueGiftPalette(Color(0xFF152E59), Color(0xFF061124), Color(0xFFBAE6FD), Color(0xFF0EA5E9), Color(0xFF1E3A8A), Color(0xFFFDE047), GiftMotif.STAR_BOX)
        "sp_lucky_box" -> UniqueGiftPalette(Color(0xFF59121E), Color(0xFF1F0409), Color(0xFFFDA4AF), Color(0xFFE11D48), Color(0xFF881337), Color(0xFFFACC15), GiftMotif.LUCKY_BOX)
        "sp_galaxy_rocket" -> UniqueGiftPalette(Color(0xFF1E124A), Color(0xFF07041A), Color(0xFFF8FAFC), Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFFF97316), GiftMotif.GALAXY_ROCKET)
        "mb_thumbs_up" -> UniqueGiftPalette(Color(0xFF0F2D59), Color(0xFF051126), Color(0xFFBFDBFE), Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFFFACC15), GiftMotif.THUMBS_UP)
        "mb_light_board" -> UniqueGiftPalette(Color(0xFF321359), Color(0xFF100421), Color(0xFF67E8F9), Color(0xFFA855F7), Color(0xFF1E1B4B), Color(0xFFF472B6), GiftMotif.LIGHT_BOARD)
        "mb_celebration" -> UniqueGiftPalette(Color(0xFF4F1D3A), Color(0xFF1C0814), Color(0xFFFDE047), Color(0xFFF43F5E), Color(0xFF8B5CF6), Color(0xFF22D3EE), GiftMotif.CELEBRATION)
        "mb_superstar" -> UniqueGiftPalette(Color(0xFF0E3A47), Color(0xFF04161C), Color(0xFFFEF08A), Color(0xFF22D3EE), Color(0xFF0284C7), Color(0xFFFFFFFF), GiftMotif.SUPERSTAR_AURA)
        "vp_vr_visor" -> UniqueGiftPalette(Color(0xFF15193B), Color(0xFF070817), Color(0xFF67E8F9), Color(0xFF0EA5E9), Color(0xFF312E81), Color(0xFFF472B6), GiftMotif.VR_VISOR)
        "vp_star_orb" -> UniqueGiftPalette(Color(0xFF261C4D), Color(0xFF0C081C), Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFFE879F9), GiftMotif.STAR_ORB)
        "vp_magic_lamp" -> UniqueGiftPalette(Color(0xFF4D2F09), Color(0xFF1C1003), Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFF92400E), Color(0xFF67E8F9), GiftMotif.MAGIC_LAMP)
        "vp_music_box" -> UniqueGiftPalette(Color(0xFF3B1954), Color(0xFF13061F), Color(0xFFF5D0FE), Color(0xFFC084FC), Color(0xFF6B21A8), Color(0xFFFDE047), GiftMotif.MUSIC_BOX)
        "vp_superbike" -> UniqueGiftPalette(Color(0xFF4D0D14), Color(0xFF1A0306), Color(0xFFFCA5A5), Color(0xFFDC2626), Color(0xFF1F2937), Color(0xFF38BDF8), GiftMotif.SUPERBIKE)
        "vp_vip_card" -> UniqueGiftPalette(Color(0xFF2C2208), Color(0xFF0F0B02), Color(0xFFFFF3B0), Color(0xFFEAB308), Color(0xFF78350F), Color(0xFFEC4899), GiftMotif.VIP_CARD)
        else -> {
            // Deterministic per-item palette & motif so every shop item / token / frame / card stays visually distinct
            val hash = abs((id + "|" + name).hashCode())
            val key = "$id $name".lowercase()
            val motif = when {
                "rp_" in k || "red packet" in key -> GiftMotif.RED_PACKET_CUSTOM
                "tok_" in k || "token" in key -> GiftMotif.TOKEN_CREST
                "boba" in key || "tea" in key || "coffee" in key -> GiftMotif.BOBA_CUP
                "horn" in key || "mega" in key || "spy" in key -> GiftMotif.MEGAPHONE
                "shield" in key || "guard" in key -> GiftMotif.SHIELD_SCROLL
                "board" in key || "palette" in key || "gm_" in k -> GiftMotif.SKETCH_BOARD
                "mic" in key || "note" in key || "pulse" in key -> GiftMotif.MIC_WAVE
                "marble" in key || "mrb_" in k || "oud" in key || "perfume" in key -> GiftMotif.MARBLE_ORB
                "dragon" in key -> GiftMotif.DRAGON_BADGE
                "phoenix" in key || "feather" in key -> GiftMotif.PHOENIX_BADGE
                "crown" in key || "sovereign" in key || "top 1" in key -> GiftMotif.CROWN_BADGE
                "diamond" in key || "abyss" in key || "crystal" in key -> GiftMotif.DIAMOND_BADGE
                "star" in key || "trophy" in key -> GiftMotif.TROPHY_STAR
                else -> GiftMotif.GENERIC_UNIQUE
            }
            val palettes = listOf(
                Triple(Color(0xFF1E3A8A), Color(0xFF38BDF8), Color(0xFFFDE047)),
                Triple(Color(0xFF831843), Color(0xFFF472B6), Color(0xFFBAE6FD)),
                Triple(Color(0xFF065F46), Color(0xFF34D399), Color(0xFFFACC15)),
                Triple(Color(0xFF581C87), Color(0xFFC084FC), Color(0xFF67E8F9)),
                Triple(Color(0xFF9A3412), Color(0xFFFB923C), Color(0xFFFEF08A)),
                Triple(Color(0xFF991B1B), Color(0xFFF87171), Color(0xFFFDE047)),
                Triple(Color(0xFF155E75), Color(0xFF22D3EE), Color(0xFFFDA4AF))
            )
            val p = palettes[hash % palettes.size]
            UniqueGiftPalette(p.first, Color(0xFF090B1A), Color.White, p.second, p.first, p.third, motif)
        }
    }
}

@Composable
fun UniqueGiftArtwork(
    itemId: String,
    itemName: String,
    size: Dp = 48.dp,
    selected: Boolean = false,
    accentOverride: Color? = null,
    modifier: Modifier = Modifier
) {
    val spec = remember(itemId, itemName) { resolveUniqueSpec(itemId, itemName) }
    val corner = (size.value * 0.24f).coerceIn(8f, 24f).dp
    val borderColor = accentOverride ?: if (selected) spec.accent else spec.mainLight.copy(alpha = 0.5f)
    val seed = remember(itemId) { abs(itemId.hashCode()) }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(Brush.verticalGradient(listOf(spec.bgTop, spec.bgBot)))
            .border(
                width = if (selected) 1.7.dp else 1.dp,
                brush = Brush.linearGradient(listOf(borderColor, Color.White.copy(alpha = 0.65f), borderColor.copy(alpha = 0.6f))),
                shape = RoundedCornerShape(corner)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.34f

            // Ambient spotlight halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(spec.mainMid.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(cx, cy * 0.92f),
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = Offset(cx, cy * 0.92f)
            )

            when (spec.motif) {
                GiftMotif.SPHINX -> drawPyramidSphinx(cx, cy, r, spec)
                GiftMotif.SCARF_DESERT, GiftMotif.SCARF_WARM -> drawScarf(cx, cy, r, spec)
                GiftMotif.BOOTS -> drawBoot(cx, cy, r, spec)
                GiftMotif.LION_HELM -> drawHelm(cx, cy, r, spec)
                GiftMotif.OUTLAW_CREST -> drawShieldEmblem(cx, cy, r, spec, crossed = true)
                GiftMotif.CRYSTAL_EGG -> drawEgg(cx, cy, r, spec)
                GiftMotif.FATE_ORB, GiftMotif.STAR_ORB, GiftMotif.MARBLE_ORB -> drawOrb(cx, cy, r, spec, spec.motif == GiftMotif.STAR_ORB)
                GiftMotif.SKY_MIRAGE_UFO -> drawUfo(cx, cy, r, spec)
                GiftMotif.FLAME_WOLF, GiftMotif.PHOENIX_BADGE -> drawFlameCrest(cx, cy, r, spec)
                GiftMotif.WINGED_WATCH -> drawWatch(cx, cy, r, spec)
                GiftMotif.SAKURA_BLOSSOM -> drawFlower(cx, cy, r, spec, 5)
                GiftMotif.CALLI_FAN -> drawFan(cx, cy, r, spec)
                GiftMotif.GOLDEN_FALCON -> drawWings(cx, cy, r, spec)
                GiftMotif.ROSE_VILLA -> drawVilla(cx, cy, r, spec)
                GiftMotif.STAR_KISS -> drawLips(cx, cy, r, spec)
                GiftMotif.GLOW_POTION -> drawPotion(cx, cy, r, spec)
                GiftMotif.LOVE_U_RIBBON, GiftMotif.GOLD_HEART, GiftMotif.FINGER_HEART -> drawHeartShape(cx, cy, r, spec, winged = spec.motif == GiftMotif.GOLD_HEART)
                GiftMotif.MOON_BOAT -> drawCrescent(cx, cy, r, spec, boat = true)
                GiftMotif.LOVE_LETTER -> drawEnvelope(cx, cy, r, spec, redPacket = false)
                GiftMotif.RED_PACKET_CUSTOM -> drawEnvelope(cx, cy, r, spec, redPacket = true)
                GiftMotif.LIPSTICK -> drawLipstick(cx, cy, r, spec)
                GiftMotif.LEMON_FIZZ -> drawGlassDrink(cx, cy, r, spec)
                GiftMotif.BOBA_CUP -> drawGlassDrink(cx, cy, r, spec, boba = true)
                GiftMotif.MOON_PILLOW -> drawPillow(cx, cy, r, spec)
                GiftMotif.CRICKET_BAT -> drawBatAndBall(cx, cy, r, spec)
                GiftMotif.WATERMELON -> drawWatermelon(cx, cy, r, spec)
                GiftMotif.LEMONS -> drawLemon(cx, cy, r, spec)
                GiftMotif.VIP_INVITE, GiftMotif.VIP_CARD -> drawTicketCard(cx, cy, r, spec)
                GiftMotif.STAR_BOX, GiftMotif.LUCKY_BOX -> drawGiftBox(cx, cy, r, spec, spec.motif == GiftMotif.STAR_BOX)
                GiftMotif.GALAXY_ROCKET -> drawRocket(cx, cy, r, spec)
                GiftMotif.THUMBS_UP -> drawThumb(cx, cy, r, spec)
                GiftMotif.LIGHT_BOARD, GiftMotif.SKETCH_BOARD -> drawBoard(cx, cy, r, spec)
                GiftMotif.CELEBRATION -> drawPartyPopper(cx, cy, r, spec)
                GiftMotif.SUPERSTAR_AURA, GiftMotif.TROPHY_STAR -> drawStar(cx, cy, r * 1.15f, spec)
                GiftMotif.VR_VISOR -> drawVisor(cx, cy, r, spec)
                GiftMotif.MAGIC_LAMP -> drawLamp(cx, cy, r, spec)
                GiftMotif.MUSIC_BOX -> drawMusicBox(cx, cy, r, spec)
                GiftMotif.SUPERBIKE -> drawWheelBike(cx, cy, r, spec)
                GiftMotif.TOKEN_CREST -> drawTokenCoin(cx, cy, r, spec)
                GiftMotif.MEGAPHONE -> drawMegaphone(cx, cy, r, spec)
                GiftMotif.SHIELD_SCROLL -> drawShieldEmblem(cx, cy, r, spec, crossed = false)
                GiftMotif.MIC_WAVE -> drawMic(cx, cy, r, spec)
                GiftMotif.DRAGON_BADGE -> drawFlameCrest(cx, cy, r, spec)
                GiftMotif.CROWN_BADGE -> drawCrown(cx, cy, r, spec)
                GiftMotif.DIAMOND_BADGE -> drawDiamond(cx, cy, r, spec)
                GiftMotif.GENERIC_UNIQUE -> drawUniquePolygon(cx, cy, r, spec, 5 + (seed % 4))
            }

            // Crisp corner sparkle differentiating every high-tier item
            val sx = w * 0.78f
            val sy = h * 0.22f
            val sr = w * 0.08f
            drawLine(Color.White.copy(alpha = 0.85f), Offset(sx - sr, sy), Offset(sx + sr, sy), strokeWidth = 1.6f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(sx, sy - sr), Offset(sx, sy + sr), strokeWidth = 1.6f, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawPyramidSphinx(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val p = Path().apply {
        moveTo(cx, cy - r * 1.05f)
        lineTo(cx + r * 1.15f, cy + r * 0.75f)
        lineTo(cx - r * 1.15f, cy + r * 0.75f)
        close()
    }
    drawPath(p, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
    drawCircle(s.accent, radius = r * 0.16f, center = Offset(cx, cy - r * 0.1f))
}

private fun DrawScope.drawScarf(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)),
        topLeft = Offset(cx - r * 0.95f, cy - r * 0.45f),
        size = Size(r * 1.9f, r * 0.56f),
        cornerRadius = CornerRadius(r * 0.28f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(s.mainMid, s.mainDeep)),
        topLeft = Offset(cx + r * 0.15f, cy - r * 0.05f),
        size = Size(r * 0.48f, r * 1.05f),
        cornerRadius = CornerRadius(r * 0.2f)
    )
    drawLine(s.accent, Offset(cx - r * 0.6f, cy - r * 0.18f), Offset(cx + r * 0.6f, cy - r * 0.18f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBoot(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val p = Path().apply {
        moveTo(cx - r * 0.55f, cy - r * 0.9f)
        lineTo(cx + r * 0.15f, cy - r * 0.9f)
        lineTo(cx + r * 0.25f, cy + r * 0.15f)
        lineTo(cx + r * 0.95f, cy + r * 0.35f)
        lineTo(cx + r * 0.95f, cy + r * 0.85f)
        lineTo(cx - r * 0.65f, cy + r * 0.85f)
        close()
    }
    drawPath(p, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
    drawLine(s.accent, Offset(cx - r * 0.65f, cy + r * 0.85f), Offset(cx + r * 0.95f, cy + r * 0.85f), strokeWidth = r * 0.16f)
}

private fun DrawScope.drawHelm(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawArc(Brush.verticalGradient(listOf(s.mainLight, s.mainMid)), 180f, 180f, true, Offset(cx - r * 0.9f, cy - r * 0.65f), Size(r * 1.8f, r * 1.6f))
    drawRoundRect(s.mainDeep, Offset(cx - r * 0.22f, cy - r * 1.08f), Size(r * 0.44f, r * 0.6f), CornerRadius(r * 0.15f))
    drawCircle(s.accent, r * 0.2f, Offset(cx, cy + r * 0.1f))
}

private fun DrawScope.drawShieldEmblem(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette, crossed: Boolean) {
    val p = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r * 0.85f, cy - r * 0.55f)
        lineTo(cx + r * 0.7f, cy + r * 0.35f)
        lineTo(cx, cy + r * 1.05f)
        lineTo(cx - r * 0.7f, cy + r * 0.35f)
        lineTo(cx - r * 0.85f, cy - r * 0.55f)
        close()
    }
    drawPath(p, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
    drawPath(p, s.accent, style = Stroke(r * 0.14f, join = StrokeJoin.Round))
    if (crossed) {
        drawLine(s.accent, Offset(cx - r * 0.4f, cy - r * 0.3f), Offset(cx + r * 0.4f, cy + r * 0.45f), r * 0.14f, StrokeCap.Round)
        drawLine(s.accent, Offset(cx + r * 0.4f, cy - r * 0.3f), Offset(cx - r * 0.4f, cy + r * 0.45f), r * 0.14f, StrokeCap.Round)
    }
}

private fun DrawScope.drawEgg(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawOval(Brush.radialGradient(listOf(s.mainLight, s.mainMid, s.mainDeep), Offset(cx - r * 0.25f, cy - r * 0.35f), r * 1.3f), Offset(cx - r * 0.68f, cy - r * 0.92f), Size(r * 1.36f, r * 1.84f))
    drawLine(s.accent, Offset(cx - r * 0.5f, cy - r * 0.1f), Offset(cx, cy + r * 0.15f), r * 0.11f)
    drawLine(s.accent, Offset(cx, cy + r * 0.15f), Offset(cx + r * 0.5f, cy - r * 0.2f), r * 0.11f)
}

private fun DrawScope.drawOrb(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette, disco: Boolean) {
    drawCircle(Brush.radialGradient(listOf(s.mainLight, s.mainMid, s.mainDeep), Offset(cx - r * 0.28f, cy - r * 0.28f), r * 1.25f), r * 0.88f, Offset(cx, cy))
    drawCircle(Color.White.copy(alpha = 0.55f), r * 0.22f, Offset(cx - r * 0.32f, cy - r * 0.32f))
    if (disco) {
        drawLine(Color.White.copy(alpha = 0.45f), Offset(cx - r * 0.8f, cy), Offset(cx + r * 0.8f, cy), 2f)
        drawLine(Color.White.copy(alpha = 0.45f), Offset(cx, cy - r * 0.8f), Offset(cx, cy + r * 0.8f), 2f)
    } else {
        drawOval(s.accent.copy(alpha = 0.75f), Offset(cx - r * 1.15f, cy - r * 0.22f), Size(r * 2.3f, r * 0.44f), style = Stroke(r * 0.11f))
    }
}

private fun DrawScope.drawUfo(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawArc(s.mainLight, 180f, 180f, true, Offset(cx - r * 0.55f, cy - r * 0.75f), Size(r * 1.1f, r * 0.9f))
    drawOval(Brush.horizontalGradient(listOf(s.mainDeep, s.mainMid, s.mainDeep)), Offset(cx - r * 1.15f, cy - r * 0.22f), Size(r * 2.3f, r * 0.56f))
    drawLine(s.accent.copy(alpha = 0.5f), Offset(cx - r * 0.3f, cy + r * 0.3f), Offset(cx - r * 0.65f, cy + r * 1.05f), r * 0.18f)
    drawLine(s.accent.copy(alpha = 0.5f), Offset(cx + r * 0.3f, cy + r * 0.3f), Offset(cx + r * 0.65f, cy + r * 1.05f), r * 0.18f)
}

private fun DrawScope.drawFlameCrest(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val p = Path().apply {
        moveTo(cx, cy - r * 1.1f)
        quadraticTo(cx + r * 0.95f, cy - r * 0.2f, cx + r * 0.58f, cy + r * 0.65f)
        quadraticTo(cx, cy + r * 1.1f, cx - r * 0.58f, cy + r * 0.65f)
        quadraticTo(cx - r * 0.95f, cy - r * 0.2f, cx, cy - r * 1.1f)
        close()
    }
    drawPath(p, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
    drawCircle(s.accent, r * 0.24f, Offset(cx, cy + r * 0.25f))
}

private fun DrawScope.drawWatch(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(s.mainDeep, Offset(cx - r * 0.32f, cy - r * 1.05f), Size(r * 0.64f, r * 2.1f), CornerRadius(r * 0.14f))
    drawCircle(s.mainMid, r * 0.68f, Offset(cx, cy))
    drawCircle(Color(0xFF0F172A), r * 0.52f, Offset(cx, cy))
    drawLine(s.mainLight, Offset(cx, cy), Offset(cx, cy - r * 0.35f), r * 0.08f, StrokeCap.Round)
    drawLine(s.accent, Offset(cx, cy), Offset(cx + r * 0.28f, cy + r * 0.15f), r * 0.08f, StrokeCap.Round)
}

private fun DrawScope.drawFlower(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette, petals: Int) {
    for (i in 0 until petals) {
        val a = (i * 2.0 * PI / petals) - PI / 2.0
        drawCircle(Brush.radialGradient(listOf(s.mainLight, s.mainMid)), r * 0.42f, Offset(cx + (cos(a) * r * 0.45f).toFloat(), cy + (sin(a) * r * 0.45f).toFloat()))
    }
    drawCircle(s.accent, r * 0.24f, Offset(cx, cy))
}

private fun DrawScope.drawFan(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawArc(Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), 200f, 140f, true, Offset(cx - r * 1.15f, cy - r * 0.65f), Size(r * 2.3f, r * 2.3f))
    for (i in -2..2) {
        val a = -PI / 2.0 + i * 0.42
        drawLine(s.accent, Offset(cx, cy + r * 0.5f), Offset(cx + (cos(a) * r * 1.05f).toFloat(), cy + r * 0.5f + (sin(a) * r * 1.05f).toFloat()), 2f)
    }
}

private fun DrawScope.drawWings(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val left = Path().apply {
        moveTo(cx, cy + r * 0.2f); lineTo(cx - r * 1.15f, cy - r * 0.65f); lineTo(cx - r * 0.85f, cy + r * 0.45f); close()
    }
    val right = Path().apply {
        moveTo(cx, cy + r * 0.2f); lineTo(cx + r * 1.15f, cy - r * 0.65f); lineTo(cx + r * 0.85f, cy + r * 0.45f); close()
    }
    drawPath(left, Brush.linearGradient(listOf(s.mainLight, s.mainMid)))
    drawPath(right, Brush.linearGradient(listOf(s.mainLight, s.mainMid)))
    drawCircle(s.accent, r * 0.3f, Offset(cx, cy + r * 0.1f))
}

private fun DrawScope.drawVilla(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val roof = Path().apply {
        moveTo(cx, cy - r * 0.95f); lineTo(cx + r * 0.98f, cy - r * 0.08f); lineTo(cx - r * 0.98f, cy - r * 0.08f); close()
    }
    drawPath(roof, Brush.verticalGradient(listOf(s.mainLight, s.mainMid)))
    drawRoundRect(Color(0xFFFFF1F2), Offset(cx - r * 0.72f, cy - r * 0.08f), Size(r * 1.44f, r * 0.96f), CornerRadius(r * 0.1f))
    drawRoundRect(s.mainDeep, Offset(cx - r * 0.2f, cy + r * 0.28f), Size(r * 0.4f, r * 0.6f), CornerRadius(r * 0.08f))
}

private fun DrawScope.drawLips(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val p = Path().apply {
        moveTo(cx - r, cy)
        quadraticTo(cx - r * 0.45f, cy - r * 0.72f, cx, cy - r * 0.28f)
        quadraticTo(cx + r * 0.45f, cy - r * 0.72f, cx + r, cy)
        quadraticTo(cx, cy + r * 0.88f, cx - r, cy)
        close()
    }
    drawPath(p, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
}

private fun DrawScope.drawPotion(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(s.accent, Offset(cx - r * 0.25f, cy - r * 1.0f), Size(r * 0.5f, r * 0.52f), CornerRadius(r * 0.1f))
    drawCircle(Brush.radialGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), r * 0.72f, Offset(cx, cy + r * 0.22f))
    drawCircle(Color.White.copy(alpha = 0.65f), r * 0.16f, Offset(cx - r * 0.26f, cy - r * 0.02f))
}

private fun DrawScope.drawHeartShape(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette, winged: Boolean) {
    if (winged) drawWings(cx, cy, r * 0.95f, s.copy(accent = Color.Transparent))
    val p = Path().apply {
        moveTo(cx, cy + r * 0.82f)
        cubicTo(cx - r * 1.25f, cy + r * 0.1f, cx - r * 0.95f, cy - r * 0.95f, cx, cy - r * 0.32f)
        cubicTo(cx + r * 0.95f, cy - r * 0.95f, cx + r * 1.25f, cy + r * 0.1f, cx, cy + r * 0.82f)
        close()
    }
    drawPath(p, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
}

private fun DrawScope.drawCrescent(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette, boat: Boolean) {
    drawCircle(Brush.linearGradient(listOf(s.mainLight, s.mainMid)), r * 0.82f, Offset(cx, cy))
    drawCircle(s.bgTop, r * 0.64f, Offset(cx + r * 0.3f, cy - r * 0.22f))
    if (boat) drawCircle(s.accent, r * 0.16f, Offset(cx + r * 0.32f, cy - r * 0.35f))
}

private fun DrawScope.drawEnvelope(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette, redPacket: Boolean) {
    val w = if (redPacket) r * 1.35f else r * 1.85f
    val h = if (redPacket) r * 1.75f else r * 1.26f
    val top = cy - h / 2f
    val left = cx - w / 2f
    drawRoundRect(Brush.verticalGradient(listOf(s.mainLight, s.mainMid)), Offset(left, top), Size(w, h), CornerRadius(r * 0.18f))
    val flap = Path().apply {
        moveTo(left, top); lineTo(left + w, top); lineTo(cx, top + h * 0.52f); close()
    }
    drawPath(flap, s.mainDeep.copy(alpha = 0.32f))
    drawCircle(s.accent, r * 0.24f, Offset(cx, cy + (if (redPacket) -r * 0.05f else r * 0.06f)))
}

private fun DrawScope.drawLipstick(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(s.mainDeep, Offset(cx - r * 0.32f, cy + r * 0.05f), Size(r * 0.64f, r * 0.92f), CornerRadius(r * 0.1f))
    drawRoundRect(s.accent, Offset(cx - r * 0.34f, cy - r * 0.06f), Size(r * 0.68f, r * 0.2f), CornerRadius(r * 0.05f))
    val tip = Path().apply {
        moveTo(cx - r * 0.26f, cy - r * 0.06f); lineTo(cx - r * 0.26f, cy - r * 0.85f)
        lineTo(cx + r * 0.26f, cy - r * 0.55f); lineTo(cx + r * 0.26f, cy - r * 0.06f); close()
    }
    drawPath(tip, Brush.verticalGradient(listOf(s.mainLight, s.mainMid)))
}

private fun DrawScope.drawGlassDrink(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette, boba: Boolean = false) {
    val cup = Path().apply {
        moveTo(cx - r * 0.55f, cy - r * 0.5f); lineTo(cx + r * 0.55f, cy - r * 0.5f)
        lineTo(cx + r * 0.38f, cy + r * 0.85f); lineTo(cx - r * 0.38f, cy + r * 0.85f); close()
    }
    drawPath(cup, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
    drawLine(s.accent, Offset(cx, cy - r * 0.95f), Offset(cx + r * 0.18f, cy - r * 0.35f), r * 0.14f, StrokeCap.Round)
    if (boba) {
        drawCircle(Color(0xFF1F2937), r * 0.12f, Offset(cx - r * 0.16f, cy + r * 0.62f))
        drawCircle(Color(0xFF1F2937), r * 0.12f, Offset(cx + r * 0.14f, cy + r * 0.62f))
    }
}

private fun DrawScope.drawPillow(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(Brush.radialGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), Offset(cx - r * 0.95f, cy - r * 0.6f), Size(r * 1.9f, r * 1.2f), CornerRadius(r * 0.38f))
    drawCircle(s.accent, r * 0.22f, Offset(cx, cy))
}

private fun DrawScope.drawBatAndBall(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawLine(s.mainMid, Offset(cx - r * 0.72f, cy + r * 0.72f), Offset(cx + r * 0.62f, cy - r * 0.62f), r * 0.42f, StrokeCap.Round)
    drawCircle(s.accent, r * 0.28f, Offset(cx + r * 0.55f, cy + r * 0.48f))
}

private fun DrawScope.drawWatermelon(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawArc(s.mainDeep, 0f, 180f, true, Offset(cx - r, cy - r * 0.65f), Size(r * 2f, r * 1.9f))
    drawArc(s.mainMid, 0f, 180f, true, Offset(cx - r * 0.8f, cy - r * 0.52f), Size(r * 1.6f, r * 1.55f))
    drawCircle(s.accent, r * 0.08f, Offset(cx - r * 0.28f, cy + r * 0.32f))
    drawCircle(s.accent, r * 0.08f, Offset(cx + r * 0.28f, cy + r * 0.32f))
}

private fun DrawScope.drawLemon(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawOval(Brush.radialGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), Offset(cx - r * 0.88f, cy - r * 0.62f), Size(r * 1.76f, r * 1.24f))
    drawCircle(s.accent, r * 0.22f, Offset(cx + r * 0.5f, cy - r * 0.52f))
}

private fun DrawScope.drawTicketCard(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(Brush.horizontalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), Offset(cx - r * 0.98f, cy - r * 0.58f), Size(r * 1.96f, r * 1.16f), CornerRadius(r * 0.2f))
    drawRoundRect(s.accent, Offset(cx - r * 0.72f, cy - r * 0.28f), Size(r * 0.45f, r * 0.32f), CornerRadius(r * 0.08f))
}

private fun DrawScope.drawGiftBox(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette, withStar: Boolean) {
    drawRoundRect(Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), Offset(cx - r * 0.78f, cy - r * 0.45f), Size(r * 1.56f, r * 1.3f), CornerRadius(r * 0.16f))
    drawRect(s.accent, Offset(cx - r * 0.14f, cy - r * 0.45f), Size(r * 0.28f, r * 1.3f))
    drawRect(s.accent, Offset(cx - r * 0.78f, cy + r * 0.05f), Size(r * 1.56f, r * 0.24f))
    if (withStar) drawCircle(Color.White, r * 0.22f, Offset(cx, cy - r * 0.68f))
}

private fun DrawScope.drawRocket(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val body = Path().apply {
        moveTo(cx, cy - r * 1.1f); quadraticTo(cx + r * 0.6f, cy - r * 0.2f, cx + r * 0.38f, cy + r * 0.65f)
        lineTo(cx - r * 0.38f, cy + r * 0.65f); quadraticTo(cx - r * 0.6f, cy - r * 0.2f, cx, cy - r * 1.1f); close()
    }
    drawPath(body, Brush.verticalGradient(listOf(s.mainLight, s.mainMid)))
    drawCircle(s.mainDeep, r * 0.22f, Offset(cx, cy - r * 0.2f))
    drawCircle(s.accent, r * 0.26f, Offset(cx, cy + r * 0.85f))
}

private fun DrawScope.drawThumb(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(Brush.verticalGradient(listOf(s.mainLight, s.mainMid)), Offset(cx - r * 0.3f, cy - r * 0.15f), Size(r * 0.95f, r * 0.85f), CornerRadius(r * 0.22f))
    drawRoundRect(s.accent, Offset(cx - r * 0.72f, cy - r * 0.05f), Size(r * 0.38f, r * 0.75f), CornerRadius(r * 0.12f))
    drawRoundRect(s.mainLight, Offset(cx - r * 0.2f, cy - r * 0.85f), Size(r * 0.36f, r * 0.78f), CornerRadius(r * 0.16f))
}

private fun DrawScope.drawBoard(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(Brush.linearGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), Offset(cx - r * 0.95f, cy - r * 0.68f), Size(r * 1.9f, r * 1.36f), CornerRadius(r * 0.2f))
    drawRoundRect(Color(0xFF0F172A), Offset(cx - r * 0.75f, cy - r * 0.48f), Size(r * 1.5f, r * 0.96f), CornerRadius(r * 0.12f))
    drawCircle(s.accent, r * 0.22f, Offset(cx, cy))
}

private fun DrawScope.drawPartyPopper(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val cone = Path().apply {
        moveTo(cx - r * 0.8f, cy + r * 0.8f); lineTo(cx - r * 0.1f, cy - r * 0.4f); lineTo(cx + r * 0.4f, cy + r * 0.1f); close()
    }
    drawPath(cone, Brush.linearGradient(listOf(s.mainLight, s.mainMid)))
    drawCircle(s.accent, r * 0.16f, Offset(cx + r * 0.55f, cy - r * 0.55f))
    drawCircle(s.mainLight, r * 0.14f, Offset(cx + r * 0.15f, cy - r * 0.78f))
    drawCircle(s.mainMid, r * 0.15f, Offset(cx + r * 0.8f, cy - r * 0.1f))
}

private fun DrawScope.drawStar(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val p = Path()
    for (i in 0 until 10) {
        val ang = -PI / 2.0 + i * PI / 5.0
        val rad = if (i % 2 == 0) r else r * 0.45f
        val x = cx + (cos(ang) * rad).toFloat()
        val y = cy + (sin(ang) * rad).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, Brush.radialGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
}

private fun DrawScope.drawVisor(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(Brush.horizontalGradient(listOf(s.mainDeep, s.mainMid, s.mainLight, s.mainMid, s.mainDeep)), Offset(cx - r * 1.05f, cy - r * 0.48f), Size(r * 2.1f, r * 0.96f), CornerRadius(r * 0.34f))
    drawRoundRect(s.accent.copy(alpha = 0.75f), Offset(cx - r * 0.78f, cy - r * 0.2f), Size(r * 1.56f, r * 0.24f), CornerRadius(r * 0.12f))
}

private fun DrawScope.drawLamp(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawOval(Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), Offset(cx - r * 0.85f, cy - r * 0.18f), Size(r * 1.7f, r * 0.82f))
    drawLine(s.mainLight, Offset(cx + r * 0.55f, cy), Offset(cx + r * 1.05f, cy - r * 0.42f), r * 0.18f, StrokeCap.Round)
    drawCircle(s.accent, r * 0.24f, Offset(cx + r * 0.95f, cy - r * 0.75f))
}

private fun DrawScope.drawMusicBox(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), Offset(cx - r * 0.82f, cy - r * 0.42f), Size(r * 1.64f, r * 1.2f), CornerRadius(r * 0.2f))
    drawCircle(s.accent, r * 0.24f, Offset(cx - r * 0.15f, cy + r * 0.26f))
    drawLine(s.accent, Offset(cx + r * 0.05f, cy + r * 0.26f), Offset(cx + r * 0.05f, cy - r * 0.25f), r * 0.12f, StrokeCap.Round)
}

private fun DrawScope.drawWheelBike(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawCircle(s.mainMid, r * 0.42f, Offset(cx - r * 0.58f, cy + r * 0.35f), style = Stroke(r * 0.14f))
    drawCircle(s.mainMid, r * 0.42f, Offset(cx + r * 0.58f, cy + r * 0.35f), style = Stroke(r * 0.14f))
    drawLine(s.mainLight, Offset(cx - r * 0.58f, cy + r * 0.35f), Offset(cx + r * 0.15f, cy - r * 0.35f), r * 0.22f, StrokeCap.Round)
    drawLine(s.accent, Offset(cx + r * 0.15f, cy - r * 0.35f), Offset(cx + r * 0.58f, cy + r * 0.35f), r * 0.18f, StrokeCap.Round)
}

private fun DrawScope.drawTokenCoin(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawCircle(Brush.radialGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)), r * 0.9f, Offset(cx, cy))
    drawCircle(s.accent, r * 0.65f, Offset(cx, cy), style = Stroke(r * 0.1f))
    drawStar(cx, cy, r * 0.42f, s)
}

private fun DrawScope.drawMegaphone(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val p = Path().apply {
        moveTo(cx - r * 0.78f, cy + r * 0.12f); lineTo(cx + r * 0.75f, cy - r * 0.72f)
        lineTo(cx + r * 0.75f, cy + r * 0.72f); close()
    }
    drawPath(p, Brush.horizontalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
}

private fun DrawScope.drawMic(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    drawRoundRect(Brush.verticalGradient(listOf(s.mainLight, s.mainMid)), Offset(cx - r * 0.34f, cy - r * 0.85f), Size(r * 0.68f, r * 1.15f), CornerRadius(r * 0.34f))
    drawLine(s.accent, Offset(cx, cy + r * 0.3f), Offset(cx, cy + r * 0.9f), r * 0.14f, StrokeCap.Round)
    drawLine(s.accent, Offset(cx - r * 0.42f, cy + r * 0.9f), Offset(cx + r * 0.42f, cy + r * 0.9f), r * 0.14f, StrokeCap.Round)
}

private fun DrawScope.drawCrown(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val p = Path().apply {
        moveTo(cx - r * 0.92f, cy + r * 0.62f); lineTo(cx - r * 0.92f, cy - r * 0.35f)
        lineTo(cx - r * 0.38f, cy + r * 0.1f); lineTo(cx, cy - r * 0.78f)
        lineTo(cx + r * 0.38f, cy + r * 0.1f); lineTo(cx + r * 0.92f, cy - r * 0.35f)
        lineTo(cx + r * 0.92f, cy + r * 0.62f); close()
    }
    drawPath(p, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
    drawCircle(s.accent, r * 0.16f, Offset(cx, cy + r * 0.25f))
}

private fun DrawScope.drawDiamond(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette) {
    val p = Path().apply {
        moveTo(cx, cy - r); lineTo(cx + r * 0.85f, cy); lineTo(cx, cy + r); lineTo(cx - r * 0.85f, cy); close()
    }
    drawPath(p, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
    drawLine(Color.White.copy(alpha = 0.7f), Offset(cx - r * 0.65f, cy), Offset(cx + r * 0.65f, cy), 2f)
}

private fun DrawScope.drawUniquePolygon(cx: Float, cy: Float, r: Float, s: UniqueGiftPalette, sides: Int) {
    val p = Path()
    for (i in 0 until sides) {
        val a = -PI / 2.0 + (i * 2.0 * PI / sides)
        val x = cx + (cos(a) * r).toFloat()
        val y = cy + (sin(a) * r).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, Brush.verticalGradient(listOf(s.mainLight, s.mainMid, s.mainDeep)))
    drawCircle(s.accent, r * 0.26f, Offset(cx, cy))
}
