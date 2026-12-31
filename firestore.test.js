const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "parent_alice_123";
const BOB_UID = "parent_bob_456";
const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validKidPayload(ownerUid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: ownerUid,
    name: "Maya",
    ageGroup: "AGE_7_9",
    avatarKey: "fox",
    colorKey: "teal",
    totalStars: 0,
    dailyStarsEarned: 0,
    dailyGoalStars: 15,
    dailyGoalDate: "2026-12-30",
    currentStreak: 0,
    bestStreak: 0,
    totalSolved: 0,
    totalCorrect: 0,
    gamesPlayed: 0,
    bestBubbleScore: 0,
    lastPlayedDate: "",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validSessionPayload(ownerUid, kidId, overrides = {}) {
  return {
    userId: ownerUid,
    kidId,
    gameType: "MATH_QUEST",
    topic: "ADDITION",
    correctCount: 7,
    totalCount: 8,
    starsEarned: 11,
    score: 700,
    createdAt: new Date(Date.now() - 1000),
    ...overrides,
  };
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user cannot read or write kids or sessions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/kids`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/kids`).doc("kid_1").set(validKidPayload(ALICE_UID))
  );
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/sessions`).get());
});

test("Parent owner can create, list, edit profile, update progress, and delete kid", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const kidsCol = aliceDb.collection(`users/${ALICE_UID}/kids`);

  // Empty subcollection list query succeeds (no existing() access in allow list)
  await assertSucceeds(kidsCol.get());

  // Create valid kid (NO @DocumentId 'id' field)
  await assertSucceeds(kidsCol.doc("kid_maya").set(validKidPayload(ALICE_UID)));

  // Action 1: Profile edit
  await assertSucceeds(
    kidsCol.doc("kid_maya").update({
      name: "Maya S",
      ageGroup: "AGE_10_12",
      avatarKey: "owl",
      colorKey: "amber",
      dailyGoalStars: 25,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Action 2: Progress update
  await assertSucceeds(
    kidsCol.doc("kid_maya").update({
      totalStars: 12,
      dailyStarsEarned: 12,
      dailyGoalDate: "2026-12-30",
      currentStreak: 1,
      bestStreak: 1,
      totalSolved: 8,
      totalCorrect: 7,
      gamesPlayed: 1,
      bestBubbleScore: 0,
      lastPlayedDate: "2026-12-30",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Read back and delete
  await assertSucceeds(kidsCol.doc("kid_maya").get());
  await assertSucceeds(kidsCol.doc("kid_maya").delete());
});

test("Kid rules reject extra ghost fields, @DocumentId id key, bad bounds, and immutable mutation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const kidsCol = aliceDb.collection(`users/${ALICE_UID}/kids`);

  // Reject 'id' field in create payload
  await assertFails(
    kidsCol.doc("kid_bad_id").set({ ...validKidPayload(ALICE_UID), id: "kid_bad_id" })
  );

  // Reject ghost field
  await assertFails(
    kidsCol.doc("kid_ghost").set({ ...validKidPayload(ALICE_UID), isAdmin: true })
  );

  // Reject future timestamp
  await assertFails(
    kidsCol
      .doc("kid_future")
      .set(validKidPayload(ALICE_UID, { updatedAt: new Date(Date.now() + 60000) }))
  );

  // Reject totalCorrect > totalSolved
  await assertFails(
    kidsCol.doc("kid_cheat").set(validKidPayload(ALICE_UID, { totalSolved: 5, totalCorrect: 6 }))
  );

  // Reject mixing profile + progress fields outside action branches
  await assertSucceeds(kidsCol.doc("kid_valid").set(validKidPayload(ALICE_UID)));
  await assertFails(
    kidsCol.doc("kid_valid").update({
      name: "Tamper",
      totalStars: 999,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject changing createdAt
  await assertFails(
    kidsCol.doc("kid_valid").update({
      name: "Maya 2",
      updatedAt: new Date(Date.now() - 100),
      createdAt: new Date(Date.now() - 100),
    })
  );

  // Reject invalid name length / type
  await assertFails(
    kidsCol.doc("kid_valid").update({
      name: "",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user access to another parent's kids and sessions is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection(`users/${BOB_UID}/kids`).doc("kid_bob").set(validKidPayload(BOB_UID));
    await db
      .collection(`users/${BOB_UID}/sessions`)
      .doc("sess_bob")
      .set(validSessionPayload(BOB_UID, "kid_bob"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection(`users/${BOB_UID}/kids`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/kids`).doc("kid_bob").get());
  await assertFails(
    aliceDb
      .collection(`users/${BOB_UID}/kids`)
      .doc("kid_bob")
      .update({ name: "Hijacked", updatedAt: new Date(Date.now() - 100) })
  );
  await assertFails(aliceDb.collection(`users/${BOB_UID}/sessions`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/sessions`).doc("sess_bob").delete());
});

test("Session rules enforce parent kid existence, immutability, and valid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const kidsCol = aliceDb.collection(`users/${ALICE_UID}/kids`);
  const sessionsCol = aliceDb.collection(`users/${ALICE_UID}/sessions`);

  // Orphan session for non-existent kid must fail
  await assertFails(
    sessionsCol.doc("sess_orphan").set(validSessionPayload(ALICE_UID, "missing_kid"))
  );

  // Create kid then valid session
  await assertSucceeds(kidsCol.doc("kid_leo").set(validKidPayload(ALICE_UID, { name: "Leo" })));
  await assertSucceeds(sessionsCol.doc("sess_1").set(validSessionPayload(ALICE_UID, "kid_leo")));

  // List sessions with orderBy matching Kotlin repository query
  await assertSucceeds(sessionsCol.orderBy("createdAt", "desc").limit(60).get());

  // Reject session update (immutable log)
  await assertFails(sessionsCol.doc("sess_1").update({ starsEarned: 150 }));

  // Reject correctCount > totalCount
  await assertFails(
    sessionsCol
      .doc("sess_bad")
      .set(validSessionPayload(ALICE_UID, "kid_leo", { correctCount: 9, totalCount: 8 }))
  );

  // Reject unknown gameType
  await assertFails(
    sessionsCol
      .doc("sess_bad2")
      .set(validSessionPayload(ALICE_UID, "kid_leo", { gameType: "UNKNOWN_GAME" }))
  );

  // Owner can delete session
  await assertSucceeds(sessionsCol.doc("sess_1").delete());
});
