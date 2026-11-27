package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AcceptableAmber
import com.example.ui.theme.AcceptableBg
import com.example.ui.theme.GoodBlue
import com.example.ui.theme.GoodBg
import com.example.ui.theme.NeedsEffortBg
import com.example.ui.theme.NeedsEffortRose
import com.example.ui.theme.VeryGoodBg
import com.example.ui.theme.VeryGoodGreen
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AttendanceStatus(
    val persianLabel: String,
    val color: Color,
    val bgColor: Color,
) {
    PRESENT("حاضر", VeryGoodGreen, VeryGoodBg),
    ABSENT("غایب", NeedsEffortRose, NeedsEffortBg),
    EXCUSED("غیبت موجه", AcceptableAmber, AcceptableBg);

    companion object {
        fun fromRaw(raw: String?): AttendanceStatus =
            entries.firstOrNull { it.name == raw } ?: PRESENT
    }
}

enum class DescriptiveLevel(
    val persianLabel: String,
    val shortHint: String,
    val color: Color,
    val bgColor: Color,
    val weight: Int,
) {
    VERY_GOOD("خیلی خوب", "تسلط کامل بر اهداف درس", VeryGoodGreen, VeryGoodBg, 4),
    GOOD("خوب", "درک مناسب و پیشرفت مطلوب", GoodBlue, GoodBg, 3),
    ACCEPTABLE("قابل قبول", "رسیدن به حداقل انتظارات", AcceptableAmber, AcceptableBg, 2),
    NEEDS_EFFORT("نیازمند تلاش بیشتر", "نیاز به تمرین و همراهی بیشتر", NeedsEffortRose, NeedsEffortBg, 1);

    companion object {
        fun fromRaw(raw: String?): DescriptiveLevel =
            entries.firstOrNull { it.name == raw } ?: GOOD
    }
}

enum class PortalRecordType(val persianTitle: String) {
    HOMEWORK("تکلیف"),
    EXAM("امتحان"),
    ATTENDANCE("حضور و غیاب"),
    EVALUATION("ارزشیابی توصیفی"),
    REPORT_CARD("کارنامه ماهانه"),
    ANNOUNCEMENT("اطلاعیه کلاس"),
    MESSAGE("پیام معلم");

    companion object {
        fun fromRaw(raw: String?): PortalRecordType =
            entries.firstOrNull { it.name == raw } ?: ANNOUNCEMENT
    }
}

@Keep
@IgnoreExtraProperties
data class SchoolClass(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val name: String = "",
    val schoolName: String = "",
    val gradeLevel: String = "",
    val subjects: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Student(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val classId: String = "",
    val fullName: String = "",
    val parentName: String = "",
    val studentCode: String = "",
    val avatarColorHex: String = "#0D9488",
    val parentToken: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Homework(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val classId: String = "",
    val subject: String = "",
    val title: String = "",
    val description: String = "",
    val dueDateJalali: String = "",
    val forToday: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Exam(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val classId: String = "",
    val subject: String = "",
    val title: String = "",
    val examDateJalali: String = "",
    val topics: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val classId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val dateJalali: String = "",
    val status: String = AttendanceStatus.PRESENT.name,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun statusEnum(): AttendanceStatus = AttendanceStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class DescriptiveEvaluation(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val classId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val subject: String = "",
    val monthName: String = "",
    val level: String = DescriptiveLevel.VERY_GOOD.name,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun levelEnum(): DescriptiveLevel = DescriptiveLevel.fromRaw(level)
}

@Keep
@IgnoreExtraProperties
data class MonthlyReportCard(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val classId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val monthName: String = "",
    val overallLevel: String = DescriptiveLevel.VERY_GOOD.name,
    val teacherSummary: String = "",
    val presentCount: Long = 0L,
    val absentCount: Long = 0L,
    val excusedCount: Long = 0L,
    val subjectCount: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun overallLevelEnum(): DescriptiveLevel = DescriptiveLevel.fromRaw(overallLevel)
}

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val classId: String = "",
    val title: String = "",
    val body: String = "",
    val dateJalali: String = "",
    val important: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ParentMessage(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val classId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val senderName: String = "",
    val body: String = "",
    val dateJalali: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ParentPortal(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val classId: String = "",
    val className: String = "",
    val schoolName: String = "",
    val gradeLevel: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val parentName: String = "",
    val parentToken: String = "",
    val teacherName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PortalRecord(
    @DocumentId val id: String = "",
    val teacherUid: String = "",
    val parentToken: String = "",
    val classId: String = "",
    val studentId: String = "",
    val recordType: String = PortalRecordType.HOMEWORK.name,
    val title: String = "",
    val subtitle: String = "",
    val body: String = "",
    val badge: String = "",
    val dateJalali: String = "",
    val monthName: String = "",
    val forToday: Boolean = false,
    val important: Boolean = false,
    val presentCount: Long = 0L,
    val absentCount: Long = 0L,
    val excusedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun recordTypeEnum(): PortalRecordType = PortalRecordType.fromRaw(recordType)
}
