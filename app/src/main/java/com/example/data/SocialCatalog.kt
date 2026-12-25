package com.example.data

object SocialCatalog {

    val languages = listOf("English", "اردو (Urdu)", "हिन्दी (Hindi)")

    val chatWallpapers = listOf(
        Triple("royal_night", "Royal Night", 0xFF120C29L),
        Triple("velvet_plum", "Velvet Plum", 0xFF28123CL),
        Triple("sapphire_mist", "Sapphire Mist", 0xFF0E2440L),
        Triple("emerald_lounge", "Emerald Lounge", 0xFF0B2B28L),
        Triple("rose_dusk", "Rose Dusk", 0xFF3A1529L),
        Triple("obsidian_gold", "Obsidian Gold", 0xFF1E1A12L)
    )

    val reportReasons = listOf("Abuse", "Sexual content", "Scam", "Underage", "Spam", "Other")

    val shopTabs = listOf("Relationship", "Decorations", "Voice Room", "Items", "Games", "Family")

    private val timedDecorationDurations = listOf("7 Days", "15 Days", "30 Days")
    private val drawingBoardDurations = listOf("7 Days", "1 Month", "3 Months")
    private val foreverOnly = listOf("Forever")

    fun isRingItem(item: ShopCatalogEntry): Boolean =
        item.section.equals("Wedding Ring", ignoreCase = true) ||
            item.section.equals("Single's Ring", ignoreCase = true) ||
            item.id.startsWith("wed_") ||
            item.id.startsWith("sng_")

    fun isTokenRibbonItem(item: ShopCatalogEntry): Boolean =
        item.section.equals("Token", ignoreCase = true) ||
            item.id.startsWith("tok_")

    fun isDrawingBoardItem(item: ShopCatalogEntry): Boolean =
        item.section.equals("Drawing Boards", ignoreCase = true)

    fun isFrameItem(item: ShopCatalogEntry): Boolean =
        item.section.equals("Frames", ignoreCase = true) ||
            item.section.equals("Family Frame", ignoreCase = true)

    fun isSeatEffectItem(item: ShopCatalogEntry): Boolean =
        item.section.equals("Seat Effects", ignoreCase = true) ||
            item.id.startsWith("seat_")

    fun durationMultiplier(duration: String): Double = when (duration) {
        "3 Days" -> 0.55
        "7 Days" -> 1.0
        "15 Days" -> 1.9
        "30 Days" -> 3.4
        "1 Month" -> 3.5
        "3 Months" -> 9.0
        "1x Card", "1x Use", "Forever", "Permanent" -> 1.0
        "3x Pack" -> 2.8
        "5x Pack" -> 4.5
        else -> 1.0
    }

    fun priceForDuration(item: ShopCatalogEntry, duration: String): Long {
        if (item.currency != "GOLD" && item.currency != "TOKEN") return item.price
        if (isRingItem(item) || isTokenRibbonItem(item)) return item.price
        if (item.durations.firstOrNull() == "7 Days" && duration == "7 Days") return item.price
        return kotlin.math.round(item.price * durationMultiplier(duration)).toLong().coerceAtLeast(1L)
    }

    fun durationMillis(duration: String): Long {
        val dayMs = 24L * 60L * 60L * 1000L
        return when (duration) {
            "3 Days" -> 3L * dayMs
            "7 Days" -> 7L * dayMs
            "15 Days" -> 15L * dayMs
            "30 Days", "1 Month" -> 30L * dayMs
            "3 Months" -> 90L * dayMs
            else -> -1L // Forever / Permanent
        }
    }

    /** Exact scaled Charm & Protection points credited strictly to the proposed partner (NOT buyer). */
    fun ringCharmFor(price: Long): Long = when (price) {
        5_200L -> 1_314L
        11_111L -> 2_222L
        41_900L -> 8_380L
        52_013L -> 10_402L
        99_999L -> 19_999L
        131_466L -> 26_293L
        else -> (price / 5L).coerceAtLeast(1L)
    }

    /** Scaled Red Packet bonus granted to buyer's backpack on Ring purchase (ZERO Gold coin refund). */
    fun ringRedPacketFor(price: Long): Pair<String, String> = when {
        price <= 10_000L -> "rp_600" to "600-gold red packet"
        price <= 25_000L -> "rp_1200" to "1,200-gold red packet"
        price <= 55_000L -> "rp_5000" to "5,000-gold red packet"
        price <= 120_000L -> "rp_21000" to "21,000-gold red packet"
        else -> "rp_50000" to "50,000-gold red packet"
    }

    /** Exact scaled Charm, Guardian & Intimacy points credited strictly to the recipient (NOT buyer). */
    fun tokenCharmFor(price: Long): Long = when (price) {
        1_500L -> 300L
        2_000L -> 400L
        3_000L -> 600L
        5_000L -> 1_000L
        15_000L -> 3_000L
        50_000L -> 10_000L
        else -> (price / 5L).coerceAtLeast(1L)
    }

    val shopItems = listOf(
        // Relationship - Wedding Rings (Forever ONLY — Partner Charm + Protection + Scaled Red Packet, NO Gold coins!)
        ShopCatalogEntry("wed_aurora", "Relationship", "Wedding Ring", "Starry Encounter", "💍", "Exchanged inside CP & Wedding lounges. Forever pair ring.", "EARNED", 0L, "From Activity", "EVENT", foreverOnly),
        ShopCatalogEntry("wed_celest", "Relationship", "Wedding Ring", "Galactic Love Ring", "💎", "Top-tier mutual couple ring with nebula halo. Forever.", "EARNED", 0L, "From Activity", "LUXURY", foreverOnly),
        ShopCatalogEntry("wed_event", "Relationship", "Wedding Ring", "Starry Beloved", "🌙", "Unlocked during seasonal CP events. Forever keepsake.", "EARNED", 0L, "From Activity", "EVENT", foreverOnly),
        ShopCatalogEntry("wed_flower", "Relationship", "Wedding Ring", "Flower Ring", "🌸", "Rose-gold floral vine couple ring. Grants Charm & Protection to your partner + 600G Red Packet.", "GOLD", 5200L, "5,200 G", "HOT", foreverOnly),
        ShopCatalogEntry("wed_silver", "Relationship", "Wedding Ring", "Silver Promise Band", "💍", "Brushed platinum solitaire couple band. Forever ownership.", "GOLD", 12800L, "12,800 G", "NEW", foreverOnly),
        ShopCatalogEntry("wed_pearl", "Relationship", "Wedding Ring", "Moon Pearl Ring", "🤍", "Champagne-gold band cradling a luminous South Sea pearl. Forever.", "GOLD", 22000L, "22,000 G", "", foreverOnly),
        ShopCatalogEntry("wed_sky", "Relationship", "Wedding Ring", "Sapphire Mist Ring", "💎", "White-gold setting with a cushion-cut sky sapphire. Forever.", "GOLD", 32000L, "32,000 G", "NEW", foreverOnly),
        ShopCatalogEntry("wed_cherry", "Relationship", "Wedding Ring", "Cherry Ring", "🌺", "Two-tone rose-platinum ring with cherry garnet heart. Forever.", "GOLD", 52013L, "52,013 G", "RARE", foreverOnly),
        ShopCatalogEntry("wed_summer", "Relationship", "Wedding Ring", "Summer Night Ring", "🌌", "Obsidian-titanium band with starlight tanzanite. Grants partner Charm & Protection + 21,000G Red Packet.", "GOLD", 99999L, "99,999 G", "LUXURY", foreverOnly),
        ShopCatalogEntry("wed_ruby_duo", "Relationship", "Wedding Ring", "Royal Ruby Duo", "❤️", "Matched emerald-cut pigeon-blood ruby crown set. Forever.", "GOLD", 131420L, "131,420 G", "EPIC", foreverOnly),
        ShopCatalogEntry("wed_eternal_gold", "Relationship", "Wedding Ring", "Eternal Sovereign", "👑", "Hand-engraved imperial gold crest with canary diamond. Forever.", "GOLD", 420000L, "420,000 G", "MYTHIC", foreverOnly),
        ShopCatalogEntry("wed_imperial_520", "Relationship", "Wedding Ring", "Imperial Love 520", "💎", "Twin-prong crimson ruby & pavé diamond throne ring. Forever.", "GOLD", 520131L, "520,131 G", "MYTHIC", foreverOnly),
        ShopCatalogEntry("wed_zyro_legend", "Relationship", "Wedding Ring", "ZYRO Celestial Crown", "💎", "Ultimate prism-cut diamond sovereign couple ring. Forever.", "GOLD", 1000000L, "1,000,000 G", "LEGEND", foreverOnly),
        // Relationship - Single's Rings (Forever ONLY — Partner Charm + Protection + Scaled Red Packet, NO Gold coins!)
        ShopCatalogEntry("sng_half", "Relationship", "Single's Ring", "Half Ring", "🤍", "Minimalist open-arc white-gold cuff ring. Grants Charm & Protection to your partner.", "GOLD", 11111L, "11,111 G", "NEW", foreverOnly),
        ShopCatalogEntry("sng_heart", "Relationship", "Single's Ring", "Heart Ring", "💖", "Hand-faceted heart-cut ruby suspended in rose gold. Forever.", "GOLD", 41900L, "41,900 G", "HOT", foreverOnly),
        ShopCatalogEntry("sng_band", "Relationship", "Single's Ring", "Minimal Steel Band", "🤍", "Sleek brushed gunmetal titanium ring with beveled edge. Forever.", "GOLD", 52000L, "52,000 G", "", foreverOnly),
        ShopCatalogEntry("sng_crystal", "Relationship", "Single's Ring", "Ice Crystal Ring", "💠", "Frost-silver prong ring with glacier aquamarine cut. Forever.", "GOLD", 66000L, "66,000 G", "", foreverOnly),
        ShopCatalogEntry("sng_uni", "Relationship", "Single's Ring", "Unicorn Ring", "🦄", "Iridescent lavender-gold twisted ring with rainbow opal. Forever.", "GOLD", 131466L, "131,466 G", "LUXURY", foreverOnly),
        ShopCatalogEntry("sng_infinity", "Relationship", "Single's Ring", "Infinity Diamond", "💎", "Interlocking figure-eight platinum halo diamond ring. Forever.", "GOLD", 520000L, "520,000 G", "MYTHIC", foreverOnly),
        // Relationship - Tokens / Ribbons (Forever ONLY — Recipient gets Charm, Guardian & Intimacy; NO Gold, NO Red Packet!)
        ShopCatalogEntry("tok_glide", "Relationship", "Token", "Paper Airplane", "✈️", "After use, the recipient gets +300 Charm, Guardian, and Intimacy.", "GOLD", 1500L, "1,500 G", "NEW", foreverOnly),
        ShopCatalogEntry("tok_braid", "Relationship", "Token", "Friendship Bracelets", "📿", "After use, the recipient gets +400 Charm, Guardian, and Intimacy.", "GOLD", 2000L, "2,000 G", "HOT", foreverOnly),
        ShopCatalogEntry("tok_scooter", "Relationship", "Token", "Electric Scooter", "🛵", "After use, the recipient gets +600 Charm, Guardian, and Intimacy.", "GOLD", 3000L, "3,000 G", "", foreverOnly),
        ShopCatalogEntry("tok_wright", "Relationship", "Token", "Wright Plane", "🛫", "After use, the recipient gets +1,000 Charm, Guardian, and Intimacy.", "GOLD", 5000L, "5,000 G", "", foreverOnly),
        ShopCatalogEntry("tok_moto", "Relationship", "Token", "Motorcycle", "🏍️", "After use, the recipient gets +3,000 Charm, Guardian, and Intimacy.", "GOLD", 15000L, "15,000 G", "HOT", foreverOnly),
        ShopCatalogEntry("tok_prop", "Relationship", "Token", "Propeller Aircraft", "🛩️", "After use, the recipient gets +10,000 Charm, Guardian, and Intimacy.", "GOLD", 50000L, "50,000 G", "RARE", foreverOnly),
        ShopCatalogEntry("tok_hypercar", "Relationship", "Token", "Neon Hypercar", "🏎️", "After use, the recipient gets +30,000 Charm, Guardian, and Intimacy.", "GOLD", 150000L, "150,000 G", "LUXURY", foreverOnly),
        ShopCatalogEntry("tok_yacht", "Relationship", "Token", "Royal Sky Yacht", "🛥️", "After use, the recipient gets +56,000 Charm, Guardian, and Intimacy.", "GOLD", 280000L, "280,000 G", "MYTHIC", foreverOnly),
        ShopCatalogEntry("tok_jet", "Relationship", "Token", "Golden Private Jet", "✈️", "After use, the recipient gets +104,000 Charm, Guardian, and Intimacy.", "GOLD", 520000L, "520,000 G", "LEGEND", foreverOnly),
        // Decorations - Frames (7/15/30 Days ONLY — strictly timed, NO Permanent!)
        ShopCatalogEntry("frm_crown", "Decorations", "Frames", "Noble Empire Frame", "👑", "Radiant golden crown ring around your profile ID.", "EARNED", 0L, "From Activity", "EVENT", timedDecorationDurations),
        ShopCatalogEntry("frm_dragon", "Decorations", "Frames", "Dragon Knight Frame", "🐉", "Royal warrior crest avatar border.", "EARNED", 0L, "From Activity", "RARE", timedDecorationDurations),
        ShopCatalogEntry("frm_tiger", "Decorations", "Frames", "Valiant Tiger Frame", "🐯", "Fierce platinum tiger avatar ring.", "EARNED", 0L, "From Activity", "RARE", timedDecorationDurations),
        ShopCatalogEntry("frm_uni", "Decorations", "Frames", "Rainbow Unicorn", "🦄", "Pastel rainbow ear frame shown on your ID for the selected duration.", "GOLD", 600L, "600 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("frm_fox", "Decorations", "Frames", "Foxie Frame", "🦊", "Playful fox ear frame shown on your ID for the selected duration.", "GOLD", 600L, "600 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("frm_tea", "Decorations", "Frames", "Iced Bubble Tea", "🧋", "Cute sweet drink avatar frame for the selected duration.", "GOLD", 600L, "600 G", "", timedDecorationDurations),
        ShopCatalogEntry("frm_sapphire", "Decorations", "Frames", "Sapphire Halo Frame", "💎", "Luminous blue diamond halo border for your ID.", "GOLD", 4500L, "4,500 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("frm_ruby_imp", "Decorations", "Frames", "Ruby Imperial Frame", "👑", "Rose-gold ruby crown DP ring.", "GOLD", 18000L, "18,000 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("frm_obsidian", "Decorations", "Frames", "Obsidian Sovereign", "🖤", "Elite black & gold luxury DP crest.", "GOLD", 65000L, "65,000 G", "LUXURY", timedDecorationDurations),
        ShopCatalogEntry("frm_golden_palace", "Decorations", "Frames", "Golden Palace Frame", "🏰", "Glowing golden palace dome throne ring with shimmering spires.", "GOLD", 12000L, "12,000 G", "LUXURY", timedDecorationDurations),
        ShopCatalogEntry("frm_fire_flame", "Decorations", "Frames", "Crimson Flame Aura", "🔥", "Blazing fiery crimson-amber ring aura around your avatar.", "GOLD", 8500L, "8,500 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("frm_electric_blue", "Decorations", "Frames", "Electric Storm Ring", "⚡", "Glowing cyan lightning storm halo around your seat avatar.", "GOLD", 7500L, "7,500 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("frm_purple_phoenix", "Decorations", "Frames", "Purple Phoenix Crest", "🦅", "Royal purple winged crest frame with golden crown.", "GOLD", 15000L, "15,000 G", "MYTHIC", timedDecorationDurations),
        ShopCatalogEntry("frm_golden_wings", "Decorations", "Frames", "Golden Wings Halo", "🪽", "Soft golden angel wings halo around your avatar.", "GOLD", 9500L, "9,500 G", "RARE", timedDecorationDurations),
        ShopCatalogEntry("frm_aurora_crown", "Decorations", "Frames", "Golden Crown Aurora", "✨", "Rotating imperial gold aurora ring visible on room seats (7/15/30d).", "GOLD", 16000L, "16,000 G", "LUXURY", timedDecorationDurations),
        ShopCatalogEntry("frm_emerald_crest", "Decorations", "Frames", "Emerald Royal Crest", "✨", "Faceted emerald-and-gold sovereign seat border (7/15/30d).", "GOLD", 14000L, "14,000 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("frm_rose_diamond", "Decorations", "Frames", "Rose Diamond Halo", "✨", "Sparkling rose-quartz diamond wreath around your avatar (7/15/30d).", "GOLD", 22000L, "22,000 G", "MYTHIC", timedDecorationDurations),
        ShopCatalogEntry("frm_cyber_phoenix", "Decorations", "Frames", "Neon Cyber Phoenix", "✨", "Electric cyan & magenta glowing halo ring for voice room seats (7/15/30d).", "GOLD", 28000L, "28,000 G", "LEGEND", timedDecorationDurations),
        // Part 4: Premium Original Animated Frames (Shop / VIP / Event / Owner grant)
        ShopCatalogEntry("frm_fire_ring", "Decorations", "Frames", "Spinning Fire Ring", "🔥", "Blazing rotating molten fire ring around your DP (7/15/30d).", "GOLD", 10500L, "10,500 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("frm_fire_dragon", "Decorations", "Frames", "Fire Dragon Crest", "🐉", "Twin blazing dragon flame wings curling around your DP (7/15/30d).", "GOLD", 32000L, "32,000 G", "MYTHIC", timedDecorationDurations),
        ShopCatalogEntry("frm_royal_square_gold", "Decorations", "Frames", "Golden Royal Square", "👑", "Ornate square golden sovereign border with corner gems (7/15/30d).", "GOLD", 24000L, "24,000 G", "LUXURY", timedDecorationDurations),
        ShopCatalogEntry("frm_blue_crystal", "Decorations", "Frames", "Blue Crystal Prism", "💎", "Faceted shimmering sapphire crystal frame (7/15/30d).", "GOLD", 13500L, "13,500 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("frm_floral_blossom", "Decorations", "Frames", "Floral Blossom Ring", "🌸", "Delicate animated blooming petal wreath outside your DP (7/15/30d).", "GOLD", 9000L, "9,000 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("frm_purple_neon", "Decorations", "Frames", "Purple Neon Halo", "⚡", "Electric violet-magenta rotating neon double ring (7/15/30d).", "GOLD", 11500L, "11,500 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("frm_golden_stars", "Decorations", "Frames", "Golden Stars Orbit", "⭐", "Orbiting 4-point golden starlight sparkles (7/15/30d).", "GOLD", 12500L, "12,500 G", "RARE", timedDecorationDurations),
        ShopCatalogEntry("frm_crown_card", "Decorations", "Frames", "Crown & Card Royal", "🃏", "Imperial crown crest with ornate gold card brackets (7/15/30d).", "GOLD", 19000L, "19,000 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("frm_rank_top1", "Decorations", "Frames", "Champion Top 1 Frame", "🏆", "Exclusive royal frame awarded to #1 Ranking Champion.", "EARNED", 0L, "Rank #1", "LEGEND", timedDecorationDurations),
        ShopCatalogEntry("frm_rank_top2", "Decorations", "Frames", "Monarch Top 2 Frame", "🥈", "Exclusive royal platinum frame awarded to #2 Ranking.", "EARNED", 0L, "Rank #2", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("frm_rank_top3", "Decorations", "Frames", "Royal Top 3 Frame", "🥉", "Exclusive bronze-amber royal frame awarded to #3 Ranking.", "EARNED", 0L, "Rank #3", "RARE", timedDecorationDurations),
        ShopCatalogEntry("frm_galaxy_orbit", "Decorations", "Frames", "Galaxy Orbit Ring", "🌌", "Compact swirling nebula ring with orbiting starlight.", "GOLD", 6800L, "6,800 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("frm_emerald_lotus", "Decorations", "Frames", "Emerald Lotus", "🍀", "Glowing jade lotus petals softly pulsing outside your DP.", "GOLD", 8200L, "8,200 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("frm_ice_diamond", "Decorations", "Frames", "Frost Diamond Rim", "❄️", "Crisp icy prism facets glimmering around your circle.", "GOLD", 9800L, "9,800 G", "RARE", timedDecorationDurations),
        ShopCatalogEntry("frm_neon_comet", "Decorations", "Frames", "Neon Comet Sweep", "☄️", "Live racing cyan-pink comet tail hugging the DP ring.", "GOLD", 14500L, "14,500 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("frm_sunset_phoenix", "Decorations", "Frames", "Sunset Phoenix", "🔥", "Amber-crimson animated wing sparkles outside your avatar.", "GOLD", 17500L, "17,500 G", "LUXURY", timedDecorationDurations),
        ShopCatalogEntry("frm_royal_amethyst", "Decorations", "Frames", "Amethyst Sovereign", "💜", "Compact imperial violet jewel ring with live shimmer.", "GOLD", 21000L, "21,000 G", "MYTHIC", timedDecorationDurations),
        ShopCatalogEntry("frm_neon_lotus", "Decorations", "Frames", "Neon Lotus Halo", "🪷", "Glowing cyan-rose animated lotus wreath around your DP.", "GOLD", 7400L, "7,400 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("frm_emerald_emperor", "Decorations", "Frames", "Emerald Emperor", "💚", "Royal jade gold-beveled circular frame with orbiting gems.", "GOLD", 13200L, "13,200 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("frm_starlight_halo", "Decorations", "Frames", "Starlight Halo", "🌟", "Pure pearlescent halo with twinkling silver-gold stardust.", "GOLD", 5500L, "5,500 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("frm_ruby_phoenix", "Decorations", "Frames", "Ruby Phoenix Ring", "❤️‍🔥", "Crimson velvet flame crest circling outside your avatar.", "GOLD", 19500L, "19,500 G", "LUXURY", timedDecorationDurations),
        ShopCatalogEntry("frm_galaxy_swirl", "Decorations", "Frames", "Galaxy Swirl", "🌀", "Deep cosmic indigo-violet vortex gently orbiting your DP.", "GOLD", 11200L, "11,200 G", "RARE", timedDecorationDurations),
        ShopCatalogEntry("frm_diamond_tiara", "Decorations", "Frames", "Diamond Tiara Crest", "👑", "Crystal circular crown tiara resting cleanly above your DP.", "GOLD", 26000L, "26,000 G", "MYTHIC", timedDecorationDurations),
        // Decorations - Chat Bubbles (3/7/15 Days ONLY — Visual only!)
        ShopCatalogEntry("bub_gold", "Decorations", "Chat Bubbles", "ZYRO Gold Crown", "💬", "Warm gold metallic ZYRO chat bubble.", "EARNED", 0L, "From Activity", "VIP", timedDecorationDurations),
        ShopCatalogEntry("bub_chick", "Decorations", "Chat Bubbles", "ZYRO Chick", "🐥", "Cheerful yellow ZYRO speech bubble.", "GOLD", 300L, "300 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("bub_sapphire", "Decorations", "Chat Bubbles", "Sapphire Spark Bubble", "💠", "Crisp electric-blue glowing message bubble.", "GOLD", 1200L, "1,200 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("bub_rose_foil", "Decorations", "Chat Bubbles", "Royal Rose Foil", "🌹", "Velvet crimson & gold foil bubble.", "GOLD", 3800L, "3,800 G", "RARE", timedDecorationDurations),
        ShopCatalogEntry("bub_neon", "Decorations", "Chat Bubbles", "ZYRO Neon Diamonds", "💠", "Family exclusive cyan diamond bubble.", "EARNED", 0L, "From Family", "FAMILY", timedDecorationDurations),
        ShopCatalogEntry("bub_fire", "Decorations", "Chat Bubbles", "ZYRO Fire Dragon", "🔥", "Crimson blaze ZYRO chat bubble.", "EARNED", 0L, "From Family", "FAMILY", timedDecorationDurations),
        ShopCatalogEntry("bub_zyro_royal", "Decorations", "Chat Bubbles", "ZYRO Royal VIP Bubble", "👑", "Luxury gold-violet WhatsApp-style glowing message bubble.", "GOLD", 2500L, "2,500 G", "VIP", timedDecorationDurations),
        ShopCatalogEntry("bub_dm_aurora", "Decorations", "Chat Bubbles", "Royal Aurora Bubble", "🌈", "Shimmering cyan-violet aurora bubble for Direct Messages & Rooms.", "GOLD", 1800L, "1,800 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("bub_dm_galaxy", "Decorations", "Chat Bubbles", "Galaxy Velvet Bubble", "🌌", "Cosmic midnight-indigo starlight bubble for stylish DMs.", "GOLD", 2800L, "2,800 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("bub_dm_emerald", "Decorations", "Chat Bubbles", "Emerald Crown Bubble", "💚", "Royal emerald-gold bordered bubble visible to your DM partner.", "GOLD", 3200L, "3,200 G", "RARE", timedDecorationDurations),
        ShopCatalogEntry("bub_dm_sakura", "Decorations", "Chat Bubbles", "Sakura Glow Bubble", "🌸", "Soft blooming pink-rose glowing DM chat bubble.", "GOLD", 1600L, "1,600 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("bub_dm_frost", "Decorations", "Chat Bubbles", "Diamond Frost Bubble", "❄️", "Crisp crystal ice-blue framed message bubble.", "GOLD", 4200L, "4,200 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("bub_dm_ember", "Decorations", "Chat Bubbles", "Obsidian Ember Bubble", "🌋", "Luxury black-gold magma glow bubble for elite DM chats.", "GOLD", 5500L, "5,500 G", "LUXURY", timedDecorationDurations),
        // Decorations - Profile Effects (3/7/15 Days ONLY — Visual only!)
        ShopCatalogEntry("eff_flower", "Decorations", "Profile Effects", "Flower Goddess", "🌸", "Blossom petal shimmer on your profile.", "EARNED", 0L, "From Activity", "EVENT", timedDecorationDurations),
        ShopCatalogEntry("eff_aurora", "Decorations", "Profile Effects", "Aurora Meteor", "🌠", "Floating meteor trail on profile cover.", "EARNED", 0L, "From Activity", "RARE", timedDecorationDurations),
        ShopCatalogEntry("eff_storm", "Decorations", "Profile Effects", "Electric Storm Aura", "⚡", "Animated cyan lightning profile glow.", "GOLD", 9500L, "9,500 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("eff_vortex", "Decorations", "Profile Effects", "Starlight Vortex", "🌌", "Deep galaxy shimmer behind your cover.", "GOLD", 28000L, "28,000 G", "LUXURY", timedDecorationDurations),
        // Decorations - Moments Card (3/7/15 Days ONLY — Visual only!)
        ShopCatalogEntry("mom_love", "Decorations", "Moments Card", "Pure Love Card", "💘", "Stylish pastel frame for Moments.", "GOLD", 300L, "300 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("mom_bottle", "Decorations", "Moments Card", "Message in a Bottle", "🧴", "Ocean breeze Moments card style.", "GOLD", 300L, "300 G", "", timedDecorationDurations),
        ShopCatalogEntry("mom_wealth", "Decorations", "Moments Card", "Clan Wealth Card", "💰", "Golden family Moments card.", "EARNED", 0L, "From Family", "FAMILY", timedDecorationDurations),
        // Voice Room - Room Backgrounds (3/7/15 Days ONLY — Visual only!)
        ShopCatalogEntry("bg_stars", "Voice Room", "Room Background", "Stars of a different world", "🌃", "Neon retro horizon lounge backdrop.", "EARNED", 0L, "From Activity", "EVENT", timedDecorationDurations),
        ShopCatalogEntry("bg_club", "Voice Room", "Room Background", "Club", "🎧", "Warm amber acoustic hall backdrop.", "EARNED", 0L, "From Activity", "HOT", timedDecorationDurations),
        ShopCatalogEntry("bg_stage", "Voice Room", "Room Background", "Shining Stage", "✨", "Animated disco grid stage theme.", "GOLD", 750L, "750 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("bg_breeze", "Voice Room", "Room Background", "Summer Breeze", "🏖️", "Airy pastel sunset room wallpaper.", "GOLD", 750L, "750 G", "", timedDecorationDurations),
        ShopCatalogEntry("bg_cyber_arena", "Voice Room", "Room Background", "Cyber Neon Arena", "🎮", "Pro esports electric-cyan hall theme.", "GOLD", 4500L, "4,500 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("bg_gold_palace", "Voice Room", "Room Background", "Golden Royal Palace", "🏰", "Crystal & gold throne room backdrop.", "GOLD", 22000L, "22,000 G", "LUXURY", timedDecorationDurations),
        ShopCatalogEntry("bg_crimson_lion", "Voice Room", "Room Background", "Crimson Lion (Live)", "🦁", "Dramatic fiery crimson lion live wallpaper with drifting embers.", "GOLD", 18000L, "18,000 G", "HOT", timedDecorationDurations),
        // Voice Room - Entrance Effects (3/7/15 Days ONLY — Visual only!)
        ShopCatalogEntry("ent_charge", "Voice Room", "Entrance Effects", "Charge Surge", "⚡", "Electric arrival banner on room join.", "GOLD", 750L, "750 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("ent_star", "Voice Room", "Entrance Effects", "Starry Sky Carpet", "🌌", "Galaxy arrival effect on room join.", "EARNED", 0L, "From Activity", "EVENT", timedDecorationDurations),
        ShopCatalogEntry("ent_crystal", "Voice Room", "Entrance Effects", "Crystal Entry", "💎", "Shimmering crystal arrival ribbon.", "EARNED", 0L, "From Family", "FAMILY", timedDecorationDurations),
        ShopCatalogEntry("ent_hypercar", "Voice Room", "Entrance Effects", "Cyber Hypercar Entry", "🏎️", "Launch into rooms in a glowing hypercar.", "GOLD", 35000L, "35,000 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("ent_royal_palace", "Voice Room", "Entrance Effects", "Royal Palace Carpet", "🏰", "Grand golden castle arrival banner.", "GOLD", 88000L, "88,000 G", "MYTHIC", timedDecorationDurations),
        ShopCatalogEntry("ent_zyro_owner_vip", "Voice Room", "Entrance Effects", "ZYRO VIP Royal Entry", "👑", "Signature golden jet & crown side-slide room entrance.", "GOLD", 50000L, "50,000 G", "VIP", timedDecorationDurations),
        ShopCatalogEntry("ent_golden_jet", "Voice Room", "Entrance Effects", "Golden Jet Entry", "✈️", "Sleek private jet slides into the chat feed on arrival.", "GOLD", 18000L, "18,000 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("ent_sakura_wind", "Voice Room", "Entrance Effects", "Sakura Breeze Entry", "🌸", "Glowing petal ribbon slides in beside room chat.", "GOLD", 4200L, "4,200 G", "NEW", timedDecorationDurations),
        // Voice Room - Room Bubbles (3/7/15 Days ONLY — Visual only!)
        ShopCatalogEntry("rb_phantom", "Voice Room", "Room Bubbles", "Phantom Bubble", "🟣", "Deep indigo voice room chat bubble.", "GOLD", 300L, "300 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("rb_moon", "Voice Room", "Room Bubbles", "Stars and the Moon", "🌙", "Celestial gold-bordered room bubble.", "GOLD", 750L, "750 G", "", timedDecorationDurations),
        ShopCatalogEntry("rb_foxie", "Voice Room", "Room Bubbles", "Foxie Bubble", "🦊", "Warm amber playful room bubble.", "GOLD", 750L, "750 G", "", timedDecorationDurations),
        // Voice Room - Seat Effects (3/7/15/30 Days — live aura/throne rendered beneath avatar on mic!)
        ShopCatalogEntry("seat_emerald_lotus", "Voice Room", "Seat Effects", "Emerald Lotus Throne", "🪷", "Glowing jade lotus aura pedestal beneath your voice seat.", "GOLD", 3800L, "3,800 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("seat_neon_pulse", "Voice Room", "Seat Effects", "Neon Cyan Pulse", "💠", "Electric pulsing soundwave ring under your avatar seat.", "GOLD", 5200L, "5,200 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("seat_golden_aura", "Voice Room", "Seat Effects", "Imperial Golden Seat", "👑", "Gilded velvet throne cushion & shimmer under your DP.", "GOLD", 9800L, "9,800 G", "EPIC", timedDecorationDurations),
        ShopCatalogEntry("seat_crimson_flame", "Voice Room", "Seat Effects", "Crimson Flame Throne", "🔥", "Blazing ruby-gold embers rising beneath your seat.", "GOLD", 14500L, "14,500 G", "LUXURY", timedDecorationDurations),
        ShopCatalogEntry("seat_galaxy_throne", "Voice Room", "Seat Effects", "Galaxy Star Throne", "🌌", "Swirling cosmic nebula ring & starlight under your mic.", "GOLD", 18000L, "18,000 G", "MYTHIC", timedDecorationDurations),
        ShopCatalogEntry("seat_sakura_cushion", "Voice Room", "Seat Effects", "Sakura Blossom Seat", "🌸", "Floating pink petal halo cushion beneath your seat.", "GOLD", 4600L, "4,600 G", "NEW", timedDecorationDurations),
        // Items - Functions (Utility only — ZERO Charm/Gold!)
        ShopCatalogEntry("itm_logbook", "Items", "Functions", "Visitor Logbook", "📒", "Unlock full list of recent profile visitors.", "GOLD", 600L, "600 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("itm_rename", "Items", "Functions", "Name Change Card", "🪪", "Instantly update your display nickname.", "GOLD", 800L, "800 G", "NEW", listOf("1x Card", "3x Pack")),
        ShopCatalogEntry("itm_horn", "Items", "Functions", "Broadcast Megaphone", "📣", "Send a highlighted global banner note.", "GOLD", 1500L, "1,500 G", "BROADCAST", listOf("1x Use", "5x Pack")),
        ShopCatalogEntry("itm_shield", "Items", "Functions", "Guard Boost Scroll", "🛡️", "Utility scroll kept in your backpack.", "GOLD", 2500L, "2,500 G", "RARE", timedDecorationDurations),
        // Items - Red Packets
        ShopCatalogEntry("rp_600", "Items", "Red Packets", "600 Gold Packets", "🧧", "Drop 600 G red packet in rooms/groups.", "REAL_RS", 300L, "Rs 300"),
        ShopCatalogEntry("rp_1800", "Items", "Red Packets", "1800 Gold Packets", "🧧", "Drop 1,800 G red packet in rooms.", "REAL_RS", 900L, "Rs 900"),
        ShopCatalogEntry("rp_3000", "Items", "Red Packets", "3000 Gold Packets", "🧧", "Mid-size celebration red packet.", "REAL_RS", 1500L, "Rs 1,500"),
        ShopCatalogEntry("rp_10000", "Items", "Red Packets", "10000 Gold Packets", "🧧", "Global Gift broadcast across rooms!", "REAL_RS", 4000L, "Rs 4,000", "BROADCAST"),
        ShopCatalogEntry("rp_50000", "Items", "Red Packets", "50000 Gold Packets", "🧧", "Royal broadcast packet for big events!", "REAL_RS", 17900L, "Rs 17,900", "BROADCAST"),
        ShopCatalogEntry("rp_100000", "Items", "Red Packets", "100000 Gold Packets", "🧧", "Mythic 100K global broadcast Red Packet!", "REAL_RS", 34900L, "Rs 34,900", "BROADCAST"),
        ShopCatalogEntry("rpc_ember", "Items", "Red Packet Cover", "Ember Flame Cover", "🔥", "Fiery custom cover for Red Packets.", "EARNED", 0L, "From Activity", "EVENT"),
        ShopCatalogEntry("rpc_royal", "Items", "Red Packet Cover", "Royal Crest Cover", "👑", "Gold throne custom Red Packet skin.", "EARNED", 0L, "From Activity", "RARE"),
        ShopCatalogEntry("rpc_nova", "Items", "Red Packet Cover", "Nova Midnight Cover", "🌌", "Starlight themed Red Packet wrapper.", "EARNED", 0L, "From Activity", "EVENT"),
        // Games - Drawing Boards (7 Days / 1 Month / 3 Months)
        ShopCatalogEntry("gm_cherry", "Games", "Drawing Boards", "Cherry Board", "🍒", "Pastel cherry sketch canvas for Sky Draw.", "GOLD", 300L, "300 G", "NEW", drawingBoardDurations),
        ShopCatalogEntry("gm_cloud", "Games", "Drawing Boards", "Cloud Palette", "☁️", "Soft pink cloud drawing board.", "GOLD", 300L, "300 G", "", drawingBoardDurations),
        ShopCatalogEntry("gm_melon", "Games", "Drawing Boards", "Watermelon Palette", "🍉", "Fresh summer melon drawing board.", "GOLD", 300L, "300 G", "", drawingBoardDurations),
        ShopCatalogEntry("gm_dango", "Games", "Drawing Boards", "Little Dango Board", "🍡", "Sweet pastel sketch canvas.", "GOLD", 300L, "300 G", "", drawingBoardDurations),
        ShopCatalogEntry("gm_sunny", "Games", "Drawing Boards", "Sunbeam Board", "☀️", "Warm yellow cheerful sketch board.", "GOLD", 300L, "300 G", "", drawingBoardDurations),
        ShopCatalogEntry("gm_winter", "Games", "Drawing Boards", "Winter Eve Board", "❄️", "Snowy starry night drawing board.", "GOLD", 300L, "300 G", "", drawingBoardDurations),
        // Games - Mic Animations (3/7/15 Days)
        ShopCatalogEntry("acc_spy", "Games", "Mic Animations", "Spy Speaker", "📢", "Animated megaphone pulse on mic.", "GOLD", 150L, "150 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("acc_pulse", "Games", "Mic Animations", "Star Pulse", "✨", "Glowing sound-wave ring while speaking.", "GOLD", 300L, "300 G", "", timedDecorationDurations),
        ShopCatalogEntry("acc_mic", "Games", "Mic Animations", "Golden Mic", "🎤", "Shining mic badge for Echo Mic games.", "GOLD", 600L, "600 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("acc_note", "Games", "Mic Animations", "Musical Note", "🎵", "Floating rainbow notes while speaking.", "GOLD", 600L, "600 G", "", timedDecorationDurations),
        // Games - Marbles (3/7/15 Days — Visual only!)
        ShopCatalogEntry("mrb_rose", "Games", "Marbles", "Rose", "🌹", "Rose-styled marble skin for Marble Vault.", "GOLD", 150L, "150 G", "NEW", timedDecorationDurations),
        ShopCatalogEntry("mrb_oud", "Games", "Marbles", "Oud", "🪵", "Warm golden oud marble skin.", "GOLD", 370L, "370 G", "", timedDecorationDurations),
        ShopCatalogEntry("mrb_perfume", "Games", "Marbles", "Perfume", "🧴", "Crystal perfume orb marble skin.", "GOLD", 370L, "370 G", "HOT", timedDecorationDurations),
        // Games - Boards (3/7/15 Days — Visual only!)
        ShopCatalogEntry("brd_bbq", "Games", "Boards", "Barbecue", "🍢", "Warm barbecue theme board skin.", "GOLD", 250L, "250 G", "HOT", timedDecorationDurations),
        ShopCatalogEntry("brd_marble", "Games", "Boards", "Marble", "🪨", "Classic polished marble game board.", "GOLD", 100L, "100 G", "", timedDecorationDurations),
        ShopCatalogEntry("brd_jewelry", "Games", "Boards", "Gold and silver jewelry", "💍", "Luxury gold & silver trim game board.", "GOLD", 100L, "100 G", "NEW", timedDecorationDurations),
        // Family - Supplies / Gift Card / Family Frame (ZERO extra Charm/Gold bonuses!)
        ShopCatalogEntry("fam_chest", "Family", "Supplies", "Normal Chest", "🧰", "Buyable by Family Chief / Deputy only.", "GOLD", 5000L, "5,000 G", "CHIEF/DEPUTY", foreverOnly),
        ShopCatalogEntry("fam_wish", "Family", "Gift Card", "Wish Bottle", "🫙", "Family gift card for clanmates.", "TOKEN", 300L, "300 Tokens", "", foreverOnly),
        ShopCatalogEntry("fam_heart", "Family", "Gift Card", "Heart", "💖", "Family gift card skin.", "TOKEN", 520L, "520 Tokens", "", foreverOnly),
        ShopCatalogEntry("fam_star", "Family", "Gift Card", "ZYRO Star", "🏆", "Prestige family star trophy card.", "TOKEN", 1200L, "1,200 Tokens", "HOT", foreverOnly),
        ShopCatalogEntry("fam_spark", "Family", "Gift Card", "Fireworks", "🎆", "Celebrate family level-ups together.", "TOKEN", 2000L, "2,000 Tokens", "", foreverOnly),
        ShopCatalogEntry("fam_roses", "Family", "Gift Card", "Roses", "🌹", "Classic quick rose gift card.", "TOKEN", 5L, "5 Tokens", "", foreverOnly),
        ShopCatalogEntry("fam_lucky", "Family", "Gift Card", "Lucky Box", "🎁", "Family gift card skin (no extra Charm or Gold).", "TOKEN", 88L, "88 Tokens", "FAMILY", foreverOnly),
        ShopCatalogEntry("fam_like", "Family", "Gift Card", "LIKE", "🫰", "Quick finger-heart appreciation card.", "TOKEN", 90L, "90 Tokens", "", foreverOnly),
        ShopCatalogEntry("fam_loveya", "Family", "Gift Card", "Loveya", "💋", "Send affection across your family.", "TOKEN", 30L, "30 Tokens", "", foreverOnly),
        ShopCatalogEntry("fam_boba", "Family", "Gift Card", "Bubble Tea", "🧋", "Cozy drink gift card for clan hangouts.", "TOKEN", 120L, "120 Tokens", "", foreverOnly),
        ShopCatalogEntry("ff_abyss", "Family", "Family Frame", "Abyss Sapphire", "💠", "Blue crystal border for top families (timed 7/15/30d).", "EARNED", 0L, "From Family", "FAMILY", timedDecorationDurations),
        ShopCatalogEntry("ff_purple", "Family", "Family Frame", "Purple Star", "💜", "Violet starlight clan crest frame (timed 7/15/30d).", "EARNED", 0L, "From Family", "FAMILY", timedDecorationDurations),
        ShopCatalogEntry("ff_gold", "Family", "Family Frame", "Golden Feather", "🪶", "Radiant golden wing family border (timed 7/15/30d).", "EARNED", 0L, "From Family", "FAMILY", timedDecorationDurations),
        ShopCatalogEntry("ff_top1", "Family", "Family Frame", "Top 1 Sovereign", "👑", "Exclusive #1 ranked family crest (timed 7/15/30d).", "EARNED", 0L, "From Family", "TOP 1", timedDecorationDurations),
        ShopCatalogEntry("ff_royal_diamond", "Family", "Family Frame", "Royal Diamond Crest", "💎", "Limited top-tier clan diamond frame (timed 7/15/30d).", "EARNED", 0L, "From Family", "MYTHIC", timedDecorationDurations)
    )


    val giftPanelItems = listOf(
        // Package
        GiftPanelItem("pkg_rose", "Package", "Glow Rose", "🌹", 0L, 1L, "BAG", quantity = 12, expiryLabel = "31d left"),
        GiftPanelItem("pkg_star", "Package", "Mini Star", "⭐", 0L, 1L, "BAG", quantity = 5, expiryLabel = "14d left"),
        // Gift
        GiftPanelItem("gf_tea", "Gift", "Chai Cup", "☕", 100L, 20L, "NEW"),
        GiftPanelItem("gf_rose", "Gift", "Velvet Rose", "🌹", 199L, 40L),
        GiftPanelItem("gf_mic", "Gift", "Echo Mic", "🎙️", 500L, 120L, "EVENT"),
        GiftPanelItem("gf_perfume", "Gift", "Gold Scent", "🧴", 888L, 180L, "FORTNIGHT"),
        GiftPanelItem("gf_ring", "Gift", "Opal Ring", "💍", 2500L, 500L, "EXCLUSIVE"),
        GiftPanelItem("gf_yacht", "Gift", "Sky Yacht", "🛥️", 9999L, 2000L, "EVENT"),
        GiftPanelItem("gf_castle", "Gift", "Crown Palace", "🏰", 25000L, 5000L, "ENDORSE"),
        GiftPanelItem("gf_jet", "Gift", "Royal Falcon", "🦅", 50000L, 10000L, "FAMILY"),
        // Special
        GiftPanelItem("sp_starbox", "Special", "Star Box", "📦", 300L, 10L, "LOTTERY"),
        GiftPanelItem("sp_lucky", "Special", "Lucky Chest", "🎁", 600L, 10L, "LOTTERY"),
        GiftPanelItem("sp_mystery", "Special", "Nebula Orb", "🔮", 1200L, 10L, "EVENT"),
        GiftPanelItem("sp_comet", "Special", "Comet Crate", "🌠", 2400L, 10L, "ACTIVITY"),
        // VIP
        GiftPanelItem("vip_frame", "VIP", "VIP Aura Frame", "💠", 1500L, 30L, "VIP3", vipReq = 3),
        GiftPanelItem("vip_bike", "VIP", "Photon Ride", "🏍️", 3500L, 30L, "VIP5", vipReq = 5),
        GiftPanelItem("vip_crown", "VIP", "Imperial Crest", "👑", 8000L, 30L, "VIP7", vipReq = 7),
        GiftPanelItem("vip_dragon", "VIP", "Golden Phoenix", "🔥", 15000L, 30L, "VIP7", vipReq = 7)
    )

    val badgesCatalog = listOf(
        ZyroBadgeSpec("ach_first", "First Steps", "ACHIEVEMENT", "🌟", "Complete your ZYRO profile & enter a lounge.", 1, 1, 50, true, "2026-11-04"),
        ZyroBadgeSpec("ach_speed", "Swift Responder", "ACHIEVEMENT", "⚡", "Reply to 20 friend messages within 1 minute.", 14, 20, 120, false),
        ZyroBadgeSpec("ach_bond", "Bound Together", "ACHIEVEMENT", "💞", "Link a CP or BFF partner inside My BFF.", 1, 1, 150, true, "2026-11-28"),
        ZyroBadgeSpec("ach_lord", "Lounge Sovereign", "ACHIEVEMENT", "👑", "Reach Top 3 in any weekly ranking podium.", 1, 3, 200, false),
        ZyroBadgeSpec("gr_rich", "Golden Patron", "GROWTH", "🪙", "Gift 10,000+ Gold across rooms and DMs.", 6400, 10000, 180, false),
        ZyroBadgeSpec("gr_pop", "Popular Host", "GROWTH", "🎙️", "Welcome 50 unique guests into your Voice Room.", 50, 50, 160, true, "2026-12-02"),
        ZyroBadgeSpec("gr_collect", "Collector", "GROWTH", "🎒", "Own 10 frames, bubbles, or entrance effects.", 6, 10, 140, false),
        ZyroBadgeSpec("gr_trend", "Trendsetter", "GROWTH", "✨", "Publish 15 Moments posts with likes.", 9, 15, 110, false),
        ZyroBadgeSpec("gr_social", "Social Spark", "GROWTH", "💬", "Add 10 friends in your Friends list.", 10, 10, 130, true, "2026-12-10"),
        ZyroBadgeSpec("gm_card", "Star Deck Pro", "GAME", "🃏", "Win 10 matches of Star Deck.", 10, 10, 120, true, "2026-12-14"),
        ZyroBadgeSpec("gm_ludo", "Royal Ludo Ace", "GAME", "🎲", "Win 5 matches of Royal Ludo.", 3, 5, 100, false),
        ZyroBadgeSpec("gm_spy", "Shadow Detective", "GAME", "🕵️", "Spot the hidden clue 5 times in Shadow Clue.", 2, 5, 110, false),
        ZyroBadgeSpec("gm_mic", "Echo Mic Star", "GAME", "🎤", "Win 3 rounds in Echo Mic Grab.", 1, 3, 120, false),
        ZyroBadgeSpec("gm_draw", "Sky Artist", "GAME", "🎨", "Score 100 pts in Sky Draw.", 100, 100, 90, true, "2026-12-07"),
        ZyroBadgeSpec("gf_rose", "Rose Giver", "GIFT", "🌹", "Send 50 Velvet Roses to friends.", 28, 50, 80, false),
        ZyroBadgeSpec("gf_royal", "Royal Gifter", "GIFT", "🏰", "Send a Crown Palace gift inside a room.", 1, 1, 220, false)
    )

    val bffOutfitsCatalog = listOf(
        BffOutfitItem("bg_none", "BACKGROUND", "Disable", "🚫", "Any", 1, 0xFF2B2248L),
        BffOutfitItem("bg_rose", "BACKGROUND", "Rose Velvet", "🌹", "LV1-2", 1, 0xFF6B1E42L),
        BffOutfitItem("bg_star", "BACKGROUND", "Starlight Dusk", "🌌", "LV3-4", 3, 0xFF1B2B66L),
        BffOutfitItem("bg_gold", "BACKGROUND", "Royal Amber", "👑", "LV5-6", 5, 0xFF5E4110L),
        BffOutfitItem("bg_myth", "BACKGROUND", "Aurora Crest", "🌈", "LV7-8", 7, 0xFF0E4D54L),
        BffOutfitItem("mc_none", "MIC_LINK", "Disable", "🚫", "Any", 1, 0xFF2B2248L),
        BffOutfitItem("mc_pulse", "MIC_LINK", "Heartbeat Arc", "💓", "LV1-2", 1, 0xFFE11D48L),
        BffOutfitItem("mc_cyan", "MIC_LINK", "Neon Spark Line", "⚡", "LV3-4", 3, 0xFF06B6D4L),
        BffOutfitItem("mc_gold", "MIC_LINK", "Crown Ribbon", "✨", "LV5-6", 5, 0xFFD4AF37L),
        BffOutfitItem("mc_nova", "MIC_LINK", "Nova Bridge", "🌠", "LV7-8", 7, 0xFF8B5CF6L),
        BffOutfitItem("rg_none", "RING", "Disable", "🚫", "Any", 1, 0xFF2B2248L),
        BffOutfitItem("rg_silver", "RING", "Silver Promise", "💍", "LV1-2", 1, 0xFF94A3B8L),
        BffOutfitItem("rg_rose", "RING", "Ruby Oath", "❤️", "LV3-4", 3, 0xFFFB7185L),
        BffOutfitItem("rg_gold", "RING", "Sovereign Gold", "💛", "LV5-6", 5, 0xFFFACC15L),
        BffOutfitItem("rg_prism", "RING", "Astral Prism", "💎", "LV7-8", 7, 0xFF38BDF8L)
    )

    val membershipCards = listOf(
        MembershipCardSpec(
            id = "monthly_premium",
            title = "Premium Monthly Card",
            durationDays = 30,
            priceRs = 900L,
            originalPriceRs = 3000L,
            discountLabel = "70% OFF",
            benefits = listOf(
                "10% off in exclusive store once daily",
                "Send exclusive Monthly Card gift",
                "Weekly exclusive profile frame claim",
                "30-day gold rebate protection on gifts",
                "Daily 100 Gold + chat bubble + entrance effect"
            )
        ),
        MembershipCardSpec(
            id = "weekly_value",
            title = "Value Weekly Card",
            durationDays = 7,
            priceRs = 350L,
            originalPriceRs = 900L,
            discountLabel = "60% OFF",
            benefits = listOf(
                "Daily 60 Gold bonus for 7 days",
                "2 lucky box chances each week",
                "Exclusive cyan chat bubble style",
                "Mini entrance highlight in rooms"
            )
        )
    )

    val zyroGamesCatalog = listOf(
        ZyroGameCard("shadow_clue", "Who is the Spy", "🕵️", "Real multiplayer · 4–8 players · Live voice", "LIVE", 0xFF312E81L, 0xFF7C3AEDL, featured = true),
        ZyroGameCard("star_deck", "Star Deck", "🃏", "Fast 4-player color & number card clash", "COMING SOON", 0xFF2563EBL, 0xFF7C3AEDL),
        ZyroGameCard("royal_ludo", "Royal Ludo", "🎲", "Real multiplayer · 2 or 4 players · Live voice", "LIVE", 0xFF059669L, 0xFF0D9488L),
        ZyroGameCard("sky_draw", "Sky Draw", "🎨", "Sketch fast, guess faster with friends", "COMING SOON", 0xFFDB2777L, 0xFFF97316L),
        ZyroGameCard("echo_mic", "Echo Mic", "🎤", "Grab the mic & sing the beat", "COMING SOON", 0xFF0284C7L, 0xFF2563EBL),
        ZyroGameCard("crown_grid", "Crown Grid", "⬛", "Strategic tile-flip duel", "COMING SOON", 0xFF4F46E5L, 0xFF0F766EL),
        ZyroGameCard("marble_vault", "Marble Vault", "🔮", "Aim, bounce & clear the arena", "COMING SOON", 0xFFB45309L, 0xFFDC2626L)
    )

    val gameLobbyModes = listOf(
        GameLobbyMode("junior", "Solo Classic Junior", "4 Players", 0L, "x1", 0xFF059669L),
        GameLobbyMode("medium", "Solo Classic Medium", "4 Players", 10L, "x2", 0xFF2563EBL),
        GameLobbyMode("senior", "Solo Classic Senior", "4 Players", 100L, "x3", 0xFF7C3AEDL),
        GameLobbyMode("team_2v2", "2v2 Fun Senior", "4 Players (2v2)", 200L, "x4", 0xFFDB2777L)
    )

    val rankTierNames = listOf("Iron", "Bronze", "Silver", "Gold", "Sapphire", "Crown")

    val defaultOfficialFeed = listOf(
        OfficialFeedCard(
            id = "off_event_1",
            kind = "EVENT",
            title = "Winter Starlight Carnival",
            body = "Collect Charm points in any Voice Room to unlock exclusive frames, entrance effects, and leaderboard titles.",
            dateRange = "Dec 19 – Dec 31, 2026",
            actionLabel = "Tap to view"
        ),
        OfficialFeedCard(
            id = "off_reward_1",
            kind = "REWARD",
            title = "Family Task Reward Earned",
            body = "You completed a Family Hangout task and earned +150 Activity Points and +40 Family Coins.",
            actionLabel = "View Family"
        ),
        OfficialFeedCard(
            id = "off_recharge_1",
            kind = "RECHARGE",
            title = "Official Recharge Help",
            body = "Gold top-ups are verified exclusively through the official ZYRO Recharge website (EasyPaisa / JazzCash / Bank QR) or Google Play Billing.",
            actionLabel = "Official Website"
        ),
        OfficialFeedCard(
            id = "off_report_1",
            kind = "REPORT_RECEIVED",
            title = "Report Received",
            body = "We have received your report against the user and queued it for policy review.",
            actionLabel = "View details"
        ),
        OfficialFeedCard(
            id = "off_rules_1",
            kind = "WARNING",
            title = "Community Rules Reminder",
            body = "Please keep Voice Rooms and DMs respectful. Submit real proof when reporting; do not ask others to mass-report.",
            actionLabel = "View details"
        )
    )
}
