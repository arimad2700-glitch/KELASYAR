package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AttendanceStatus
import com.example.model.SchoolClass
import com.example.model.Student
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SegmentedTabRow
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.GoodBg
import com.example.ui.theme.GoodBlue
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import com.example.ui.viewmodel.ClassroomDashboardData
import com.example.util.PersianCalendar

@Composable
fun ClassroomOpsScreen(
    data: ClassroomDashboardData,
    activeClass: SchoolClass?,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onMarkAttendance: (Student, String, AttendanceStatus) -> Unit,
    onMarkAllPresent: (List<Student>, String) -> Unit,
    onAddHomework: (subject: String, title: String, desc: String, dueDate: String, forToday: Boolean, students: List<Student>) -> Unit,
    onDeleteHomework: (homeworkId: String, students: List<Student>) -> Unit,
    onAddExam: (subject: String, title: String, examDate: String, topics: String, students: List<Student>) -> Unit,
    onDeleteExam: (examId: String, students: List<Student>) -> Unit,
) {
    val today = remember { PersianCalendar.todayFormatted() }
    val classStudents = remember(data.students, activeClass) {
        data.students.filter { activeClass == null || it.classId == activeClass.id }
    }
    val classHomework = remember(data.homework, activeClass) {
        data.homework.filter { activeClass == null || it.classId == activeClass.id }
    }
    val classExams = remember(data.exams, activeClass) {
        data.exams.filter { activeClass == null || it.classId == activeClass.id }
    }
    val subjects = activeClass?.subjects?.ifEmpty { listOf("فارسی", "ریاضی", "علوم تجربی") }
        ?: listOf("فارسی", "ریاضی", "علوم تجربی")

    var showHomeworkDialog by remember { mutableStateOf(false) }
    var showExamDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        SegmentedTabRow(
            tabs = listOf("حضور و غیاب", "تکالیف", "امتحانات"),
            selectedIndex = selectedSubTab.coerceIn(0, 2),
            onSelect = onSelectSubTab,
        )

        when (selectedSubTab.coerceIn(0, 2)) {
            0 -> {
                // Attendance Tab
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = TealContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "حضور و غیاب امروز",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = PersianCalendar.todayJalali().readable(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                        }
                        if (classStudents.isNotEmpty()) {
                            Button(
                                onClick = { onMarkAllPresent(classStudents, today) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("mark_all_present_btn"),
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("همه حاضر", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (classStudents.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.CheckCircle,
                        title = "دانش‌آموزی برای حضور و غیاب نیست",
                        subtitle = "ابتدا دانش‌آموزان کلاس را اضافه کنید.",
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(classStudents, key = { it.id }) { student ->
                            val currentStatus = data.attendance
                                .firstOrNull { it.studentId == student.id && it.dateJalali == today }
                                ?.statusEnum()

                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        StudentAvatar(student.fullName, student.avatarColorHex, 44.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = student.fullName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = currentStatus?.persianLabel?.let { "وضعیت ثبت‌شده: $it" } ?: "هنوز ثبت نشده",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = currentStatus?.color ?: MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        AttendanceStatus.entries.forEach { st ->
                                            val isSelected = currentStatus == st
                                            Surface(
                                                color = if (isSelected) st.color else st.bgColor,
                                                shape = RoundedCornerShape(14.dp),
                                                border = if (isSelected) BorderStroke(2.dp, st.color) else null,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { onMarkAttendance(student, today, st) }
                                                    .testTag("att_${student.id}_${st.name}"),
                                            ) {
                                                Text(
                                                    text = st.persianLabel,
                                                    color = if (isSelected) Color.White else st.color,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Homework Tab
                Button(
                    onClick = { showHomeworkDialog = true },
                    enabled = activeClass != null,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralTertiary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("add_homework_button"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ثبت تکلیف جدید",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (classHomework.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.Assignment,
                        title = "تکلیفی ثبت نشده است",
                        subtitle = "با ثبت تکلیف، بلافاصله در پنل والدین نمایش داده می‌شود.",
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(classHomework, key = { it.id }) { hw ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            color = CoralContainer,
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Text(
                                                text = hw.subject,
                                                color = CoralTertiary,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        if (hw.forToday) {
                                            Surface(
                                                color = TealContainer,
                                                shape = RoundedCornerShape(10.dp),
                                            ) {
                                                Text(
                                                    text = "تکلیف امروز",
                                                    color = TealPrimary,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        IconButton(onClick = { onDeleteHomework(hw.id, classStudents) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "حذف تکلیف",
                                                tint = MaterialTheme.colorScheme.error,
                                            )
                                        }
                                    }
                                    Text(
                                        text = hw.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (hw.description.isNotBlank()) {
                                        Text(
                                            text = hw.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = "تاریخ تحویل: ${hw.dueDateJalali}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TealPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // Exams Tab
                Button(
                    onClick = { showExamDialog = true },
                    enabled = activeClass != null,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoodBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("add_exam_button"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ثبت تاریخ امتحان جدید",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (classExams.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.Event,
                        title = "تاریخ امتحانی ثبت نشده است",
                        subtitle = "زمان امتحان و بودجه‌بندی دروس را برای اطلاع والدین ثبت کنید.",
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(classExams, key = { it.id }) { exam ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            color = GoodBg,
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Text(
                                                text = exam.subject,
                                                color = GoodBlue,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = TealContainer,
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Text(
                                                text = "تاریخ: ${exam.examDateJalali}",
                                                color = TealPrimary,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        IconButton(onClick = { onDeleteExam(exam.id, classStudents) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "حذف امتحان",
                                                tint = MaterialTheme.colorScheme.error,
                                            )
                                        }
                                    }
                                    Text(
                                        text = exam.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (exam.topics.isNotBlank()) {
                                        Text(
                                            text = "مباحث: ${exam.topics}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHomeworkDialog) {
        AddHomeworkDialog(
            subjects = subjects,
            defaultDate = today,
            onDismiss = { showHomeworkDialog = false },
            onSave = { subject, title, desc, dueDate, forToday ->
                onAddHomework(subject, title, desc, dueDate, forToday, classStudents)
                showHomeworkDialog = false
            },
        )
    }

    if (showExamDialog) {
        AddExamDialog(
            subjects = subjects,
            defaultDate = today,
            onDismiss = { showExamDialog = false },
            onSave = { subject, title, date, topics ->
                onAddExam(subject, title, date, topics, classStudents)
                showExamDialog = false
            },
        )
    }
}

@Composable
private fun AddHomeworkDialog(
    subjects: List<String>,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Boolean) -> Unit,
) {
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull() ?: "ریاضی") }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(defaultDate) }
    var forToday by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت تکلیف جدید", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("انتخاب درس:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    subjects.forEach { subj ->
                        val active = subj == selectedSubject
                        Surface(
                            color = if (active) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedSubject = subj },
                        ) {
                            Text(
                                text = subj,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان تکلیف") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("توضیحات برای دانش‌آموز و والدین") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("تاریخ تحویل (شمسی)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { forToday = !forToday },
                ) {
                    Checkbox(checked = forToday, onCheckedChange = { forToday = it })
                    Text("نمایش در بخش «تکلیف امروز» والدین")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(selectedSubject, title, desc, dueDate, forToday)
                    }
                },
                modifier = Modifier.testTag("confirm_add_homework_btn"),
            ) {
                Text("ثبت تکلیف")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        },
    )
}

@Composable
private fun AddExamDialog(
    subjects: List<String>,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull() ?: "علوم تجربی") }
    var title by remember { mutableStateOf("") }
    var examDate by remember { mutableStateOf(defaultDate) }
    var topics by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت تاریخ امتحان", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("انتخاب درس:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    subjects.forEach { subj ->
                        val active = subj == selectedSubject
                        Surface(
                            color = if (active) GoodBlue else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedSubject = subj },
                        ) {
                            Text(
                                text = subj,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان آزمون") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = examDate,
                    onValueChange = { examDate = it },
                    label = { Text("تاریخ امتحان (مثلاً ۱۴۰۵/۰۹/۲۰)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = topics,
                    onValueChange = { topics = it },
                    label = { Text("بودجه‌بندی و مباحث") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(selectedSubject, title, examDate, topics)
                    }
                },
                modifier = Modifier.testTag("confirm_add_exam_btn"),
            ) {
                Text("ثبت امتحان")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        },
    )
}
