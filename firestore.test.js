import { createRequire } from "node:module";
import { test, before, after, beforeEach } from "node:test";
import fs from "node:fs";

const require = createRequire(
  fs.existsSync("/usr/lib/node_modules/@firebase/rules-unit-testing")
    ? "/usr/lib/node_modules/"
    : import.meta.url
);
const { initializeTestEnvironment, assertFails, assertSucceeds } = require("@firebase/rules-unit-testing");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const DEVICE_A = "device_install_alpha_1234567890";
const DEVICE_B = "device_install_beta_0987654321";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("licenseKeys").doc("SM1H-7K4M-9Q2X").get());
  await assertFails(unauthDb.collection("licenseKeys").get());
  await assertFails(
    unauthDb.collection("licenseKeys").doc("SM1H-7K4M-9Q2X").set({
      userId: ALICE_UID,
      deviceInstallId: DEVICE_A,
      tier: "ONE_HOUR",
      durationMs: 3600000,
      activatedAt: ts,
      createdAt: ts,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sessionState").doc("current").get()
  );
});

test("License key claim: single-use immutable create succeeds once and blocks reuse/update/delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);
  const key = "SM1H-7K4M-9Q2X";

  // Check unclaimed key returns missing without error
  const unclaimedSnap = await assertSucceeds(aliceDb.collection("licenseKeys").doc(key).get());
  if (unclaimedSnap.exists) {
    throw new Error("Expected unclaimed document not to exist");
  }

  // First activation succeeds
  await assertSucceeds(
    aliceDb.collection("licenseKeys").doc(key).set({
      userId: ALICE_UID,
      deviceInstallId: DEVICE_A,
      tier: "ONE_HOUR",
      durationMs: 3600000,
      activatedAt: ts,
      createdAt: ts,
    })
  );

  // Owner can read own claimed license key
  await assertSucceeds(aliceDb.collection("licenseKeys").doc(key).get());

  // Cross-user cannot read or claim the same key
  await assertFails(bobDb.collection("licenseKeys").doc(key).get());
  await assertFails(
    bobDb.collection("licenseKeys").doc(key).set({
      userId: BOB_UID,
      deviceInstallId: DEVICE_B,
      tier: "ONE_HOUR",
      durationMs: 3600000,
      activatedAt: new Date(Date.now() - 500),
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Same user cannot update, overwrite, or delete an already claimed key
  await assertFails(
    aliceDb.collection("licenseKeys").doc(key).update({
      deviceInstallId: DEVICE_B,
    })
  );
  await assertFails(
    aliceDb.collection("licenseKeys").doc(key).delete()
  );
});

test("License key validation: rejects unlisted keys, mismatched duration/tier, future timestamps, and extra fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  // Forged key not in allowlist
  await assertFails(
    aliceDb.collection("licenseKeys").doc("SM1H-AAAA-BBBB").set({
      userId: ALICE_UID,
      deviceInstallId: DEVICE_A,
      tier: "ONE_HOUR",
      durationMs: 3600000,
      activatedAt: ts,
      createdAt: ts,
    })
  );

  // Tampered duration for 1-Hour key
  await assertFails(
    aliceDb.collection("licenseKeys").doc("SM1H-3N8P-5V6R").set({
      userId: ALICE_UID,
      deviceInstallId: DEVICE_A,
      tier: "ONE_HOUR",
      durationMs: 2592000000,
      activatedAt: ts,
      createdAt: ts,
    })
  );

  // Tampered future timestamp
  await assertFails(
    aliceDb.collection("licenseKeys").doc("SM1D-4K8W-2N7R").set({
      userId: ALICE_UID,
      deviceInstallId: DEVICE_A,
      tier: "ONE_DAY",
      durationMs: 86400000,
      activatedAt: new Date(Date.now() + 60000),
      createdAt: ts,
    })
  );

  // Ghost field / @DocumentId 'id' leakage
  await assertFails(
    aliceDb.collection("licenseKeys").doc("SM1M-6R2N-9W5K").set({
      id: "SM1M-6R2N-9W5K",
      userId: ALICE_UID,
      deviceInstallId: DEVICE_A,
      tier: "ONE_MONTH",
      durationMs: 2592000000,
      activatedAt: ts,
      createdAt: ts,
    })
  );

  // Unfiltered list query denied; user-scoped list query succeeds
  await assertFails(aliceDb.collection("licenseKeys").get());
  await assertSucceeds(aliceDb.collection("licenseKeys").where("userId", "==", ALICE_UID).get());
});

test("Session clock state: owner create, partial update preserving createdAt, cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const aliceStateRef = aliceDb.collection("users").doc(ALICE_UID).collection("sessionState").doc("current");

  await assertSucceeds(
    aliceStateRef.set({
      userId: ALICE_UID,
      deviceInstallId: DEVICE_A,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceStateRef.update({
      deviceInstallId: DEVICE_A,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Mutating createdAt must fail
  await assertFails(
    aliceStateRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Arbitrary stateId other than 'current' fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessionState").doc("other").set({
      userId: ALICE_UID,
      deviceInstallId: DEVICE_A,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user access fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sessionState").doc("current").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sessionState").get()
  );
});

test("Admin activeClients & blockedTargets: only verified aceteenpatti1@gmail.com can monitor and block", async () => {
  const ADMIN_UID = "admin_uid_001";
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "aceteenpatti1@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "aceteenpatti1@gmail.com",
    email_verified: false,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const ts = new Date(Date.now() - 2000);
  const aliceClientRef = aliceDb.collection("activeClients").doc(ALICE_UID);

  // Alice creates her own presence record
  await assertSucceeds(
    aliceClientRef.set({
      userId: ALICE_UID,
      email: "alice@example.com",
      deviceInstallId: DEVICE_A,
      deviceLabel: "Samsung Galaxy S24",
      activeKey: "SM1D-4K8W-2N7R",
      tierLabel: "1 Day",
      expiresAtMs: Date.now() + 86400000,
      createdAt: ts,
      lastSeenAt: ts,
    })
  );

  // Alice can update her own heartbeat while preserving createdAt
  await assertSucceeds(
    aliceClientRef.update({
      email: "alice@example.com",
      deviceInstallId: DEVICE_A,
      deviceLabel: "Samsung Galaxy S24",
      activeKey: "SM1D-4K8W-2N7R",
      tierLabel: "1 Day",
      expiresAtMs: Date.now() + 86400000,
      lastSeenAt: new Date(Date.now() - 1000),
    })
  );

  // Normal users and spoofed unverified admin CANNOT list activeClients or read Alice's entry
  await assertFails(aliceDb.collection("activeClients").get());
  await assertFails(bobDb.collection("activeClients").doc(ALICE_UID).get());
  await assertFails(spoofedAdminDb.collection("activeClients").get());

  // Verified admin aceteenpatti1@gmail.com CAN list all activeClients
  await assertSucceeds(adminDb.collection("activeClients").get());

  // Deterministic SHA-like IDs for email & device block
  const emailBlockId = "email_0123456789abcdef0123456789abcdef0123456789abcdef";
  const devBlockId = "dev_0123456789abcdef0123456789abcdef";

  // Non-admin & spoofed admin CANNOT create, update, delete, or list blockedTargets
  await assertFails(
    aliceDb.collection("blockedTargets").doc(emailBlockId).set({
      targetType: "EMAIL",
      targetValue: "alice@example.com",
      blockedBy: ALICE_UID,
      reason: "Unauthorized self block",
      createdAt: ts,
    })
  );
  await assertFails(
    spoofedAdminDb.collection("blockedTargets").doc(emailBlockId).set({
      targetType: "EMAIL",
      targetValue: "alice@example.com",
      blockedBy: "spoof_uid",
      reason: "Spoofed block",
      createdAt: ts,
    })
  );
  await assertFails(aliceDb.collection("blockedTargets").get());

  // Verified admin CAN block Gmail & Device, list blockedTargets, and unblock
  await assertSucceeds(
    adminDb.collection("blockedTargets").doc(emailBlockId).set({
      targetType: "EMAIL",
      targetValue: "alice@example.com",
      blockedBy: ADMIN_UID,
      reason: "Blocked by admin",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("blockedTargets").doc(devBlockId).set({
      targetType: "DEVICE",
      targetValue: "Samsung Galaxy S24",
      blockedBy: ADMIN_UID,
      reason: "Blocked by admin",
      createdAt: ts,
    })
  );
  await assertSucceeds(adminDb.collection("blockedTargets").get());

  // Signed-in user can single-get deterministic block checks, cannot delete
  await assertSucceeds(aliceDb.collection("blockedTargets").doc(emailBlockId).get());
  await assertSucceeds(aliceDb.collection("blockedTargets").doc(devBlockId).get());
  await assertSucceeds(aliceDb.collection("blockedTargets").doc("uid_" + ALICE_UID).get());
  await assertFails(aliceDb.collection("blockedTargets").doc(emailBlockId).delete());

  // Verified admin CAN unblock
  await assertSucceeds(adminDb.collection("blockedTargets").doc(emailBlockId).delete());
});

