"use strict";

const crypto = require("crypto");
const express = require("express");
const cors = require("cors");
const admin = require("firebase-admin");
const { onRequest } = require("firebase-functions/v2/https");
const { FieldValue } = require("firebase-admin/firestore");

// Read active project/database from environment with defaults matching this workspace.
// IMPORTANT: If deploying to a different Firebase project (e.g. gen-lang-client-0463186646),
// set FIREBASE_PROJECT_ID and FIRESTORE_DATABASE_ID in Cloud Run / Functions env vars.
const PROJECT_ID = process.env.FIREBASE_PROJECT_ID || "gen-lang-client-0095983112";
const DATABASE_ID =
  process.env.FIRESTORE_DATABASE_ID ||
  "ai-studio-android-zyro20-c6f35d60-473a-45c1-9aef-f91909e84c9c";
const OWNER_EMAIL = "sajeelahmedbroken@gmail.com";

if (!admin.apps.length) {
  admin.initializeApp({ projectId: PROJECT_ID });
}

const db = admin.firestore();
if (DATABASE_ID && DATABASE_ID !== "(default)") {
  db.settings({ databaseId: DATABASE_ID });
}

// Strict CORS allowlist (never wildcard with credentials)
const ALLOWED_ORIGINS = new Set([
  "https://skahmed3d-maker.github.io",
  ...(process.env.ALLOWED_EXTRA_ORIGIN
    ? process.env.ALLOWED_EXTRA_ORIGIN.split(",").map((s) => s.trim()).filter(Boolean)
    : []),
]);

// Server-side catalog — NEVER trust prices/amounts sent from browser
const SERVER_CATALOG = {
  // Coins (base + bonus)
  "coins_300": { type: "COINS", title: "300 Coins (+60 Bonus)", priceRs: 150, goldAmount: 360 },
  "coins_600": { type: "COINS", title: "600 Coins (+120 Bonus)", priceRs: 300, goldAmount: 720 },
  "coins_1800": { type: "COINS", title: "1,800 Coins (+360 Bonus)", priceRs: 900, goldAmount: 2160 },
  "coins_3000": { type: "COINS", title: "3,000 Coins (+600 Bonus)", priceRs: 1500, goldAmount: 3600 },
  "coins_10000": { type: "COINS", title: "10,000 Coins (+2,000 Bonus)", priceRs: 4000, goldAmount: 12000 },
  "coins_50000": { type: "COINS", title: "50,000 Coins (+10,000 Bonus)", priceRs: 17900, goldAmount: 60000 },
  "coins_100000": { type: "COINS", title: "100,000 Coins (+20,000 Bonus)", priceRs: 35800, goldAmount: 120000 },

  // Red packets (added to user's backpack)
  "rp_600": { type: "RED_PACKET", title: "600G Red Packet", priceRs: 300, goldAmount: 0, backpackId: "rp_600" },
  "rp_3000": { type: "RED_PACKET", title: "3,000G Red Packet", priceRs: 1500, goldAmount: 0, backpackId: "rp_2500" },
  "rp_10000": { type: "RED_PACKET", title: "10,000G Red Packet", priceRs: 4000, goldAmount: 0, backpackId: "rp_5000" },
  "rp_50000": { type: "RED_PACKET", title: "50,000G Red Packet", priceRs: 17900, goldAmount: 0, backpackId: "rp_5000" },

  // VIP memberships (1m first-time discount Rs 900 decided strictly server-side)
  "vip_1m": { type: "VIP", title: "VIP 1 Month", priceRs: 2500, firstTimePriceRs: 900, goldAmount: 0, vipDays: 30 },
  "vip_3m": { type: "VIP", title: "VIP 3 Months", priceRs: 6900, goldAmount: 0, vipDays: 90 },
  "vip_12m": { type: "VIP", title: "VIP 12 Months", priceRs: 27900, goldAmount: 0, vipDays: 365 },
};

// Lightweight in-memory rate limiter (per Cloud Function instance)
const ipBuckets = new Map();
const zyroBuckets = new Map();

function checkRateLimit(map, key, limit, windowMs) {
  const now = Date.now();
  const list = (map.get(key) || []).filter((t) => now - t < windowMs);
  if (list.length >= limit) {
    map.set(key, list);
    return false;
  }
  list.push(now);
  map.set(key, list);
  return true;
}

function generateOrderCode() {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  const bytes = crypto.randomBytes(6);
  let out = "ZY";
  for (let i = 0; i < 6; i++) {
    out += chars[bytes[i] % chars.length];
  }
  return out;
}

function timingSafeEqualStr(a, b) {
  if (typeof a !== "string" || typeof b !== "string") return false;
  const bufA = Buffer.from(a);
  const bufB = Buffer.from(b);
  if (bufA.length !== bufB.length) return false;
  return crypto.timingSafeEqual(bufA, bufB);
}

function getMerchantPayTo(method) {
  const normalized = String(method || "").toLowerCase();
  if (normalized === "jazzcash") {
    return {
      provider: "JAZZCASH",
      label: "JazzCash",
      title: process.env.JAZZCASH_TITLE || "Configure JAZZCASH_TITLE",
      number: process.env.JAZZCASH_NUMBER || "",
    };
  }
  return {
    provider: "EASYPAISA",
    label: "EasyPaisa",
    title: process.env.EASYPAISA_TITLE || "Configure EASYPAISA_TITLE",
    number: process.env.EASYPAISA_NUMBER || "",
  };
}

function buildPaymentQrPayload(payTo, amountRs, orderCode) {
  // Structured merchant QR payload (never fakes a bank transaction; exact EMV/wallet string
  // can be substituted once merchant acquirer issues their dynamic QR spec).
  return JSON.stringify({
    app: "ZYRO",
    provider: payTo.provider,
    account: payTo.number || "NOT_CONFIGURED",
    title: payTo.title,
    amountPkr: amountRs,
    ref: orderCode,
  });
}

function parseBackpackMap(entries) {
  const map = new Map();
  if (!Array.isArray(entries)) return map;
  for (const raw of entries) {
    const parts = String(raw).split(":");
    if (parts.length === 2) {
      const qty = parseInt(parts[1], 10);
      if (!Number.isNaN(qty) && qty > 0) {
        map.set(parts[0], (map.get(parts[0]) || 0) + qty);
      }
    }
  }
  return map;
}

function encodeBackpackMap(map) {
  const out = [];
  for (const [k, v] of map.entries()) {
    if (v > 0) out.push(`${k}:${v}`);
  }
  return out;
}

async function resolveCatalogItem(itemKey, targetUid) {
  const key = String(itemKey || "").trim().toLowerCase();

  // Check weekly bonus packs from Owner Panel appConfig/owner
  if (key === "weekly_900" || key === "weekly_1" || key === "weekly_1800" || key === "weekly_2") {
    const cfgSnap = await db.collection("appConfig").doc("owner").get();
    const cfg = cfgSnap.exists ? cfgSnap.data() : {};
    if (key === "weekly_900" || key === "weekly_1") {
      return {
        id: "weekly_900",
        type: "WEEKLY",
        title: cfg.weekly1Title || "900 Rs Weekly Pack",
        priceRs: Number(cfg.weekly1PriceRs || 900),
        goldAmount: Number(cfg.weekly1Gold || 1800),
        freeGiftCount: Number(cfg.weekly1FreeGifts || 2),
      };
    }
    return {
      id: "weekly_1800",
      type: "WEEKLY",
      title: cfg.weekly2Title || "1,800 Rs Weekly Pack",
      priceRs: Number(cfg.weekly2PriceRs || 1800),
      goldAmount: Number(cfg.weekly2Gold || 3800),
      freeGiftCount: Number(cfg.weekly2FreeGifts || 4),
    };
  }

  const base = SERVER_CATALOG[key];
  if (!base) return null;

  let priceRs = base.priceRs;
  // Server-side first-time VIP buyer check (Rs 900 vs Rs 2500)
  if (key === "vip_1m" && targetUid) {
    const priorVip = await db
      .collection("topupOrders")
      .where("targetUid", "==", targetUid)
      .where("productType", "==", "VIP")
      .where("status", "==", "CREDITED")
      .limit(1)
      .get();
    if (priorVip.empty && base.firstTimePriceRs) {
      priceRs = base.firstTimePriceRs;
    }
  }

  return { id: key, ...base, priceRs };
}

/**
 * Shared idempotent Firestore transaction that credits an order ONCE.
 */
async function creditOrderAtomically({ orderId, referenceId, provider, actorUid, note }) {
  const orderRef = db.collection("topupOrders").doc(orderId);
  const cleanRef = String(referenceId || "").trim().slice(0, 80);

  return db.runTransaction(async (tx) => {
    const orderSnap = await tx.get(orderRef);
    if (!orderSnap.exists) {
      throw new Error("ORDER_NOT_FOUND");
    }
    const order = orderSnap.data();

    // Idempotency check
    if (order.status === "CREDITED") {
      return { alreadyCredited: true, order };
    }
    if (order.expiresAtMs && Date.now() > Number(order.expiresAtMs) && !note?.includes("OWNER_OVERRIDE")) {
      tx.update(orderRef, { status: "EXPIRED", updatedAt: FieldValue.serverTimestamp() });
      throw new Error("ORDER_EXPIRED");
    }

    // Ensure referenceId has never been used on another credited order
    if (cleanRef) {
      const dupSnap = await tx.get(
        db
          .collection("topupOrders")
          .where("referenceId", "==", cleanRef)
          .where("status", "==", "CREDITED")
          .limit(1)
      );
      if (!dupSnap.empty) {
        return { alreadyCredited: true, duplicateRef: true, order };
      }
    }

    const userRef = db.collection("users").doc(order.targetUid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) {
      throw new Error("TARGET_USER_NOT_FOUND");
    }
    const user = userSnap.data();

    const nowMs = Date.now();
    const goldToAdd = Math.max(0, Number(order.goldAmount || 0));
    const currentGold = Number(user.goldCoins || 0);
    const currentPaid = Number(user.paidCoinsLedgerTotal || 0);
    const productType = String(order.productType || "COINS").toUpperCase();

    const userPatch = {
      updatedAt: FieldValue.serverTimestamp(),
    };

    if (goldToAdd > 0) {
      userPatch.goldCoins = currentGold + goldToAdd;
      userPatch.paidCoinsLedgerTotal = currentPaid + goldToAdd;
    }

    if (productType === "VIP") {
      const vipDays =
        order.itemId === "vip_12m" ? 365 : order.itemId === "vip_3m" ? 90 : 30;
      const baseMs = Math.max(nowMs, Number(user.vipExpiresAtMs || 0));
      userPatch.vipActive = true;
      userPatch.vipExpiresAtMs = baseMs + vipDays * 86_400_000;
      userPatch.vipLevel = Math.max(Number(user.vipLevel || 1), 1);
    } else if (productType === "RED_PACKET") {
      const bp = parseBackpackMap(user.backpackEntries);
      const packId =
        order.itemId === "rp_600"
          ? "rp_600"
          : order.itemId === "rp_3000"
          ? "rp_2500"
          : "rp_5000";
      bp.set(packId, (bp.get(packId) || 0) + 1);
      userPatch.backpackEntries = encodeBackpackMap(bp);
    } else if (productType === "WEEKLY") {
      const bp = parseBackpackMap(user.backpackEntries);
      const giftQty = order.itemId === "weekly_1800" ? 4 : 2;
      bp.set("gift_free_200", (bp.get("gift_free_200") || 0) + giftQty);
      userPatch.backpackEntries = encodeBackpackMap(bp);
    }

    tx.update(userRef, userPatch);

    const ledgerRef = db.collection("coinLedger").doc();
    tx.set(ledgerRef, {
      targetUid: order.targetUid,
      targetZyroId: order.targetZyroId || "",
      amount: goldToAdd,
      sourceType: "WEBSITE_QR_VERIFIED",
      actorUid: actorUid || "payment-server",
      reason: `${order.itemTitle || order.productType} (${cleanRef || order.orderCode || orderId})`.slice(0, 190),
      createdAt: FieldValue.serverTimestamp(),
    });

    tx.update(orderRef, {
      status: "CREDITED",
      provider: provider || order.provider || "EASYPAISA",
      referenceId: cleanRef || order.referenceId || "",
      refundNote: note ? String(note).slice(0, 290) : order.refundNote || "",
      updatedAt: FieldValue.serverTimestamp(),
    });

    const auditRef = db.collection("auditLogs").doc();
    tx.set(auditRef, {
      actorUid: actorUid || "payment-server",
      targetId: orderId,
      action: "ORDER_CREDITED",
      detail: `${order.targetZyroId} • Rs${order.amountRs} • +${goldToAdd}G • ${cleanRef || "manual"}`.slice(0, 290),
      createdAt: FieldValue.serverTimestamp(),
    });

    return { alreadyCredited: false, creditedGold: goldToAdd, orderId };
  });
}

const app = express();
app.set("trust proxy", true);
app.use(express.json({ limit: "64kb" }));

app.use(
  cors({
    origin(origin, callback) {
      if (!origin || ALLOWED_ORIGINS.has(origin)) {
        callback(null, true);
      } else {
        callback(new Error("CORS_ORIGIN_DENIED"));
      }
    },
    methods: ["GET", "POST", "OPTIONS"],
    allowedHeaders: ["Content-Type", "Authorization", "X-Zyro-Signature", "X-Webhook-Secret"],
  })
);

// Health check (never leaks secrets)
app.get("/health", (_req, res) => {
  res.json({ ok: true, service: "zyro-payment-api", projectId: PROJECT_ID });
});

// 1) POST /api/orders
app.post("/api/orders", async (req, res) => {
  try {
    const ip = req.ip || "unknown";
    if (!checkRateLimit(ipBuckets, ip, 20, 60_000)) {
      return res.status(429).json({ error: "Too many requests. Please wait a minute." });
    }

    const body = req.body || {};
    const zyroId = String(body.zyroId || "").trim().toUpperCase();
    const item = String(body.item || "").trim();
    const method = String(body.method || "easypaisa").trim().toLowerCase();
    const email = String(body.email || "").trim().slice(0, 120);
    const walletNumber = String(body.walletNumber || "").trim().slice(0, 32);
    const whatsapp = String(body.whatsapp || "").trim().slice(0, 32);

    if (!/^Z[A-Z0-9]{4,16}$/.test(zyroId)) {
      return res.status(400).json({ error: "Invalid ZYRO ID format." });
    }
    if (!["easypaisa", "jazzcash"].includes(method)) {
      return res.status(400).json({ error: "Method must be easypaisa or jazzcash." });
    }
    if (!checkRateLimit(zyroBuckets, zyroId, 8, 60_000)) {
      return res.status(429).json({ error: "Rate limit exceeded for this ZYRO ID." });
    }

    // Look up target profile from publicProfiles (single source of truth)
    const profSnap = await db
      .collection("publicProfiles")
      .where("zyroId", "==", zyroId)
      .limit(1)
      .get();

    if (profSnap.empty) {
      return res.status(404).json({ error: "ZYRO ID not found." });
    }

    const profile = profSnap.docs[0].data();
    const targetUid = String(profile.userId || profSnap.docs[0].id);

    const catalogItem = await resolveCatalogItem(item, targetUid);
    if (!catalogItem) {
      return res.status(400).json({ error: "Unknown recharge item." });
    }

    const payTo = getMerchantPayTo(method);
    const nowMs = Date.now();
    const expiresAtMs = nowMs + 10 * 60 * 1000; // 10 minutes
    const orderCode = generateOrderCode();
    const orderRef = db.collection("topupOrders").doc();

    const orderDoc = {
      orderCode,
      targetUid,
      targetZyroId: zyroId,
      itemId: catalogItem.id,
      itemTitle: catalogItem.title,
      productType: catalogItem.type,
      amountRs: catalogItem.priceRs,
      goldAmount: Number(catalogItem.goldAmount || 0),
      provider: payTo.provider,
      referenceId: "",
      email,
      walletNumber,
      whatsapp,
      refundNote: "",
      expiresAtMs,
      status: "CREATED",
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    };

    await orderRef.set(orderDoc);

    return res.status(201).json({
      id: orderRef.id,
      code: orderCode,
      amount: catalogItem.priceRs,
      itemTitle: catalogItem.title,
      goldAmount: catalogItem.goldAmount || 0,
      payTo: {
        label: payTo.label,
        title: payTo.title,
        number: payTo.number,
      },
      expires: expiresAtMs,
      qr: buildPaymentQrPayload(payTo, catalogItem.priceRs, orderCode),
    });
  } catch (err) {
    console.error("create_order_error", err.message);
    return res.status(500).json({ error: "Unable to create order right now." });
  }
});

// 2) GET /api/orders/:id
app.get("/api/orders/:id", async (req, res) => {
  try {
    const orderId = String(req.params.id || "").trim();
    if (!/^[a-zA-Z0-9_-]{4,80}$/.test(orderId)) {
      return res.status(400).json({ error: "Invalid order ID." });
    }
    const snap = await db.collection("topupOrders").doc(orderId).get();
    if (!snap.exists) {
      return res.status(404).json({ error: "Order not found." });
    }
    const data = snap.data();
    const rawStatus = String(data.status || "CREATED").toUpperCase();
    if (rawStatus === "CREDITED") {
      return res.json({ status: "paid", code: data.orderCode || "" });
    }
    if (data.expiresAtMs && Date.now() > Number(data.expiresAtMs)) {
      return res.json({ status: "EXPIRED", code: data.orderCode || "" });
    }
    return res.json({ status: rawStatus, code: data.orderCode || "" });
  } catch (err) {
    console.error("get_order_error", err.message);
    return res.status(500).json({ error: "Unable to fetch order status." });
  }
});

// 3) POST /api/webhooks/payment (EasyPaisa / JazzCash merchant IPN webhook)
app.post("/api/webhooks/payment", async (req, res) => {
  try {
    const webhookSecret = process.env.WEBHOOK_SECRET || "";
    if (!webhookSecret) {
      return res.status(503).json({ error: "Webhook secret is not configured." });
    }

    const providedSecret = String(req.header("X-Webhook-Secret") || "");
    const providedSig = String(req.header("X-Zyro-Signature") || "");
    const payloadStr = JSON.stringify(req.body || {});
    const expectedSig = crypto
      .createHmac("sha256", webhookSecret)
      .update(payloadStr)
      .digest("hex");

    const authorized =
      (providedSecret && timingSafeEqualStr(providedSecret, webhookSecret)) ||
      (providedSig && timingSafeEqualStr(providedSig, expectedSig));

    if (!authorized) {
      return res.status(401).json({ error: "Invalid webhook signature." });
    }

    const { orderId, orderCode, amountRs, referenceId, provider } = req.body || {};
    let resolvedOrderId = String(orderId || "").trim();

    if (!resolvedOrderId && orderCode) {
      const q = await db
        .collection("topupOrders")
        .where("orderCode", "==", String(orderCode).trim())
        .limit(1)
        .get();
      if (!q.empty) resolvedOrderId = q.docs[0].id;
    }

    if (!resolvedOrderId) {
      return res.status(400).json({ error: "orderId or orderCode required." });
    }

    const orderSnap = await db.collection("topupOrders").doc(resolvedOrderId).get();
    if (!orderSnap.exists) {
      return res.status(404).json({ error: "Order not found." });
    }
    const order = orderSnap.data();

    if (Number(amountRs) !== Number(order.amountRs)) {
      return res.status(400).json({ error: "Payment amount mismatch." });
    }

    const result = await creditOrderAtomically({
      orderId: resolvedOrderId,
      referenceId,
      provider: String(provider || order.provider || "EASYPAISA").toUpperCase(),
      actorUid: "payment-webhook",
      note: "Verified merchant webhook",
    });

    return res.json({ ok: true, status: "paid", ...result });
  } catch (err) {
    if (err.message === "ORDER_EXPIRED") {
      return res.status(409).json({ error: "Order expired." });
    }
    console.error("webhook_error", err.message);
    return res.status(500).json({ error: "Webhook processing failed." });
  }
});

// 4) POST /api/admin/orders/:id/mark-paid (Verified App Owner only)
app.post("/api/admin/orders/:id/mark-paid", async (req, res) => {
  try {
    const authHeader = String(req.header("Authorization") || "");
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ error: "Missing Bearer ID token." });
    }
    const idToken = authHeader.slice(7).trim();
    const decoded = await admin.auth().verifyIdToken(idToken);
    if (!decoded.email_verified || String(decoded.email || "").toLowerCase() !== OWNER_EMAIL) {
      return res.status(403).json({ error: "Owner access required." });
    }

    const orderId = String(req.params.id || "").trim();
    const referenceId = String(req.body?.referenceId || "").trim();
    const note = `OWNER_OVERRIDE: ${String(req.body?.note || "Manually verified").slice(0, 220)}`;

    const result = await creditOrderAtomically({
      orderId,
      referenceId,
      provider: String(req.body?.provider || "OWNER").toUpperCase(),
      actorUid: decoded.uid,
      note,
    });

    return res.json({ ok: true, status: "paid", ...result });
  } catch (err) {
    console.error("admin_mark_paid_error", err.message);
    return res.status(500).json({ error: "Unable to mark order paid." });
  }
});

// 5) POST /api/livekit/token (Verified Firebase user only — mints short-lived LiveKit voice token)
// Set LIVEKIT_API_KEY and LIVEKIT_API_SECRET as Cloud Functions env vars / secrets.
// NEVER hardcode LiveKit secrets in source code or Android APK!
function toBase64Url(input) {
  return Buffer.from(input)
    .toString("base64")
    .replace(/=/g, "")
    .replace(/\+/g, "-")
    .replace(/\//g, "_");
}

function signLiveKitAccessToken({ apiKey, apiSecret, identity, name, roomName, ttlSeconds = 7200 }) {
  const nowSec = Math.floor(Date.now() / 1000);
  const header = toBase64Url(JSON.stringify({ alg: "HS256", typ: "JWT" }));
  const payload = toBase64Url(
    JSON.stringify({
      iss: apiKey,
      sub: identity,
      name: String(name || identity).slice(0, 64),
      nbf: nowSec - 10,
      exp: nowSec + ttlSeconds,
      video: {
        roomJoin: true,
        room: roomName,
        canPublish: true,
        canSubscribe: true,
        canPublishData: true,
      },
    })
  );
  const sigInput = `${header}.${payload}`;
  const signature = crypto
    .createHmac("sha256", apiSecret)
    .update(sigInput)
    .digest("base64")
    .replace(/=/g, "")
    .replace(/\+/g, "-")
    .replace(/\//g, "_");
  return `${sigInput}.${signature}`;
}

app.post("/api/livekit/token", async (req, res) => {
  try {
    const authHeader = String(req.header("Authorization") || "");
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ error: "Missing Firebase Bearer ID token." });
    }
    const idToken = authHeader.slice(7).trim();
    const decoded = await admin.auth().verifyIdToken(idToken);
    if (!decoded || !decoded.uid) {
      return res.status(401).json({ error: "Invalid Firebase ID token." });
    }

    const roomId = String(req.body?.roomId || "").trim().replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 80);
    if (!roomId) {
      return res.status(400).json({ error: "Valid roomId is required." });
    }

    // Part 8 #25: Enforce user ban / disable & room close / block strictly on the server (App Owner bypasses room blocks)
    const appOwnerUid = await resolveAppOwnerUid();
    const isActorAppOwner =
      (appOwnerUid && decoded.uid === appOwnerUid) ||
      (String(decoded.email || "").toLowerCase() === OWNER_EMAIL && decoded.email_verified === true);

    if (!isActorAppOwner) {
      const userSnap = await db.collection("users").doc(decoded.uid).get();
      if (userSnap.exists) {
        const u = userSnap.data() || {};
        const nowMs = Date.now();
        const banStatus = String(u.banStatus || "NONE").toUpperCase();
        const banUntilMs = Number(u.banUntilMs || 0);
        const isTimedActive = banUntilMs > nowMs && banStatus !== "NONE" && banStatus !== "CHAT_BAN";
        const isPermBan = banStatus === "PERMANENT";
        const isDisabled = u.disabled === true;
        if (isDisabled || isPermBan || isTimedActive) {
          return res.status(403).json({
            error: "USER_BANNED",
            message: isDisabled
              ? "Your account has been disabled by the App Owner."
              : (u.banReason || "Your account is currently banned."),
            banUntilMs,
          });
        }
      }
      const roomSnap = await db.collection("rooms").doc(roomId).get();
      if (roomSnap.exists) {
        const r = roomSnap.data() || {};
        const nowMs = Date.now();
        const isClosed = r.closedByOwner === true;
        const isBlocked = r.blockedPermanently === true || Number(r.blockedUntilMs || 0) > nowMs;
        if (isClosed || isBlocked) {
          return res.status(403).json({
            error: "ROOM_BLOCKED",
            message: isClosed
              ? "This room was closed by the App Owner."
              : "This room is currently blocked by the App Owner.",
            blockedUntilMs: Number(r.blockedUntilMs || 0),
          });
        }
      }
    }

    const apiKey = process.env.LIVEKIT_API_KEY || "";
    const apiSecret = process.env.LIVEKIT_API_SECRET || "";
    if (!apiKey || !apiSecret) {
      return res.status(503).json({
        error: "LIVEKIT_SECRETS_MISSING",
        message: "Set LIVEKIT_API_KEY and LIVEKIT_API_SECRET in Firebase Cloud Functions environment variables.",
      });
    }

    let configuredUrl = process.env.LIVEKIT_URL || "wss://zyro-awv091qv.livekit.cloud";
    try {
      const cfgSnap = await db.collection("appConfig").doc("owner").get();
      const dbUrl = cfgSnap.exists ? String(cfgSnap.data()?.livekitUrl || "").trim() : "";
      if (dbUrl.startsWith("wss://")) configuredUrl = dbUrl;
    } catch (_e) {
      // Fall back to env/default URL
    }

    const displayName = String(req.body?.displayName || decoded.name || "ZYRO User").trim().slice(0, 40);
    const livekitRoomName = roomId.startsWith("ludo_") ? `zyro_${roomId}` : `zyro_room_${roomId}`;
    const token = signLiveKitAccessToken({
      apiKey,
      apiSecret,
      identity: decoded.uid,
      name: displayName,
      roomName: livekitRoomName,
      ttlSeconds: 7200,
    });

    return res.json({
      token,
      url: configuredUrl,
      roomName: livekitRoomName,
      identity: decoded.uid,
    });
  } catch (err) {
    console.error("livekit_token_error", err.message);
    return res.status(500).json({ error: "Unable to mint LiveKit token." });
  }
});

// 6) POST /api/gifts/send (Server-authoritative gift send + return strictly < totalCost)
function rollServerGiftReturn(totalCost, maxReturnPct) {
  if (totalCost < 100 || totalCost <= 1) return { returnGold: 0, rare: false };
  const safeMaxPct = Math.min(95, Math.max(10, Math.floor(Number(maxReturnPct || 85))));
  const maxAllowed = Math.max(1, Math.min(totalCost - 1, Math.floor((totalCost * safeMaxPct) / 100)));
  const roll = crypto.randomInt(0, 100);
  let pct = 1;
  if (roll < 62) {
    pct = crypto.randomInt(1, Math.max(2, Math.min(19, safeMaxPct + 1)));
  } else if (roll < 90) {
    const lo = Math.min(19, safeMaxPct);
    pct = crypto.randomInt(lo, Math.max(lo + 1, Math.min(46, safeMaxPct + 1)));
  } else if (roll < 98) {
    const lo = Math.min(46, safeMaxPct);
    pct = crypto.randomInt(lo, Math.max(lo + 1, Math.min(71, safeMaxPct + 1)));
  } else {
    const lo = Math.min(71, safeMaxPct);
    pct = crypto.randomInt(lo, Math.max(lo + 1, safeMaxPct + 1));
  }
  const returned = Math.max(1, Math.min(maxAllowed, Math.floor((totalCost * pct) / 100)));
  return { returnGold: returned, rare: pct >= 71 };
}

app.post("/api/gifts/send", async (req, res) => {
  try {
    const authHeader = String(req.header("Authorization") || "");
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ error: "Missing Firebase Bearer ID token." });
    }
    const decoded = await admin.auth().verifyIdToken(authHeader.slice(7).trim());
    const senderUid = decoded.uid;
    const {
      eventId,
      roomId,
      giftId,
      giftName,
      unitCost,
      quantity = 1,
      receiverUid = "",
      receiverName = "Host",
    } = req.body || {};

    const cleanEventId = String(eventId || "").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 120);
    const cleanRoomId = String(roomId || "").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 120);
    const safeUnit = Math.max(0, Math.floor(Number(unitCost || 0)));
    const safeQty = Math.min(99, Math.max(1, Math.floor(Number(quantity || 1))));
    const totalCost = safeUnit * safeQty;
    if (!cleanEventId || !cleanRoomId) {
      return res.status(400).json({ error: "eventId and roomId are required." });
    }

    const cfgSnap = await db.collection("appConfig").doc("owner").get();
    const maxReturnPct = cfgSnap.exists ? Number(cfgSnap.data()?.maxGiftReturnPct || 85) : 85;
    const eventRef = db.collection("giftEvents").doc(cleanEventId);
    const senderRef = db.collection("users").doc(senderUid);
    const isSelf = !receiverUid || receiverUid === senderUid;
    const recRef = isSelf ? senderRef : db.collection("users").doc(String(receiverUid));

    const result = await db.runTransaction(async (tx) => {
      const existing = await tx.get(eventRef);
      if (existing.exists) {
        return { duplicate: true, event: existing.data() };
      }
      const senderSnap = await tx.get(senderRef);
      if (!senderSnap.exists) throw new Error("SENDER_NOT_FOUND");
      const liveGold = Number(senderSnap.data()?.goldCoins || 0);
      if (liveGold < totalCost) throw new Error("INSUFFICIENT_COINS");

      const { returnGold, rare } = totalCost > 1 ? rollServerGiftReturn(totalCost, maxReturnPct) : { returnGold: 0, rare: false };
      const charmAdded = totalCost > 0 ? Math.max(1, Math.floor(totalCost / 5)) : 0;
      const vipPtsAdded = Math.floor(totalCost / 100);
      const nextSenderGold = liveGold - totalCost + (isSelf ? returnGold : 0);

      tx.update(senderRef, {
        goldCoins: nextSenderGold,
        chancePoints: Number(senderSnap.data()?.chancePoints || 0) + (isSelf ? charmAdded : 0),
        vipPoints: Number(senderSnap.data()?.vipPoints || 0) + vipPtsAdded,
        updatedAt: FieldValue.serverTimestamp(),
      });
      if (!isSelf && (returnGold > 0 || charmAdded > 0)) {
        const recSnap = await tx.get(recRef);
        if (recSnap.exists) {
          tx.update(recRef, {
            goldCoins: Number(recSnap.data()?.goldCoins || 0) + returnGold,
            chancePoints: Number(recSnap.data()?.chancePoints || 0) + charmAdded,
            updatedAt: FieldValue.serverTimestamp(),
          });
        }
      }
      const eventDoc = {
        eventId: cleanEventId,
        roomId: cleanRoomId,
        senderUid,
        receiverUid: isSelf ? senderUid : String(receiverUid),
        receiverName: String(receiverName).slice(0, 40),
        giftId: String(giftId || "").slice(0, 64),
        giftName: String(giftName || "").slice(0, 50),
        quantity: safeQty,
        coinCost: totalCost,
        charmAdded,
        returnGold,
        rareReturn: rare,
        createdAtMs: Date.now(),
        createdAt: FieldValue.serverTimestamp(),
      };
      tx.set(eventRef, eventDoc);
      return { duplicate: false, event: eventDoc, senderGold: nextSenderGold };
    });
    return res.json({ ok: true, ...result });
  } catch (err) {
    if (err.message === "INSUFFICIENT_COINS") {
      return res.status(409).json({ error: "Insufficient Coins." });
    }
    console.error("gift_send_error", err.message);
    return res.status(500).json({ error: "Unable to process gift send." });
  }
});

// App Owner Immunity helper (Part 4 #16) — always checked by UID or verified owner email
async function resolveAppOwnerUid() {
  try {
    const snap = await db.collection("appConfig").doc("owner").get();
    if (snap.exists && snap.data()?.ownerUid) {
      return String(snap.data().ownerUid);
    }
  } catch (_err) {
    // Fallback to Auth lookup below
  }
  try {
    const ownerUser = await admin.auth().getUserByEmail(OWNER_EMAIL);
    return ownerUser?.uid || "";
  } catch (_err) {
    return "";
  }
}

app.post("/rooms/moderate-check", async (req, res) => {
  try {
    const authHeader = String(req.headers.authorization || "");
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ error: "Missing auth token." });
    }
    const idToken = authHeader.slice(7).trim();
    const decoded = await admin.auth().verifyIdToken(idToken);
    const { roomId, targetUid, action } = req.body || {};
    if (!roomId || !targetUid || !action) {
      return res.status(400).json({ error: "roomId, targetUid, and action are required." });
    }
    const appOwnerUid = await resolveAppOwnerUid();
    if (appOwnerUid && String(targetUid) === appOwnerUid) {
      return res.status(403).json({ error: "App owner cannot be muted or removed" });
    }
    const roomSnap = await db.collection("rooms").doc(String(roomId)).get();
    if (!roomSnap.exists) {
      return res.status(404).json({ error: "Room not found." });
    }
    const room = roomSnap.data() || {};
    if (String(targetUid) === String(room.ownerUid || "")) {
      return res.status(403).json({ error: "Room Owner cannot be muted or removed" });
    }
    const actorUid = decoded.uid;
    const isActorAppOwner = (appOwnerUid && actorUid === appOwnerUid) ||
      (decoded.email === OWNER_EMAIL && decoded.email_verified === true);
    const isActorController = isActorAppOwner ||
      actorUid === room.ownerUid ||
      (Array.isArray(room.roomCoLeaderUids) && room.roomCoLeaderUids.includes(actorUid)) ||
      (Array.isArray(room.roomAdminUids) && room.roomAdminUids.includes(actorUid));
    if (!isActorController) {
      return res.status(403).json({ error: "Only Room Owner, Co-Leader, or Admin can perform moderation actions." });
    }
    return res.json({ ok: true, allowed: true });
  } catch (err) {
    console.error("moderate_check_error", err.message);
    return res.status(500).json({ error: "Unable to verify moderation permission." });
  }
});

// 7) POST /api/destiny/draw (Part 7 #23 — server-only Destiny Chosen draw using secret eventSecrets/destinyChosen)
app.post("/api/destiny/draw", async (req, res) => {
  try {
    const authHeader = String(req.header("Authorization") || "");
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ error: "Missing Firebase Bearer ID token." });
    }
    const decoded = await admin.auth().verifyIdToken(authHeader.slice(7).trim());
    const uid = decoded.uid;
    const drawCount = Math.min(10, Math.max(1, Math.floor(Number(req.body?.count || 1))));

    const secretRef = db.collection("eventSecrets").doc("destinyChosen");
    const cfgRef = db.collection("eventConfig").doc("destinyChosen");
    const progressRef = db.collection("destinyProgress").doc(uid);

    const result = await db.runTransaction(async (tx) => {
      const [cfgSnap, secretSnap, progSnap] = await Promise.all([
        tx.get(cfgRef),
        tx.get(secretRef),
        tx.get(progressRef),
      ]);
      const cfg = cfgSnap.exists ? cfgSnap.data() : {};
      if (!cfg.enabled) {
        throw new Error("EVENT_DISABLED");
      }
      const secret = secretSnap.exists ? secretSnap.data() : {};
      const fortunateNumbers = Array.isArray(secret.fortunateNumbers)
        ? secret.fortunateNumbers.map((n) => Number(n))
        : [];
      const premiumNumbers = Array.isArray(secret.premiumNumbers)
        ? secret.premiumNumbers.map((n) => Number(n))
        : [];
      const poolGold = Math.max(0, Number(cfg.prizePool || 0));

      const prog = progSnap.exists ? progSnap.data() : {};
      const availableDraws = Math.max(0, Number(prog.availableDraws || 0));
      if (availableDraws < drawCount) {
        throw new Error("NO_DRAWS_LEFT");
      }

      const drawnNumbers = [];
      let wins = 0;
      let rewardGold = 0;
      for (let i = 0; i < drawCount; i++) {
        const num = crypto.randomInt(100, 1000);
        drawnNumbers.push(num);
        if (premiumNumbers.includes(num)) {
          wins += 1;
          rewardGold += Math.min(poolGold, Number(cfg.premiumRewardGold || 5000));
        } else if (fortunateNumbers.includes(num)) {
          wins += 1;
          rewardGold += Math.min(poolGold, Number(cfg.fortunateRewardGold || 1000));
        }
      }

      tx.set(
        progressRef,
        {
          uid,
          availableDraws: availableDraws - drawCount,
          totalDraws: Number(prog.totalDraws || 0) + drawCount,
          winsCount: Number(prog.winsCount || 0) + wins,
          lastDrawnNumbers: drawnNumbers,
          pendingRewardGold: Number(prog.pendingRewardGold || 0) + rewardGold,
          updatedAt: FieldValue.serverTimestamp(),
        },
        { merge: true }
      );
      if (rewardGold > 0) {
        tx.set(
          cfgRef,
          { prizePool: Math.max(0, poolGold - rewardGold), updatedAt: FieldValue.serverTimestamp() },
          { merge: true }
        );
      }
      return { drawnNumbers, wins, rewardGold, remainingDraws: availableDraws - drawCount };
    });

    return res.json({ ok: true, ...result });
  } catch (err) {
    if (err.message === "EVENT_DISABLED") {
      return res.status(409).json({ error: "Destiny Chosen event is currently inactive." });
    }
    if (err.message === "NO_DRAWS_LEFT") {
      return res.status(409).json({ error: "No Destiny draws available." });
    }
    console.error("destiny_draw_error", err.message);
    return res.status(500).json({ error: "Unable to complete Destiny draw." });
  }
});

// 8) POST /api/cp/respond (Part 7 #24 — atomic CP accept/reject & mutual divorce on server)
app.post("/api/cp/respond", async (req, res) => {
  try {
    const authHeader = String(req.header("Authorization") || "");
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ error: "Missing Firebase Bearer ID token." });
    }
    const decoded = await admin.auth().verifyIdToken(authHeader.slice(7).trim());
    const actorUid = decoded.uid;
    const requestId = String(req.body?.requestId || "").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 120);
    const accept = req.body?.accept === true;
    if (!requestId) {
      return res.status(400).json({ error: "requestId is required." });
    }

    const reqRef = db.collection("cpRequests").doc(requestId);
    const outcome = await db.runTransaction(async (tx) => {
      const reqSnap = await tx.get(reqRef);
      if (!reqSnap.exists) throw new Error("REQUEST_NOT_FOUND");
      const r = reqSnap.data() || {};
      if (String(r.toUid || "") !== actorUid) throw new Error("NOT_RECIPIENT");
      if (String(r.status || "") !== "PENDING") throw new Error("ALREADY_PROCESSED");

      const fromRef = db.collection("users").doc(String(r.fromUid));
      const toRef = db.collection("users").doc(String(r.toUid));
      const fromPubRef = db.collection("publicProfiles").doc(String(r.fromUid));
      const toPubRef = db.collection("publicProfiles").doc(String(r.toUid));
      const [fromSnap, toSnap] = await Promise.all([tx.get(fromRef), tx.get(toRef)]);
      if (!fromSnap.exists || !toSnap.exists) throw new Error("USER_NOT_FOUND");
      const fromData = fromSnap.data() || {};
      const toData = toSnap.data() || {};
      const kind = String(r.kind || "CP_REQUEST").toUpperCase();
      const ringItemId = String(r.ringItemId || "");
      const ringName = String(r.ringName || "CP Ring");
      const ringCharm = Math.max(0, Number(r.ringCharm || 0));

      const bp = parseBackpackMap(fromData.backpackEntries);
      if (!accept) {
        if (kind === "CP_REQUEST" && ringItemId) {
          bp.set(ringItemId, (bp.get(ringItemId) || 0) + 1);
          tx.update(fromRef, {
            backpackEntries: encodeBackpackMap(bp),
            updatedAt: FieldValue.serverTimestamp(),
          });
        }
        tx.update(reqRef, {
          status: "REJECTED",
          resolvedAtMs: Date.now(),
          updatedAt: FieldValue.serverTimestamp(),
        });
        return { status: "REJECTED", kind };
      }

      if (kind === "DIVORCE_REQUEST") {
        tx.update(fromRef, {
          cpPartnerZyroId: "",
          cpPartnerName: "",
          cpRingName: "",
          updatedAt: FieldValue.serverTimestamp(),
        });
        tx.update(toRef, {
          cpPartnerZyroId: "",
          cpPartnerName: "",
          cpRingName: "",
          updatedAt: FieldValue.serverTimestamp(),
        });
        tx.set(fromPubRef, { cpPartnerName: "", cpRingName: "", updatedAt: FieldValue.serverTimestamp() }, { merge: true });
        tx.set(toPubRef, { cpPartnerName: "", cpRingName: "", updatedAt: FieldValue.serverTimestamp() }, { merge: true });
        tx.update(reqRef, { status: "ACCEPTED", resolvedAtMs: Date.now(), updatedAt: FieldValue.serverTimestamp() });
        return { status: "ACCEPTED", kind };
      }

      // CP_REQUEST accept: block double CP & consume ring once + grant Charm once
      if (String(fromData.cpPartnerZyroId || "") || String(toData.cpPartnerZyroId || "")) {
        throw new Error("ALREADY_HAS_CP");
      }
      if (ringItemId && (bp.get(ringItemId) || 0) > 0) {
        const nextQty = (bp.get(ringItemId) || 0) - 1;
        if (nextQty <= 0) bp.delete(ringItemId);
        else bp.set(ringItemId, nextQty);
      }
      tx.update(fromRef, {
        backpackEntries: encodeBackpackMap(bp),
        cpPartnerZyroId: String(toData.zyroId || ""),
        cpPartnerName: String(toData.displayName || "").slice(0, 40),
        cpRingName: ringName.slice(0, 40),
        chancePoints: Number(fromData.chancePoints || 0) + ringCharm,
        updatedAt: FieldValue.serverTimestamp(),
      });
      tx.update(toRef, {
        cpPartnerZyroId: String(fromData.zyroId || ""),
        cpPartnerName: String(fromData.displayName || "").slice(0, 40),
        cpRingName: ringName.slice(0, 40),
        chancePoints: Number(toData.chancePoints || 0) + ringCharm,
        updatedAt: FieldValue.serverTimestamp(),
      });
      tx.set(
        fromPubRef,
        { cpPartnerName: String(toData.displayName || "").slice(0, 40), cpRingName: ringName.slice(0, 40), updatedAt: FieldValue.serverTimestamp() },
        { merge: true }
      );
      tx.set(
        toPubRef,
        { cpPartnerName: String(fromData.displayName || "").slice(0, 40), cpRingName: ringName.slice(0, 40), updatedAt: FieldValue.serverTimestamp() },
        { merge: true }
      );
      tx.update(reqRef, { status: "ACCEPTED", resolvedAtMs: Date.now(), updatedAt: FieldValue.serverTimestamp() });
      return { status: "ACCEPTED", kind, charmGranted: ringCharm };
    });

    return res.json({ ok: true, ...outcome });
  } catch (err) {
    const codeMap = {
      REQUEST_NOT_FOUND: 404,
      NOT_RECIPIENT: 403,
      ALREADY_PROCESSED: 409,
      ALREADY_HAS_CP: 409,
      USER_NOT_FOUND: 404,
    };
    const status = codeMap[err.message] || 500;
    return res.status(status).json({ error: err.message || "Unable to process CP request." });
  }
});

// 9) ZYRO Royal Ludo — Server-Authoritative Multiplayer Engine (Section 32)
// Token progress representation:
//   -1 = in Home Yard
//    0 = Start square (global track offset per color)
//  1..50 = Main shared outer track (52 total cells, 0..51)
// 51..56 = Color's private Home Column
//   57 = Center Finish (Home Goal — exact roll required!)
const LUDO_START_OFFSETS = { RED: 0, GREEN: 13, YELLOW: 26, BLUE: 39 };
const LUDO_SAFE_GLOBAL = new Set([0, 8, 13, 21, 26, 34, 39, 47]); // 4 start + 4 star squares
const LUDO_TURN_MS = 15_000;

function ludoGlobalTrackIndex(color, progress) {
  if (progress < 0 || progress > 50) return -1;
  const offset = LUDO_START_OFFSETS[color];
  if (offset === undefined) return -1;
  return (offset + progress) % 52;
}

function ludoCanMoveToken(progress, diceValue) {
  if (diceValue < 1 || diceValue > 6) return false;
  if (progress === -1) return diceValue === 6;
  if (progress >= 57) return false;
  return progress + diceValue <= 57;
}

function ludoValidTokenIndices(tokens, diceValue) {
  const out = [];
  for (let i = 0; i < 4; i++) {
    if (ludoCanMoveToken(Number(tokens[i] ?? -1), diceValue)) out.push(i);
  }
  return out;
}

function ludoActiveOrder(match) {
  const removed = new Set(Array.isArray(match.removedUids) ? match.removedUids : []);
  const winners = new Set(Array.isArray(match.winners) ? match.winners : []);
  return (Array.isArray(match.playerUids) ? match.playerUids : []).filter(
    (uid) => !removed.has(uid) && !winners.has(uid)
  );
}

function ludoNextTurnUid(match, currentUid) {
  const all = Array.isArray(match.playerUids) ? match.playerUids : [];
  if (all.length === 0) return "";
  const activeSet = new Set(ludoActiveOrder(match));
  if (activeSet.size === 0) return "";
  const curIdx = all.indexOf(currentUid);
  for (let step = 1; step <= all.length; step++) {
    const candidate = all[(curIdx + step) % all.length];
    if (activeSet.has(candidate)) return candidate;
  }
  return [...activeSet][0] || "";
}

function ludoCheckGameOver(match, nextWinners, nextRemoved) {
  const all = Array.isArray(match.playerUids) ? match.playerUids : [];
  const remaining = all.filter((u) => !nextWinners.includes(u) && !nextRemoved.includes(u));
  if (all.length <= 2) {
    if (nextWinners.length >= 1 || remaining.length <= 1) {
      const finalRanks = [...nextWinners];
      for (const u of remaining) {
        if (!finalRanks.includes(u)) finalRanks.push(u);
      }
      return { finished: true, rankings: finalRanks };
    }
  } else {
    if (remaining.length <= 1) {
      const finalRanks = [...nextWinners];
      for (const u of remaining) {
        if (!finalRanks.includes(u)) finalRanks.push(u);
      }
      return { finished: true, rankings: finalRanks };
    }
  }
  return { finished: false, rankings: nextWinners };
}

function ludoApplyMoveInternal(match, actorUid, tokenIndex, diceValue) {
  const seats = Array.isArray(match.seats) ? match.seats.map((s) => ({ ...s })) : [];
  const seat = seats.find((s) => s.uid === actorUid);
  if (!seat) throw new Error("NOT_IN_MATCH");
  const tokens = Array.isArray(seat.tokens) ? seat.tokens.map((t) => Number(t)) : [-1, -1, -1, -1];
  const curPos = tokens[tokenIndex];
  if (!ludoCanMoveToken(curPos, diceValue)) throw new Error("INVALID_MOVE");

  const nextPos = curPos === -1 ? 0 : curPos + diceValue;
  tokens[tokenIndex] = nextPos;
  seat.tokens = tokens;

  let captured = false;
  let capturedColor = "";
  let capturedUid = "";
  if (nextPos >= 0 && nextPos <= 50) {
    const destGlobal = ludoGlobalTrackIndex(seat.color, nextPos);
    if (!LUDO_SAFE_GLOBAL.has(destGlobal)) {
      const oppMatches = [];
      for (const other of seats) {
        if (other.uid === actorUid) continue;
        const otherTokens = Array.isArray(other.tokens) ? other.tokens.map((t) => Number(t)) : [-1, -1, -1, -1];
        otherTokens.forEach((op, oIdx) => {
          if (op >= 0 && op <= 50 && ludoGlobalTrackIndex(other.color, op) === destGlobal) {
            oppMatches.push({ other, oIdx });
          }
        });
      }
      // Rule: Landing on a SINGLE opponent token outside a safe square sends it home and grants extra roll
      if (oppMatches.length === 1) {
        const { other, oIdx } = oppMatches[0];
        const nextOtherTokens = [...other.tokens];
        nextOtherTokens[oIdx] = -1;
        other.tokens = nextOtherTokens;
        captured = true;
        capturedColor = other.color;
        capturedUid = other.uid;
      }
    }
  }

  const reachedHome = nextPos === 57;
  const allHome = tokens.every((t) => t === 57);
  const nextWinners = Array.isArray(match.winners) ? [...match.winners] : [];
  if (allHome && !nextWinners.includes(actorUid)) {
    nextWinners.push(actorUid);
  }
  const nextRemoved = Array.isArray(match.removedUids) ? [...match.removedUids] : [];
  const endState = ludoCheckGameOver({ ...match, winners: nextWinners, removedUids: nextRemoved }, nextWinners, nextRemoved);

  const extraRoll = !allHome && (diceValue === 6 || captured || reachedHome);
  const nextTurnUid = endState.finished
    ? ""
    : extraRoll
    ? actorUid
    : ludoNextTurnUid({ ...match, winners: nextWinners, removedUids: nextRemoved }, actorUid);

  return {
    seats,
    winners: endState.rankings,
    status: endState.finished ? "FINISHED" : "ACTIVE",
    currentTurnUid: nextTurnUid,
    diceValue: 0,
    awaitingMove: false,
    consecutiveSixes: extraRoll && diceValue === 6 ? Number(match.consecutiveSixes || 0) : 0,
    captured,
    capturedColor,
    capturedUid,
    reachedHome,
    extraRoll,
    finished: endState.finished,
    movedFrom: curPos,
    movedTo: nextPos,
    movedColor: seat.color,
  };
}

function ludoWriteHistory(tx, matchId, match, finalRankings, seats) {
  const nowMs = Date.now();
  for (const s of seats) {
    if (!s.uid) continue;
    const rankIdx = finalRankings.indexOf(s.uid);
    const histRef = db.collection("ludoHistory").doc(s.uid).collection("matches").doc(matchId);
    tx.set(histRef, {
      matchId,
      roomCode: match.roomCode || "",
      rank: rankIdx >= 0 ? rankIdx + 1 : seats.length,
      playerCount: seats.length,
      color: s.color || "",
      opponents: seats.filter((o) => o.uid !== s.uid).map((o) => ({ uid: o.uid, name: o.name || "Player", dpUri: o.dpUri || "" })),
      finishedAtMs: nowMs,
      finishedAt: FieldValue.serverTimestamp(),
    });
  }
}

app.post("/api/ludo/roll", async (req, res) => {
  try {
    const authHeader = String(req.header("Authorization") || "");
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ error: "Missing Firebase Bearer ID token." });
    }
    const decoded = await admin.auth().verifyIdToken(authHeader.slice(7).trim());
    const uid = decoded.uid;
    const matchId = String(req.body?.matchId || "").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 120);
    const expectedMove = Number(req.body?.expectedMoveNumber);
    if (!matchId) return res.status(400).json({ error: "matchId is required." });

    const matchRef = db.collection("ludoMatches").doc(matchId);
    const result = await db.runTransaction(async (tx) => {
      const snap = await tx.get(matchRef);
      if (!snap.exists) throw new Error("MATCH_NOT_FOUND");
      const m = snap.data() || {};
      if (m.status !== "ACTIVE") throw new Error("MATCH_NOT_ACTIVE");
      if (m.currentTurnUid !== uid) throw new Error("NOT_YOUR_TURN");
      if (m.awaitingMove === true) throw new Error("MOVE_REQUIRED");
      if (!Number.isNaN(expectedMove) && Number(m.moveNumber || 0) !== expectedMove) {
        return { duplicate: true, diceValue: m.diceValue, moveNumber: m.moveNumber };
      }

      const roll = crypto.randomInt(1, 7);
      const prevSixes = Number(m.consecutiveSixes || 0);
      const nextSixes = roll === 6 ? prevSixes + 1 : 0;
      const moveNumber = Number(m.moveNumber || 0) + 1;
      const seats = Array.isArray(m.seats) ? m.seats : [];
      const mySeat = seats.find((s) => s.uid === uid);
      const tokens = mySeat && Array.isArray(mySeat.tokens) ? mySeat.tokens : [-1, -1, -1, -1];
      const nowMs = Date.now();

      // Rule: Three 6s in a row cancel the third and pass the turn
      if (nextSixes >= 3) {
        const nextUid = ludoNextTurnUid(m, uid);
        tx.update(matchRef, {
          diceValue: roll,
          consecutiveSixes: 0,
          awaitingMove: false,
          currentTurnUid: nextUid,
          moveNumber,
          turnDeadlineMs: nowMs + LUDO_TURN_MS,
          lastEvent: "THREE_SIXES_CANCELLED",
          lastEventUid: uid,
          updatedAt: FieldValue.serverTimestamp(),
        });
        return { diceValue: roll, threeSixes: true, validMoves: [], moveNumber, nextTurnUid: nextUid };
      }

      const validMoves = ludoValidTokenIndices(tokens, roll);
      if (validMoves.length === 0) {
        const nextUid = ludoNextTurnUid(m, uid);
        tx.update(matchRef, {
          diceValue: roll,
          consecutiveSixes: 0,
          awaitingMove: false,
          currentTurnUid: nextUid,
          moveNumber,
          turnDeadlineMs: nowMs + LUDO_TURN_MS,
          lastEvent: "NO_VALID_MOVE",
          lastEventUid: uid,
          updatedAt: FieldValue.serverTimestamp(),
        });
        return { diceValue: roll, validMoves: [], autoPassed: true, moveNumber, nextTurnUid: nextUid };
      }

      tx.update(matchRef, {
        diceValue: roll,
        consecutiveSixes: nextSixes,
        awaitingMove: true,
        moveNumber,
        turnDeadlineMs: nowMs + LUDO_TURN_MS,
        lastEvent: `ROLLED_${roll}`,
        lastEventUid: uid,
        updatedAt: FieldValue.serverTimestamp(),
      });
      return { diceValue: roll, validMoves, moveNumber, nextTurnUid: uid };
    });

    return res.json({ ok: true, ...result });
  } catch (err) {
    const map = { MATCH_NOT_FOUND: 404, MATCH_NOT_ACTIVE: 409, NOT_YOUR_TURN: 403, MOVE_REQUIRED: 409 };
    return res.status(map[err.message] || 500).json({ error: err.message || "Roll failed." });
  }
});

app.post("/api/ludo/move", async (req, res) => {
  try {
    const authHeader = String(req.header("Authorization") || "");
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ error: "Missing Firebase Bearer ID token." });
    }
    const decoded = await admin.auth().verifyIdToken(authHeader.slice(7).trim());
    const uid = decoded.uid;
    const matchId = String(req.body?.matchId || "").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 120);
    const tokenIndex = Math.floor(Number(req.body?.tokenIndex));
    const expectedMove = Number(req.body?.expectedMoveNumber);
    if (!matchId || tokenIndex < 0 || tokenIndex > 3 || Number.isNaN(tokenIndex)) {
      return res.status(400).json({ error: "matchId and tokenIndex (0-3) are required." });
    }

    const matchRef = db.collection("ludoMatches").doc(matchId);
    const outcome = await db.runTransaction(async (tx) => {
      const snap = await tx.get(matchRef);
      if (!snap.exists) throw new Error("MATCH_NOT_FOUND");
      const m = snap.data() || {};
      if (m.status !== "ACTIVE") throw new Error("MATCH_NOT_ACTIVE");
      if (m.currentTurnUid !== uid) throw new Error("NOT_YOUR_TURN");
      if (m.awaitingMove !== true || Number(m.diceValue || 0) < 1) throw new Error("ROLL_REQUIRED");
      if (!Number.isNaN(expectedMove) && Number(m.moveNumber || 0) !== expectedMove) {
        return { duplicate: true, moveNumber: m.moveNumber };
      }

      const applied = ludoApplyMoveInternal(m, uid, tokenIndex, Number(m.diceValue));
      const moveNumber = Number(m.moveNumber || 0) + 1;
      const nowMs = Date.now();
      const eventLabel = applied.finished
        ? "MATCH_FINISHED"
        : applied.captured
        ? "CAPTURE"
        : applied.reachedHome
        ? "REACHED_HOME"
        : applied.extraRoll
        ? "EXTRA_ROLL"
        : "MOVED";

      tx.update(matchRef, {
        seats: applied.seats,
        winners: applied.winners,
        status: applied.status,
        currentTurnUid: applied.currentTurnUid,
        diceValue: applied.diceValue,
        awaitingMove: applied.awaitingMove,
        consecutiveSixes: applied.consecutiveSixes,
        moveNumber,
        turnDeadlineMs: applied.finished ? 0 : nowMs + LUDO_TURN_MS,
        lastEvent: eventLabel,
        lastEventUid: uid,
        lastMovedFrom: applied.movedFrom,
        lastMovedTo: applied.movedTo,
        lastMovedColor: applied.movedColor,
        updatedAt: FieldValue.serverTimestamp(),
      });
      if (applied.finished) {
        ludoWriteHistory(tx, matchId, m, applied.winners, applied.seats);
      }
      return { moveNumber, ...applied };
    });

    return res.json({ ok: true, ...outcome });
  } catch (err) {
    const map = { MATCH_NOT_FOUND: 404, MATCH_NOT_ACTIVE: 409, NOT_YOUR_TURN: 403, ROLL_REQUIRED: 409, INVALID_MOVE: 400 };
    return res.status(map[err.message] || 500).json({ error: err.message || "Move failed." });
  }
});

app.post("/api/ludo/timeout", async (req, res) => {
  try {
    const authHeader = String(req.header("Authorization") || "");
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({ error: "Missing Firebase Bearer ID token." });
    }
    const decoded = await admin.auth().verifyIdToken(authHeader.slice(7).trim());
    const matchId = String(req.body?.matchId || "").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 120);
    if (!matchId) return res.status(400).json({ error: "matchId is required." });

    const matchRef = db.collection("ludoMatches").doc(matchId);
    const outcome = await db.runTransaction(async (tx) => {
      const snap = await tx.get(matchRef);
      if (!snap.exists) throw new Error("MATCH_NOT_FOUND");
      const m = snap.data() || {};
      if (m.status !== "ACTIVE") return { skipped: true };
      if (!Array.isArray(m.playerUids) || !m.playerUids.includes(decoded.uid)) throw new Error("NOT_IN_MATCH");
      const nowMs = Date.now();
      if (Number(m.turnDeadlineMs || 0) > nowMs) return { skipped: true, remainingMs: Number(m.turnDeadlineMs) - nowMs };

      const turnUid = String(m.currentTurnUid || "");
      const missedMap = { ...(m.missedTurns || {}) };
      const missedCount = Number(missedMap[turnUid] || 0) + 1;
      missedMap[turnUid] = missedCount;

      const nextRemoved = Array.isArray(m.removedUids) ? [...m.removedUids] : [];
      const moveNumber = Number(m.moveNumber || 0) + 1;
      if (missedCount >= 3 && !nextRemoved.includes(turnUid)) {
        nextRemoved.push(turnUid);
        const endState = ludoCheckGameOver({ ...m, removedUids: nextRemoved }, Array.isArray(m.winners) ? [...m.winners] : [], nextRemoved);
        const nextUid = endState.finished ? "" : ludoNextTurnUid({ ...m, removedUids: nextRemoved }, turnUid);
        tx.update(matchRef, {
          missedTurns: missedMap,
          removedUids: nextRemoved,
          winners: endState.rankings,
          status: endState.finished ? "FINISHED" : "ACTIVE",
          currentTurnUid: nextUid,
          diceValue: 0,
          awaitingMove: false,
          consecutiveSixes: 0,
          moveNumber,
          turnDeadlineMs: endState.finished ? 0 : nowMs + LUDO_TURN_MS,
          lastEvent: "PLAYER_REMOVED_TIMEOUT",
          lastEventUid: turnUid,
          updatedAt: FieldValue.serverTimestamp(),
        });
        if (endState.finished) {
          ludoWriteHistory(tx, matchId, m, endState.rankings, Array.isArray(m.seats) ? m.seats : []);
        }
        return { removedUid: turnUid, finished: endState.finished };
      }

      // Auto-roll (if needed) and auto-make a valid move on timeout
      const roll = m.awaitingMove && Number(m.diceValue || 0) >= 1 ? Number(m.diceValue) : crypto.randomInt(1, 7);
      const seats = Array.isArray(m.seats) ? m.seats : [];
      const seat = seats.find((s) => s.uid === turnUid);
      const valid = seat ? ludoValidTokenIndices(seat.tokens || [-1, -1, -1, -1], roll) : [];
      if (valid.length === 0) {
        const nextUid = ludoNextTurnUid(m, turnUid);
        tx.update(matchRef, {
          missedTurns: missedMap,
          diceValue: roll,
          awaitingMove: false,
          consecutiveSixes: 0,
          currentTurnUid: nextUid,
          moveNumber,
          turnDeadlineMs: nowMs + LUDO_TURN_MS,
          lastEvent: "TIMEOUT_AUTO_PASS",
          lastEventUid: turnUid,
          updatedAt: FieldValue.serverTimestamp(),
        });
        return { autoPassed: true, diceValue: roll };
      }

      const applied = ludoApplyMoveInternal(m, turnUid, valid[0], roll);
      tx.update(matchRef, {
        missedTurns: missedMap,
        seats: applied.seats,
        winners: applied.winners,
        status: applied.status,
        currentTurnUid: applied.currentTurnUid,
        diceValue: applied.diceValue,
        awaitingMove: applied.awaitingMove,
        consecutiveSixes: applied.consecutiveSixes,
        moveNumber,
        turnDeadlineMs: applied.finished ? 0 : nowMs + LUDO_TURN_MS,
        lastEvent: "TIMEOUT_AUTO_MOVE",
        lastEventUid: turnUid,
        updatedAt: FieldValue.serverTimestamp(),
      });
      if (applied.finished) {
        ludoWriteHistory(tx, matchId, m, applied.winners, applied.seats);
      }
      return { autoMoved: true, diceValue: roll, tokenIndex: valid[0], finished: applied.finished };
    });

    return res.json({ ok: true, ...outcome });
  } catch (err) {
    return res.status(500).json({ error: err.message || "Timeout handler failed." });
  }
});

// Error handler for CORS denials
app.use((err, _req, res, _next) => {
  if (err && err.message === "CORS_ORIGIN_DENIED") {
    return res.status(403).json({ error: "Origin not allowed." });
  }
  return res.status(500).json({ error: "Server error." });
});

exports.api = onRequest({ region: "asia-south1", maxInstances: 10 }, app);

