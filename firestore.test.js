const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const OWNER_UID = "owner_999";
const OWNER_EMAIL = "sajeelahmedbroken@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function sampleUser(uid, extra = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    zyroId: "Z104829",
    displayName: "Aria Nova",
    styledNameStyle: "ROYAL_GOLD",
    bio: "Voice room host & Ludo fan",
    avatarEmoji: "👑",
    chancePoints: 1200,
    goldCoins: 3500,
    paidCoinsLedgerTotal: 2000,
    grantCoinsLedgerTotal: 1500,
    hideLocation: true,
    invisibleMode: false,
    vipActive: false,
    loginStreak: 3,
    lastDailyClaimDay: "2026-12-18",
    role: "USER",
    banStatus: "NONE",
    cpPartnerZyroId: "",
    familyId: "fam_auras",
    createdAt: now,
    updatedAt: now,
    ...extra,
  };
}

test("Unauthenticated users are denied all access", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("rooms").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(sampleUser(ALICE_UID)));
  await assertFails(unauth.collection("events").where("visibility", "==", "PUBLIC").get());
});

test("User account isolation & anti-role-escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid create succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(sampleUser(ALICE_UID)));
  // Cannot self-assign OWNER or ADMIN on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(sampleUser(BOB_UID, { role: "OWNER" }))
  );
  // Cannot include extra @DocumentId 'id' field
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(sampleUser(BOB_UID, { id: BOB_UID }))
  );
  // Cross-user read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  // Valid partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Aria Z",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Cannot escalate role or mutate createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Aria",
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Email spoofing test: unverified owner email rejected", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_1", { email: OWNER_EMAIL, email_verified: false })
    .firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("events").doc("ev_spoof").set({
      title: "Fake Event",
      theme: "Crown",
      description: "Spoof",
      rulesText: "Rules",
      milestoneTarget: 100,
      rewardSummary: "Badge",
      status: "PUBLISHED",
      visibility: "PUBLIC",
      createdByUid: "spoof_1",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Verified Owner can manage events, admins, and OWNER_GRANT ledger", async () => {
  const ownerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    ownerDb.collection("events").doc("ev_crown").set({
      title: "Royal Crown Season",
      theme: "Crown",
      description: "Transparent milestone celebration",
      rulesText: "No wagering; guaranteed milestone frames.",
      milestoneTarget: 5000,
      rewardSummary: "7-day Royal Frame",
      startLabel: "Dec 18",
      endLabel: "Dec 31",
      status: "PUBLISHED",
      visibility: "PUBLIC",
      createdByUid: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Normal user cannot create events or grant coins
  await assertFails(
    aliceDb.collection("events").doc("ev_bad").set({
      title: "Unauthorized",
      theme: "Crown",
      description: "Nope",
      rulesText: "Nope",
      milestoneTarget: 10,
      rewardSummary: "Nope",
      status: "PUBLISHED",
      visibility: "PUBLIC",
      createdByUid: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("coinLedger").doc("led_bad").set({
      targetUid: ALICE_UID,
      targetZyroId: "Z104829",
      amount: 5000,
      sourceType: "OWNER_GRANT",
      actorUid: ALICE_UID,
      reason: "Self grant attempt",
      createdAt: now,
    })
  );
  // Verified Owner can grant coins
  await assertSucceeds(
    ownerDb.collection("coinLedger").doc("led_ok").set({
      targetUid: ALICE_UID,
      targetZyroId: "Z104829",
      amount: 5000,
      sourceType: "OWNER_GRANT",
      actorUid: OWNER_UID,
      reason: "Creator reward",
      createdAt: now,
    })
  );
  // Filtered ledger query succeeds for target user; unfiltered fails
  await assertSucceeds(
    aliceDb.collection("coinLedger").where("targetUid", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("coinLedger").get());
  // Owner can appoint admin
  await assertSucceeds(
    ownerDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      zyroId: "Z104829",
      permissions: ["EVENTS", "MODERATION"],
      grantedByUid: OWNER_UID,
      createdAt: now,
    })
  );
});

test("Rooms: aligned PUBLIC queries succeed; unfiltered fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_1").set({
      ownerUid: ALICE_UID,
      ownerZyroId: "Z104829",
      ownerName: "Aria Nova",
      title: "Midnight Lounge",
      announcement: "Welcome to ZYRO!",
      category: "VOICE",
      permanent: true,
      level: 1,
      points: 0,
      partnerSeatEnabled: true,
      highQualityAudio: true,
      chatRestricted: false,
      redPacketsDisabled: false,
      bgStyle: "ROYAL",
      musicTitle: "Lo-Fi Starlight",
      musicPlaying: true,
      selectedGame: "Ludo",
      gameMode: "FREE",
      activeCount: 1,
      followersCount: 12,
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("rooms").where("visibility", "==", "PUBLIC").get());
  await assertFails(aliceDb.collection("rooms").get());
  // Bob can send room chat message
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_1").collection("messages").doc("m1").set({
      senderUid: BOB_UID,
      senderName: "Zain",
      text: "Salam everyone!",
      kind: "CHAT",
      createdAt: now,
    })
  );
  // Bob cannot hijack room title (owner-only)
  await assertFails(
    bobDb.collection("rooms").doc("room_1").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Conversations: memberUids isolation enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext("eve_789").firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_ab").set({
      title: "Aria & Zain",
      kind: "DIRECT",
      memberUids: [ALICE_UID, BOB_UID],
      lastMessage: "Hey!",
      initiatorUid: ALICE_UID,
      firstContactCount: 1,
      recipientReplied: false,
      mutedByUids: [],
      blockedByUids: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("conversations").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(eveDb.collection("conversations").doc("conv_ab").get());
  await assertFails(
    eveDb.collection("conversations").doc("conv_ab").collection("messages").doc("x").set({
      senderUid: "eve_789",
      senderName: "Eve",
      text: "Sneak",
      mediaType: "TEXT",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
    })
  );
});

test("Reports & Notifications scoped properly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterUid: ALICE_UID,
      targetZyroId: "Z999001",
      category: "Spam",
      evidence: "Repeated spam invites",
      aiVerdict: "Pending review",
      recommendedAction: "PENDING",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("reports").doc("rep_1").get());
  await assertSucceeds(
    aliceDb.collection("notifications").doc("n1").set({
      userId: ALICE_UID,
      title: "Star 1 Badge Earned",
      body: "Judge Agent awarded your Star 1 title.",
      agentType: "JUDGE",
      targetRoomId: "",
      readFlag: false,
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("notifications").doc("n1").get());
  await assertSucceeds(
    aliceDb.collection("notifications").where("userId", "==", ALICE_UID).get()
  );
});

test("Families: Diamond 4 (30,000 Chance) strictly enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice has only 1,200 Chance (< 30,000) -> denied
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(sampleUser(ALICE_UID, { chancePoints: 1200, familyId: "" })));
  await assertFails(
    aliceDb.collection("families").doc("fam_alice").set({
      leaderUid: ALICE_UID,
      leaderZyroId: "Z104829",
      name: "Early Clan",
      crestEmoji: "🔥",
      tagline: "Should fail",
      visibility: "PUBLIC",
      memberCount: 1,
      totalPoints: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob has 30,000 Chance (Diamond 4) -> allowed
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(sampleUser(BOB_UID, { chancePoints: 30000, goldCoins: 15000, familyId: "" })));
  await assertSucceeds(
    bobDb.collection("families").doc("fam_royal").set({
      leaderUid: BOB_UID,
      leaderZyroId: "Z200455",
      name: "Royal Diamonds",
      crestEmoji: "💎",
      tagline: "Top Diamond 4 Family",
      visibility: "PUBLIC",
      memberCount: 1,
      totalPoints: 30000,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("families").where("visibility", "==", "PUBLIC").get());
  await assertFails(aliceDb.collection("families").get());
});

test("Ledger: DEMO_INAPP_PURCHASE blocked; RED_PACKET_PACK & GIFT_REBATE allowed; OWNER_GRANT denied for users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(sampleUser(ALICE_UID, { familyId: "" })));
  // Demo coins MUST be rejected
  await assertFails(
    aliceDb.collection("coinLedger").doc("led_demo").set({
      targetUid: ALICE_UID,
      targetZyroId: "Z104829",
      amount: 12800,
      sourceType: "DEMO_INAPP_PURCHASE",
      actorUid: ALICE_UID,
      reason: "Blocked demo recharge attempt",
      createdAt: now,
    })
  );
  // Real-Gold Red Packet Pack purchase allowed
  await assertSucceeds(
    aliceDb.collection("coinLedger").doc("led_rp_pack").set({
      targetUid: ALICE_UID,
      targetZyroId: "Z104829",
      amount: -600,
      sourceType: "RED_PACKET_PACK",
      actorUid: ALICE_UID,
      reason: "Bought 600G Red Packet pack into Backpack",
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("coinLedger").doc("led_rebate").set({
      targetUid: ALICE_UID,
      targetZyroId: "Z104829",
      amount: 104,
      sourceType: "GIFT_REBATE",
      actorUid: ALICE_UID,
      reason: "20% loyalty rebate on Royal Crown",
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("coinLedger").doc("led_fake_owner").set({
      targetUid: ALICE_UID,
      targetZyroId: "Z104829",
      amount: 99999,
      sourceType: "OWNER_GRANT",
      actorUid: ALICE_UID,
      reason: "Fake grant",
      createdAt: now,
    })
  );
});

test("Assigned Admin can adjust user coins, ban user, and close room; non-admin denied", async () => {
  const ownerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
  const adminDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(sampleUser(BOB_UID, { zyroId: "Z200455", familyId: "" })));
  await assertSucceeds(
    ownerDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      zyroId: "Z104829",
      permissions: ["COINS", "BANS", "ROOMS", "REPORTS"],
      grantedByUid: OWNER_UID,
      createdAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("coinLedger").doc("led_admin").set({
      targetUid: BOB_UID,
      targetZyroId: "Z200455",
      amount: 2000,
      sourceType: "ADMIN_ADJUST",
      actorUid: ALICE_UID,
      reason: "Contest reward",
      createdAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      goldCoins: 5500,
      grantCoinsLedgerTotal: 3500,
      banStatus: "CHAT_BAN",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Admin cannot escalate Bob to OWNER
  await assertFails(
    adminDb.collection("users").doc(BOB_UID).update({
      role: "OWNER",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  // Bob cannot self-adjust as ADMIN_ADJUST
  await assertFails(
    bobDb.collection("coinLedger").doc("led_bob_hack").set({
      targetUid: BOB_UID,
      targetZyroId: "Z200455",
      amount: 9999,
      sourceType: "ADMIN_ADJUST",
      actorUid: BOB_UID,
      reason: "Fake admin adjust",
      createdAt: now,
    })
  );
});

test("AppConfig & ShopItems: Owner-only writes, signed-in reads", async () => {
  const ownerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    aliceDb.collection("appConfig").doc("owner").set({
      ownerUid: ALICE_UID,
      ownerZyroId: "Z999999",
      rechargeWebsiteUrl: "https://evil.example",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    ownerDb.collection("appConfig").doc("owner").set({
      ownerUid: OWNER_UID,
      ownerZyroId: "Z100001",
      rechargeWebsiteUrl: "https://sites.google.com/view/zyro-recharge",
      announcementBanner: "Welcome to ZYRO Live Party!",
      maintenanceMode: false,
      roomLevel2Threshold: 8000,
      giftPointMultiplier: 50,
      rebatePercent: 25,
      roomGrowthRatePct: 100,
      bonusMultiplierPct: 80,
      redPacketFeePct: 5,
      updatedAt: now,
    })
  );
  // Out-of-bounds economy config (>100%) rejected even for Owner
  await assertFails(
    ownerDb.collection("appConfig").doc("owner").set({
      ownerUid: OWNER_UID,
      ownerZyroId: "Z100001",
      giftPointMultiplier: 150,
      rebatePercent: 25,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("appConfig").doc("owner").get());

  await assertFails(
    aliceDb.collection("shopItems").doc("item_bad").set({
      name: "Hack Frame",
      category: "FRAMES",
      emoji: "👑",
      description: "Unauthorized",
      currency: "GOLD",
      price: 1,
      active: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    ownerDb.collection("shopItems").doc("item_frame_gold").set({
      name: "Royal Halo Frame",
      category: "FRAMES",
      emoji: "✨",
      description: "Animated golden avatar frame",
      currency: "GOLD",
      price: 1200,
      active: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("shopItems").where("active", "==", true).get());
  await assertFails(aliceDb.collection("shopItems").get());
});

test("GuardRecords: self-protect strictly denied; cross-user protect allowed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice trying to protect herself -> MUST FAIL
  await assertFails(
    aliceDb.collection("guardRecords").doc(`${ALICE_UID}_${ALICE_UID}`).set({
      targetUid: ALICE_UID,
      senderUid: ALICE_UID,
      senderZyroId: "Z104829",
      senderName: "Aria Nova",
      senderAvatar: "👑",
      senderDpUri: "",
      giftCharm: 0,
      protectCharm: 30,
      totalCharm: 30,
      updatedAt: now,
    })
  );

  // Bob protecting Alice -> MUST SUCCEED
  await assertSucceeds(
    bobDb.collection("guardRecords").doc(`${ALICE_UID}_${BOB_UID}`).set({
      targetUid: ALICE_UID,
      senderUid: BOB_UID,
      senderZyroId: "Z200455",
      senderName: "Zain",
      senderAvatar: "🔥",
      senderDpUri: "",
      giftCharm: 0,
      protectCharm: 30,
      totalCharm: 30,
      updatedAt: now,
    })
  );

  // Signed-in users can read guard list
  await assertSucceeds(
    aliceDb.collection("guardRecords").where("targetUid", "==", ALICE_UID).get()
  );

  // Delete denied
  await assertFails(
    bobDb.collection("guardRecords").doc(`${ALICE_UID}_${BOB_UID}`).delete()
  );
});

test("TopupOrders: clients cannot self-credit; Owner settles and target user reads own", async () => {
  const ownerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Normal user cannot create/credit topupOrders
  await assertFails(
    aliceDb.collection("topupOrders").doc("ord_fake").set({
      targetUid: ALICE_UID,
      targetZyroId: "Z104829",
      amountRs: 900,
      goldAmount: 1800,
      provider: "EASYPAISA",
      referenceId: "EP-FAKE-01",
      status: "CREDITED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified Owner (or backend Admin SDK) can create/settle topupOrders
  await assertSucceeds(
    ownerDb.collection("topupOrders").doc("ord_ep_001").set({
      targetUid: ALICE_UID,
      targetZyroId: "Z104829",
      amountRs: 900,
      goldAmount: 1800,
      provider: "EASYPAISA",
      referenceId: "EP-20261219-001",
      status: "CREDITED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Target user can read own order
  await assertSucceeds(aliceDb.collection("topupOrders").doc("ord_ep_001").get());
  await assertSucceeds(
    aliceDb.collection("topupOrders").where("targetUid", "==", ALICE_UID).get()
  );

  // Other user cannot read Alice's topupOrder
  await assertFails(bobDb.collection("topupOrders").doc("ord_ep_001").get());
  // Delete denied even for Owner
  await assertFails(ownerDb.collection("topupOrders").doc("ord_ep_001").delete());
});
