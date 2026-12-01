const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_genie_123";
const BOB_UID = "bob_genie_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, createdAt = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    childName: "Léo",
    avatarId: "hero",
    avatarSkin: 1,
    avatarHair: 0,
    avatarShirt: 2,
    avatarAccessory: "",
    ownedAccessories: [],
    totalStars: 0,
    coins: 0,
    currentStage: 1,
    streakDays: 1,
    niveauIndex: 2,
    activeMode: "enfants",
    soundEnabled: true,
    profileCompleted: true,
    unlockedBadges: [],
    visitedWorlds: [],
    acquiredSkills: [],
    playSeconds: 0,
    createdAt,
    updatedAt: createdAt,
  };
}

function validStagePayload(uid, createdAt = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    mode: "enfants",
    worldId: "chiffres",
    completed: true,
    stars: 3,
    bestScore: 5,
    runs: 1,
    perfect: true,
    adaptiveLevel: 3,
    createdAt,
    updatedAt: createdAt,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: cannot read or write user profiles or stages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("ramasser")
      .set(validStagePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("stages").get()
  );
});

test("Authenticated owner: valid Kotlin profile create, profile update, progress update, and reset succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Action 1: Profile & accessory shop update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      childName: "Lina",
      avatarSkin: 2,
      avatarAccessory: "couronne",
      ownedAccessories: ["couronne"],
      coins: 5,
      soundEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Gameplay progression update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalStars: 6,
      coins: 16,
      currentStage: 3,
      streakDays: 2,
      unlockedBadges: ["premier-pas", "sans-faute"],
      visitedWorlds: ["chiffres"],
      acquiredSkills: ["Compter jusqu’à 10"],
      playSeconds: 120,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Action 3: Parent reset
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalStars: 0,
      coins: 0,
      currentStage: 1,
      streakDays: 0,
      ownedAccessories: [],
      avatarAccessory: "",
      niveauIndex: 0,
      activeMode: "enfants",
      unlockedBadges: [],
      visitedWorlds: [],
      acquiredSkills: [],
      playSeconds: 0,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Authenticated owner: valid stage create, partial update, list, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const stagesRef = aliceDb.collection("users").doc(ALICE_UID).collection("stages");

  // List on empty subcollection must succeed
  await assertSucceeds(stagesRef.get());

  // Create stage progress
  await assertSucceeds(
    stagesRef.doc("ramasser").set(validStagePayload(ALICE_UID, created))
  );

  // Partial update preserving createdAt, userId, mode, worldId
  await assertSucceeds(
    stagesRef.doc("ramasser").update({
      completed: true,
      stars: 3,
      bestScore: 5,
      runs: 2,
      perfect: true,
      adaptiveLevel: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // List populated subcollection
  await assertSucceeds(stagesRef.get());

  // Delete stage (used during Parent Reset)
  await assertSucceeds(stagesRef.doc("ramasser").delete());
});

test("Cross-user isolation: Alice cannot read, list, create, or modify Bob's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("stages")
      .doc("addition")
      .set(validStagePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      childName: "Pirate",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("stages").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("stages").doc("addition").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("stages")
      .doc("addition")
      .update({ stars: 3, updatedAt: new Date(Date.now() - 500) })
  );
});

test("Security & schema validation: reject ghost fields, @DocumentId id, future timestamps, immutable edits, and out-of-bounds values", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Ghost field & forbidden id field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfilePayload(ALICE_UID, created),
      id: ALICE_UID,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfilePayload(ALICE_UID, created),
      isAdmin: true,
    })
  );

  // Tampered future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validProfilePayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // Create valid doc first
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Immutable createdAt change rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Oversized childName rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      childName: "A".repeat(45),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid stage stars (> 3) rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("ramasser")
      .set({
        ...validStagePayload(ALICE_UID, created),
        stars: 5,
      })
  );
});
