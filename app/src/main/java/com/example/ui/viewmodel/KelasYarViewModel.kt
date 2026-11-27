package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KelasYarRepository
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
import com.example.model.SchoolClass
import com.example.model.Student
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ClassroomDashboardData(
    val classes: List<SchoolClass> = emptyList(),
    val students: List<Student> = emptyList(),
    val homework: List<Homework> = emptyList(),
    val exams: List<Exam> = emptyList(),
    val attendance: List<AttendanceRecord> = emptyList(),
    val evaluations: List<DescriptiveEvaluation> = emptyList(),
    val reportCards: List<MonthlyReportCard> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val messages: List<ParentMessage> = emptyList(),
)

data class ParentPortalData(
    val portal: ParentPortal? = null,
    val records: List<PortalRecord> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class KelasYarViewModel(
    private val repository: KelasYarRepository,
    private val currentUserId: String,
    val teacherDisplayName: String,
    initialParentToken: String = "",
) : ViewModel() {

    private val _selectedClassId = MutableStateFlow<String?>(null)
    val selectedClassId: StateFlow<String?> = _selectedClassId.asStateFlow()

    private val _parentToken = MutableStateFlow(initialParentToken)
    val parentToken: StateFlow<String> = _parentToken.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    private fun <T> safeFlow(flow: Flow<T>, tag: String): Flow<UiState<T>> =
        flow.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error in stream $tag", rootError)
                emit(UiState.Error(rootError.message ?: "خطا در دریافت اطلاعات از سرور"))
            }

    private val firstFiveFlow = combine(
        repository.observeClasses(currentUserId),
        repository.observeStudents(currentUserId),
        repository.observeHomework(currentUserId),
        repository.observeExams(currentUserId),
        repository.observeAttendance(currentUserId),
    ) { classes, students, homework, exams, attendance ->
        ClassroomDashboardData(
            classes = classes,
            students = students,
            homework = homework,
            exams = exams,
            attendance = attendance,
        )
    }

    private val lastFourFlow = combine(
        repository.observeEvaluations(currentUserId),
        repository.observeReportCards(currentUserId),
        repository.observeAnnouncements(currentUserId),
        repository.observeMessages(currentUserId),
    ) { evaluations, reportCards, announcements, messages ->
        ClassroomDashboardData(
            evaluations = evaluations,
            reportCards = reportCards,
            announcements = announcements,
            messages = messages,
        )
    }

    val dashboardState: StateFlow<UiState<ClassroomDashboardData>> =
        safeFlow(
            combine(firstFiveFlow, lastFourFlow) { a, b ->
                a.copy(
                    evaluations = b.evaluations,
                    reportCards = b.reportCards,
                    announcements = b.announcements,
                    messages = b.messages,
                )
            },
            "dashboard"
        ).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val parentPortalState: StateFlow<UiState<ParentPortalData>> =
        _parentToken.flatMapLatest { token ->
            val clean = token.trim()
            if (clean.length < 4) {
                flowOf(UiState.Success(ParentPortalData()))
            } else {
                safeFlow(
                    combine(
                        repository.observeParentPortal(clean),
                        repository.observeParentRecords(clean),
                    ) { portal, records ->
                        ParentPortalData(portal = portal, records = records)
                    },
                    "parentPortal"
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    init {
        viewModelScope.launch {
            val result = repository.ensureDemoSeeded(teacherDisplayName)
            result.onSuccess { seeded ->
                if (seeded) {
                    _snackbarMessage.value = "کلاس نمونه آزمایشی با ۶ دانش‌آموز با موفقیت ساخته شد!"
                }
            }.onFailure { err ->
                Log.w(TAG, "Demo seeding skipped/failed: ${err.message}")
            }
        }
    }

    fun selectClass(classId: String) {
        _selectedClassId.value = classId
    }

    fun setParentToken(token: String) {
        _parentToken.value = token.trim()
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun createDemoClass() {
        runMutation("کلاس نمونه آزمایشی جدید ایجاد شد.") {
            repository.createDemoClassroom(teacherDisplayName).map { }
        }
    }

    fun addClass(name: String, schoolName: String, gradeLevel: String, subjects: List<String>) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.addClass(name, schoolName, gradeLevel, subjects)
            _isActionBusy.value = false
            res.onSuccess { newId ->
                _selectedClassId.value = newId
                _snackbarMessage.value = "کلاس «$name» با موفقیت ثبت شد."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "خطا در ثبت کلاس"
            }
        }
    }

    fun addStudent(
        schoolClass: SchoolClass,
        fullName: String,
        parentName: String,
        studentCode: String,
        avatarColorHex: String,
    ) {
        runMutation("دانش‌آموز «$fullName» با لینک اختصاصی والدین ثبت شد.") {
            repository.addStudent(
                schoolClass = schoolClass,
                fullName = fullName,
                parentName = parentName,
                studentCode = studentCode,
                avatarColorHex = avatarColorHex,
                teacherName = teacherDisplayName,
            )
        }
    }

    fun deleteStudent(student: Student) {
        runMutation("پرونده دانش‌آموز حذف شد.") {
            repository.deleteStudent(student)
        }
    }

    fun addHomework(
        classId: String,
        subject: String,
        title: String,
        description: String,
        dueDateJalali: String,
        forToday: Boolean,
        classStudents: List<Student>,
    ) {
        runMutation("تکلیف جدید ثبت و به والدین ارسال شد.") {
            repository.addHomework(classId, subject, title, description, dueDateJalali, forToday, classStudents)
        }
    }

    fun deleteHomework(homeworkId: String, classStudents: List<Student>) {
        runMutation("تکلیف حذف شد.") {
            repository.deleteHomework(homeworkId, classStudents)
        }
    }

    fun addExam(
        classId: String,
        subject: String,
        title: String,
        examDateJalali: String,
        topics: String,
        classStudents: List<Student>,
    ) {
        runMutation("تاریخ امتحان ثبت شد.") {
            repository.addExam(classId, subject, title, examDateJalali, topics, classStudents)
        }
    }

    fun deleteExam(examId: String, classStudents: List<Student>) {
        runMutation("امتحان حذف شد.") {
            repository.deleteExam(examId, classStudents)
        }
    }

    fun markAttendance(
        student: Student,
        dateJalali: String,
        status: AttendanceStatus,
        note: String = "",
    ) {
        runMutation("وضعیت ${student.fullName}: ${status.persianLabel}") {
            repository.saveAttendance(student, dateJalali, status, note)
        }
    }

    fun markAllPresent(students: List<Student>, dateJalali: String) {
        viewModelScope.launch {
            _isActionBusy.value = true
            var failed = false
            for (s in students) {
                val res = repository.saveAttendance(s, dateJalali, AttendanceStatus.PRESENT, "حضور در کلاس")
                if (res.isFailure) failed = true
            }
            _isActionBusy.value = false
            _snackbarMessage.value = if (failed) {
                "برخی موارد با خطا مواجه شدند."
            } else {
                "همه دانش‌آموزان به عنوان «حاضر» ثبت شدند."
            }
        }
    }

    fun saveEvaluation(
        student: Student,
        subject: String,
        monthName: String,
        level: DescriptiveLevel,
        comment: String,
    ) {
        runMutation("ارزشیابی درس $subject برای ${student.fullName} ثبت شد.") {
            repository.saveEvaluation(student, subject, monthName, level, comment)
        }
    }

    fun issueReportCard(
        student: Student,
        monthName: String,
        overallLevel: DescriptiveLevel,
        teacherSummary: String,
        presentCount: Long,
        absentCount: Long,
        excusedCount: Long,
        subjectCount: Long,
    ) {
        runMutation("کارنامه ماه $monthName برای ${student.fullName} صادر و برای والدین ارسال شد!") {
            repository.issueReportCard(
                student = student,
                monthName = monthName,
                overallLevel = overallLevel,
                teacherSummary = teacherSummary,
                presentCount = presentCount,
                absentCount = absentCount,
                excusedCount = excusedCount,
                subjectCount = subjectCount,
            )
        }
    }

    fun addAnnouncement(
        classId: String,
        title: String,
        body: String,
        important: Boolean,
        classStudents: List<Student>,
    ) {
        runMutation("اطلاعیه کلاس منتشر شد.") {
            repository.addAnnouncement(classId, title, body, important, classStudents)
        }
    }

    fun sendParentMessage(
        student: Student,
        body: String,
    ) {
        runMutation("پیام برای والدین ${student.fullName} ارسال شد.") {
            repository.sendParentMessage(student, teacherDisplayName, body)
        }
    }

    private fun runMutation(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = block()
            _isActionBusy.value = false
            res.onSuccess {
                _snackbarMessage.value = successMsg
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "خطا در ذخیره اطلاعات"
            }
        }
    }

    private companion object {
        const val TAG = "KelasYarVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
