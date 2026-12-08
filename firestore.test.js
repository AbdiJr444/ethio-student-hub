const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_EMAIL = "maherhusen04@gmail.com";
const ADMIN_UID = "admin_user_1";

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

test("Unauthenticated user cannot read or write profiles or GPA entries", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("gpa_entries").get());
});

test("Student can create & update own profile, cannot escalate role to ADMIN", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Reject self-assigned ADMIN role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice",
      email: "alice@aau.edu.et",
      role: "ADMIN",
      universityCode: "AAU",
      academicTrack: "FRESHMAN",
      premiumActive: false,
      subscriptionPlan: "Free Plan",
      languageCode: "EN",
      twoFactorEnabled: false,
      profileVisibility: "University Peers & Teachers",
      showOnlineStatus: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid STUDENT profile creation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Student",
      email: "alice@aau.edu.et",
      role: "STUDENT",
      universityCode: "AAU",
      academicTrack: "FRESHMAN",
      premiumActive: false,
      subscriptionPlan: "Free Plan",
      languageCode: "EN",
      twoFactorEnabled: false,
      profileVisibility: "University Peers & Teachers",
      showOnlineStatus: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject role escalation on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User-scoped GPA entries isolate Alice from Bob", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gpa_entries").doc("gpa_1").set({
      userId: ALICE_UID,
      semesterName: "Year 1 • Semester I",
      courseName: "Math 1011",
      creditHours: 3,
      letterGrade: "A",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("gpa_entries").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("gpa_entries").get());
});

test("Email spoofing with unverified admin email is rejected; verified admin succeeds", async () => {
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const payload = {
    trackId: "GRADE_9_12",
    titleEn: "Grade 9-12 High School",
    activated: true,
    courseCountLabel: "Active",
    published: true,
    updatedAt: new Date(Date.now() - 1000),
  };

  await assertFails(spoofAdminDb.collection("academic_tracks").doc("GRADE_9_12").set(payload));
  await assertSucceeds(realAdminDb.collection("academic_tracks").doc("GRADE_9_12").set(payload));
});

test("Published catalog queries align with rules; unfiltered queries fail", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("courses").doc("course_1").set({
      courseId: 1,
      code: "Math 1011",
      titleEn: "Mathematics",
      trackId: "FRESHMAN",
      creditHours: 3,
      description: "Freshman Math",
      published: true,
      createdAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 1000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("courses").where("published", "==", true).get());
  await assertFails(aliceDb.collection("courses").get());
});
