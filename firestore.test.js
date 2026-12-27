const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_A = "student_a_123";
const STUDENT_B = "student_b_456";
const ADMIN_UID = "admin_khushbu_789";
const ADMIN_EMAIL = "khushbu.kri.62038@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowMinus(ms = 2000) {
  return new Date(Date.now() - ms);
}

function sampleCourse(priceInr = 0, published = true) {
  const ts = nowMinus(5000);
  return {
    title: "71st BPSC Prelims Foundation",
    titleHi: "71वीं BPSC प्रारंभिक फाउंडेशन बैच",
    category: "BPSC",
    batchType: "FOUNDATION",
    subject: "ALL_SUBJECTS",
    description: "Complete Hindi-medium foundation course for BPSC Prelims.",
    instructorName: "Khushbu Kumari",
    priceInr,
    originalPriceInr: priceInr === 0 ? 0 : 2999,
    durationLabel: "6 Months",
    lessonCount: 40,
    testCount: 15,
    popular: true,
    published,
    imageKey: "bpsc",
    syllabusHighlights: ["Bihar Special GK", "History & Polity", "Current Affairs"],
    createdAt: ts,
    updatedAt: ts,
  };
}

function sampleProfile(uid, email = "student@example.com", role = "STUDENT") {
  const ts = nowMinus(5000);
  return {
    userId: uid,
    displayName: "Aarav Kumar",
    email,
    targetExam: "BPSC",
    language: "HI",
    role,
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("courses").where("published", "==", true).get());
  await assertFails(db.collection("users").doc(STUDENT_A).get());
  await assertFails(db.collection("users").doc(STUDENT_A).set(sampleProfile(STUDENT_A)));
  await assertFails(db.collection("announcements").where("published", "==", true).get());
  await assertFails(db.collection("payment_orders").where("userId", "==", STUDENT_A).get());
});

test("Student profile isolation and anti-privilege-escalation", async () => {
  const aDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const bDb = testEnv.authenticatedContext(STUDENT_B).firestore();

  // Student A creates own STUDENT profile
  await assertSucceeds(aDb.collection("users").doc(STUDENT_A).set(sampleProfile(STUDENT_A)));

  // Reject self-assigned ADMIN role
  await assertFails(
    bDb.collection("users").doc(STUDENT_B).set(sampleProfile(STUDENT_B, "b@example.com", "ADMIN"))
  );

  // Reject ghost field
  await assertFails(
    bDb.collection("users").doc(STUDENT_B).set({
      ...sampleProfile(STUDENT_B),
      isVerified: true,
    })
  );

  // Cross-user read & write blocked
  await assertFails(bDb.collection("users").doc(STUDENT_A).get());
  await assertFails(bDb.collection("users").doc(STUDENT_A).update({ displayName: "Hacked", updatedAt: nowMinus() }));
  await assertFails(aDb.collection("users").get());

  // Owner partial update allowed
  await assertSucceeds(
    aDb.collection("users").doc(STUDENT_A).update({
      targetExam: "UPSC",
      language: "EN",
      updatedAt: nowMinus(1000),
    })
  );

  // Owner cannot escalate role or mutate createdAt
  await assertFails(
    aDb.collection("users").doc(STUDENT_A).update({
      role: "ADMIN",
      updatedAt: nowMinus(1000),
    })
  );
  await assertFails(
    aDb.collection("users").doc(STUDENT_A).update({
      createdAt: nowMinus(500),
      updatedAt: nowMinus(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aDb.collection("users").doc(STUDENT_A).update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Admin email spoofing rejected when email_verified is false", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertFails(spoofDb.collection("courses").doc("c_free").set(sampleCourse(0, true)));
  await assertSucceeds(realAdminDb.collection("courses").doc("c_free").set(sampleCourse(0, true)));
});

test("Courses query alignment and admin-only mutations", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_A).firestore();

  await assertSucceeds(adminDb.collection("courses").doc("c_pub").set(sampleCourse(0, true)));
  await assertSucceeds(adminDb.collection("courses").doc("c_draft").set(sampleCourse(999, false)));

  // Reject @DocumentId `id` field inside body
  await assertFails(
    adminDb.collection("courses").doc("c_bad").set({
      id: "c_bad",
      ...sampleCourse(0, true),
    })
  );

  // Student filtered published query succeeds; unfiltered query fails
  await assertSucceeds(studentDb.collection("courses").where("published", "==", true).get());
  await assertFails(studentDb.collection("courses").get());
  await assertFails(studentDb.collection("courses").doc("c_draft").get());
  await assertFails(studentDb.collection("courses").doc("c_pub").update({ priceInr: 0, updatedAt: nowMinus() }));

  // Admin unfiltered query succeeds
  await assertSucceeds(adminDb.collection("courses").get());
});

test("Enrollments: students can self-enroll in FREE courses only, never PAID", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("courses").doc("c_free").set(sampleCourse(0, true));
    await db.collection("courses").doc("c_paid").set(sampleCourse(1499, true));
  });

  const aDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const ts = nowMinus(2000);

  // Free enrollment succeeds
  await assertSucceeds(
    aDb.collection("users").doc(STUDENT_A).collection("enrollments").doc("c_free").set({
      userId: STUDENT_A,
      courseId: "c_free",
      courseTitle: "71st BPSC Prelims Foundation",
      accessType: "FREE",
      paymentOrderId: "",
      completedLessons: [],
      progressPercent: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student progress update succeeds
  await assertSucceeds(
    aDb.collection("users").doc(STUDENT_A).collection("enrollments").doc("c_free").update({
      completedLessons: ["lesson_1"],
      progressPercent: 25,
      updatedAt: nowMinus(1000),
    })
  );

  // Student CANNOT enroll in paid course as FREE or PAID_VERIFIED
  await assertFails(
    aDb.collection("users").doc(STUDENT_A).collection("enrollments").doc("c_paid").set({
      userId: STUDENT_A,
      courseId: "c_paid",
      courseTitle: "Paid Course",
      accessType: "FREE",
      paymentOrderId: "",
      completedLessons: [],
      progressPercent: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aDb.collection("users").doc(STUDENT_A).collection("enrollments").doc("c_paid").set({
      userId: STUDENT_A,
      courseId: "c_paid",
      courseTitle: "Paid Course",
      accessType: "PAID_VERIFIED",
      paymentOrderId: "order_123",
      completedLessons: [],
      progressPercent: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin CAN grant paid verified enrollment
  await assertSucceeds(
    adminDb.collection("users").doc(STUDENT_A).collection("enrollments").doc("c_paid").set({
      userId: STUDENT_A,
      courseId: "c_paid",
      courseTitle: "Paid Course",
      accessType: "PAID_VERIFIED",
      paymentOrderId: "order_123",
      completedLessons: [],
      progressPercent: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Payment orders enforce exact course price and block fake payment success", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("courses").doc("c_paid").set(sampleCourse(1499, true));
  });

  const aDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const bDb = testEnv.authenticatedContext(STUDENT_B).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const ts = nowMinus(2000);

  // Reject creating VERIFIED payment order directly as student
  await assertFails(
    aDb.collection("payment_orders").doc("ord_fake").set({
      userId: STUDENT_A,
      userEmail: "a@example.com",
      courseId: "c_paid",
      courseTitle: "Paid Course",
      amountInr: 1499,
      gatewayRef: "FAKE123",
      status: "VERIFIED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject tampered price
  await assertFails(
    aDb.collection("payment_orders").doc("ord_tamper").set({
      userId: STUDENT_A,
      userEmail: "a@example.com",
      courseId: "c_paid",
      courseTitle: "Paid Course",
      amountInr: 1,
      gatewayRef: "",
      status: "PENDING_GATEWAY_VERIFICATION",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid pending order succeeds
  await assertSucceeds(
    aDb.collection("payment_orders").doc("ord_1").set({
      userId: STUDENT_A,
      userEmail: "a@example.com",
      courseId: "c_paid",
      courseTitle: "Paid Course",
      amountInr: 1499,
      gatewayRef: "PENDING",
      status: "PENDING_GATEWAY_VERIFICATION",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student cannot self-verify or read another user's orders
  await assertFails(
    aDb.collection("payment_orders").doc("ord_1").update({
      status: "VERIFIED",
      updatedAt: nowMinus(1000),
    })
  );
  await assertFails(bDb.collection("payment_orders").doc("ord_1").get());
  await assertFails(aDb.collection("payment_orders").get());

  // Filtered own query succeeds
  await assertSucceeds(
    aDb.collection("payment_orders").where("userId", "==", STUDENT_A).get()
  );

  // Admin can verify payment order
  await assertSucceeds(
    adminDb.collection("payment_orders").doc("ord_1").update({
      status: "VERIFIED",
      gatewayRef: "UPI_REF_998877",
      updatedAt: nowMinus(1000),
    })
  );

  // Student can cancel own pending order
  await assertSucceeds(
    aDb.collection("payment_orders").doc("ord_2").set({
      userId: STUDENT_A,
      userEmail: "a@example.com",
      courseId: "c_paid",
      courseTitle: "Paid Course",
      amountInr: 1499,
      gatewayRef: "PENDING",
      status: "PENDING_GATEWAY_VERIFICATION",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aDb.collection("payment_orders").doc("ord_2").update({
      status: "CANCELLED",
      updatedAt: nowMinus(500),
    })
  );
});

test("Test attempts and saved notes are isolated per student", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const ts = nowMinus(10000);
    await db.collection("tests").doc("t1").set({
      title: "BPSC Daily MCQ 1",
      category: "BPSC",
      subject: "BIHAR_GK",
      testType: "DAILY_MCQ",
      durationMinutes: 10,
      questionCount: 5,
      totalMarks: 5,
      negativeMarking: 0.25,
      freeAccess: true,
      published: true,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("materials").doc("m1").set({
      courseId: "",
      category: "BPSC",
      subject: "HISTORY",
      materialType: "NOTES",
      title: "Modern History Notes",
      summary: "Concise chapter notes for BPSC.",
      pages: 18,
      resourceUrl: "https://example.com/notes.pdf",
      freeAccess: true,
      published: true,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const bDb = testEnv.authenticatedContext(STUDENT_B).firestore();
  const ts = nowMinus(1500);

  await assertSucceeds(
    aDb.collection("users").doc(STUDENT_A).collection("test_attempts").doc("att_1").set({
      userId: STUDENT_A,
      testId: "t1",
      testTitle: "BPSC Daily MCQ 1",
      category: "BPSC",
      totalQuestions: 5,
      answeredCount: 5,
      correctCount: 4,
      incorrectCount: 1,
      unansweredCount: 0,
      score: 3.75,
      totalMarks: 5,
      accuracyPercent: 80,
      timeTakenSeconds: 185,
      selectedAnswers: [0, 1, 2, 0, 3],
      createdAt: ts,
    })
  );

  await assertFails(
    bDb.collection("users").doc(STUDENT_A).collection("test_attempts").get()
  );

  await assertSucceeds(
    aDb.collection("users").doc(STUDENT_A).collection("saved_notes").doc("m1").set({
      userId: STUDENT_A,
      materialId: "m1",
      title: "Modern History Notes",
      materialType: "NOTES",
      category: "BPSC",
      savedAt: ts,
    })
  );

  await assertFails(
    bDb.collection("users").doc(STUDENT_A).collection("saved_notes").doc("m1").delete()
  );
});
