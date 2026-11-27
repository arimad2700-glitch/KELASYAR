package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AttendanceStatus
import com.example.model.DescriptiveLevel
import com.example.model.SchoolClass
import com.example.model.Student
import com.example.ui.components.DescriptiveLevelBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedTabRow
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.GoodBg
import com.example.ui.theme.GoodBlue
import com.example.ui.theme.NeedsEffortBg
import com.example.ui.theme.NeedsEffortRose
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.VeryGoodBg
import com.example.ui.theme.VeryGoodGreen
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.VioletBg
import com.example.ui.viewmodel.ClassroomDashboardData
import com.example.util.PersianCalendar
import kotlin.math.roundToInt

@Composable
fun EvaluationsAndReportsScreen(
    data: ClassroomDashboardData,
    activeClass: SchoolClass?,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onSaveEvaluation: (student: Student, subject: String, monthName: String, level: DescriptiveLevel, comment: String) -> Unit,
    onIssueReportCard: (
        student: Student,
        monthName: String,
        overallLevel: DescriptiveLevel,
        teacherSummary: String,
        presentCount: Long,
        absentCount: Long,
        excusedCount: Long,
        subjectCount: Long,
    ) -> Unit,
) {
    val subjects = activeClass?.subjects?.ifEmpty { listOf("فارسی", "ریاضی", "علوم تجربی") }
        ?: listOf("فارسی", "ریاضی", "علوم تجربی")
    val classStudents = remember(data.students, activeClass) {
        data.students.filter { activeClass == null || it.classId == activeClass.id }
    }
    var selectedMonth by remember { mutableStateOf(PersianCalendar.currentSchoolMonth()) }
    var selectedSubject by remember(subjects) { mutableStateOf(subjects.first()) }
    var commentTarget by remember { mutableStateOf<Pair<Student, DescriptiveLevel>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        SegmentedTabRow(
            tabs = listOf("ارزشیابی دروس", "کارنامه ماهانه", "گزارش‌گیری"),
            selectedIndex = selectedSubTab.coerceIn(0, 2),
            onSelect = onSelectSubTab,
        )

        // Month selector strip shared across evaluation/report card/analytics
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PersianCalendar.schoolMonths.forEach { month ->
                val active = month == selectedMonth
                Surface(
                    color = if (active) SaffronSecondary else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(50),
                    tonalElevation = if (active) 0.dp else 1.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedMonth = month },
                ) {
                    Text(
                        text = month,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        when (selectedSubTab.coerceIn(0, 2)) {
            0 -> {
                // Per-subject Descriptive Evaluation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    subjects.forEach { subj ->
                        val active = subj == selectedSubject
                        Surface(
                            color = if (active) TealPrimary else TealContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedSubject = subj },
                        ) {
                            Text(
                                text = subj,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            )
                        }
                    }
                }

                if (classStudents.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.Grade,
                        title = "دانش‌آموزی ثبت نشده است",
                        subtitle = "پس از افزودن دانش‌آموز، ارزشیابی توصیفی هر درس را ثبت کنید.",
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(classStudents, key = { it.id }) { student ->
                            val existingEval = data.evaluations.firstOrNull {
                                it.studentId == student.id &&
                                    it.subject == selectedSubject &&
                                    it.monthName == selectedMonth
                            }
                            val currentLevel = existingEval?.levelEnum()

                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        StudentAvatar(student.fullName, student.avatarColorHex, 44.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = student.fullName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = "$selectedSubject • ماه $selectedMonth",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        if (currentLevel != null) {
                                            DescriptiveLevelBadge(currentLevel)
                                        }
                                    }

                                    // 4 Big Descriptive Level Buttons (2x2 grid for huge tap targets)
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            DescriptiveLevelButton(
                                                level = DescriptiveLevel.VERY_GOOD,
                                                selected = currentLevel == DescriptiveLevel.VERY_GOOD,
                                                onClick = {
                                                    onSaveEvaluation(
                                                        student,
                                                        selectedSubject,
                                                        selectedMonth,
                                                        DescriptiveLevel.VERY_GOOD,
                                                        existingEval?.comment ?: DescriptiveLevel.VERY_GOOD.shortHint,
                                                    )
                                                },
                                                modifier = Modifier.weight(1f),
                                            )
                                            DescriptiveLevelButton(
                                                level = DescriptiveLevel.GOOD,
                                                selected = currentLevel == DescriptiveLevel.GOOD,
                                                onClick = {
                                                    onSaveEvaluation(
                                                        student,
                                                        selectedSubject,
                                                        selectedMonth,
                                                        DescriptiveLevel.GOOD,
                                                        existingEval?.comment ?: DescriptiveLevel.GOOD.shortHint,
                                                    )
                                                },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            DescriptiveLevelButton(
                                                level = DescriptiveLevel.ACCEPTABLE,
                                                selected = currentLevel == DescriptiveLevel.ACCEPTABLE,
                                                onClick = {
                                                    onSaveEvaluation(
                                                        student,
                                                        selectedSubject,
                                                        selectedMonth,
                                                        DescriptiveLevel.ACCEPTABLE,
                                                        existingEval?.comment ?: DescriptiveLevel.ACCEPTABLE.shortHint,
                                                    )
                                                },
                                                modifier = Modifier.weight(1f),
                                            )
                                            DescriptiveLevelButton(
                                                level = DescriptiveLevel.NEEDS_EFFORT,
                                                selected = currentLevel == DescriptiveLevel.NEEDS_EFFORT,
                                                onClick = {
                                                    onSaveEvaluation(
                                                        student,
                                                        selectedSubject,
                                                        selectedMonth,
                                                        DescriptiveLevel.NEEDS_EFFORT,
                                                        existingEval?.comment ?: DescriptiveLevel.NEEDS_EFFORT.shortHint,
                                                    )
                                                },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }

                                    if (!existingEval?.comment.isNullOrBlank()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = "توضیح توصیفی: ${existingEval?.comment}",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(10.dp),
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            commentTarget = student to (currentLevel ?: DescriptiveLevel.GOOD)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                    ) {
                                        Icon(Icons.Default.EditNote, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("افزودن یا ویرایش توضیح توصیفی معلم")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Monthly Report Card Issuance
                MonthlyReportCardsSection(
                    data = data,
                    activeClass = activeClass,
                    classStudents = classStudents,
                    selectedMonth = selectedMonth,
                    onIssueReportCard = onIssueReportCard,
                )
            }

            else -> {
                // Analytics & Reporting
                ClassAnalyticsSection(
                    data = data,
                    activeClass = activeClass,
                    classStudents = classStudents,
                    selectedMonth = selectedMonth,
                )
            }
        }
    }

    commentTarget?.let { (student, level) ->
        val existingComment = data.evaluations.firstOrNull {
            it.studentId == student.id && it.subject == selectedSubject && it.monthName == selectedMonth
        }?.comment ?: ""
        var commentText by remember { mutableStateOf(existingComment) }
        var chosenLevel by remember { mutableStateOf(level) }

        AlertDialog(
            onDismissRequest = { commentTarget = null },
            title = { Text("توضیح توصیفی: ${student.fullName}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("$selectedSubject • ماه $selectedMonth", style = MaterialTheme.typography.bodySmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DescriptiveLevel.entries.forEach { lvl ->
                            Surface(
                                color = if (chosenLevel == lvl) lvl.color else lvl.bgColor,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { chosenLevel = lvl },
                            ) {
                                Text(
                                    text = lvl.persianLabel,
                                    color = if (chosenLevel == lvl) Color.White else lvl.color,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        label = { Text("شرح پیشرفت و توصیه معلم") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveEvaluation(student, selectedSubject, selectedMonth, chosenLevel, commentText)
                        commentTarget = null
                    },
                ) {
                    Text("ذخیره ارزشیابی")
                }
            },
            dismissButton = {
                TextButton(onClick = { commentTarget = null }) { Text("انصراف") }
            },
        )
    }
}

@Composable
private fun DescriptiveLevelButton(
    level: DescriptiveLevel,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) level.color else level.bgColor,
        shape = RoundedCornerShape(14.dp),
        border = if (selected) BorderStroke(2.dp, level.color) else null,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Text(
            text = level.persianLabel,
            color = if (selected) Color.White else level.color,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
        )
    }
}

@Composable
private fun MonthlyReportCardsSection(
    data: ClassroomDashboardData,
    activeClass: SchoolClass?,
    classStudents: List<Student>,
    selectedMonth: String,
    onIssueReportCard: (
        student: Student,
        monthName: String,
        overallLevel: DescriptiveLevel,
        teacherSummary: String,
        presentCount: Long,
        absentCount: Long,
        excusedCount: Long,
        subjectCount: Long,
    ) -> Unit,
) {
    var issuingStudent by remember { mutableStateOf<Student?>(null) }

    if (classStudents.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Default.Description,
            title = "دانش‌آموزی برای صدور کارنامه نیست",
            subtitle = "ابتدا دانش‌آموزان کلاس را ثبت کنید.",
        )
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = VioletBg),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = VioletAccent,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "صدور کارنامه ماهانه ($selectedMonth)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "کارنامه از ارزشیابی‌های دروس و حضور و غیاب جمع‌بندی و برای والدین منتشر می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        items(classStudents, key = { it.id }) { student ->
            val monthEvals = data.evaluations.filter {
                it.studentId == student.id && it.monthName == selectedMonth
            }
            val issuedCard = data.reportCards.firstOrNull {
                it.studentId == student.id && it.monthName == selectedMonth
            }
            val attList = data.attendance.filter { it.studentId == student.id }
            val presentC = attList.count { it.status == AttendanceStatus.PRESENT.name }.toLong()
            val absentC = attList.count { it.status == AttendanceStatus.ABSENT.name }.toLong()
            val excusedC = attList.count { it.status == AttendanceStatus.EXCUSED.name }.toLong()

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StudentAvatar(student.fullName, student.avatarColorHex, 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "ارزشیابی‌های ماه $selectedMonth: ${PersianCalendar.toPersianNumber(monthEvals.size)} درس • غیبت: ${PersianCalendar.toPersianNumber(absentC.toInt())}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (issuedCard != null) {
                            Surface(
                                color = VeryGoodBg,
                                shape = RoundedCornerShape(50),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = VeryGoodGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "صادر شده",
                                        color = VeryGoodGreen,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    if (monthEvals.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            monthEvals.forEach { ev ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(ev.subject, style = MaterialTheme.typography.bodyMedium)
                                    DescriptiveLevelBadge(ev.levelEnum())
                                }
                            }
                        }
                    }

                    if (issuedCard != null) {
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "نتیجه کلی کارنامه:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            DescriptiveLevelBadge(issuedCard.overallLevelEnum())
                        }
                        if (issuedCard.teacherSummary.isNotBlank()) {
                            Text(
                                text = issuedCard.teacherSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Button(
                        onClick = { issuingStudent = student },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (issuedCard != null) TealPrimary else VioletAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("issue_rc_${student.id}"),
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (issuedCard != null) "به‌روزرسانی کارنامه ماه $selectedMonth" else "صدور کارنامه ماه $selectedMonth",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    issuingStudent?.let { student ->
        val monthEvals = data.evaluations.filter {
            it.studentId == student.id && it.monthName == selectedMonth
        }
        val attList = data.attendance.filter { it.studentId == student.id }
        val presentC = attList.count { it.status == AttendanceStatus.PRESENT.name }.toLong().coerceAtLeast(18L)
        val absentC = attList.count { it.status == AttendanceStatus.ABSENT.name }.toLong()
        val excusedC = attList.count { it.status == AttendanceStatus.EXCUSED.name }.toLong()

        val suggestedLevel = remember(monthEvals) {
            if (monthEvals.isEmpty()) {
                DescriptiveLevel.GOOD
            } else {
                val avg = monthEvals.map { it.levelEnum().weight }.average()
                when {
                    avg >= 3.5 -> DescriptiveLevel.VERY_GOOD
                    avg >= 2.5 -> DescriptiveLevel.GOOD
                    avg >= 1.5 -> DescriptiveLevel.ACCEPTABLE
                    else -> DescriptiveLevel.NEEDS_EFFORT
                }
            }
        }
        var chosenOverall by remember { mutableStateOf(suggestedLevel) }
        var summaryText by remember {
            mutableStateOf(
                "عملکرد ${student.fullName} در ماه $selectedMonth در مجموع «${suggestedLevel.persianLabel}» ارزیابی گردید."
            )
        }

        AlertDialog(
            onDismissRequest = { issuingStudent = null },
            title = { Text("صدور کارنامه ماه $selectedMonth", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${student.fullName} • ${activeClass?.name ?: ""}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "جمع‌بندی ${PersianCalendar.toPersianNumber(monthEvals.size)} درس | حضور: ${PersianCalendar.toPersianNumber(presentC.toInt())} | غیبت: ${PersianCalendar.toPersianNumber(absentC.toInt())}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text("ارزیابی کلی کارنامه:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DescriptiveLevel.entries.forEach { lvl ->
                            Surface(
                                color = if (chosenOverall == lvl) lvl.color else lvl.bgColor,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { chosenOverall = lvl },
                            ) {
                                Text(
                                    text = lvl.persianLabel,
                                    color = if (chosenOverall == lvl) Color.White else lvl.color,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = summaryText,
                        onValueChange = { summaryText = it },
                        label = { Text("توضیح و جمع‌بندی نهایی معلم") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onIssueReportCard(
                            student,
                            selectedMonth,
                            chosenOverall,
                            summaryText,
                            presentC,
                            absentC,
                            excusedC,
                            monthEvals.size.toLong(),
                        )
                        issuingStudent = null
                    },
                    modifier = Modifier.testTag("confirm_issue_report_card_btn"),
                ) {
                    Text("صدور و ارسال به والدین")
                }
            },
            dismissButton = {
                TextButton(onClick = { issuingStudent = null }) { Text("انصراف") }
            },
        )
    }
}

@Composable
private fun ClassAnalyticsSection(
    data: ClassroomDashboardData,
    activeClass: SchoolClass?,
    classStudents: List<Student>,
    selectedMonth: String,
) {
    val classEvals = remember(data.evaluations, activeClass, selectedMonth) {
        data.evaluations.filter {
            (activeClass == null || it.classId == activeClass.id) && it.monthName == selectedMonth
        }
    }
    val classAttendance = remember(data.attendance, activeClass) {
        data.attendance.filter { activeClass == null || it.classId == activeClass.id }
    }
    val totalAtt = classAttendance.size.coerceAtLeast(1)
    val presentCount = classAttendance.count { it.status == AttendanceStatus.PRESENT.name }
    val attendancePercent = ((presentCount.toFloat() / totalAtt.toFloat()) * 100f).roundToInt()

    val levelCounts = remember(classEvals) {
        DescriptiveLevel.entries.associateWith { lvl ->
            classEvals.count { it.level == lvl.name }
        }
    }
    val totalEvals = classEvals.size.coerceAtLeast(1)
    val subjects = activeClass?.subjects?.ifEmpty { listOf("فارسی", "ریاضی", "علوم تجربی") }
        ?: listOf("فارسی", "ریاضی", "علوم تجربی")

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            SectionHeader(title = "گزارش تحلیلی کلاس • ماه $selectedMonth")
        }

        // Attendance & Report Card KPIs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = VeryGoodBg),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("نرخ حضور کلاس", style = MaterialTheme.typography.labelMedium, color = VeryGoodGreen)
                        Text(
                            text = "${PersianCalendar.toPersianNumber(attendancePercent)}٪",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = VeryGoodGreen,
                        )
                        Text(
                            text = "${PersianCalendar.toPersianNumber(presentCount)} حضور از ${PersianCalendar.toPersianNumber(classAttendance.size)} ثبت",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = GoodBg),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("ارزشیابی‌های ثبت‌شده", style = MaterialTheme.typography.labelMedium, color = GoodBlue)
                        Text(
                            text = PersianCalendar.toPersianNumber(classEvals.size),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoodBlue,
                        )
                        Text(
                            text = "بین ${PersianCalendar.toPersianNumber(classStudents.size)} دانش‌آموز",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        // Custom Canvas Bar Chart for Descriptive Levels Distribution
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BarChart, contentDescription = null, tint = TealPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "توزیع سطوح ارزشیابی توصیفی کلاس",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    DescriptiveLevel.entries.forEach { lvl ->
                        val count = levelCounts[lvl] ?: 0
                        val ratio = count.toFloat() / totalEvals.toFloat()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = lvl.persianLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${PersianCalendar.toPersianNumber(count)} مورد (${PersianCalendar.toPersianNumber((ratio * 100).roundToInt())}٪)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = lvl.color,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(14.dp)
                            ) {
                                drawRoundRect(
                                    color = lvl.bgColor,
                                    cornerRadius = CornerRadius(14f, 14f),
                                    size = size,
                                )
                                val fillW = (size.width * ratio).coerceAtLeast(if (count > 0) 18f else 0f)
                                if (fillW > 0f) {
                                    drawRoundRect(
                                        color = lvl.color,
                                        cornerRadius = CornerRadius(14f, 14f),
                                        topLeft = Offset.Zero,
                                        size = Size(fillW, size.height),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Per-Subject Breakdown
        item {
            SectionHeader(title = "گزارش عملکرد به تفکیک درس")
        }

        items(subjects) { subject ->
            val subjEvals = classEvals.filter { it.subject == subject }
            val topCount = subjEvals.count { it.level == DescriptiveLevel.VERY_GOOD.name }
            val effortCount = subjEvals.count { it.level == DescriptiveLevel.NEEDS_EFFORT.name }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = subject,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "تعداد ارزیابی: ${PersianCalendar.toPersianNumber(subjEvals.size)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = VeryGoodBg, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "خیلی خوب: ${PersianCalendar.toPersianNumber(topCount)}",
                                color = VeryGoodGreen,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                        if (effortCount > 0) {
                            Surface(color = NeedsEffortBg, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "نیاز به تلاش: ${PersianCalendar.toPersianNumber(effortCount)}",
                                    color = NeedsEffortRose,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
