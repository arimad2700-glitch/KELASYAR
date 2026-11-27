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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PortalRecord
import com.example.model.PortalRecordType
import com.example.model.Student
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralTertiary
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
import com.example.ui.viewmodel.ParentPortalData
import com.example.ui.viewmodel.UiState
import com.example.util.PersianCalendar

@Composable
fun ParentPortalScreen(
    currentToken: String,
    portalState: UiState<ParentPortalData>,
    demoStudents: List<Student>,
    onSubmitToken: (String) -> Unit,
    onExitParentMode: () -> Unit,
) {
    var linkInput by remember(currentToken) { mutableStateOf(currentToken) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Entry Header Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FamilyRestroom,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "پنل اختصاصی والدین",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        OutlinedButton(
                            onClick = onExitParentMode,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("back_to_teacher_mode_btn"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("پنل معلم")
                        }
                    }

                    OutlinedTextField(
                        value = linkInput,
                        onValueChange = { linkInput = it },
                        label = { Text("لینک یا کد اختصاصی فرزند خود را وارد کنید") },
                        placeholder = { Text("مثلاً https://kelasyar.app/p/KLS_... یا کد") },
                        leadingIcon = { Icon(Icons.Default.QrCode2, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parent_link_input"),
                    )

                    Button(
                        onClick = {
                            val token = PersianCalendar.extractTokenFromInput(linkInput)
                            if (token.isNotBlank()) {
                                onSubmitToken(token)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("enter_parent_portal_btn"),
                    ) {
                        Text(
                            text = "ورود و مشاهده پرونده فرزند",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    if (demoStudents.isNotEmpty()) {
                        Text(
                            text = "لینک‌های نمونه آزمایشی برای تست سریع:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            demoStudents.forEach { st ->
                                val active = st.parentToken == currentToken
                                Surface(
                                    color = if (active) TealPrimary else TealContainer,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            linkInput = st.parentToken
                                            onSubmitToken(st.parentToken)
                                        },
                                ) {
                                    Text(
                                        text = st.fullName,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (currentToken.isBlank()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Lock,
                    title = "لینک اختصاصی را وارد کنید",
                    subtitle = "برای حفظ حریم خصوصی، هر لینک فقط اطلاعات همان دانش‌آموز را نمایش می‌دهد.",
                )
            }
        } else {
            when (portalState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = TealPrimary)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Lock,
                            title = "خطا در باز کردن لینک اختصاصی",
                            subtitle = portalState.message,
                        )
                    }
                }

                is UiState.Success -> {
                    val portal = portalState.data.portal
                    val records = portalState.data.records
                    if (portal == null) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Lock,
                                title = "لینک اختصاصی یافت نشد",
                                subtitle = "کد واردشده معتبر نیست یا هنوز توسط معلم فعال نشده است.",
                            )
                        }
                    } else {
                        // Child Hero Banner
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
                                            .height(140.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_parent_portal_banner),
                                            contentDescription = "بنر پورتال والدین",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                                    )
                                                )
                                                .padding(16.dp),
                                            contentAlignment = Alignment.BottomStart,
                                        ) {
                                            Column {
                                                Text(
                                                    text = portal.studentName,
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                )
                                                Text(
                                                    text = "${portal.className} • ${portal.schoolName} • معلم: ${portal.teacherName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.9f),
                                                )
                                            }
                                        }
                                    }
                                    Surface(
                                        color = VeryGoodBg,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = VeryGoodGreen,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "حریم خصوصی فعال: فقط اطلاعات «${portal.studentName}» نمایش داده می‌شود.",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = VeryGoodGreen,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 1. Today's Homework
                        val homeworkRecords = records.filter { it.recordTypeEnum() == PortalRecordType.HOMEWORK }
                        item { SectionHeader(title = "تکلیف امروز") }
                        if (homeworkRecords.isEmpty()) {
                            item { ParentEmptyBanner("تکلیفی برای امروز ثبت نشده است.") }
                        } else {
                            items(homeworkRecords, key = { "hw_${it.id}" }) { rec ->
                                ParentRecordCard(
                                    rec = rec,
                                    icon = Icons.Default.Assignment,
                                    tint = CoralTertiary,
                                    bg = CoralContainer,
                                )
                            }
                        }

                        // 2. Upcoming Exams
                        val examRecords = records.filter { it.recordTypeEnum() == PortalRecordType.EXAM }
                        if (examRecords.isNotEmpty()) {
                            item { SectionHeader(title = "تاریخ امتحانات") }
                            items(examRecords, key = { "ex_${it.id}" }) { rec ->
                                ParentRecordCard(
                                    rec = rec,
                                    icon = Icons.Default.Event,
                                    tint = GoodBlue,
                                    bg = GoodBg,
                                )
                            }
                        }

                        // 3. Report Cards & Descriptive Evaluations
                        val reportCards = records.filter { it.recordTypeEnum() == PortalRecordType.REPORT_CARD }
                        val evaluations = records.filter { it.recordTypeEnum() == PortalRecordType.EVALUATION }
                        item { SectionHeader(title = "نمره‌های توصیفی و کارنامه ماهانه") }
                        if (reportCards.isEmpty() && evaluations.isEmpty()) {
                            item { ParentEmptyBanner("هنوز ارزشیابی یا کارنامه‌ای منتشر نشده است.") }
                        } else {
                            items(reportCards, key = { "rc_${it.id}" }) { rec ->
                                ParentRecordCard(
                                    rec = rec,
                                    icon = Icons.Default.Description,
                                    tint = VioletAccent,
                                    bg = VioletBg,
                                )
                            }
                            items(evaluations, key = { "ev_${it.id}" }) { rec ->
                                ParentRecordCard(
                                    rec = rec,
                                    icon = Icons.Default.Grade,
                                    tint = TealPrimary,
                                    bg = TealContainer,
                                )
                            }
                        }

                        // 4. Attendance & Absences
                        val attendance = records.filter { it.recordTypeEnum() == PortalRecordType.ATTENDANCE }
                        item { SectionHeader(title = "غیبت‌ها و حضور در کلاس") }
                        if (attendance.isEmpty()) {
                            item { ParentEmptyBanner("موردی در حضور و غیاب ثبت نشده است.") }
                        } else {
                            items(attendance, key = { "att_${it.id}" }) { rec ->
                                val isAbsent = rec.badge.contains("غایب") || rec.badge.contains("غیبت")
                                ParentRecordCard(
                                    rec = rec,
                                    icon = Icons.Default.EventBusy,
                                    tint = if (isAbsent) NeedsEffortRose else VeryGoodGreen,
                                    bg = if (isAbsent) NeedsEffortBg else VeryGoodBg,
                                )
                            }
                        }

                        // 5. Announcements & Teacher Messages
                        val announcements = records.filter { it.recordTypeEnum() == PortalRecordType.ANNOUNCEMENT }
                        val messages = records.filter { it.recordTypeEnum() == PortalRecordType.MESSAGE }
                        item { SectionHeader(title = "اطلاعیه‌ها و پیام معلم") }
                        if (announcements.isEmpty() && messages.isEmpty()) {
                            item { ParentEmptyBanner("اطلاعیه یا پیامی از معلم ثبت نشده است.") }
                        } else {
                            items(messages, key = { "msg_${it.id}" }) { rec ->
                                ParentRecordCard(
                                    rec = rec,
                                    icon = Icons.Default.MarkChatRead,
                                    tint = TealPrimary,
                                    bg = TealContainer,
                                )
                            }
                            items(announcements, key = { "ann_${it.id}" }) { rec ->
                                ParentRecordCard(
                                    rec = rec,
                                    icon = Icons.Default.Campaign,
                                    tint = SaffronSecondary,
                                    bg = SaffronContainer,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentEmptyBanner(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp),
        )
    }
}

@Composable
private fun ParentRecordCard(
    rec: PortalRecord,
    icon: ImageVector,
    tint: Color,
    bg: Color,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = rec.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    if (rec.badge.isNotBlank()) {
                        Surface(color = bg, shape = RoundedCornerShape(50)) {
                            Text(
                                text = rec.badge,
                                color = tint,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
                if (rec.subtitle.isNotBlank()) {
                    Text(
                        text = rec.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = tint,
                    )
                }
                if (rec.body.isNotBlank()) {
                    Text(
                        text = rec.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (rec.recordTypeEnum() == PortalRecordType.REPORT_CARD) {
                    Text(
                        text = "حضور: ${PersianCalendar.toPersianNumber(rec.presentCount.toInt())} | غیبت: ${PersianCalendar.toPersianNumber(rec.absentCount.toInt())} | موجه: ${PersianCalendar.toPersianNumber(rec.excusedCount.toInt())}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
