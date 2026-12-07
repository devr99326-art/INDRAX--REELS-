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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated requests are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("reels").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("vault_items").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("inbox").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("ai_messages").get()
  );
});

test("UserProfile: owner create, partial update, cross-user denial, and ghost field denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Indradev Kumar",
      handle: "@indradevkumar",
      bio: "Dream Big | Create More",
      email: "indradev@indrax.com",
      postsCount: 2,
      followersCount: 1500,
      followingCount: 120,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Beyond Limits. Beyond Digital.",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );

  // Shadow/ghost field denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastDate(1000),
    })
  );

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
});

test("UserReel: create, list, update, delete, and reject extra id field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reels").doc("reel_1").set({
      userId: ALICE_UID,
      creatorName: "Indradev Kumar",
      creatorHandle: "@indradevkumar",
      caption: "Launching IndraX Reels!",
      hashtags: "#INDRAX #MadeInIndia",
      soundTitle: "Original Sound",
      category: "For You",
      accentHex: "#F5B700",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reels").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reels").doc("reel_1").update({
      likesCount: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Extra @DocumentId `id` field must be rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reels").doc("reel_2").set({
      id: "reel_2",
      userId: ALICE_UID,
      creatorName: "Indradev",
      creatorHandle: "@indradev",
      caption: "Invalid",
      hashtags: "#test",
      soundTitle: "Original Sound",
      category: "For You",
      accentHex: "#F5B700",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user read/delete denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("reels").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("reels").doc("reel_1").delete()
  );
});

test("ReelInteraction, VaultItem, ShopOrder, InboxItem, and AiChatMessage parity checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  // ReelInteraction
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reel_interactions")
      .doc("reel_featured_1")
      .set({
        userId: ALICE_UID,
        reelId: "reel_featured_1",
        title: "Smile always...",
        creatorHandle: "@NanheStar",
        accentHex: "#FF4D8D",
        liked: true,
        saved: true,
        lastComment: "Superb!",
        createdAt: created,
        updatedAt: created,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reel_interactions")
      .doc("reel_featured_1")
      .update({
        liked: false,
        updatedAt: pastDate(1000),
      })
  );

  // VaultItem
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vault_items").doc("v1").set({
      userId: ALICE_UID,
      title: "Launch Roadmap",
      category: "Notes",
      content: "Beyond Limits. Beyond Digital.",
      sizeLabel: "2.4 KB",
      pinned: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vault_items").doc("v1").update({
      pinned: false,
      updatedAt: pastDate(1000),
    })
  );

  // ShopOrder
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").set({
      userId: ALICE_UID,
      productId: "prod_1",
      productName: "IndraX Pro Earbuds",
      priceInr: 2499,
      quantity: 1,
      status: "Confirmed",
      createdAt: created,
      updatedAt: created,
    })
  );

  // InboxItem
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("inbox").doc("msg_1").set({
      userId: ALICE_UID,
      senderName: "INDRAX Team",
      senderHandle: "@IndraxOfficial",
      preview: "Welcome to INDRAX!",
      category: "System",
      read: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("inbox").doc("msg_1").update({
      read: true,
      updatedAt: pastDate(1000),
    })
  );

  // AiChatMessage
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_messages").doc("ai_1").set({
      userId: ALICE_UID,
      role: "user",
      text: "Write a reel script about Made in India tech.",
      mode: "Reel Script",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_messages").doc("ai_future").set({
      userId: ALICE_UID,
      role: "user",
      text: "Future timestamp attack",
      mode: "Chat",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user list denied on all subcollections
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("ai_messages").get()
  );
});
