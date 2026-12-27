package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.AcademyRepository
import com.example.data.Course
import com.example.data.UiState
import com.example.ui.AcademyViewModel
import com.example.ui.components.KhushbuBrandBadge
import com.example.ui.components.LanguageTogglePill
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MaterialsScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.theme.KhushbuAcademyTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AcademyTab(
    val labelEn: String,
    val labelHi: String,
    val iconOutlined: ImageVector,
    val iconFilled: ImageVector,
    val tag: String,
) {
    HOME("Home", "होम", Icons.Outlined.Home, Icons.Filled.Home, "nav_home"),
    COURSES("Courses", "कोर्स", Icons.Outlined.School, Icons.Filled.School, "nav_courses"),
    TESTS("Tests", "टेस्ट", Icons.Outlined.Quiz, Icons.Filled.Quiz, "nav_tests"),
    NOTES("Notes", "नोट्स", Icons.Outlined.AutoStories, Icons.Filled.AutoStories, "nav_notes"),
    DASHBOARD("Profile", "प्रोफ़ाइल", Icons.Outlined.Person, Icons.Filled.Person, "nav_dashboard");

    fun label(isHindi: Boolean): String = if (isHindi) labelHi else labelEn
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KhushbuAcademyTheme {
                AcademyAppRoot()
            }
        }
    }
}

@Composable
private fun AcademyAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AcademyMainShell(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AcademyMainShell(
    currentUserId: String,
    userEmail: String,
) {
    val vm: AcademyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AcademyViewModel(AcademyRepository(db), currentUserId)
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val isHindi by vm.isHindi.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val statusMsg by vm.statusMessage.collectAsStateWithLifecycle()

    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val selectedPriceFilter by vm.selectedPriceFilter.collectAsStateWithLifecycle()

    val profileState by vm.userProfileState.collectAsStateWithLifecycle()
    val coursesState by vm.coursesState.collectAsStateWithLifecycle()
    val activeCourseLessons by vm.activeCourseLessons.collectAsStateWithLifecycle()
    val materialsState by vm.materialsState.collectAsStateWithLifecycle()
    val announcementsState by vm.announcementsState.collectAsStateWithLifecycle()
    val testsState by vm.testsState.collectAsStateWithLifecycle()
    val enrollmentsState by vm.enrollmentsState.collectAsStateWithLifecycle()
    val savedNotesState by vm.savedNotesState.collectAsStateWithLifecycle()
    val attemptsState by vm.testAttemptsState.collectAsStateWithLifecycle()
    val myOrdersState by vm.myOrdersState.collectAsStateWithLifecycle()
    val adminOrdersState by vm.adminOrdersState.collectAsStateWithLifecycle()
    val adminStudentsState by vm.adminStudentsState.collectAsStateWithLifecycle()
    val activeTest by vm.activeTest.collectAsStateWithLifecycle()
    val latestTestResult by vm.latestTestResult.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AcademyTab.HOME) }
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var showAdminPanel by remember { mutableStateOf(false) }

    LaunchedEffect(statusMsg) {
        val m = statusMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(m)
        vm.clearMessage()
    }

    val openCourse: (Course) -> Unit = { course ->
        selectedCourse = course
        vm.selectCourseForDetail(course.id)
    }

    val hideChrome = activeTest != null

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (!hideChrome) {
                    TopAppBar(
                        title = { KhushbuBrandBadge(isHindi = isHindi) },
                        actions = {
                            LanguageTogglePill(
                                isHindi = isHindi,
                                onToggle = vm::toggleLanguage,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            },
            bottomBar = {
                if (!hideChrome && !isWide) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AcademyTab.entries.forEach { tab ->
                            val selected = currentTab == tab && selectedCourse == null && !showAdminPanel
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    selectedCourse = null
                                    showAdminPanel = false
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.iconFilled else tab.iconOutlined,
                                        contentDescription = tab.label(isHindi)
                                    )
                                },
                                label = { Text(tab.label(isHindi), maxLines = 1) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!hideChrome && isWide) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NavigationRail(
                            modifier = Modifier.padding(top = 8.dp),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            AcademyTab.entries.forEach { tab ->
                                val selected = currentTab == tab && selectedCourse == null && !showAdminPanel
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        selectedCourse = null
                                        showAdminPanel = false
                                        currentTab = tab
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.iconFilled else tab.iconOutlined,
                                            contentDescription = tab.label(isHindi)
                                        )
                                    },
                                    label = { Text(tab.label(isHindi), maxLines = 1) },
                                    modifier = Modifier.testTag("${tab.tag}_rail")
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val detailCourse = selectedCourse
                    when {
                        showAdminPanel && isAdmin -> {
                            AdminPanelScreen(
                                isHindi = isHindi,
                                isBusy = isBusy,
                                coursesState = coursesState,
                                announcementsState = announcementsState,
                                testsState = testsState,
                                studentsState = adminStudentsState,
                                ordersState = adminOrdersState,
                                onBack = { showAdminPanel = false },
                                onSeedCatalog = vm::seedStarterCatalog,
                                onCreateCourse = vm::adminCreateCourse,
                                onToggleCoursePublished = vm::adminToggleCoursePublished,
                                onDeleteCourse = vm::adminDeleteCourse,
                                onCreateLesson = vm::adminCreateLesson,
                                onCreateMaterial = vm::adminCreateMaterial,
                                onCreateAnnouncement = vm::adminCreateAnnouncement,
                                onDeleteAnnouncement = vm::adminDeleteAnnouncement,
                                onCreateTest = { vm.adminCreateTest(it) },
                                onCreateQuestion = vm::adminCreateQuestion,
                                onVerifyPayment = vm::adminVerifyPayment
                            )
                        }

                        detailCourse != null -> {
                            val enrollment = (enrollmentsState as? UiState.Success)?.data
                                ?.firstOrNull { it.courseId == detailCourse.id }
                            val pendingOrder = (myOrdersState as? UiState.Success)?.data
                                ?.firstOrNull { it.courseId == detailCourse.id && it.status == "PENDING_GATEWAY_VERIFICATION" }
                            CourseDetailScreen(
                                course = detailCourse,
                                isHindi = isHindi,
                                isBusy = isBusy,
                                lessonsState = activeCourseLessons,
                                enrollment = enrollment,
                                pendingOrder = pendingOrder,
                                onBack = {
                                    selectedCourse = null
                                    vm.selectCourseForDetail(null)
                                },
                                onEnrollFree = { vm.enrollInFreeCourse(detailCourse) },
                                onCreatePaymentOrder = { note, onDone ->
                                    vm.createPendingPaymentOrder(detailCourse, note, onDone)
                                },
                                onToggleLessonComplete = { lesson, total ->
                                    vm.toggleLessonComplete(detailCourse.id, lesson.id, total)
                                }
                            )
                        }

                        currentTab == AcademyTab.HOME -> {
                            HomeScreen(
                                isHindi = isHindi,
                                isAdmin = isAdmin,
                                searchQuery = searchQuery,
                                coursesState = coursesState,
                                announcementsState = announcementsState,
                                enrollmentsState = enrollmentsState,
                                onSearchChange = { vm.searchQuery.value = it },
                                onSelectCategory = { cat ->
                                    vm.selectedCategory.value = cat
                                    currentTab = AcademyTab.COURSES
                                },
                                onOpenCourse = openCourse,
                                onNavigateToCourses = { priceFilter ->
                                    vm.selectedPriceFilter.value = priceFilter
                                    currentTab = AcademyTab.COURSES
                                },
                                onNavigateToTests = { currentTab = AcademyTab.TESTS },
                                onNavigateToMaterials = { currentTab = AcademyTab.NOTES },
                                onSeedCatalog = vm::seedStarterCatalog
                            )
                        }

                        currentTab == AcademyTab.COURSES -> {
                            CoursesScreen(
                                isHindi = isHindi,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                selectedPriceFilter = selectedPriceFilter,
                                coursesState = coursesState,
                                enrollmentsState = enrollmentsState,
                                onSearchChange = { vm.searchQuery.value = it },
                                onCategoryChange = { vm.selectedCategory.value = it },
                                onPriceFilterChange = { vm.selectedPriceFilter.value = it },
                                onOpenCourse = openCourse
                            )
                        }

                        currentTab == AcademyTab.TESTS -> {
                            TestsScreen(
                                isHindi = isHindi,
                                isBusy = isBusy,
                                testsState = testsState,
                                attemptsState = attemptsState,
                                activeSession = activeTest,
                                resultDetail = latestTestResult,
                                onStartTest = vm::startTest,
                                onSelectAnswer = vm::selectAnswer,
                                onClearAnswer = vm::clearAnswer,
                                onGoToQuestion = vm::goToQuestion,
                                onSubmitTest = vm::submitActiveTest,
                                onExitTest = vm::exitActiveTest,
                                onDismissResult = vm::dismissTestResult
                            )
                        }

                        currentTab == AcademyTab.NOTES -> {
                            MaterialsScreen(
                                isHindi = isHindi,
                                materialsState = materialsState,
                                savedNotesState = savedNotesState,
                                onToggleSave = vm::toggleSaveNote
                            )
                        }

                        currentTab == AcademyTab.DASHBOARD -> {
                            DashboardScreen(
                                isHindi = isHindi,
                                isAdmin = isAdmin,
                                userEmail = userEmail,
                                profileState = profileState,
                                coursesState = coursesState,
                                enrollmentsState = enrollmentsState,
                                savedNotesState = savedNotesState,
                                attemptsState = attemptsState,
                                ordersState = myOrdersState,
                                onUpdateProfile = vm::updateProfile,
                                onOpenCourse = openCourse,
                                onRemoveSavedNote = { matId ->
                                    val mat = (materialsState as? UiState.Success)?.data?.firstOrNull { it.id == matId }
                                        ?: com.example.data.StudyMaterial(id = matId)
                                    vm.toggleSaveNote(mat, alreadySaved = true)
                                },
                                onCancelOrder = vm::cancelOrder,
                                onOpenAdminPanel = { showAdminPanel = true },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
