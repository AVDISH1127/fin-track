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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Aarav Sharma",
    email: "aarav@example.com",
    monthlyBudgetLimit: 2000.0,
    currencySymbol: "₹",
    seededDemoData: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validTransaction(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    merchant: "Starbucks Reserve",
    amount: 6.75,
    category: "Coffee",
    paymentMethod: "Visa *4821",
    statusTag: "Cleared",
    monthKey: "2024-10",
    dateLabel: "Today, Oct 24",
    timeLabel: "08:42 AM",
    occurredAtMillis: 1729759320000,
    taxDeductible: false,
    recurring: false,
    note: "Morning pour over",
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

test("Unauthenticated users cannot read or write profiles or transactions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_1").set(validTransaction(ALICE_UID))
  );
});

test("Authenticated owner can create, read, update budget, and list own transactions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Create profile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Update monthly budget limit
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      monthlyBudgetLimit: 2500.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Create transaction (no @DocumentId `id` key)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_1").set(validTransaction(ALICE_UID, created))
  );

  // Create transaction without optional `note` key
  const noNoteTxn = validTransaction(ALICE_UID, created);
  delete noNoteTxn.note;
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_2").set(noNoteTxn)
  );

  // List own subcollection matching Kotlin query (orderBy occurredAtMillis desc)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").orderBy("occurredAtMillis", "desc").get()
  );

  // Partial update on transaction (mutable fields only; createdAt preserved)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_1").update({
      merchant: "Starbucks Reserve Roastery",
      amount: 8.25,
      taxDeductible: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Delete own transaction
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_2").delete()
  );
});

test("Atomic batch creation of profile + seeded transactions succeeds via existsAfter", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("users").doc(ALICE_UID), validProfile(ALICE_UID, now));
  batch.set(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("seed_1"),
    validTransaction(ALICE_UID, now)
  );
  await assertSucceeds(batch.commit());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    const now = new Date(Date.now() - 5000);
    await adminDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now));
    await adminDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_1").set(validTransaction(ALICE_UID, now));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").get()); // listing /users forbidden
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_1").update({
      merchant: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_1").delete());
});

test("Schema hardening: rejects ghost fields, @DocumentId id key, future timestamps, immutable edits, invalid amounts", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_1").set(validTransaction(ALICE_UID, created))
  );

  // Reject ghost field / @DocumentId `id` field
  const withId = { ...validTransaction(ALICE_UID, created), id: "txn_bad" };
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_bad").set(withId));

  // Reject future timestamp
  const futureTxn = validTransaction(ALICE_UID, new Date(Date.now() + 60000));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_future").set(futureTxn));

  // Reject negative/zero amount
  const zeroAmount = { ...validTransaction(ALICE_UID, created), amount: 0 };
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_zero").set(zeroAmount));

  // Reject invalid monthKey format
  const badMonth = { ...validTransaction(ALICE_UID, created), monthKey: "Oct-2024" };
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_month").set(badMonth));

  // Reject immutable createdAt mutation on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("txn_1").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field on profile shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Quick tax-deductible toggle and selective batch clear of seed_txn_* preserve user entries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const txnsCol = aliceDb.collection("users").doc(ALICE_UID).collection("transactions");

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created)));
  await assertSucceeds(txnsCol.doc("seed_txn_1").set(validTransaction(ALICE_UID, created)));
  await assertSucceeds(txnsCol.doc("seed_txn_2").set(validTransaction(ALICE_UID, created)));
  await assertSucceeds(txnsCol.doc("user_custom_1").set(validTransaction(ALICE_UID, created)));

  // Quick tax-deductible toggle matches partial update allowlist ['statusTag', 'taxDeductible', 'updatedAt']
  await assertSucceeds(
    txnsCol.doc("user_custom_1").update({
      taxDeductible: true,
      statusTag: "HSA Tagged",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Batch delete only seed_txn_* sample docs
  const batch = aliceDb.batch();
  batch.delete(txnsCol.doc("seed_txn_1"));
  batch.delete(txnsCol.doc("seed_txn_2"));
  await assertSucceeds(batch.commit());

  // Confirm user's own entry remains intact while sample entries are gone
  const remainingSnap = await assertSucceeds(txnsCol.get());
  if (remainingSnap.size !== 1 || remainingSnap.docs[0].id !== "user_custom_1") {
    throw new Error(`Expected only user_custom_1 to remain, got ${remainingSnap.docs.map((d) => d.id)}`);
  }
});
