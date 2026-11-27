const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const TEACHER_A = "teacher_alice_uid";
const TEACHER_B = "teacher_bob_uid";
const PARENT_C = "parent_charlie_uid";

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

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated user: denied across all teacher and parent portal collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(TEACHER_A).collection("classes").get());
  await assertFails(unauthDb.collection("users").doc(TEACHER_A).collection("students").get());
  await assertFails(unauthDb.collection("parentPortals").doc("KLS_TOKEN_1").get());
  await assertFails(unauthDb.collection("parentPortals").get());
});

test("Teacher owner: valid Kotlin payloads succeed for class, student, homework, exam, attendance, evaluation, reportCard, announcement, message", async () => {
  const aliceDb = testEnv.authenticatedContext(TEACHER_A).firestore();
  const ts = pastDate(5000);

  // 1. Class
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("classes").doc("cls_4a").set({
      teacherUid: TEACHER_A,
      name: "چهارم الف",
      schoolName: "دبستان شکوفه‌ها",
      gradeLevel: "چهارم ابتدایی",
      subjects: ["فارسی", "ریاضی", "علوم تجربی"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 2. Student
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("students").doc("stu_1").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      fullName: "سارا محمدی",
      parentName: "آقای محمدی",
      studentCode: "401",
      avatarColorHex: "#0D9488",
      parentToken: "KLS_8F3K9M2P",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 3. Homework
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("homework").doc("hw_1").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      subject: "ریاضی",
      title: "تمرین صفحه ۴۲",
      description: "مسائل کسرها حل شود",
      dueDateJalali: "۱۴۰۵/۰۹/۰۷",
      forToday: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 4. Exam
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("exams").doc("ex_1").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      subject: "علوم تجربی",
      title: "آزمون فصل سوم",
      examDateJalali: "۱۴۰۵/۰۹/۱۲",
      topics: "مباحث انرژی و حرکت",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 5. Attendance
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("attendance").doc("att_1").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      studentId: "stu_1",
      studentName: "سارا محمدی",
      dateJalali: "۱۴۰۵/۰۹/۰۶",
      status: "PRESENT",
      note: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 6. Descriptive Evaluation
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("evaluations").doc("eval_1").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      studentId: "stu_1",
      studentName: "سارا محمدی",
      subject: "فارسی",
      monthName: "آذر",
      level: "VERY_GOOD",
      comment: "روان‌خوانی و املا بسیار عالی است.",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 7. Monthly Report Card
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("reportCards").doc("rc_1").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      studentId: "stu_1",
      studentName: "سارا محمدی",
      monthName: "آذر",
      overallLevel: "VERY_GOOD",
      teacherSummary: "عملکرد بسیار درخشان در طول ماه آذر.",
      presentCount: 20,
      absentCount: 0,
      excusedCount: 1,
      subjectCount: 5,
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 8. Announcement & Direct Message
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("announcements").doc("ann_1").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      title: "جلسه اولیا و مربیان",
      body: "سه‌شنبه ساعت ۱۰ صبح در سالن اجتماعات برگزار می‌شود.",
      dateJalali: "۱۴۰۵/۰۹/۰۶",
      important: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("messages").doc("msg_1").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      studentId: "stu_1",
      studentName: "سارا محمدی",
      senderName: "آموزگار کلاس",
      body: "سارا امروز در کار گروهی بسیار فعال بود.",
      dateJalali: "۱۴۰۵/۰۹/۰۶",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(TEACHER_A).collection("evaluations").doc("eval_1").update({
      level: "GOOD",
      comment: "نیاز به تمرین بیشتر در انشا.",
      updatedAt: pastDate(500),
    })
  );
});

test("Security bounds: reject @DocumentId 'id', shadow fields, future timestamps, invalid enums, and cross-teacher access", async () => {
  const aliceDb = testEnv.authenticatedContext(TEACHER_A).firestore();
  const bobDb = testEnv.authenticatedContext(TEACHER_B).firestore();
  const ts = pastDate(5000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(TEACHER_A).collection("students").doc("stu_1").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      fullName: "سارا محمدی",
      parentName: "آقای محمدی",
      studentCode: "401",
      avatarColorHex: "#0D9488",
      parentToken: "KLS_8F3K9M2P",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Cross-teacher isolation
  await assertFails(bobDb.collection("users").doc(TEACHER_A).collection("students").get());
  await assertFails(bobDb.collection("users").doc(TEACHER_A).collection("students").doc("stu_1").get());
  await assertFails(
    bobDb.collection("users").doc(TEACHER_A).collection("students").doc("stu_1").update({
      fullName: "Hijacked",
      updatedAt: pastDate(500),
    })
  );

  // Reject @DocumentId 'id' inside payload
  await assertFails(
    aliceDb.collection("users").doc(TEACHER_A).collection("classes").doc("cls_bad").set({
      id: "cls_bad",
      teacherUid: TEACHER_A,
      name: "چهارم ب",
      schoolName: "دبستان",
      gradeLevel: "چهارم",
      subjects: ["فارسی"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(TEACHER_A).collection("students").doc("stu_1").update({
      fullName: "سارا",
      isVerified: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(TEACHER_A).collection("homework").doc("hw_future").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      subject: "ریاضی",
      title: "تست",
      description: "",
      dueDateJalali: "۱۴۰۵/۰۹/۱۰",
      forToday: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: ts,
    })
  );

  // Reject invalid descriptive evaluation enum
  await assertFails(
    aliceDb.collection("users").doc(TEACHER_A).collection("evaluations").doc("eval_bad").set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      studentId: "stu_1",
      studentName: "سارا",
      subject: "ریاضی",
      monthName: "آذر",
      level: "A_PLUS",
      comment: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Parent portal: token-gated read works, listing all portals fails, and parents cannot mutate records", async () => {
  const aliceDb = testEnv.authenticatedContext(TEACHER_A).firestore();
  const parentDb = testEnv.authenticatedContext(PARENT_C).firestore();
  const ts = pastDate(5000);
  const token = "KLS_8F3K9M2P";

  await assertSucceeds(
    aliceDb.collection("parentPortals").doc(token).set({
      teacherUid: TEACHER_A,
      classId: "cls_4a",
      className: "چهارم الف",
      schoolName: "دبستان شکوفه‌ها",
      gradeLevel: "چهارم ابتدایی",
      studentId: "stu_1",
      studentName: "سارا محمدی",
      parentName: "آقای محمدی",
      parentToken: token,
      teacherName: "خانم رضوی",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("parentPortals").doc(token).collection("records").doc("rec_hw_1").set({
      teacherUid: TEACHER_A,
      parentToken: token,
      classId: "cls_4a",
      studentId: "stu_1",
      recordType: "HOMEWORK",
      title: "تمرین ریاضی صفحه ۴۲",
      subtitle: "ریاضی",
      body: "مسائل کسرها حل شود",
      badge: "تکلیف امروز",
      dateJalali: "۱۴۰۵/۰۹/۰۷",
      monthName: "آذر",
      forToday: true,
      important: false,
      presentCount: 0,
      absentCount: 0,
      excusedCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Listing all portals is strictly denied
  await assertFails(parentDb.collection("parentPortals").get());

  // Parent with exact token can read portal & query its records with parentToken filter
  await assertSucceeds(parentDb.collection("parentPortals").doc(token).get());
  await assertSucceeds(
    parentDb.collection("parentPortals").doc(token).collection("records")
      .where("parentToken", "==", token)
      .get()
  );

  // Parent cannot write/modify portal or records
  await assertFails(
    parentDb.collection("parentPortals").doc(token).update({
      studentName: "Modified",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    parentDb.collection("parentPortals").doc(token).collection("records").doc("rec_hw_1").update({
      title: "Changed",
      updatedAt: pastDate(500),
    })
  );
});
