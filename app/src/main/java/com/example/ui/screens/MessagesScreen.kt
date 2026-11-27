package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.SchoolClass
import com.example.model.Student
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SegmentedTabRow
import com.example.ui.theme.NeedsEffortBg
import com.example.ui.theme.NeedsEffortRose
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import com.example.ui.viewmodel.ClassroomDashboardData

@Composable
fun MessagesScreen(
    data: ClassroomDashboardData,
    activeClass: SchoolClass?,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onAddAnnouncement: (title: String, body: String, important: Boolean, students: List<Student>) -> Unit,
    onSendParentMessage: (student: Student, body: String) -> Unit,
) {
    val classStudents = remember(data.students, activeClass) {
        data.students.filter { activeClass == null || it.classId == activeClass.id }
    }
    val classAnnouncements = remember(data.announcements, activeClass) {
        data.announcements.filter { activeClass == null || it.classId == activeClass.id }
    }
    val classMessages = remember(data.messages, activeClass) {
        data.messages.filter { activeClass == null || it.classId == activeClass.id }
    }

    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var showDirectMessageDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        SegmentedTabRow(
            tabs = listOf("اطلاعیه‌های کلاس", "پیام خصوصی والدین"),
            selectedIndex = selectedSubTab.coerceIn(0, 1),
            onSelect = onSelectSubTab,
        )

        if (selectedSubTab == 0) {
            Button(
                onClick = { showAnnouncementDialog = true },
                enabled = activeClass != null,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("add_announcement_btn"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("انتشار اطلاعیه جدید برای کل کلاس", fontWeight = FontWeight.Bold)
            }

            if (classAnnouncements.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Campaign,
                    title = "اطلاعیه‌ای منتشر نشده است",
                    subtitle = "اطلاعیه‌های عمومی کلاس در لینک اختصاصی همه والدین نمایش داده می‌شود.",
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(classAnnouncements, key = { it.id }) { ann ->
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
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        color = if (ann.important) NeedsEffortBg else SaffronContainer,
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Text(
                                            text = if (ann.important) "اطلاعیه فوری" else "اطلاعیه کلاس",
                                            color = if (ann.important) NeedsEffortRose else SaffronSecondary,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                    Text(
                                        text = ann.dateJalali,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = ann.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = ann.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = { showDirectMessageDialog = true },
                enabled = classStudents.isNotEmpty(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("send_parent_message_btn"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ارسال پیام اختصاصی به ولی دانش‌آموز", fontWeight = FontWeight.Bold)
            }

            if (classMessages.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.MarkChatUnread,
                    title = "پیام مستقیمی ثبت نشده است",
                    subtitle = "پیام‌های اختصاصی فقط در پنل والدین همان دانش‌آموز نمایش داده می‌شود.",
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(classMessages, key = { it.id }) { msg ->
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
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(color = TealContainer, shape = RoundedCornerShape(10.dp)) {
                                        Text(
                                            text = "والدین ${msg.studentName}",
                                            color = TealPrimary,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                    Text(
                                        text = msg.dateJalali,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = msg.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAnnouncementDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var important by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAnnouncementDialog = false },
            title = { Text("انتشار اطلاعیه کلاس", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان اطلاعیه") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("متن اطلاعیه") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { important = !important },
                    ) {
                        Checkbox(checked = important, onCheckedChange = { important = it })
                        Text("علامت‌گذاری به عنوان اطلاعیه فوری")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && body.isNotBlank()) {
                            onAddAnnouncement(title, body, important, classStudents)
                            showAnnouncementDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_add_announcement_btn"),
                ) {
                    Text("انتشار")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnnouncementDialog = false }) { Text("انصراف") }
            },
        )
    }

    if (showDirectMessageDialog && classStudents.isNotEmpty()) {
        var selectedStudent by remember { mutableStateOf(classStudents.first()) }
        var body by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDirectMessageDialog = false },
            title = { Text("ارسال پیام خصوصی به والدین", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("انتخاب دانش‌آموز:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        classStudents.forEach { st ->
                            val active = st.id == selectedStudent.id
                            Surface(
                                color = if (active) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedStudent = st },
                            ) {
                                Text(
                                    text = st.fullName,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("متن پیام برای والدین ${selectedStudent.fullName}") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (body.isNotBlank()) {
                            onSendParentMessage(selectedStudent, body)
                            showDirectMessageDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_send_message_btn"),
                ) {
                    Text("ارسال پیام")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDirectMessageDialog = false }) { Text("انصراف") }
            },
        )
    }
}
