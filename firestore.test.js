const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_manisha";
const ADMIN_EMAIL = "jain.manisha0109@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

test("Unauthenticated users are denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("suvichar").where("published", "==", true).get());
  await assertFails(unauthDb.collection("pathshala_lessons").where("published", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("jap_mala").doc("state").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("jap_mala").doc("state").set({
      userId: ALICE_UID,
      beadCount: 1,
      malasCompleted: 0,
      selectedMantraIndex: 0,
      soundEnabled: true,
      vibrateEnabled: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User-scoped Jap Mala & Quiz stats: owner CRUD succeeds, cross-user & ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  const malaRef = aliceDb.collection("users").doc(ALICE_UID).collection("jap_mala").doc("state");
  await assertSucceeds(
    malaRef.set({
      userId: ALICE_UID,
      beadCount: 12,
      malasCompleted: 2,
      selectedMantraIndex: 0,
      soundEnabled: true,
      vibrateEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserving createdAt succeeds
  await assertSucceeds(
    malaRef.update({
      beadCount: 13,
      updatedAt: pastDate(1000),
    })
  );

  // Tampering immutable createdAt fails
  await assertFails(
    malaRef.update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Shadow update with ghost field fails
  await assertFails(
    malaRef.update({
      beadCount: 14,
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Future timestamp fails
  await assertFails(
    malaRef.update({
      beadCount: 14,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("jap_mala").doc("state").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("jap_mala").get());

  // Quiz stats create & update
  const quizRef = aliceDb.collection("users").doc(ALICE_UID).collection("quiz_stats").doc("state");
  await assertSucceeds(
    quizRef.set({
      userId: ALICE_UID,
      streakCount: 1,
      lastCompletedEpochDay: 810000,
      lastScore: 5,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    quizRef.update({
      streakCount: 2,
      lastScore: 4,
      updatedAt: pastDate(1000),
    })
  );
});

test("User bookmarks & liked_reels: owner create/list/delete succeed, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const bmRef = aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("lesson_1");
  await assertSucceeds(
    bmRef.set({
      userId: ALICE_UID,
      lessonId: "lesson_1",
      createdAt: pastDate(),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertSucceeds(bmRef.delete());

  const likeRef = aliceDb.collection("users").doc(ALICE_UID).collection("liked_reels").doc("reel_1");
  await assertSucceeds(
    likeRef.set({
      userId: ALICE_UID,
      reelId: "reel_1",
      createdAt: pastDate(),
    })
  );
  await assertFails(
    likeRef.set({
      userId: ALICE_UID,
      reelId: "wrong_id",
      createdAt: pastDate(),
    })
  );
});

test("Email spoofing test: unverified admin email cannot write content", async () => {
  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const now = pastDate();

  await assertFails(
    spoofedDb.collection("suvichar").doc("suv_1").set({
      hindiText: "अहिंसा सबसे बड़ा धर्म है",
      englishText: "Non-violence is the highest religion.",
      author: "Bhagwan Mahavira",
      published: true,
      createdBy: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Admin verified email: full CRUD on shared collections; learners read published only", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  // Admin creates published Suvichar (no @DocumentId 'id' field)
  await assertSucceeds(
    adminDb.collection("suvichar").doc("suv_1").set({
      hindiText: "अहिंसा सबसे बड़ा धर्म है",
      englishText: "Non-violence is the highest religion.",
      author: "Bhagwan Mahavira",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject payload containing redundant @DocumentId 'id' key
  await assertFails(
    adminDb.collection("suvichar").doc("suv_2").set({
      id: "suv_2",
      hindiText: "test",
      englishText: "test",
      author: "Mahavira",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Learner filtered query matching rules succeeds; unfiltered list fails
  await assertSucceeds(aliceDb.collection("suvichar").where("published", "==", true).get());
  await assertFails(aliceDb.collection("suvichar").get());

  // Regular learner cannot create, update, or delete Suvichar
  await assertFails(
    aliceDb.collection("suvichar").doc("suv_hack").set({
      hindiText: "hack",
      englishText: "hack",
      author: "Alice",
      published: true,
      createdBy: ALICE_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("suvichar").doc("suv_1").update({
      author: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(aliceDb.collection("suvichar").doc("suv_1").delete());

  // Admin updates and deletes Suvichar
  await assertSucceeds(
    adminDb.collection("suvichar").doc("suv_1").update({
      author: "Bhagwan Mahavira Swami",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(adminDb.collection("suvichar").doc("suv_1").delete());
});

test("Reels like action: learner can increment/decrement likesCount by 1 only, cannot edit title", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    adminDb.collection("reels").doc("reel_1").set({
      title: "Ahimsa Parmo Dharma",
      titleHi: "अहिंसा परमो धर्मः",
      subtitle: "Compassion in Every Breath",
      caption: "True Ahimsa begins in thoughts.",
      themeIndex: 0,
      videoUri: "",
      likesCount: 100,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Learner +1 like succeeds
  await assertSucceeds(
    aliceDb.collection("reels").doc("reel_1").update({
      likesCount: 101,
      updatedAt: pastDate(1000),
    })
  );

  // Learner jumping +50 fails
  await assertFails(
    aliceDb.collection("reels").doc("reel_1").update({
      likesCount: 151,
      updatedAt: pastDate(500),
    })
  );

  // Learner modifying title fails
  await assertFails(
    aliceDb.collection("reels").doc("reel_1").update({
      title: "Hacked",
      likesCount: 102,
      updatedAt: pastDate(500),
    })
  );
});

test("Admin CRUD across pathshala_lessons, bhajans, quiz_questions, and tambola_terms", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    adminDb.collection("pathshala_lessons").doc("lesson_1").set({
      category: "Tattva",
      titleEn: "Nav Tattva",
      titleHi: "नव तत्त्व",
      shloka: "जीवाजीव...",
      summary: "Nine truths",
      content: "Full lesson text",
      readMinutes: 4,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("pathshala_lessons").where("published", "==", true).get());

  await assertSucceeds(
    adminDb.collection("bhajans").doc("bhajan_1").set({
      title: "Navkar Mantra",
      titleHi: "णमोकार महामंत्र",
      artist: "Sacred Chanting",
      durationSeconds: 95,
      audioUri: "",
      lyricsHi: "णमो अरिहंताणं",
      lyricsEn: "I bow to Arihantas",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("bhajans").where("published", "==", true).get());

  await assertSucceeds(
    adminDb.collection("quiz_questions").doc("q_1").set({
      questionEn: "How many Tirthankaras?",
      questionHi: "कितने तीर्थंकर?",
      optionA: "12",
      optionB: "24",
      optionC: "36",
      optionD: "108",
      correctIndex: 1,
      explanation: "24 Tirthankaras.",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("quiz_questions").where("published", "==", true).get());

  await assertSucceeds(
    adminDb.collection("tambola_terms").doc("t_1").set({
      term: "Daya",
      termHi: "दया",
      meaning: "Compassion",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("tambola_terms").where("published", "==", true).get());
});
