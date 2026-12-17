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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, now) {
  return {
    userId: uid,
    username: "gamemaster_" + uid.slice(0, 4),
    displayName: "Game Master",
    avatarIndex: 0,
    mathElo: 1000,
    memoryElo: 1000,
    puzzleElo: 1000,
    strategyElo: 1000,
    totalXp: 0,
    piCoins: 250,
    currentStreak: 0,
    maxStreak: 0,
    totalDuels: 0,
    totalWins: 0,
    dailySolvedCount: 0,
    lastDailyDate: "",
    acceptedTerms: true,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));
  await assertFails(unauthDb.collection("custom_boards").where("publicBoard", "==", true).get());
});

test("Owner can create and partially update profile; cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));

  // Partial update of ELO & XP succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      mathElo: 1014,
      totalXp: 45,
      piCoins: 275,
      totalDuels: 1,
      totalWins: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt change fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ mathElo: 1200 }));
});

test("Match history & quests are strictly owner-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("match_history").doc("m1").set({
      mode: "SPRINT",
      category: "MATH",
      playerScore: 12,
      opponentScore: 9,
      opponentName: "duartehavlik",
      eloBefore: 1000,
      eloAfter: 1014,
      xpEarned: 45,
      coinsEarned: 25,
      won: true,
      accuracyPercent: 92,
      createdAt: now,
    })
  );

  // Owner list succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("match_history").get());
  // Cross-user list fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("match_history").get());

  // Quest create and partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quests").doc("q1").set({
      questKey: "sprint_1",
      title: "Play 1 Sprint Duel",
      category: "MATH",
      progress: 0,
      target: 1,
      rewardCoins: 30,
      rewardXp: 40,
      claimed: false,
      dateKey: "2026-12-17",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quests").doc("q1").update({
      progress: 1,
      claimed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quests").get());
});

test("Custom leaderboards support global public queries, private invite joins, and reject unfiltered scraping", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);

  // Create private board & invite pointer
  await assertSucceeds(
    aliceDb.collection("custom_boards").doc("board_1").set({
      ownerId: ALICE_UID,
      name: "Night Owls Math",
      inviteCode: "OWL482",
      category: "MATH",
      publicBoard: false,
      memberUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("board_invites").doc("OWL482").set({
      boardId: "board_1",
      ownerId: ALICE_UID,
      boardName: "Night Owls Math",
      category: "MATH",
      createdAt: now,
    })
  );

  // Unfiltered list on custom_boards and board_invites must fail
  await assertFails(bobDb.collection("custom_boards").get());
  await assertFails(bobDb.collection("board_invites").get());

  // Bob cannot read private board before joining
  await assertFails(bobDb.collection("custom_boards").doc("board_1").get());

  // Bob looks up exact invite code, then joins board_1
  await assertSucceeds(bobDb.collection("board_invites").doc("OWL482").get());
  await assertSucceeds(
    bobDb.collection("custom_boards").doc("board_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Now Bob can query boards he belongs to and add his entry
  await assertSucceeds(
    bobDb.collection("custom_boards").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("custom_boards").doc("board_1").collection("entries").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "bob_456",
      avatarIndex: 2,
      mathElo: 1050,
      memoryElo: 1000,
      puzzleElo: 1000,
      strategyElo: 1000,
      totalXp: 120,
      totalWins: 3,
      publicBoard: false,
      boardMemberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Global arena board cold-start get, create, and multi-user entry upsert succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Reading non-existent global_arena must succeed with exists == false
  const initialSnap = await assertSucceeds(aliceDb.collection("custom_boards").doc("global_arena").get());
  if (initialSnap.exists) throw new Error("Expected global_arena not to exist yet");

  // Alice creates global_arena
  await assertSucceeds(
    aliceDb.collection("custom_boards").doc("global_arena").set({
      ownerId: ALICE_UID,
      name: "Global Matiks Arena",
      inviteCode: "MATIKSGLOBAL",
      category: "OVERALL",
      publicBoard: true,
      memberUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob checks global_arena and his non-existent entry, then creates his own entry
  await assertSucceeds(bobDb.collection("custom_boards").doc("global_arena").get());
  await assertSucceeds(
    bobDb.collection("custom_boards").doc("global_arena").collection("entries").doc(BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("custom_boards").doc("global_arena").collection("entries").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "bob_456",
      avatarIndex: 1,
      mathElo: 1000,
      memoryElo: 1000,
      puzzleElo: 1000,
      strategyElo: 1000,
      totalXp: 0,
      totalWins: 0,
      publicBoard: true,
      boardMemberUids: [BOB_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
});

