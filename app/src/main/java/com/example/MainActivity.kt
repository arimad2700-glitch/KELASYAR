package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.data.KelasYarRepository
import com.example.ui.components.EmptyStateCard
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClassroomOpsScreen
import com.example.ui.screens.EvaluationsAndReportsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.ParentPortalScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.KelasYarTheme
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import com.example.ui.viewmodel.ClassroomDashboardData
import com.example.ui.viewmodel.KelasYarViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private data class TeacherNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialToken = extractDeepLinkToken(intent)
        setContent {
            KelasYarTheme {
                AppNavigation(initialParentToken = initialToken)
            }
        }
    }

    private fun extractDeepLinkToken(intent: Intent?): String {
        val data = intent?.data ?: return ""
        val segments = data.pathSegments
        if (data.scheme == "kelasyar" && data.host == "parent") {
            return segments.firstOrNull().orEmpty()
        }
        if (data.host == "kelasyar.app" && segments.size >= 2 && segments[0] == "p") {
            return segments[1]
        }
        return ""
    }
}

@Composable
fun AppNavigation(
    auth: FirebaseAuth = Firebase.auth,
    initialParentToken: String = "",
) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            KelasYarAppShell(
                currentUserId = user.uid,
                teacherDisplayName = user.displayName ?: "آموزگار کلاس",
                initialParentToken = initialParentToken,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelasYarAppShell(
    currentUserId: String,
    teacherDisplayName: String,
    initialParentToken: String,
) {
    val viewModel: KelasYarViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                KelasYarViewModel(
                    repository = KelasYarRepository(db),
                    currentUserId = currentUserId,
                    teacherDisplayName = teacherDisplayName,
                    initialParentToken = initialParentToken,
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val selectedClassId by viewModel.selectedClassId.collectAsStateWithLifecycle()
    val parentToken by viewModel.parentToken.collectAsStateWithLifecycle()
    val parentPortalState by viewModel.parentPortalState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    var isParentMode by rememberSaveable { mutableStateOf(initialParentToken.isNotBlank()) }
    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    var opsSubTab by rememberSaveable { mutableIntStateOf(0) }
    var evalSubTab by rememberSaveable { mutableIntStateOf(0) }
    var msgSubTab by rememberSaveable { mutableIntStateOf(0) }

    if (isParentMode) {
        BackHandler {
            isParentMode = false
        }
    } else if (currentTab != 0) {
        BackHandler {
            currentTab = 0
        }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val navItems = remember {
        listOf(
            TeacherNavItem("خانه", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            TeacherNavItem("دانش‌آموزان", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_students"),
            TeacherNavItem("تکالیف و حضور", Icons.Filled.Assignment, Icons.Outlined.Assignment, "nav_ops"),
            TeacherNavItem("ارزشیابی و کارنامه", Icons.Filled.Grade, Icons.Outlined.Grade, "nav_eval"),
            TeacherNavItem("پیام‌ها", Icons.Filled.Campaign, Icons.Outlined.Campaign, "nav_msg"),
        )
    }

    val dashboardData = (dashboardState as? UiState.Success)?.data ?: ClassroomDashboardData()
    val activeClass = remember(dashboardData.classes, selectedClassId) {
        dashboardData.classes.firstOrNull { it.id == selectedClassId } ?: dashboardData.classes.firstOrNull()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "کلاس‌یار",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = if (isParentMode) MaterialTheme.colorScheme.secondaryContainer else TealContainer,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .testTag("mode_switch_chip"),
                                onClick = {
                                    if (isParentMode) {
                                        isParentMode = false
                                    } else {
                                        if (parentToken.isBlank()) {
                                            dashboardData.students.firstOrNull()?.parentToken?.let {
                                                viewModel.setParentToken(it)
                                            }
                                        }
                                        isParentMode = true
                                    }
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FamilyRestroom,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = TealPrimary,
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isParentMode) "بازگشت به پنل معلم" else "نمای والدین",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                signOut(credentialManager, scope)
                            },
                            modifier = Modifier.testTag("sign_out_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "خروج از حساب",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                )
            },
            bottomBar = {
                if (!isParentMode && !useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navItems.forEachIndexed { idx, item ->
                            val selected = currentTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                modifier = Modifier.testTag(item.tag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (!isParentMode && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        navItems.forEachIndexed { idx, item ->
                            val selected = currentTab == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = {
                                    Text(text = item.label, maxLines = 1)
                                },
                                modifier = Modifier.testTag(item.tag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize(),
                    ) {
                        if (isParentMode) {
                            ParentPortalScreen(
                                currentToken = parentToken,
                                portalState = parentPortalState,
                                demoStudents = dashboardData.students,
                                onSubmitToken = { token -> viewModel.setParentToken(token) },
                                onExitParentMode = { isParentMode = false },
                            )
                        } else {
                            when (val state = dashboardState) {
                                is UiState.Loading -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            CircularProgressIndicator(color = TealPrimary)
                                            Text("در حال بارگذاری اطلاعات کلاس...")
                                        }
                                    }
                                }

                                is UiState.Error -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(20.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        EmptyStateCard(
                                            icon = Icons.Default.Home,
                                            title = "خطا در ارتباط با سرور",
                                            subtitle = state.message,
                                        )
                                    }
                                }

                                is UiState.Success -> {
                                    when (currentTab) {
                                        0 -> HomeScreen(
                                            data = state.data,
                                            activeClass = activeClass,
                                            onSelectClass = { viewModel.selectClass(it) },
                                            onAddClass = { n, s, g, subs ->
                                                viewModel.addClass(n, s, g, subs)
                                            },
                                            onSeedDemoClass = { viewModel.createDemoClass() },
                                            onNavigateTab = { tab, sub ->
                                                currentTab = tab
                                                when (tab) {
                                                    2 -> opsSubTab = sub
                                                    3 -> evalSubTab = sub
                                                    4 -> msgSubTab = sub
                                                }
                                            },
                                            onOpenParentPortal = { token ->
                                                if (token.isNotBlank()) viewModel.setParentToken(token)
                                                isParentMode = true
                                            },
                                        )

                                        1 -> StudentsScreen(
                                            data = state.data,
                                            activeClass = activeClass,
                                            onAddStudent = { name, parent, code, color ->
                                                activeClass?.let { cls ->
                                                    viewModel.addStudent(cls, name, parent, code, color)
                                                }
                                            },
                                            onDeleteStudent = { viewModel.deleteStudent(it) },
                                            onPreviewParentPortal = { token ->
                                                viewModel.setParentToken(token)
                                                isParentMode = true
                                            },
                                            onShowMessage = { viewModel.showMessage(it) },
                                        )

                                        2 -> ClassroomOpsScreen(
                                            data = state.data,
                                            activeClass = activeClass,
                                            selectedSubTab = opsSubTab,
                                            onSelectSubTab = { opsSubTab = it },
                                            onMarkAttendance = { student, date, status ->
                                                viewModel.markAttendance(student, date, status)
                                            },
                                            onMarkAllPresent = { students, date ->
                                                viewModel.markAllPresent(students, date)
                                            },
                                            onAddHomework = { subj, title, desc, due, forToday, students ->
                                                activeClass?.let { cls ->
                                                    viewModel.addHomework(cls.id, subj, title, desc, due, forToday, students)
                                                }
                                            },
                                            onDeleteHomework = { hwId, students ->
                                                viewModel.deleteHomework(hwId, students)
                                            },
                                            onAddExam = { subj, title, date, topics, students ->
                                                activeClass?.let { cls ->
                                                    viewModel.addExam(cls.id, subj, title, date, topics, students)
                                                }
                                            },
                                            onDeleteExam = { exId, students ->
                                                viewModel.deleteExam(exId, students)
                                            },
                                        )

                                        3 -> EvaluationsAndReportsScreen(
                                            data = state.data,
                                            activeClass = activeClass,
                                            selectedSubTab = evalSubTab,
                                            onSelectSubTab = { evalSubTab = it },
                                            onSaveEvaluation = { student, subj, month, lvl, comment ->
                                                viewModel.saveEvaluation(student, subj, month, lvl, comment)
                                            },
                                            onIssueReportCard = { student, month, lvl, summary, p, a, e, sc ->
                                                viewModel.issueReportCard(student, month, lvl, summary, p, a, e, sc)
                                            },
                                        )

                                        else -> MessagesScreen(
                                            data = state.data,
                                            activeClass = activeClass,
                                            selectedSubTab = msgSubTab,
                                            onSelectSubTab = { msgSubTab = it },
                                            onAddAnnouncement = { title, body, important, students ->
                                                activeClass?.let { cls ->
                                                    viewModel.addAnnouncement(cls.id, title, body, important, students)
                                                }
                                            },
                                            onSendParentMessage = { student, body ->
                                                viewModel.sendParentMessage(student, body)
                                            },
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
}
