const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DOCTOR_UID = "doctor_1";
const SECRETARY_UID = "secretary_1";
const PARENT_A_UID = "parent_a";
const PARENT_B_UID = "parent_b";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

async function seedRoles() {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("userRoles").doc(DOCTOR_UID).set({
      uid: DOCTOR_UID, role: "doctor", displayName: "دکتر مریم رضایی", createdAt: now, updatedAt: now,
    });
    await db.collection("userRoles").doc(SECRETARY_UID).set({
      uid: SECRETARY_UID, role: "secretary", displayName: "سارا مرادی", createdAt: now, updatedAt: now,
    });
    await db.collection("userRoles").doc(PARENT_A_UID).set({
      uid: PARENT_A_UID, role: "parent", displayName: "خانواده کریمی", createdAt: now, updatedAt: now,
    });
    await db.collection("userRoles").doc(PARENT_B_UID).set({
      uid: PARENT_B_UID, role: "parent", displayName: "خانواده احمدی", createdAt: now, updatedAt: now,
    });
  });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
    await seedRoles();
  }
});

test("Unauthenticated users cannot read or write children or visits", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("children").get());
  await assertFails(db.collection("visits").get());
  await assertFails(db.collection("visitPrivate").get());
});

test("Parent sees only own children; cannot read another parent's child", async () => {
  const now = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("children").doc("child_b").set({
      parentUid: PARENT_B_UID, parentName: "خانواده احمدی", name: "نیما", sex: "boy",
      birthGregorian: "2025-01-01", birthJalali: "1403/10/12", bloodType: "O+",
      allergies: "", chronicConditions: "", createdAt: now, updatedAt: now,
    });
  });
  const parentA = testEnv.authenticatedContext(PARENT_A_UID).firestore();
  await assertSucceeds(parentA.collection("children").doc("child_a").set({
    parentUid: PARENT_A_UID, parentName: "خانواده کریمی", name: "آرتین", sex: "boy",
    birthGregorian: "2026-08-01", birthJalali: "1405/05/10", bloodType: "A+",
    allergies: "", chronicConditions: "", createdAt: now, updatedAt: now,
  }));
  await assertSucceeds(parentA.collection("children").where("parentUid", "==", PARENT_A_UID).get());
  await assertFails(parentA.collection("children").get());
  await assertFails(parentA.collection("children").doc("child_b").get());
});

test("Private visit notes and diagnoses are strictly doctor-only", async () => {
  const now = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("visits").doc("v_1").set({
      childId: "child_a", childName: "آرتین", parentUid: PARENT_A_UID,
      visitGregorian: "2026-12-20", visitJalali: "1405/09/29",
      symptoms: "تب خفیف", parentInstructions: "مایعات زیاد", medicinesText: "قطره استامینوفن",
      doctorName: "دکتر مریم رضایی", createdAt: now, updatedAt: now,
    });
    await db.collection("visitPrivate").doc("v_1").set({
      visitId: "v_1", childId: "child_a", doctorUid: DOCTOR_UID,
      diagnosis: "عفونت ویروسی", privateNote: "پیگیری بعد از ۳ روز",
      createdAt: now, updatedAt: now,
    });
  });
  const doctorDb = testEnv.authenticatedContext(DOCTOR_UID).firestore();
  const secretaryDb = testEnv.authenticatedContext(SECRETARY_UID).firestore();
  const parentADb = testEnv.authenticatedContext(PARENT_A_UID).firestore();

  await assertSucceeds(doctorDb.collection("visits").doc("v_1").get());
  await assertSucceeds(doctorDb.collection("visitPrivate").doc("v_1").get());

  await assertSucceeds(parentADb.collection("visits").doc("v_1").get());
  await assertFails(parentADb.collection("visitPrivate").doc("v_1").get());
  await assertFails(parentADb.collection("visitPrivate").get());

  await assertFails(secretaryDb.collection("visits").doc("v_1").get());
  await assertFails(secretaryDb.collection("visits").get());
  await assertFails(secretaryDb.collection("visitPrivate").doc("v_1").get());
  await assertFails(secretaryDb.collection("growthRecords").get());
  await assertFails(secretaryDb.collection("vaccineEvents").get());
});

test("Atomic slot lock prevents double booking and rejects past-date bookings", async () => {
  const now = new Date(Date.now() - 2000);
  const futureEpoch = Date.now() + 24 * 60 * 60 * 1000;
  const pastEpoch = Date.now() - 24 * 60 * 60 * 1000;
  const slotKey = "2027-01-10_0930";

  const parentADb = testEnv.authenticatedContext(PARENT_A_UID).firestore();
  const parentBDb = testEnv.authenticatedContext(PARENT_B_UID).firestore();

  // Valid future booking with atomic slotLock succeeds
  const batchA = parentADb.batch();
  batchA.set(parentADb.collection("appointments").doc("appt_1"), {
    childId: "child_a", childName: "آرتین", parentUid: PARENT_A_UID, parentName: "خانواده کریمی",
    gregorianDate: "2027-01-10", jalaliDate: "1405/10/20", timeHHmm: "09:30",
    slotKey, slotEpochMillis: futureEpoch, reason: "معاینه دوره‌ای", status: "pending",
    createdAt: now, updatedAt: now,
  });
  batchA.set(parentADb.collection("slotLocks").doc(slotKey), {
    appointmentId: "appt_1", parentUid: PARENT_A_UID, gregorianDate: "2027-01-10", timeHHmm: "09:30",
    createdAt: now,
  });
  await assertSucceeds(batchA.commit());

  // Second parent attempting to double book same slot fails
  const batchB = parentBDb.batch();
  batchB.set(parentBDb.collection("appointments").doc("appt_2"), {
    childId: "child_b", childName: "نیما", parentUid: PARENT_B_UID, parentName: "خانواده احمدی",
    gregorianDate: "2027-01-10", jalaliDate: "1405/10/20", timeHHmm: "09:30",
    slotKey, slotEpochMillis: futureEpoch, reason: "تب", status: "pending",
    createdAt: now, updatedAt: now,
  });
  batchB.set(parentBDb.collection("slotLocks").doc(slotKey), {
    appointmentId: "appt_2", parentUid: PARENT_B_UID, gregorianDate: "2027-01-10", timeHHmm: "09:30",
    createdAt: now,
  });
  await assertFails(batchB.commit());

  // Past-date booking fails
  const pastSlot = "2025-01-01_1000";
  const batchPast = parentBDb.batch();
  batchPast.set(parentBDb.collection("appointments").doc("appt_past"), {
    childId: "child_b", childName: "نیما", parentUid: PARENT_B_UID, parentName: "خانواده احمدی",
    gregorianDate: "2025-01-01", jalaliDate: "1403/10/12", timeHHmm: "10:00",
    slotKey: pastSlot, slotEpochMillis: pastEpoch, reason: "چکاپ", status: "pending",
    createdAt: now, updatedAt: now,
  });
  batchPast.set(parentBDb.collection("slotLocks").doc(pastSlot), {
    appointmentId: "appt_past", parentUid: PARENT_B_UID, gregorianDate: "2025-01-01", timeHHmm: "10:00",
    createdAt: now,
  });
  await assertFails(batchPast.commit());
});

test("Only Doctor can edit vaccineTemplates", async () => {
  const now = new Date(Date.now() - 2000);
  const doctorDb = testEnv.authenticatedContext(DOCTOR_UID).firestore();
  const parentDb = testEnv.authenticatedContext(PARENT_A_UID).firestore();
  const secretaryDb = testEnv.authenticatedContext(SECRETARY_UID).firestore();
  const payload = {
    name: "پنتاوالان نوبت اول", targetAgeMonths: 2, doseLabel: "نوبت اول",
    description: "داده نمونه", sortOrder: 2, sampleData: true, verifiedByDoctor: false,
    createdAt: now, updatedAt: now,
  };
  await assertFails(parentDb.collection("vaccineTemplates").doc("vac_2m").set(payload));
  await assertFails(secretaryDb.collection("vaccineTemplates").doc("vac_2m").set(payload));
  await assertSucceeds(doctorDb.collection("vaccineTemplates").doc("vac_2m").set(payload));
  await assertSucceeds(parentDb.collection("vaccineTemplates").doc("vac_2m").get());
});

test("Parent checking non-existent child or appointment returns empty instead of PERMISSION_DENIED", async () => {
  const parentDb = testEnv.authenticatedContext(PARENT_A_UID).firestore();
  const childSnap = await assertSucceeds(parentDb.collection("children").doc("missing_child_1").get());
  const apptSnap = await assertSucceeds(parentDb.collection("appointments").doc("missing_appt_1").get());
  if (childSnap.exists || apptSnap.exists) throw new Error("Expected non-existent docs");
});

test("Secretary manages clinicConfig/settings and books, confirms, moves, and cancels appointments atomically", async () => {
  const now = new Date(Date.now() - 2000);
  const futureEpoch1 = Date.now() + 2 * 24 * 60 * 60 * 1000;
  const futureEpoch2 = Date.now() + 3 * 24 * 60 * 60 * 1000;
  const slot1 = "2027-02-01_1000";
  const slot2 = "2027-02-02_1100";

  const secretaryDb = testEnv.authenticatedContext(SECRETARY_UID).firestore();
  const parentDb = testEnv.authenticatedContext(PARENT_A_UID).firestore();

  // Only staff can update clinic settings
  const settingsPayload = {
    clinicName: "مطب کودک‌یار",
    doctorName: "دکتر مریم رضایی",
    workingDays: [0, 1, 2, 3, 4],
    startTimeHHmm: "09:00",
    endTimeHHmm: "17:00",
    slotLengthMinutes: 20,
    holidaysJalali: ["1405/12/29"],
    updatedByUid: SECRETARY_UID,
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(parentDb.collection("clinicConfig").doc("settings").set({ ...settingsPayload, updatedByUid: PARENT_A_UID }));
  await assertSucceeds(secretaryDb.collection("clinicConfig").doc("settings").set(settingsPayload));

  // Book for parent A
  const bookBatch = secretaryDb.batch();
  bookBatch.set(secretaryDb.collection("appointments").doc("sec_appt_1"), {
    childId: "child_a", childName: "آرتین", parentUid: PARENT_A_UID, parentName: "خانواده کریمی",
    gregorianDate: "2027-02-01", jalaliDate: "1405/11/12", timeHHmm: "10:00",
    slotKey: slot1, slotEpochMillis: futureEpoch1, reason: "واکسیناسیون", status: "pending",
    createdAt: now, updatedAt: now,
  });
  bookBatch.set(secretaryDb.collection("slotLocks").doc(slot1), {
    appointmentId: "sec_appt_1", parentUid: PARENT_A_UID, gregorianDate: "2027-02-01", timeHHmm: "10:00",
    createdAt: now,
  });
  await assertSucceeds(bookBatch.commit());

  // Confirm
  await assertSucceeds(secretaryDb.collection("appointments").doc("sec_appt_1").update({
    status: "confirmed", updatedAt: now,
  }));

  // Move with atomic slotLock swap
  const moveBatch = secretaryDb.batch();
  moveBatch.update(secretaryDb.collection("appointments").doc("sec_appt_1"), {
    gregorianDate: "2027-02-02", jalaliDate: "1405/11/13", timeHHmm: "11:00",
    slotKey: slot2, slotEpochMillis: futureEpoch2, status: "confirmed", updatedAt: now,
  });
  moveBatch.set(secretaryDb.collection("slotLocks").doc(slot2), {
    appointmentId: "sec_appt_1", parentUid: PARENT_A_UID, gregorianDate: "2027-02-02", timeHHmm: "11:00",
    createdAt: now,
  });
  moveBatch.delete(secretaryDb.collection("slotLocks").doc(slot1));
  await assertSucceeds(moveBatch.commit());

  // Cancel and release slot2
  const cancelBatch = secretaryDb.batch();
  cancelBatch.update(secretaryDb.collection("appointments").doc("sec_appt_1"), {
    status: "cancelled", updatedAt: now,
  });
  cancelBatch.delete(secretaryDb.collection("slotLocks").doc(slot2));
  await assertSucceeds(cancelBatch.commit());
});

