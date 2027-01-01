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
const ADMIN_UID = "admin_001";
const ADMIN_EMAIL = "kumarlover4205@gmail.com";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(unauth.collection("movies").get());
  await assertFails(unauth.collection("banners").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).collection("watchlist").doc("m1").set({
      userId: ALICE_UID,
      contentId: "m1",
      title: "Test",
      mediaType: "MOVIE",
      accessType: "FREE",
      addedAt: now,
    })
  );
});

test("User profile enforces strict PII isolation and immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      email: "alice@example.com",
      preferredLanguage: "en",
      favouriteGenres: ["Sci-Fi", "Action"],
      notificationsEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner partial update succeeds when immutable fields untouched
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "hi",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt tamper or ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Watchlist and history subcollections strictly isolate per owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").doc("bbb_free").set({
      userId: ALICE_UID,
      contentId: "bbb_free",
      title: "Big Buck Bunny",
      mediaType: "MOVIE",
      releaseYear: 2008,
      rating: 7.4,
      accessType: "FREE",
      addedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("bbb_free").set({
      userId: ALICE_UID,
      contentId: "bbb_free",
      title: "Big Buck Bunny",
      mediaType: "MOVIE",
      progressMs: 45000,
      durationMs: 596000,
      lastWatchedAt: ts,
    })
  );

  // Reject future timestamps
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("bad_ts").set({
      userId: ALICE_UID,
      contentId: "bad_ts",
      title: "Future",
      mediaType: "MOVIE",
      progressMs: 0,
      durationMs: 1000,
      lastWatchedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Only verified admin can manage catalog movies and banners", async () => {
  const userDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  const moviePayload = {
    title: "Tears of Steel",
    description: "Open-source sci-fi short film.",
    mediaType: "MOVIE",
    streamUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
    releaseYear: 2012,
    runtimeMinutes: 12,
    rating: 7.1,
    ratingSource: "Blender Open Movie",
    genres: ["Sci-Fi"],
    accessType: "FREE",
    featured: true,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(userDb.collection("movies").doc("tos_2012").set({ ...moviePayload, createdBy: ALICE_UID }));
  await assertFails(spoofAdminDb.collection("movies").doc("tos_2012").set({ ...moviePayload, createdBy: "spoof" }));
  await assertSucceeds(verifiedAdminDb.collection("movies").doc("tos_2012").set(moviePayload));
  await assertSucceeds(userDb.collection("movies").get());
});

test("Reports enforce owner-scoped queries and admin resolution", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      userId: ALICE_UID,
      contentId: "in_dd_news",
      contentTitle: "DD News",
      reason: "Stream buffering frequently",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice can query her own reports; unfiltered query fails for non-admin
  await assertSucceeds(aliceDb.collection("reports").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("reports").get());
  await assertFails(aliceDb.collection("reports").doc("rep_1").update({ status: "RESOLVED", updatedAt: new Date(Date.now() - 500) }));

  // Verified admin can list and resolve
  await assertSucceeds(adminDb.collection("reports").get());
  await assertSucceeds(adminDb.collection("reports").doc("rep_1").update({ status: "RESOLVED", updatedAt: new Date(Date.now() - 500) }));
});
