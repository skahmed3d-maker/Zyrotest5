package com.example

import com.example.data.FamilyTaskUiState
import com.example.data.GiftAnimationEvent
import com.example.data.GiftAnimationTier
import com.example.data.GiftCatalogItem
import com.example.data.GiftTier
import com.example.data.GuardRecord
import com.example.data.ZyroCatalog
import com.example.data.ZyroDomainRules
import com.example.ui.screens.GiftPlaybackQueue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying critical ZYRO economy, Guard aggregation, Gift priority queue,
 * 3-second combo merging, Royal Tiger duration, and Family task claim invariants.
 */
class ZyroRulesAndFixesTest {

    @Test
    fun giftAllocation_otherRecipient_receivesGoldReturnAndCharm() {
        val alloc = ZyroDomainRules.computeGiftAllocation(
            senderUid = "user_a",
            receiverUid = "user_b",
            totalCost = 200L,
            charmAdded = 40L,
            returnGold = 180L
        )
        assertEquals(-200L, alloc.senderNetDelta)
        assertEquals(180L, alloc.receiverGoldReturn)
        assertEquals(40L, alloc.receiverCharmAdded)
    }

    @Test
    fun giftAllocation_selfGift_senderReceivesOwnReturnAndCharm() {
        val alloc = ZyroDomainRules.computeGiftAllocation(
            senderUid = "user_a",
            receiverUid = "user_a",
            totalCost = 400L,
            charmAdded = 80L,
            returnGold = 180L
        )
        assertEquals(-220L, alloc.senderNetDelta) // -400 cost + 180 return
        assertEquals(180L, alloc.receiverGoldReturn)
        assertEquals(80L, alloc.receiverCharmAdded)
    }

    @Test
    fun guardContribution_aggregatesByUidAndIsIdempotentPerEventId() {
        val initial = ZyroDomainRules.applyGuardGiftContribution(
            existing = null,
            targetUid = "receiver_b",
            senderUid = "sender_a",
            senderZyroId = "ZYRO1001",
            senderName = "Old Nick",
            senderAvatar = "😀",
            senderDpUri = "dp1",
            giftCharm = 40L,
            eventId = "ev_1"
        )
        assertNotNull(initial)
        assertEquals("sender_a", initial!!.senderUid)
        assertEquals(40L, initial.giftCharm)
        assertEquals(40L, initial.totalCharm)

        // Duplicate event replay must NOT double-count
        val duplicate = ZyroDomainRules.applyGuardGiftContribution(
            existing = initial,
            targetUid = "receiver_b",
            senderUid = "sender_a",
            senderZyroId = "ZYRO1001",
            senderName = "Old Nick",
            senderAvatar = "😀",
            senderDpUri = "dp1",
            giftCharm = 40L,
            eventId = "ev_1"
        )
        assertEquals(40L, duplicate!!.giftCharm)
        assertEquals(40L, duplicate.totalCharm)

        // Second gift after nickname/avatar change preserves senderUid & sums total
        val second = ZyroDomainRules.applyGuardGiftContribution(
            existing = duplicate,
            targetUid = "receiver_b",
            senderUid = "sender_a",
            senderZyroId = "ZYRO1001",
            senderName = "New Nick",
            senderAvatar = "👑",
            senderDpUri = "dp2",
            giftCharm = 100L,
            eventId = "ev_2"
        )
        assertEquals("sender_a", second!!.senderUid)
        assertEquals("New Nick", second.senderName)
        assertEquals("👑", second.senderAvatar)
        assertEquals("dp2", second.senderDpUri)
        assertEquals(140L, second.giftCharm)
        assertEquals(140L, second.totalCharm)
    }

    @Test
    fun guardContribution_rejectsSelfGift() {
        val result = ZyroDomainRules.applyGuardGiftContribution(
            existing = null,
            targetUid = "user_a",
            senderUid = "user_a",
            senderZyroId = "ZYRO1",
            senderName = "Self",
            senderAvatar = "😀",
            senderDpUri = "",
            giftCharm = 100L,
            eventId = "self_ev"
        )
        assertNull(result)
    }

    @Test
    fun guardRecord_preservesProtectCharmWhenAddingGiftCharm() {
        val existing = GuardRecord(
            targetUid = "b",
            senderUid = "a",
            giftCharm = 20L,
            protectCharm = 30L,
            totalCharm = 50L,
            processedEventIds = listOf("old_ev")
        )
        val updated = ZyroDomainRules.applyGuardGiftContribution(
            existing = existing,
            targetUid = "b",
            senderUid = "a",
            senderZyroId = "Z1",
            senderName = "A",
            senderAvatar = "⭐",
            senderDpUri = "",
            giftCharm = 50L,
            eventId = "new_ev"
        )
        assertEquals(70L, updated!!.giftCharm)
        assertEquals(30L, updated.protectCharm)
        assertEquals(100L, updated.totalCharm)
        assertEquals(2, updated.processedEventIds.size)
    }

    @Test
    fun giftTierAndDuration_matchWePlaySpecIncludingRoyalTiger() {
        assertEquals(GiftAnimationTier.SMALL, ZyroDomainRules.giftTierFor(200L))
        assertEquals(GiftAnimationTier.MEDIUM, ZyroDomainRules.giftTierFor(2000L))
        assertEquals(GiftAnimationTier.BIG, ZyroDomainRules.giftTierFor(50_000L))

        assertEquals(8500L, ZyroDomainRules.giftDurationMsFor("g_royal_tiger", 50_000L))
        assertEquals(8000L, ZyroDomainRules.giftDurationMsFor("g_lamborghini", 180_000L))
        assertEquals(9500L, ZyroDomainRules.giftDurationMsFor("g_rainbow_lamborghini", 480_000L))
        assertEquals(11_000L, ZyroDomainRules.giftDurationMsFor("g_sovereign_crown", 1_300_000L))
        assertTrue(ZyroDomainRules.giftDurationMsFor("g_fireworks", 2000L) in 4000L..6000L)
        assertTrue(ZyroDomainRules.giftDurationMsFor("g_rose_halo", 999L) < 4000L)
    }

    @Test
    fun giftPlaybackQueue_prioritizesBigGiftsFirst() {
        val q = GiftPlaybackQueue()
        val small = GiftAnimationEvent(1L, "e1", "A", "", "", "B", "b", "", GiftCatalogItem("s", "Rose", "🌹", 100L, GiftTier.STANDARD), 1, 0L, 0L)
        val med = GiftAnimationEvent(2L, "e2", "A", "", "", "B", "b", "", GiftCatalogItem("m", "Fireworks", "🎆", 2000L, GiftTier.LUXURY), 1, 0L, 0L)
        val big = GiftAnimationEvent(3L, "e3", "A", "", "", "B", "b", "", GiftCatalogItem("g_royal_tiger", "Royal Tiger", "🐯", 50_000L, GiftTier.MYTHIC), 1, 0L, 0L)

        q.enqueue(small)
        q.enqueue(med)
        q.enqueue(big)

        assertEquals("g_royal_tiger", q.dequeueNext()?.gift?.id)
        assertEquals("m", q.dequeueNext()?.gift?.id)
        assertEquals("s", q.dequeueNext()?.gift?.id)
        assertNull(q.dequeueNext())
    }

    @Test
    fun comboWindow_extendsWithinThreeSecondsOnlyForSameSenderAndGift() {
        assertTrue(ZyroDomainRules.shouldExtendCombo("A", "g1", 1000L, "A", "g1", 3900L))
        assertFalse(ZyroDomainRules.shouldExtendCombo("A", "g1", 1000L, "A", "g1", 4100L))
        assertFalse(ZyroDomainRules.shouldExtendCombo("A", "g1", 1000L, "B", "g1", 2000L))
        assertFalse(ZyroDomainRules.shouldExtendCombo("A", "g1", 1000L, "A", "g2", 2000L))
    }

    @Test
    fun familyTaskClaimDocIdAndStateTransitions_areDeterministicAndUnique() {
        val id1 = ZyroDomainRules.familyTaskClaimDocId("fam1", "u1", "daily_checkin", "2026-12-21")
        val id2 = ZyroDomainRules.familyTaskClaimDocId("fam1", "u1", "daily_checkin", "2026-12-22")
        assertEquals("fam1_u1_daily_checkin_2026-12-21", id1)
        assertFalse(id1 == id2)

        assertEquals(
            FamilyTaskUiState.NOT_STARTED,
            ZyroDomainRules.resolveFamilyTaskState(completedOnServer = false, alreadyClaimedToday = false, hasStartedProgress = false)
        )
        assertEquals(
            FamilyTaskUiState.IN_PROGRESS,
            ZyroDomainRules.resolveFamilyTaskState(completedOnServer = false, alreadyClaimedToday = false, hasStartedProgress = true)
        )
        assertEquals(
            FamilyTaskUiState.CLAIM_AVAILABLE,
            ZyroDomainRules.resolveFamilyTaskState(completedOnServer = true, alreadyClaimedToday = false, hasStartedProgress = true)
        )
        assertEquals(
            FamilyTaskUiState.CLAIMED,
            ZyroDomainRules.resolveFamilyTaskState(completedOnServer = true, alreadyClaimedToday = true, hasStartedProgress = true)
        )
    }

    @Test
    fun zyroLegendaryGift_isStrictlyMostExpensiveAtThirteenLakhPlusWithFullVideoDuration() {
        val zyro = ZyroCatalog.resolveGiftById(ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID)
        assertNotNull(zyro)
        assertEquals("ZYRO", zyro!!.name)
        assertEquals(GiftTier.MYTHIC, zyro.tier)
        assertEquals(1_305_200L, zyro.coinCost)
        assertEquals(261_040L, zyro.coinCost / ZyroCatalog.CHARM_GOLD_PER_POINT)

        val allOtherPrices = (ZyroCatalog.gifts + ZyroCatalog.extraDrawerGifts)
            .filter { it.id != ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID }
            .maxOf { it.coinCost }
        assertEquals(1_300_000L, allOtherPrices)
        assertTrue("ZYRO price (${zyro.coinCost}) must exceed max other gift ($allOtherPrices)", zyro.coinCost > allOtherPrices)

        assertEquals(GiftAnimationTier.BIG, ZyroDomainRules.giftTierFor(zyro.coinCost))
        assertEquals(7_500L, ZyroDomainRules.giftDurationMsFor(zyro.id, zyro.coinCost))
        assertTrue(zyro.coinCost >= ZyroDomainRules.GLOBAL_GIFT_BANNER_THRESHOLD)
    }

    @Test
    fun mythicLuxuryCatalog_containsCrownJetPalace13LAndLoweredSupercars() {
        val crown = ZyroCatalog.resolveGiftById(ZyroDomainRules.SOVEREIGN_CROWN_GIFT_ID)
        val imperialJet = ZyroCatalog.resolveGiftById(ZyroDomainRules.IMPERIAL_PRIVATE_JET_GIFT_ID)
        val privateJet = ZyroCatalog.resolveGiftById("g_private_jet")
        val rainbowLambo = ZyroCatalog.resolveGiftById(ZyroDomainRules.RAINBOW_LAMBORGHINI_GIFT_ID)
        val lambo = ZyroCatalog.resolveGiftById(ZyroDomainRules.LAMBORGHINI_GIFT_ID)
        val jet = ZyroCatalog.resolveGiftById(ZyroDomainRules.DIAMOND_JET_GIFT_ID)
        val yacht = ZyroCatalog.resolveGiftById(ZyroDomainRules.ROYAL_YACHT_GIFT_ID)

        assertNotNull(crown)
        assertEquals(1_300_000L, crown!!.coinCost)
        assertEquals(260_000L, crown.coinCost / ZyroCatalog.CHARM_GOLD_PER_POINT)
        assertEquals(11_000L, ZyroDomainRules.giftDurationMsFor(crown.id, crown.coinCost))

        assertNotNull(imperialJet)
        assertEquals(1_300_000L, imperialJet!!.coinCost)
        assertNotNull(privateJet)
        assertEquals(52_013L, privateJet!!.coinCost)

        assertNotNull(rainbowLambo)
        assertEquals(480_000L, rainbowLambo!!.coinCost)
        assertEquals(9_500L, ZyroDomainRules.giftDurationMsFor(rainbowLambo.id, rainbowLambo.coinCost))

        assertNotNull(lambo)
        assertEquals(180_000L, lambo!!.coinCost)
        assertEquals(8_000L, ZyroDomainRules.giftDurationMsFor(lambo.id, lambo.coinCost))

        assertNotNull(jet)
        assertEquals(240_000L, jet!!.coinCost)
        assertNotNull(yacht)
        assertEquals(380_000L, yacht!!.coinCost)
    }

    @Test
    fun giftPlaybackQueue_prioritizesZyro15LAheadOf13LRainbowLamboAndTiger() {
        val q = GiftPlaybackQueue()
        val royalTiger = ZyroCatalog.resolveGiftById("g_royal_tiger")!!
        val lambo = ZyroCatalog.resolveGiftById(ZyroDomainRules.LAMBORGHINI_GIFT_ID)!!
        val rainbowLambo = ZyroCatalog.resolveGiftById(ZyroDomainRules.RAINBOW_LAMBORGHINI_GIFT_ID)!!
        val crown = ZyroCatalog.resolveGiftById(ZyroDomainRules.SOVEREIGN_CROWN_GIFT_ID)!!
        val zyro = ZyroCatalog.resolveGiftById(ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID)!!
        val med = GiftCatalogItem("m", "Fireworks", "🎆", 2000L, GiftTier.LUXURY)

        q.enqueue(GiftAnimationEvent(1L, "e_m", "A", "", "", "B", "b", "", med, 1, 0L, 0L))
        q.enqueue(GiftAnimationEvent(2L, "e_t", "A", "", "", "B", "b", "", royalTiger, 1, 0L, 0L))
        q.enqueue(GiftAnimationEvent(3L, "e_l", "A", "", "", "B", "b", "", lambo, 1, 0L, 0L))
        q.enqueue(GiftAnimationEvent(4L, "e_r", "A", "", "", "B", "b", "", rainbowLambo, 1, 0L, 0L))
        q.enqueue(GiftAnimationEvent(5L, "e_c", "A", "", "", "B", "b", "", crown, 1, 0L, 0L))
        q.enqueue(GiftAnimationEvent(6L, "e_z", "A", "", "", "B", "b", "", zyro, 1, 0L, 0L))

        assertEquals(ZyroDomainRules.ZYRO_LEGENDARY_GIFT_ID, q.dequeueNext()?.gift?.id)
        assertEquals(ZyroDomainRules.SOVEREIGN_CROWN_GIFT_ID, q.dequeueNext()?.gift?.id)
        assertEquals(ZyroDomainRules.RAINBOW_LAMBORGHINI_GIFT_ID, q.dequeueNext()?.gift?.id)
        assertEquals(ZyroDomainRules.LAMBORGHINI_GIFT_ID, q.dequeueNext()?.gift?.id)
        assertEquals("g_royal_tiger", q.dequeueNext()?.gift?.id)
        assertEquals("m", q.dequeueNext()?.gift?.id)
        assertNull(q.dequeueNext())
    }

    @Test
    fun zyroOwnerExclusiveFrame_isPermanentAndNeverSoldInShop() {
        val id = ZyroDomainRules.ZYRO_OWNER_FRAME_ID
        assertTrue(ZyroDomainRules.isPermanentOwnerFrame(id))
        assertTrue(ZyroDomainRules.isFrameActive(id, 0L, nowMs = 999_999_999L))
        assertTrue(com.example.data.SocialCatalog.shopItems.none { it.id == id })
    }

    @Test
    fun timedFrameExpiry_encodesParsesAndDropsExpiredAutomatically() {
        val now = 1_000_000L
        val future = now + 7L * 24L * 60L * 60L * 1000L
        val past = now - 5_000L
        val initial = listOf("rp_600:1", "${ZyroDomainRules.FRAME_EXPIRY_PREFIX}frm_old:$past")
        val updated = ZyroDomainRules.upsertFrameExpiryEntry(initial, "frm_new", future, nowMs = now)
        val parsed = ZyroDomainRules.parseFrameExpiries(updated)
        assertFalse(parsed.containsKey("frm_old"))
        assertEquals(future, parsed["frm_new"])
        assertTrue(ZyroDomainRules.isFrameActive("frm_new", future, nowMs = now))
        assertFalse(ZyroDomainRules.isFrameActive("frm_new", future, nowMs = future + 1L))
        assertTrue(updated.contains("rp_600:1"))
    }
}
