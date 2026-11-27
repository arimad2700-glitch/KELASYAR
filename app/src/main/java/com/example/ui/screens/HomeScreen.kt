package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SchoolClass
import com.example.ui.components.BigActionTile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniChip
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.GoodBg
import com.example.ui.theme.GoodBlue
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

@Composable
fun HomeScreen(
    data: ClassroomDashboardData,
    activeClass: SchoolClass?,
    onSelectClass: (String) -> Unit,
    onAddClass: (name: String, schoolName: String, gradeLevel: String, subjects: List<String>) -> Unit,
    onSeedDemoClass: () -> Unit,
    onNavigateTab: (tabIndex: Int, subTabIndex: Int) -> Unit,
    onOpenParentPortal: (token: String) -> Unit,
) {
    var showAddClassDialog by remember { mutableStateOf(false) }

    val classStudents = remember(data.students, activeClass) {
        data.students.filter { activeClass == null || it.classId == activeClass.id }
    }
    val classHomework = remember(data.homework, activeClass) {
        data.homework.filter { activeClass == null || it.classId == activeClass.id }
    }
    val classExams = remember(data.exams, activeClass) {
        data.exams.filter { activeClass == null || it.classId == activeClass.id }
    }
    val classReportCards = remember(data.reportCards, activeClass) {
        data.reportCards.filter { activeClass == null || it.classId == activeClass.id }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Class Switcher Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                data.classes.forEach { cls ->
                    val selected = cls.id == activeClass?.id
                    Surface(
                        color = if (selected) TealPrimary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50),
                        tonalElevation = if (selected) 0.dp else 1.dp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectClass(cls.id) }
                            .testTag("class_chip_${cls.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = if (selected) Color.White else TealPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = cls.name,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Surface(
                    color = SaffronContainer,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { showAddClassDialog = true }
                        .testTag("add_class_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "افزودن کلاس",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "کلاس جدید",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // Hero Classroom Banner
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_classroom_banner),
                            contentDescription = "بنر کلاس ابتدایی",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                                    )
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.BottomStart,
                        ) {
                            Column {
                                Text(
                                    text = activeClass?.let { "${it.name} • ${it.schoolName}" } ?: "کلاس انتخاب نشده",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "${activeClass?.gradeLevel ?: ""} • امروز ${PersianCalendar.todayJalali().readable()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatMiniChip(
                            label = "دانش‌آموز",
                            value = PersianCalendar.toPersianNumber(classStudents.size),
                            tint = TealPrimary,
                            bg = TealContainer,
                            modifier = Modifier.weight(1f),
                        )
                        StatMiniChip(
                            label = "تکلیف فعال",
                            value = PersianCalendar.toPersianNumber(classHomework.size),
                            tint = CoralTertiary,
                            bg = CoralContainer,
                            modifier = Modifier.weight(1f),
                        )
                        StatMiniChip(
                            label = "امتحان",
                            value = PersianCalendar.toPersianNumber(classExams.size),
                            tint = GoodBlue,
                            bg = GoodBg,
                            modifier = Modifier.weight(1f),
                        )
                        StatMiniChip(
                            label = "کارنامه",
                            value = PersianCalendar.toPersianNumber(classReportCards.size),
                            tint = VeryGoodGreen,
                            bg = VeryGoodBg,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (activeClass == null) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.School,
                    title = "هنوز کلاسی ثبت نشده است",
                    subtitle = "برای شروع سریع می‌توانید کلاس نمونه آزمایشی با ۶ دانش‌آموز بسازید یا کلاس جدید اضافه کنید.",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onSeedDemoClass,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("seed_demo_button"),
                ) {
                    Text(
                        text = "ساخت کلاس نمونه آزمایشی (۶ دانش‌آموز)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        } else {
            // Quick Big Actions Grid
            item {
                SectionHeader(title = "دسترسی سریع معلم")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        BigActionTile(
                            title = "حضور و غیاب",
                            subtitle = "ثبت سریع حاضر و غایب امروز",
                            icon = Icons.Default.CheckCircle,
                            tint = VeryGoodGreen,
                            containerColor = VeryGoodBg,
                            testTag = "quick_attendance_tile",
                            onClick = { onNavigateTab(2, 0) },
                            modifier = Modifier.weight(1f),
                        )
                        BigActionTile(
                            title = "ارزشیابی توصیفی",
                            subtitle = "ثبت نمره توصیفی هر درس",
                            icon = Icons.Default.Grade,
                            tint = TealPrimary,
                            containerColor = TealContainer,
                            testTag = "quick_eval_tile",
                            onClick = { onNavigateTab(3, 0) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        BigActionTile(
                            title = "ثبت تکلیف",
                            subtitle = "تکلیف امروز و دروس",
                            icon = Icons.Default.Assignment,
                            tint = CoralTertiary,
                            containerColor = CoralContainer,
                            testTag = "quick_homework_tile",
                            onClick = { onNavigateTab(2, 1) },
                            modifier = Modifier.weight(1f),
                        )
                        BigActionTile(
                            title = "کارنامه ماهانه",
                            subtitle = "صدور کارنامه و گزارش‌گیری",
                            icon = Icons.Default.Description,
                            tint = VioletAccent,
                            containerColor = VioletBg,
                            testTag = "quick_report_tile",
                            onClick = { onNavigateTab(3, 1) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        BigActionTile(
                            title = "تاریخ امتحانات",
                            subtitle = "برنامه آزمون و بودجه‌بندی",
                            icon = Icons.Default.EventNote,
                            tint = GoodBlue,
                            containerColor = GoodBg,
                            testTag = "quick_exams_tile",
                            onClick = { onNavigateTab(2, 2) },
                            modifier = Modifier.weight(1f),
                        )
                        BigActionTile(
                            title = "پیام و اطلاعیه",
                            subtitle = "اطلاع‌رسانی به اولیا",
                            icon = Icons.Default.Campaign,
                            tint = SaffronSecondary,
                            containerColor = SaffronContainer,
                            testTag = "quick_messages_tile",
                            onClick = { onNavigateTab(4, 0) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Parent Portal Simulator Callout
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FamilyRestroom,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "آزمایش لینک اختصاصی والدین",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Text(
                            text = "هر دانش‌آموز یک لینک اختصاصی دارد. والدین با ورود از طریق لینک اختصاصی، فقط تکلیف امروز، ارزشیابی‌ها، غیبت‌ها و پیام‌های فرزند خودشان را می‌بینند.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                        Button(
                            onClick = {
                                val firstToken = classStudents.firstOrNull()?.parentToken ?: ""
                                onOpenParentPortal(firstToken)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("open_parent_portal_demo_btn"),
                        ) {
                            Icon(imageVector = Icons.Default.Groups, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ورود به نمای والدین (تست لینک اختصاصی)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Today's Homework Preview
            item {
                SectionHeader(
                    title = "تکلیف امروز",
                    actionLabel = "همه تکالیف",
                    onActionClick = { onNavigateTab(2, 1) },
                )
            }
            val todayHw = classHomework.filter { it.forToday }.ifEmpty { classHomework.take(2) }
            if (todayHw.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.MenuBook,
                        title = "تکلیفی برای امروز ثبت نشده",
                        subtitle = "از بخش حضور و تکالیف می‌توانید تکلیف جدید اضافه کنید.",
                    )
                }
            } else {
                items(todayHw.size) { idx ->
                    val hw = todayHw[idx]
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = CoralContainer,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    text = hw.subject,
                                    color = CoralTertiary,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hw.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (hw.description.isNotBlank()) {
                                    Text(
                                        text = hw.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick link to Analytics
            item {
                Button(
                    onClick = { onNavigateTab(3, 2) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("home_analytics_button"),
                ) {
                    Icon(imageVector = Icons.Default.BarChart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "مشاهده گزارش‌گیری و نمودار پیشرفت کلاس",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    if (showAddClassDialog) {
        AddClassDialog(
            onDismiss = { showAddClassDialog = false },
            onSave = { name, school, grade, subjects ->
                onAddClass(name, school, grade, subjects)
                showAddClassDialog = false
            },
        )
    }
}

@Composable
private fun AddClassDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, List<String>) -> Unit,
) {
    var className by remember { mutableStateOf("") }
    var schoolName by remember { mutableStateOf("دبستان شکوفه‌ها") }
    var gradeLevel by remember { mutableStateOf("پایه چهارم ابتدایی") }
    var subjectsText by remember { mutableStateOf("فارسی، ریاضی، علوم تجربی، هدیه‌های آسمان، مطالعات اجتماعی") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ثبت کلاس جدید",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("نام کلاس (مثلاً پنجم ب)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = schoolName,
                    onValueChange = { schoolName = it },
                    label = { Text("نام دبستان") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = gradeLevel,
                    onValueChange = { gradeLevel = it },
                    label = { Text("پایه تحصیلی") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = subjectsText,
                    onValueChange = { subjectsText = it },
                    label = { Text("دروس (با ویرگول جدا کنید)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val subjects = subjectsText.split("،", ",").map { it.trim() }.filter { it.isNotEmpty() }
                    if (className.isNotBlank() && subjects.isNotEmpty()) {
                        onSave(className, schoolName, gradeLevel, subjects)
                    }
                },
                modifier = Modifier.testTag("confirm_add_class_button"),
            ) {
                Text("ثبت کلاس")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        },
    )
}
