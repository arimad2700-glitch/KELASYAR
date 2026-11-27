package com.example.data

import android.content.Context
import com.example.R
import com.example.model.Announcement
import com.example.model.AttendanceRecord
import com.example.model.AttendanceStatus
import com.example.model.DescriptiveEvaluation
import com.example.model.DescriptiveLevel
import com.example.model.Exam
import com.example.model.Homework
import com.example.model.MonthlyReportCard
import com.example.model.ParentMessage
import com.example.model.ParentPortal
import com.example.model.PortalRecord
import com.example.model.PortalRecordType
import com.example.model.SchoolClass
import com.example.model.Student
import com.example.util.PersianCalendar
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class KelasYarRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("کاربر باید با حساب گوگل وارد شده باشد.")
    }

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    private fun asciiId(prefix: String, raw: String): String {
        val hash = raw.hashCode().toUInt().toString(16)
        return "${prefix}_$hash"
    }

    private fun monthAsciiKey(monthName: String): String {
        val idx = PersianCalendar.schoolMonths.indexOf(monthName).let { if (it >= 0) it + 1 else 0 }
        return "m$idx"
    }

    private fun <T> observeUserCollection(
        uid: String,
        collectionName: String,
        clazz: Class<T>,
    ): Flow<List<T>> = flow {
        require(uid.isNotBlank()) { "شناسه کاربر معتبر نیست." }
        val path = "users/$uid/$collectionName"
        emitAll(
            userRoot(uid).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeClasses(uid: String): Flow<List<SchoolClass>> =
        observeUserCollection(uid, "classes", SchoolClass::class.java)

    fun observeStudents(uid: String): Flow<List<Student>> =
        observeUserCollection(uid, "students", Student::class.java)

    fun observeHomework(uid: String): Flow<List<Homework>> =
        observeUserCollection(uid, "homework", Homework::class.java)

    fun observeExams(uid: String): Flow<List<Exam>> =
        observeUserCollection(uid, "exams", Exam::class.java)

    fun observeAttendance(uid: String): Flow<List<AttendanceRecord>> =
        observeUserCollection(uid, "attendance", AttendanceRecord::class.java)

    fun observeEvaluations(uid: String): Flow<List<DescriptiveEvaluation>> =
        observeUserCollection(uid, "evaluations", DescriptiveEvaluation::class.java)

    fun observeReportCards(uid: String): Flow<List<MonthlyReportCard>> =
        observeUserCollection(uid, "reportCards", MonthlyReportCard::class.java)

    fun observeAnnouncements(uid: String): Flow<List<Announcement>> =
        observeUserCollection(uid, "announcements", Announcement::class.java)

    fun observeMessages(uid: String): Flow<List<ParentMessage>> =
        observeUserCollection(uid, "messages", ParentMessage::class.java)

    fun observeParentPortal(token: String): Flow<ParentPortal?> = flow {
        val cleanToken = token.trim()
        require(cleanToken.matches(Regex("^[a-zA-Z0-9_\\-]{4,32}$"))) {
            "کد یا لینک اختصاصی والدین معتبر نیست."
        }
        val path = "parentPortals/$cleanToken"
        emitAll(
            db.collection("parentPortals").document(cleanToken)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            ParentPortal::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeParentRecords(token: String): Flow<List<PortalRecord>> = flow {
        val cleanToken = token.trim()
        require(cleanToken.matches(Regex("^[a-zA-Z0-9_\\-]{4,32}$"))) {
            "کد یا لینک اختصاصی والدین معتبر نیست."
        }
        val path = "parentPortals/$cleanToken/records"
        emitAll(
            db.collection("parentPortals").document(cleanToken)
                .collection("records")
                .whereEqualTo("parentToken", cleanToken)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PortalRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureDemoSeeded(teacherDisplayName: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("کاربر وارد نشده است."))
        return try {
            val existingClasses = userRoot(uid).collection("classes").limit(1).get().await()
            if (!existingClasses.isEmpty) {
                return Result.success(false)
            }
            seedDemoClassroomInternal(uid, teacherDisplayName.ifBlank { "آموزگار کلاس" })
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/classes")
            Result.failure(e)
        }
    }

    suspend fun createDemoClassroom(teacherDisplayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("کاربر وارد نشده است."))
        return try {
            seedDemoClassroomInternal(uid, teacherDisplayName.ifBlank { "آموزگار کلاس" })
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/classes")
            Result.failure(e)
        }
    }

    private suspend fun seedDemoClassroomInternal(uid: String, teacherName: String) {
        val today = PersianCalendar.todayFormatted()
        val month = PersianCalendar.currentSchoolMonth()
        val classId = "cls_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val subjects = listOf(
            "فارسی",
            "ریاضی",
            "علوم تجربی",
            "هدیه‌های آسمان",
            "مطالعات اجتماعی",
            "هنر و تربیت بدنی",
        )

        val classPayload = mapOf(
            "teacherUid" to uid,
            "name" to "چهارم الف",
            "schoolName" to "دبستان شکوفه‌ها",
            "gradeLevel" to "پایه چهارم ابتدایی",
            "subjects" to subjects,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        userRoot(uid).collection("classes").document(classId).set(classPayload).await()

        data class DemoStudentSeed(
            val id: String,
            val name: String,
            val parent: String,
            val code: String,
            val color: String,
            val token: String,
            val level: DescriptiveLevel,
            val status: AttendanceStatus,
            val message: String,
        )

        val uidTag = uid.filter { it.isLetterOrDigit() }.take(4).uppercase().ifEmpty { "DEMO" }
        val demoStudents = listOf(
            DemoStudentSeed(
                id = "stu_${classId}_1",
                name = "سارا محمدی",
                parent = "خانم و آقای محمدی",
                code = "۴۰۱",
                color = "#0D9488",
                token = "KLS_${uidTag}_SARA",
                level = DescriptiveLevel.VERY_GOOD,
                status = AttendanceStatus.PRESENT,
                message = "سارا امروز در خوانش درس فارسی و حل مسائل کسرها بسیار فعال بود."
            ),
            DemoStudentSeed(
                id = "stu_${classId}_2",
                name = "امیرعلی رضایی",
                parent = "آقای رضایی",
                code = "۴۰۲",
                color = "#F59E0B",
                token = "KLS_${uidTag}_AMIR",
                level = DescriptiveLevel.GOOD,
                status = AttendanceStatus.PRESENT,
                message = "پیشرفت امیرعلی در املا بسیار خوب است؛ لطفاً تمرین جدول ضرب در منزل ادامه یابد."
            ),
            DemoStudentSeed(
                id = "stu_${classId}_3",
                name = "نازنین زهرا کریمی",
                parent = "خانم کریمی",
                code = "۴۰۳",
                color = "#F97316",
                token = "KLS_${uidTag}_NAZ",
                level = DescriptiveLevel.VERY_GOOD,
                status = AttendanceStatus.PRESENT,
                message = "آزمایش علوم را با دقت و خلاقیت بالا به هم‌کلاسی‌ها ارائه داد."
            ),
            DemoStudentSeed(
                id = "stu_${classId}_4",
                name = "پارسا حسینی",
                parent = "آقای حسینی",
                code = "۴۰۴",
                color = "#0EA5E9",
                token = "KLS_${uidTag}_PARS",
                level = DescriptiveLevel.ACCEPTABLE,
                status = AttendanceStatus.ABSENT,
                message = "امروز غیبت داشتند؛ لطفاً تکلیف ریاضی صفحه ۴۲ را در منزل انجام دهند."
            ),
            DemoStudentSeed(
                id = "stu_${classId}_5",
                name = "مهسا جعفری",
                parent = "خانم جعفری",
                code = "۴۰۵",
                color = "#8B5CF6",
                token = "KLS_${uidTag}_MAHS",
                level = DescriptiveLevel.VERY_GOOD,
                status = AttendanceStatus.PRESENT,
                message = "دفتر مشق منظم و خط بسیار خوانا و مرتب دارد."
            ),
            DemoStudentSeed(
                id = "stu_${classId}_6",
                name = "طاها عباسی",
                parent = "آقای عباسی",
                code = "۴۰۶",
                color = "#10B981",
                token = "KLS_${uidTag}_TAHA",
                level = DescriptiveLevel.NEEDS_EFFORT,
                status = AttendanceStatus.EXCUSED,
                message = "برای درس ریاضی و روان‌خوانی فارسی نیازمند تمرین روزانه ۱۵ دقیقه‌ای در منزل است."
            ),
        )

        // Create students and their parentPortal headers first
        for (s in demoStudents) {
            userRoot(uid).collection("students").document(s.id).set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "fullName" to s.name,
                    "parentName" to s.parent,
                    "studentCode" to s.code,
                    "avatarColorHex" to s.color,
                    "parentToken" to s.token,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            db.collection("parentPortals").document(s.token).set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "className" to "چهارم الف",
                    "schoolName" to "دبستان شکوفه‌ها",
                    "gradeLevel" to "پایه چهارم ابتدایی",
                    "studentId" to s.id,
                    "studentName" to s.name,
                    "parentName" to s.parent,
                    "parentToken" to s.token,
                    "teacherName" to teacherName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }

        val hw1Id = "hw_${classId}_1"
        val hw2Id = "hw_${classId}_2"
        val hwList = listOf(
            Triple(hw1Id, "ریاضی", "حل تمرین‌های کسر صفحه ۴۲ و ۴۳") to Triple("سوالات ۱ تا ۵ در دفتر ریاضی با مداد رنگی رسم شود.", today, true),
            Triple(hw2Id, "فارسی", "روان‌خوانی و نوشتن یک صفحه املا از درس پنجم") to Triple("واژه‌های جدید درس در دفتر مشق نوشته و جمله‌سازی شود.", today, true),
        )
        for ((meta, details) in hwList) {
            val (hwId, subj, title) = meta
            val (desc, due, forToday) = details
            userRoot(uid).collection("homework").document(hwId).set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "subject" to subj,
                    "title" to title,
                    "description" to desc,
                    "dueDateJalali" to due,
                    "forToday" to forToday,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            for (s in demoStudents) {
                writePortalRecord(
                    token = s.token,
                    recordId = "rec_$hwId",
                    teacherUid = uid,
                    classId = classId,
                    studentId = s.id,
                    type = PortalRecordType.HOMEWORK,
                    title = title,
                    subtitle = subj,
                    body = desc,
                    badge = if (forToday) "تکلیف امروز" else "تکلیف",
                    dateJalali = due,
                    forToday = forToday,
                )
            }
        }

        val ex1Id = "ex_${classId}_1"
        val ex2Id = "ex_${classId}_2"
        val exams = listOf(
            listOf(ex1Id, "علوم تجربی", "آزمون مدادکاغذی فصل انرژی و گرما", "۱۴۰۵/۰۹/۱۲", "مباحث انرژی، دما و تغییر حالت مواد"),
            listOf(ex2Id, "ریاضی", "آزمون جمع‌بندی فصل کسرها و ضرب", "۱۴۰۵/۰۹/۱۸", "صفحات ۳۵ تا ۵۰ کتاب درسی"),
        )
        for (ex in exams) {
            userRoot(uid).collection("exams").document(ex[0]).set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "subject" to ex[1],
                    "title" to ex[2],
                    "examDateJalali" to ex[3],
                    "topics" to ex[4],
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            for (s in demoStudents) {
                writePortalRecord(
                    token = s.token,
                    recordId = "rec_${ex[0]}",
                    teacherUid = uid,
                    classId = classId,
                    studentId = s.id,
                    type = PortalRecordType.EXAM,
                    title = ex[2],
                    subtitle = ex[1],
                    body = ex[4],
                    badge = ex[3],
                    dateJalali = ex[3],
                )
            }
        }

        val annId = "ann_${classId}_1"
        userRoot(uid).collection("announcements").document(annId).set(
            mapOf(
                "teacherUid" to uid,
                "classId" to classId,
                "title" to "نشست صمیمی اولیا و معلم کلاس",
                "body" to "روز سه‌شنبه ساعت ۱۰:۳۰ صبح جهت بررسی روند پیشرفت توصیفی دانش‌آموزان در کلاس حضور به هم رسانید.",
                "dateJalali" to today,
                "important" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        for (s in demoStudents) {
            writePortalRecord(
                token = s.token,
                recordId = "rec_$annId",
                teacherUid = uid,
                classId = classId,
                studentId = s.id,
                type = PortalRecordType.ANNOUNCEMENT,
                title = "نشست صمیمی اولیا و معلم کلاس",
                subtitle = "اطلاعیه مهم کلاس چهارم الف",
                body = "روز سه‌شنبه ساعت ۱۰:۳۰ صبح جهت بررسی روند پیشرفت توصیفی دانش‌آموزان در کلاس حضور به هم رسانید.",
                badge = "فوری",
                dateJalali = today,
                important = true,
            )
        }

        val dateKey = today.replace("/", "")
            .map { ch -> if (ch in '۰'..'۹') ('0' + (ch - '۰')) else ch }
            .joinToString("")
            .ifBlank { "14050906" }

        for (s in demoStudents) {
            // Attendance
            val attId = "att_${s.id}_$dateKey"
            val attNote = when (s.status) {
                AttendanceStatus.PRESENT -> "حضور به‌موقع در کلاس"
                AttendanceStatus.ABSENT -> "غیبت ثبت شده — نیاز به اطلاع‌رسانی ولی"
                AttendanceStatus.EXCUSED -> "مرخصی با هماهنگی ولی"
            }
            userRoot(uid).collection("attendance").document(attId).set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "studentId" to s.id,
                    "studentName" to s.name,
                    "dateJalali" to today,
                    "status" to s.status.name,
                    "note" to attNote,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writePortalRecord(
                token = s.token,
                recordId = "rec_$attId",
                teacherUid = uid,
                classId = classId,
                studentId = s.id,
                type = PortalRecordType.ATTENDANCE,
                title = "وضعیت حضور: ${s.status.persianLabel}",
                subtitle = today,
                body = attNote,
                badge = s.status.persianLabel,
                dateJalali = today,
            )

            // Subject evaluations for top 4 core subjects
            val sampleSubjects = listOf("فارسی", "ریاضی", "علوم تجربی", "هدیه‌های آسمان")
            for ((idx, subj) in sampleSubjects.withIndex()) {
                val evalLevel = when {
                    idx == 1 && s.level == DescriptiveLevel.NEEDS_EFFORT -> DescriptiveLevel.NEEDS_EFFORT
                    idx == 2 && s.level == DescriptiveLevel.GOOD -> DescriptiveLevel.VERY_GOOD
                    else -> s.level
                }
                val evalId = asciiId("eval_${s.id}_${monthAsciiKey(month)}", subj)
                val comment = when (evalLevel) {
                    DescriptiveLevel.VERY_GOOD -> "تسلط کامل بر مفاهیم $subj و مشارکت عالی در کلاس."
                    DescriptiveLevel.GOOD -> "پیشرفت خوب در درس $subj؛ با تمرین بیشتر به عالی می‌رسد."
                    DescriptiveLevel.ACCEPTABLE -> "نیاز به مرور بیشتر تمرین‌های کتاب در درس $subj."
                    DescriptiveLevel.NEEDS_EFFORT -> "نیازمند تمرین روزانه و همراهی بیشتر در منزل در درس $subj."
                }
                userRoot(uid).collection("evaluations").document(evalId).set(
                    mapOf(
                        "teacherUid" to uid,
                        "classId" to classId,
                        "studentId" to s.id,
                        "studentName" to s.name,
                        "subject" to subj,
                        "monthName" to month,
                        "level" to evalLevel.name,
                        "comment" to comment,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                writePortalRecord(
                    token = s.token,
                    recordId = "rec_$evalId",
                    teacherUid = uid,
                    classId = classId,
                    studentId = s.id,
                    type = PortalRecordType.EVALUATION,
                    title = subj,
                    subtitle = "ارزشیابی ماه $month",
                    body = comment,
                    badge = evalLevel.persianLabel,
                    monthName = month,
                )
            }

            // Issue initial Monthly Report Card
            val rcId = "rc_${classId}_${s.id}_${monthAsciiKey(month)}"
            val presentC = if (s.status == AttendanceStatus.PRESENT) 21L else 19L
            val absentC = if (s.status == AttendanceStatus.ABSENT) 2L else 0L
            val excusedC = if (s.status == AttendanceStatus.EXCUSED) 1L else 0L
            val rcSummary = "کارنامه توصیفی ماه $month برای ${s.name}: عملکرد کلی در سطح «${s.level.persianLabel}» ارزیابی شده است."
            userRoot(uid).collection("reportCards").document(rcId).set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "studentId" to s.id,
                    "studentName" to s.name,
                    "monthName" to month,
                    "overallLevel" to s.level.name,
                    "teacherSummary" to rcSummary,
                    "presentCount" to presentC,
                    "absentCount" to absentC,
                    "excusedCount" to excusedC,
                    "subjectCount" to 4L,
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writePortalRecord(
                token = s.token,
                recordId = "rec_$rcId",
                teacherUid = uid,
                classId = classId,
                studentId = s.id,
                type = PortalRecordType.REPORT_CARD,
                title = "کارنامه ماه $month",
                subtitle = "وضعیت کلی: ${s.level.persianLabel}",
                body = rcSummary,
                badge = s.level.persianLabel,
                monthName = month,
                presentCount = presentC,
                absentCount = absentC,
                excusedCount = excusedC,
            )

            // Direct message
            val msgId = "msg_${s.id}_1"
            userRoot(uid).collection("messages").document(msgId).set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "studentId" to s.id,
                    "studentName" to s.name,
                    "senderName" to teacherName,
                    "body" to s.message,
                    "dateJalali" to today,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writePortalRecord(
                token = s.token,
                recordId = "rec_$msgId",
                teacherUid = uid,
                classId = classId,
                studentId = s.id,
                type = PortalRecordType.MESSAGE,
                title = "پیام از $teacherName",
                subtitle = "پیام اختصاصی والدین ${s.name}",
                body = s.message,
                badge = today,
                dateJalali = today,
            )
        }
    }

    private suspend fun writePortalRecord(
        token: String,
        recordId: String,
        teacherUid: String,
        classId: String,
        studentId: String,
        type: PortalRecordType,
        title: String,
        subtitle: String,
        body: String,
        badge: String,
        dateJalali: String = "",
        monthName: String = "",
        forToday: Boolean = false,
        important: Boolean = false,
        presentCount: Long = 0L,
        absentCount: Long = 0L,
        excusedCount: Long = 0L,
    ) {
        val cleanRecordId = recordId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val payload = mapOf(
            "teacherUid" to teacherUid,
            "parentToken" to token,
            "classId" to classId,
            "studentId" to studentId,
            "recordType" to type.name,
            "title" to title.take(140).ifBlank { "اطلاعیه" },
            "subtitle" to subtitle.take(140),
            "body" to body.take(800),
            "badge" to badge.take(40),
            "dateJalali" to dateJalali.take(40),
            "monthName" to monthName.take(30),
            "forToday" to forToday,
            "important" to important,
            "presentCount" to presentCount,
            "absentCount" to absentCount,
            "excusedCount" to excusedCount,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        db.collection("parentPortals").document(token)
            .collection("records").document(cleanRecordId)
            .set(payload)
            .await()
    }

    suspend fun addClass(
        name: String,
        schoolName: String,
        gradeLevel: String,
        subjects: List<String>,
    ): Result<String> {
        var path = "users/unauthenticated/classes"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanSchool = schoolName.trim()
            val cleanGrade = gradeLevel.trim()
            val cleanSubjects = subjects.map { it.trim() }.filter { it.isNotEmpty() }.take(15)
            require(cleanName.isNotEmpty() && cleanName.length <= 80) { "نام کلاس باید بین ۱ تا ۸۰ حرف باشد." }
            require(cleanSchool.isNotEmpty() && cleanSchool.length <= 100) { "نام مدرسه معتبر نیست." }
            require(cleanGrade.isNotEmpty() && cleanGrade.length <= 50) { "پایه تحصیلی معتبر نیست." }
            require(cleanSubjects.isNotEmpty()) { "حداقل یک درس باید انتخاب شود." }

            val docRef = userRoot(uid).collection("classes").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "teacherUid" to uid,
                    "name" to cleanName,
                    "schoolName" to cleanSchool,
                    "gradeLevel" to cleanGrade,
                    "subjects" to cleanSubjects,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addStudent(
        schoolClass: SchoolClass,
        fullName: String,
        parentName: String,
        studentCode: String,
        avatarColorHex: String,
        teacherName: String,
    ): Result<Unit> {
        var path = "users/unauthenticated/students"
        return try {
            val uid = requireUserId()
            val cleanName = fullName.trim()
            val cleanParent = parentName.trim().ifBlank { "ولی $cleanName" }
            val cleanCode = studentCode.trim().ifBlank { "۱۰۰" }
            require(cleanName.isNotEmpty() && cleanName.length <= 80) { "نام دانش‌آموز معتبر نیست." }
            val token = PersianCalendar.generateParentToken()
            val docRef = userRoot(uid).collection("students").document()
            path = docRef.path

            docRef.set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to schoolClass.id,
                    "fullName" to cleanName,
                    "parentName" to cleanParent.take(80),
                    "studentCode" to cleanCode.take(30),
                    "avatarColorHex" to avatarColorHex,
                    "parentToken" to token,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            db.collection("parentPortals").document(token).set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to schoolClass.id,
                    "className" to schoolClass.name,
                    "schoolName" to schoolClass.schoolName,
                    "gradeLevel" to schoolClass.gradeLevel,
                    "studentId" to docRef.id,
                    "studentName" to cleanName,
                    "parentName" to cleanParent.take(80),
                    "parentToken" to token,
                    "teacherName" to teacherName.ifBlank { "آموزگار کلاس" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudent(student: Student): Result<Unit> {
        var path = "users/unauthenticated/students/${student.id}"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("students").document(student.id)
            path = docRef.path
            docRef.delete().await()
            if (student.parentToken.isNotBlank()) {
                db.collection("parentPortals").document(student.parentToken).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addHomework(
        classId: String,
        subject: String,
        title: String,
        description: String,
        dueDateJalali: String,
        forToday: Boolean,
        classStudents: List<Student>,
    ): Result<Unit> {
        var path = "users/unauthenticated/homework"
        return try {
            val uid = requireUserId()
            require(title.trim().isNotEmpty() && title.trim().length <= 120) { "عنوان تکلیف معتبر نیست." }
            val docRef = userRoot(uid).collection("homework").document()
            path = docRef.path
            val cleanTitle = title.trim()
            val cleanDesc = description.trim().take(500)
            val cleanDate = dueDateJalali.trim().ifBlank { PersianCalendar.todayFormatted() }.take(40)
            docRef.set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "subject" to subject.trim().take(60),
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "dueDateJalali" to cleanDate,
                    "forToday" to forToday,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            for (s in classStudents) {
                if (s.parentToken.isNotBlank()) {
                    writePortalRecord(
                        token = s.parentToken,
                        recordId = "rec_${docRef.id}",
                        teacherUid = uid,
                        classId = classId,
                        studentId = s.id,
                        type = PortalRecordType.HOMEWORK,
                        title = cleanTitle,
                        subtitle = subject.trim(),
                        body = cleanDesc,
                        badge = if (forToday) "تکلیف امروز" else "تکلیف",
                        dateJalali = cleanDate,
                        forToday = forToday,
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHomework(homeworkId: String, classStudents: List<Student>): Result<Unit> {
        var path = "users/unauthenticated/homework/$homeworkId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("homework").document(homeworkId)
            path = docRef.path
            docRef.delete().await()
            for (s in classStudents) {
                if (s.parentToken.isNotBlank()) {
                    db.collection("parentPortals").document(s.parentToken)
                        .collection("records").document("rec_$homeworkId").delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addExam(
        classId: String,
        subject: String,
        title: String,
        examDateJalali: String,
        topics: String,
        classStudents: List<Student>,
    ): Result<Unit> {
        var path = "users/unauthenticated/exams"
        return try {
            val uid = requireUserId()
            require(title.trim().isNotEmpty() && title.trim().length <= 120) { "عنوان امتحان معتبر نیست." }
            val docRef = userRoot(uid).collection("exams").document()
            path = docRef.path
            val cleanTitle = title.trim()
            val cleanDate = examDateJalali.trim().ifBlank { PersianCalendar.todayFormatted() }.take(40)
            val cleanTopics = topics.trim().take(400)
            docRef.set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "subject" to subject.trim().take(60),
                    "title" to cleanTitle,
                    "examDateJalali" to cleanDate,
                    "topics" to cleanTopics,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            for (s in classStudents) {
                if (s.parentToken.isNotBlank()) {
                    writePortalRecord(
                        token = s.parentToken,
                        recordId = "rec_${docRef.id}",
                        teacherUid = uid,
                        classId = classId,
                        studentId = s.id,
                        type = PortalRecordType.EXAM,
                        title = cleanTitle,
                        subtitle = subject.trim(),
                        body = cleanTopics,
                        badge = cleanDate,
                        dateJalali = cleanDate,
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteExam(examId: String, classStudents: List<Student>): Result<Unit> {
        var path = "users/unauthenticated/exams/$examId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("exams").document(examId)
            path = docRef.path
            docRef.delete().await()
            for (s in classStudents) {
                if (s.parentToken.isNotBlank()) {
                    db.collection("parentPortals").document(s.parentToken)
                        .collection("records").document("rec_$examId").delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAttendance(
        student: Student,
        dateJalali: String,
        status: AttendanceStatus,
        note: String = "",
    ): Result<Unit> {
        var path = "users/unauthenticated/attendance"
        return try {
            val uid = requireUserId()
            val dateKey = dateJalali.replace("/", "")
                .map { ch -> if (ch in '۰'..'۹') ('0' + (ch - '۰')) else ch }
                .filter { it.isLetterOrDigit() }
                .joinToString("")
                .ifBlank { "today" }
            val docId = "att_${student.id}_$dateKey"
            val docRef = userRoot(uid).collection("attendance").document(docId)
            path = docRef.path
            val cleanNote = note.trim().take(200)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "status" to status.name,
                        "note" to cleanNote,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "teacherUid" to uid,
                        "classId" to student.classId,
                        "studentId" to student.id,
                        "studentName" to student.fullName,
                        "dateJalali" to dateJalali.take(30),
                        "status" to status.name,
                        "note" to cleanNote,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            if (student.parentToken.isNotBlank()) {
                writePortalRecord(
                    token = student.parentToken,
                    recordId = "rec_$docId",
                    teacherUid = uid,
                    classId = student.classId,
                    studentId = student.id,
                    type = PortalRecordType.ATTENDANCE,
                    title = "وضعیت حضور: ${status.persianLabel}",
                    subtitle = dateJalali,
                    body = cleanNote.ifBlank { "ثبت حضور و غیاب روزانه در تاریخ $dateJalali" },
                    badge = status.persianLabel,
                    dateJalali = dateJalali,
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveEvaluation(
        student: Student,
        subject: String,
        monthName: String,
        level: DescriptiveLevel,
        comment: String,
    ): Result<Unit> {
        var path = "users/unauthenticated/evaluations"
        return try {
            val uid = requireUserId()
            val docId = asciiId("eval_${student.id}_${monthAsciiKey(monthName)}", subject)
            val docRef = userRoot(uid).collection("evaluations").document(docId)
            path = docRef.path
            val cleanComment = comment.trim().take(400)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "level" to level.name,
                        "comment" to cleanComment,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "teacherUid" to uid,
                        "classId" to student.classId,
                        "studentId" to student.id,
                        "studentName" to student.fullName,
                        "subject" to subject.trim().take(60),
                        "monthName" to monthName.trim().take(30),
                        "level" to level.name,
                        "comment" to cleanComment,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            if (student.parentToken.isNotBlank()) {
                writePortalRecord(
                    token = student.parentToken,
                    recordId = "rec_$docId",
                    teacherUid = uid,
                    classId = student.classId,
                    studentId = student.id,
                    type = PortalRecordType.EVALUATION,
                    title = subject.trim(),
                    subtitle = "ارزشیابی ماه $monthName",
                    body = cleanComment.ifBlank { level.shortHint },
                    badge = level.persianLabel,
                    monthName = monthName,
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun issueReportCard(
        student: Student,
        monthName: String,
        overallLevel: DescriptiveLevel,
        teacherSummary: String,
        presentCount: Long,
        absentCount: Long,
        excusedCount: Long,
        subjectCount: Long,
    ): Result<Unit> {
        var path = "users/unauthenticated/reportCards"
        return try {
            val uid = requireUserId()
            val docId = "rc_${student.classId}_${student.id}_${monthAsciiKey(monthName)}"
            val docRef = userRoot(uid).collection("reportCards").document(docId)
            path = docRef.path
            val cleanSummary = teacherSummary.trim().take(500)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "overallLevel" to overallLevel.name,
                        "teacherSummary" to cleanSummary,
                        "presentCount" to presentCount,
                        "absentCount" to absentCount,
                        "excusedCount" to excusedCount,
                        "subjectCount" to subjectCount,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "teacherUid" to uid,
                        "classId" to student.classId,
                        "studentId" to student.id,
                        "studentName" to student.fullName,
                        "monthName" to monthName.trim().take(30),
                        "overallLevel" to overallLevel.name,
                        "teacherSummary" to cleanSummary,
                        "presentCount" to presentCount,
                        "absentCount" to absentCount,
                        "excusedCount" to excusedCount,
                        "subjectCount" to subjectCount,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            if (student.parentToken.isNotBlank()) {
                writePortalRecord(
                    token = student.parentToken,
                    recordId = "rec_$docId",
                    teacherUid = uid,
                    classId = student.classId,
                    studentId = student.id,
                    type = PortalRecordType.REPORT_CARD,
                    title = "کارنامه ماه $monthName",
                    subtitle = "ارزیابی کلی: ${overallLevel.persianLabel}",
                    body = cleanSummary.ifBlank { "کارنامه ماه $monthName صادر شد." },
                    badge = overallLevel.persianLabel,
                    monthName = monthName,
                    presentCount = presentCount,
                    absentCount = absentCount,
                    excusedCount = excusedCount,
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addAnnouncement(
        classId: String,
        title: String,
        body: String,
        important: Boolean,
        classStudents: List<Student>,
    ): Result<Unit> {
        var path = "users/unauthenticated/announcements"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanBody = body.trim().take(800)
            require(cleanTitle.isNotEmpty() && cleanBody.isNotEmpty()) { "عنوان و متن اطلاعیه الزامی است." }
            val today = PersianCalendar.todayFormatted()
            val docRef = userRoot(uid).collection("announcements").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to classId,
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "dateJalali" to today,
                    "important" to important,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            for (s in classStudents) {
                if (s.parentToken.isNotBlank()) {
                    writePortalRecord(
                        token = s.parentToken,
                        recordId = "rec_${docRef.id}",
                        teacherUid = uid,
                        classId = classId,
                        studentId = s.id,
                        type = PortalRecordType.ANNOUNCEMENT,
                        title = cleanTitle,
                        subtitle = "اطلاعیه کلاس",
                        body = cleanBody,
                        badge = if (important) "مهم" else "اطلاعیه",
                        dateJalali = today,
                        important = important,
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendParentMessage(
        student: Student,
        senderName: String,
        body: String,
    ): Result<Unit> {
        var path = "users/unauthenticated/messages"
        return try {
            val uid = requireUserId()
            val cleanBody = body.trim().take(600)
            require(cleanBody.isNotEmpty()) { "متن پیام نمی‌تواند خالی باشد." }
            val today = PersianCalendar.todayFormatted()
            val cleanSender = senderName.trim().ifBlank { "آموزگار کلاس" }.take(80)
            val docRef = userRoot(uid).collection("messages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "teacherUid" to uid,
                    "classId" to student.classId,
                    "studentId" to student.id,
                    "studentName" to student.fullName,
                    "senderName" to cleanSender,
                    "body" to cleanBody,
                    "dateJalali" to today,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            if (student.parentToken.isNotBlank()) {
                writePortalRecord(
                    token = student.parentToken,
                    recordId = "rec_${docRef.id}",
                    teacherUid = uid,
                    classId = student.classId,
                    studentId = student.id,
                    type = PortalRecordType.MESSAGE,
                    title = "پیام از $cleanSender",
                    subtitle = "پیام اختصاصی والدین ${student.fullName}",
                    body = cleanBody,
                    badge = today,
                    dateJalali = today,
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
