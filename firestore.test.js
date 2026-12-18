const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Alice Volt",
    email: "alice@example.com",
    avatarInitials: "AV",
    accountTier: "Pulse Pioneer",
    authProvider: "google",
    preferredLanguage: "en",
    darkMode: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validLogPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    title: "Fast Charge Started",
    description: "USB-C PD active at 4.18V",
    statTag: "18.4W",
    eventType: "CHARGE",
    percentage: 64,
    voltageMv: 4180,
    currentMa: 4400,
    temperatureC: 33.5,
    timestampFormatted: "09:30 AM",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validCablePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    cableGrade: "TIER A",
    resistanceMilliOhms: 165,
    measuredCurrentMa: 3200,
    protocolLabel: "USB-C PD / PPS",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated users are denied all profile, log, and cable reads/writes", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("battery_logs").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).collection("cable_tests").doc("t1").set(validCablePayload(ALICE_UID))
  );
});

test("Owner can create, read, partially update, and delete UserProfile", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = alice.collection("users").doc(ALICE_UID);

  await assertSucceeds(ref.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    ref.update({
      displayName: "Alice Pro",
      avatarInitials: "AP",
      darkMode: false,
      preferredLanguage: "ar",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    ref.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject immutable field mutation
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp
  await assertFails(
    alice.collection("users").doc(BOB_UID).set(
      validProfilePayload(BOB_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  await assertSucceeds(ref.delete());
});

test("Cross-user access to profile, logs, and cable tests is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("battery_logs").doc("log_1").set(validLogPayload(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("cable_tests").doc("test_1").set(validCablePayload(BOB_UID));
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(alice.collection("users").doc(BOB_UID).get());
  await assertFails(alice.collection("users").doc(BOB_UID).update({ displayName: "Hacked" }));
  await assertFails(alice.collection("users").doc(BOB_UID).collection("battery_logs").get());
  await assertFails(alice.collection("users").doc(BOB_UID).collection("battery_logs").doc("log_1").delete());
  await assertFails(alice.collection("users").doc(BOB_UID).collection("cable_tests").get());
});

test("Owner battery_logs and cable_tests CRUD and schema validation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const logs = alice.collection("users").doc(ALICE_UID).collection("battery_logs");
  const cables = alice.collection("users").doc(ALICE_UID).collection("cable_tests");

  await assertSucceeds(logs.doc("log_1").set(validLogPayload(ALICE_UID)));
  await assertSucceeds(logs.get());
  await assertFails(logs.doc("bad_pct").set(validLogPayload(ALICE_UID, { percentage: 150 })));
  await assertFails(logs.doc("bad_type").set(validLogPayload(ALICE_UID, { eventType: "INVALID" })));
  await assertFails(logs.doc("bad_id").set({ id: "bad_id", ...validLogPayload(ALICE_UID) }));
  await assertSucceeds(logs.doc("log_1").delete());

  await assertSucceeds(cables.doc("test_1").set(validCablePayload(ALICE_UID)));
  await assertSucceeds(cables.get());
  await assertFails(cables.doc("bad_ohm").set(validCablePayload(ALICE_UID, { resistanceMilliOhms: -5 })));
  await assertSucceeds(cables.doc("test_1").delete());
});
