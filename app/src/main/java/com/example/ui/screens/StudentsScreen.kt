package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AttendanceStatus
import com.example.model.SchoolClass
import com.example.model.Student
import com.example.ui.components.AttendanceBadge
import com.example.ui.components.DescriptiveLevelBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import com.example.ui.viewmodel.ClassroomDashboardData
import com.example.util.PersianCalendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsScreen(
    data: ClassroomDashboardData,
    activeClass: SchoolClass?,
    onAddStudent: (fullName: String, parentName: String, code: String, colorHex: String) -> Unit,
    onDeleteStudent: (Student) -> Unit,
    onPreviewParentPortal: (token: String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }

    val today = remember { PersianCalendar.todayFormatted() }
    val classStudents = remember(data.students, activeClass, searchQuery) {
        data.students
            .filter { activeClass == null || it.classId == activeClass.id }
            .filter {
                searchQuery.isBlank() ||
                    it.fullName.contains(searchQuery, ignoreCase = true) ||
                    it.parentName.contains(searchQuery, ignoreCase = true)
            }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (activeClass != null) {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = TealPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_student_fab"),
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("افزودن دانش‌آموز", fontWeight = FontWeight.Bold)
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("جستجوی نام دانش‌آموز یا ولی...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("student_search_field"),
            )

            if (classStudents.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.PersonAdd,
                    title = "دانش‌آموزی یافت نشد",
                    subtitle = "با دکمه «افزودن دانش‌آموز» دانش‌آموزان کلاس را ثبت کنید تا لینک اختصاصی والدین ساخته شود.",
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp),
                ) {
                    items(classStudents, key = { it.id }) { student ->
                        val todayAttendance = data.attendance.firstOrNull {
                            it.studentId == student.id && it.dateJalali == today
                        }
                        val latestEval = data.evaluations.lastOrNull { it.studentId == student.id }

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { selectedStudent = student }
                                .testTag("student_card_${student.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StudentAvatar(
                                        fullName = student.fullName,
                                        colorHex = student.avatarColorHex,
                                        size = 52.dp,
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = student.fullName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "${student.parentName} • کد ${student.studentCode}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Surface(
                                        color = TealContainer,
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Link,
                                                contentDescription = "لینک اختصاصی",
                                                tint = TealPrimary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "لینک والدین",
                                                color = TealPrimary,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AttendanceBadge(
                                        status = todayAttendance?.statusEnum() ?: AttendanceStatus.PRESENT,
                                    )
                                    if (latestEval != null) {
                                        DescriptiveLevelBadge(level = latestEval.levelEnum())
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "مشاهده پرونده و لینک >",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedStudent?.let { student ->
        val studentEvals = data.evaluations.filter { it.studentId == student.id }
        val studentReportCards = data.reportCards.filter { it.studentId == student.id }
        val studentAbsences = data.attendance.count {
            it.studentId == student.id && it.status == AttendanceStatus.ABSENT.name
        }
        val clipboardManager = LocalClipboardManager.current
        val context = LocalContext.current
        val shareUrl = PersianCalendar.buildShareableParentUrl(student.parentToken)

        ModalBottomSheet(
            onDismissRequest = { selectedStudent = null },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StudentAvatar(student.fullName, student.avatarColorHex, 58.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = student.fullName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${student.parentName} • کد دانش‌آموزی: ${student.studentCode}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = {
                            onDeleteStudent(student)
                            selectedStudent = null
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "حذف دانش‌آموز",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                // Dedicated Parent Link Box
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = TealContainer.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "لینک اختصاصی والدین (فقط اطلاعات ${student.fullName})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = shareUrl,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TealPrimary,
                                )
                                Text(
                                    text = "کد ورود سریع: ${student.parentToken}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(shareUrl))
                                    onShowMessage("لینک اختصاصی ${student.fullName} کپی شد.")
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("copy_parent_link_btn"),
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("کپی لینک", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "سلام ${student.parentName} گرامی؛\nلینک اختصاصی مشاهده تکالیف، نمره‌های توصیفی و کارنامه ${student.fullName} در اپلیکیشن کلاس‌یار:\n$shareUrl\nکد ورود: ${student.parentToken}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "ارسال لینک اختصاصی به والدین"))
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اشتراک‌گذاری", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                val token = student.parentToken
                                selectedStudent = null
                                onPreviewParentPortal(token)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("preview_parent_view_btn"),
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "مشاهده با چشم والدین",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Summary Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        color = SaffronContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = PersianCalendar.toPersianNumber(studentEvals.size),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text("ارزشیابی ثبت‌شده", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Surface(
                        color = TealContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = PersianCalendar.toPersianNumber(studentReportCards.size),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text("کارنامه صادرشده", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = PersianCalendar.toPersianNumber(studentAbsences),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text("تعداد غیبت", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                if (studentEvals.isNotEmpty()) {
                    Text(
                        text = "آخرین ارزشیابی‌های دروس",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    studentEvals.take(4).forEach { ev ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${ev.subject} (${ev.monthName})", style = MaterialTheme.typography.bodyMedium)
                            DescriptiveLevelBadge(ev.levelEnum())
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showAddDialog) {
        AddStudentDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, parent, code, color ->
                onAddStudent(name, parent, code, color)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun AddStudentDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    var fullName by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("۴۰۷") }
    val palette = listOf("#0D9488", "#F59E0B", "#F97316", "#0EA5E9", "#8B5CF6", "#10B981")
    var selectedColor by remember { mutableStateOf(palette.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "افزودن دانش‌آموز جدید",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("نام و نام خانوادگی دانش‌آموز") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("نام ولی (مثلاً خانم رضایی)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("شماره کلاسی / کد دانش‌آموزی") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("رنگ پروفایل:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palette.forEach { hex ->
                        val c = Color(android.graphics.Color.parseColor(hex))
                        Surface(
                            color = c,
                            shape = RoundedCornerShape(50),
                            border = if (selectedColor == hex) {
                                androidx.compose.foundation.BorderStroke(3.dp, Color.Black)
                            } else null,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { selectedColor = hex },
                        ) {}
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotBlank()) {
                        onSave(fullName, parentName, code, selectedColor)
                    }
                },
                modifier = Modifier.testTag("confirm_add_student_btn"),
            ) {
                Text("ثبت و ساخت لینک والدین")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        },
    )
}
