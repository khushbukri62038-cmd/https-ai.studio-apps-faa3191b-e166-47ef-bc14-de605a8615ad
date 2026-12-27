package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Announcement
import com.example.data.BatchType
import com.example.data.Course
import com.example.data.ExamCategory
import com.example.data.Lesson
import com.example.data.MaterialType
import com.example.data.MockTest
import com.example.data.PaymentOrder
import com.example.data.StudyMaterial
import com.example.data.SubjectArea
import com.example.data.TestQuestion
import com.example.data.TestType
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatTile
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGoldContainer
import com.example.ui.theme.AcademicGoldOnContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@Composable
fun AdminPanelScreen(
    isHindi: Boolean,
    isBusy: Boolean,
    coursesState: UiState<List<Course>>,
    announcementsState: UiState<List<Announcement>>,
    testsState: UiState<List<MockTest>>,
    studentsState: UiState<List<UserProfile>>,
    ordersState: UiState<List<PaymentOrder>>,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onCreateCourse: (Course) -> Unit,
    onToggleCoursePublished: (String, Boolean) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onCreateLesson: (Lesson) -> Unit,
    onCreateMaterial: (StudyMaterial) -> Unit,
    onCreateAnnouncement: (Announcement) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onCreateTest: (MockTest) -> Unit,
    onCreateQuestion: (TestQuestion) -> Unit,
    onVerifyPayment: (PaymentOrder, String) -> Unit,
) {
    BackHandler(onBack = onBack)
    var activeTab by remember { mutableIntStateOf(0) }

    val courses = (coursesState as? UiState.Success)?.data ?: emptyList()
    val announcements = (announcementsState as? UiState.Success)?.data ?: emptyList()
    val tests = (testsState as? UiState.Success)?.data ?: emptyList()
    val students = (studentsState as? UiState.Success)?.data ?: emptyList()
    val orders = (ordersState as? UiState.Success)?.data ?: emptyList()

    val tabs = listOf(
        if (isHindi) "ओवरव्यू" else "Overview",
        if (isHindi) "कोर्स" else "Courses",
        if (isHindi) "सामग्री" else "Content",
        if (isHindi) "टेस्ट/MCQ" else "Tests",
        if (isHindi) "भुगतान/छात्र" else "Students"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text(
                            text = if (isHindi) "एडमिन नियंत्रण पैनल" else "Admin Control Panel",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Khushbu Study Academy Management",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs.size) { idx ->
                        FilterChip(
                            selected = activeTab == idx,
                            onClick = { activeTab = idx },
                            label = { Text(tabs[idx]) }
                        )
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile(if (isHindi) "कोर्स" else "Courses", "${courses.size}", Icons.Outlined.School, modifier = Modifier.weight(1f))
                            StatTile(if (isHindi) "छात्र" else "Students", "${students.size}", Icons.Outlined.People, modifier = Modifier.weight(1f))
                            StatTile(if (isHindi) "लंबित ऑर्डर" else "Pending", "${orders.count { it.status == "PENDING_GATEWAY_VERIFICATION" }}", Icons.Outlined.Payments, AcademicGoldOnContainer, Modifier.weight(1f))
                        }
                    }
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "प्रारंभिक पाठ्यक्रम प्रकाशित करें" else "Seed Starter Curriculum",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (isHindi) "8 मूल कोर्स (BPSC, UPSC, बिहार पुलिस, SSC, RRB NTPC, BSSC, शिक्षक), वीडियो कक्षाएं, नोट्स, घोषणाएं और MCQ मॉक टेस्ट एक क्लिक में जोड़ें।"
                                    else "Publish 8 original courses, chapter-wise lessons, notes, announcements, and bilingual MCQ mock tests in one click.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Button(
                                    onClick = onSeedCatalog,
                                    enabled = !isBusy,
                                    modifier = Modifier.testTag("admin_seed_button")
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isHindi) "पाठ्यक्रम डेटा लोड करें" else "Publish Starter Content")
                                }
                            }
                        }
                    }
                    // Quick Announcement Form
                    item {
                        AnnouncementAdminForm(isHindi, isBusy, onCreateAnnouncement)
                    }
                    items(announcements, key = { it.id }) { ann ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall)
                                    Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = ErrorRed)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item { CourseAdminForm(isHindi, isBusy, onCreateCourse) }
                    items(courses, key = { it.id }) { c ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(c.displayTitle(isHindi), style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${c.category} • ${if (c.isFree()) "FREE" else "₹${c.priceInr}"} • ${if (c.published) "Published" else "Draft"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(onClick = { onToggleCoursePublished(c.id, !c.published) }) {
                                    Text(if (c.published) (if (isHindi) "छुपाएं" else "Hide") else (if (isHindi) "दिखाएं" else "Publish"))
                                }
                                IconButton(onClick = { onDeleteCourse(c.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = ErrorRed)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item { LessonAdminForm(isHindi, isBusy, courses, onCreateLesson) }
                    item { MaterialAdminForm(isHindi, isBusy, courses, onCreateMaterial) }
                }

                3 -> {
                    item { TestAdminForm(isHindi, isBusy, onCreateTest) }
                    item { QuestionAdminForm(isHindi, isBusy, tests, onCreateQuestion) }
                }

                4 -> {
                    item {
                        Text(
                            text = if (isHindi) "भुगतान ऑर्डर सत्यापन (Payment Orders)" else "Payment Orders Verification",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    if (orders.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = if (isHindi) "कोई भुगतान ऑर्डर नहीं" else "No payment orders yet",
                                subtitle = if (isHindi) "छात्रों द्वारा बनाए गए पेंडिंग ऑर्डर यहां सत्यापन के लिए दिखेंगे।"
                                else "Student pending payment orders will appear here for manual verification.",
                                icon = Icons.Outlined.Payments
                            )
                        }
                    } else {
                        items(orders, key = { it.id }) { order ->
                            AdminPaymentOrderCard(order, isHindi, isBusy, onVerifyPayment)
                        }
                    }
                    item {
                        Text(
                            text = if (isHindi) "पंजीकृत छात्र (${students.size})" else "Registered Students (${students.size})",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    items(students, key = { it.id }) { stu ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stu.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text(stu.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(
                                    text = stu.targetExam,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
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
private fun AdminPaymentOrderCard(
    order: PaymentOrder,
    isHindi: Boolean,
    isBusy: Boolean,
    onVerify: (PaymentOrder, String) -> Unit,
) {
    var refCode by remember(order.id) { mutableStateOf(order.gatewayRef) }
    val pending = order.status == "PENDING_GATEWAY_VERIFICATION"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.courseTitle, style = MaterialTheme.typography.titleSmall)
                    Text("${order.userEmail} • ₹${order.amountInr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusBadge(
                    text = order.status.replace("_GATEWAY_VERIFICATION", ""),
                    containerColor = if (order.status == "VERIFIED") SuccessGreenContainer else AcademicGoldContainer,
                    contentColor = if (order.status == "VERIFIED") SuccessGreen else AcademicGoldOnContainer
                )
            }
            if (pending) {
                OutlinedTextField(
                    value = refCode,
                    onValueChange = { refCode = it },
                    label = { Text(if (isHindi) "सत्यापित लेनदेन संदर्भ" else "Verified Transaction Ref") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onVerify(order, refCode) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isHindi) "भुगतान सत्यापित करें व एक्सेस दें" else "Verify Payment & Grant Course Access")
                }
            }
        }
    }
}

@Composable
private fun AnnouncementAdminForm(isHindi: Boolean, isBusy: Boolean, onPublish: (Announcement) -> Unit) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("EXAM_UPDATE") }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(if (isHindi) "नई घोषणा प्रकाशित करें" else "Publish Announcement", style = MaterialTheme.typography.titleMedium)
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (isHindi) "शीर्षक" else "Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text(if (isHindi) "विवरण" else "Body") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("EXAM_UPDATE", "NEW_BATCH", "TEST_SERIES", "FREE_CLASS", "RESULT")) { t ->
                    FilterChip(selected = tag == t, onClick = { tag = t }, label = { Text(t) })
                }
            }
            Button(
                onClick = {
                    if (title.trim().length >= 2 && body.trim().length >= 2) {
                        onPublish(Announcement(title = title, body = body, tag = tag, published = true))
                        title = ""; body = ""
                    }
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isHindi) "प्रकाशित करें" else "Publish Announcement")
            }
        }
    }
}

@Composable
private fun CourseAdminForm(isHindi: Boolean, isBusy: Boolean, onCreate: (Course) -> Unit) {
    var title by remember { mutableStateOf("") }
    var titleHi by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("0") }
    var desc by remember { mutableStateOf("") }
    var instructor by remember { mutableStateOf("Khushbu Kumari") }
    var category by remember { mutableStateOf(ExamCategory.BPSC) }
    var batchType by remember { mutableStateOf(BatchType.FOUNDATION) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isHindi) "नया कोर्स जोड़ें" else "Add New Course", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Course Title (EN)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("कोर्स का नाम (हिन्दी)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Price ₹ (0=Free)") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = instructor, onValueChange = { instructor = it }, label = { Text("Instructor") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ExamCategory.entries) { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.name) })
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(BatchType.entries) { b ->
                    FilterChip(selected = batchType == b, onClick = { batchType = b }, label = { Text(b.name) })
                }
            }
            Button(
                onClick = {
                    val p = price.toLongOrNull() ?: 0L
                    if (title.trim().length >= 2 && desc.trim().length >= 5) {
                        onCreate(
                            Course(
                                title = title,
                                titleHi = titleHi.ifBlank { title },
                                category = category.name,
                                batchType = batchType.name,
                                subject = SubjectArea.ALL_SUBJECTS.name,
                                description = desc,
                                instructorName = instructor,
                                priceInr = p,
                                originalPriceInr = if (p == 0L) 0L else p * 2,
                                durationLabel = "6 Months",
                                popular = false,
                                published = true,
                                imageKey = if (category == ExamCategory.BPSC || category == ExamCategory.UPSC) "bpsc" else "gs"
                            )
                        )
                        title = ""; titleHi = ""; price = "0"; desc = ""
                    }
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isHindi) "कोर्स सहेजें" else "Save Course")
            }
        }
    }
}

@Composable
private fun LessonAdminForm(isHindi: Boolean, isBusy: Boolean, courses: List<Course>, onCreate: (Lesson) -> Unit) {
    var selectedCourseId by remember(courses) { mutableStateOf(courses.firstOrNull()?.id.orEmpty()) }
    var chapterTitle by remember { mutableStateOf("Chapter 1") }
    var title by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("40") }
    var videoType by remember { mutableStateOf("RECORDED") }
    var videoUrl by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isHindi) "वीडियो क्लास जोड़ें" else "Add Video Lesson", style = MaterialTheme.typography.titleMedium)
            if (courses.isEmpty()) {
                Text(if (isHindi) "पहले कम से कम एक कोर्स बनाएं।" else "Create a course first.", style = MaterialTheme.typography.bodySmall)
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(courses, key = { it.id }) { c ->
                        FilterChip(
                            selected = selectedCourseId == c.id,
                            onClick = { selectedCourseId = c.id },
                            label = { Text(c.title.take(18)) }
                        )
                    }
                }
                OutlinedTextField(value = chapterTitle, onValueChange = { chapterTitle = it }, label = { Text("Chapter Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lesson Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = duration, onValueChange = { duration = it.filter(Char::isDigit) }, label = { Text("Minutes") }, modifier = Modifier.weight(1f), singleLine = true)
                    FilterChip(selected = videoType == "RECORDED", onClick = { videoType = "RECORDED" }, label = { Text("Recorded") })
                    FilterChip(selected = videoType == "LIVE", onClick = { videoType = "LIVE" }, label = { Text("Live") })
                }
                OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text("HTTPS Video URL (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Button(
                    onClick = {
                        if (selectedCourseId.isNotBlank() && title.trim().length >= 2) {
                            onCreate(
                                Lesson(
                                    courseId = selectedCourseId,
                                    chapterNumber = 1,
                                    chapterTitle = chapterTitle,
                                    title = title,
                                    durationMinutes = duration.toLongOrNull() ?: 30L,
                                    videoType = videoType,
                                    videoUrl = videoUrl.takeIf { it.isBlank() || it.startsWith("https://") || it.startsWith("http://") }.orEmpty(),
                                    scheduledLabel = if (videoType == "LIVE") "Live Class" else "Recorded HD",
                                    freePreview = true,
                                    published = true
                                )
                            )
                            title = ""; videoUrl = ""
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isHindi) "वीडियो क्लास जोड़ें" else "Add Video Lesson")
                }
            }
        }
    }
}

@Composable
private fun MaterialAdminForm(isHindi: Boolean, isBusy: Boolean, courses: List<Course>, onCreate: (StudyMaterial) -> Unit) {
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var pages by remember { mutableStateOf("12") }
    var resourceUrl by remember { mutableStateOf("") }
    var matType by remember { mutableStateOf(MaterialType.NOTES) }
    var category by remember { mutableStateOf(ExamCategory.BPSC) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isHindi) "PDF / नोट्स जोड़ें" else "Add Study Material / PDF", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Material Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = pages, onValueChange = { pages = it.filter(Char::isDigit) }, label = { Text("Pages") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = resourceUrl, onValueChange = { resourceUrl = it }, label = { Text("HTTPS PDF URL") }, modifier = Modifier.weight(2f), singleLine = true)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(MaterialType.entries) { m -> FilterChip(selected = matType == m, onClick = { matType = m }, label = { Text(m.name) }) }
            }
            Button(
                onClick = {
                    if (title.trim().length >= 2 && summary.trim().length >= 2) {
                        onCreate(
                            StudyMaterial(
                                courseId = courses.firstOrNull()?.id.orEmpty(),
                                category = category.name,
                                subject = SubjectArea.GENERAL_STUDIES.name,
                                materialType = matType.name,
                                title = title,
                                summary = summary,
                                pages = pages.toLongOrNull()?.coerceAtLeast(1L) ?: 10L,
                                resourceUrl = resourceUrl.takeIf { it.isBlank() || it.startsWith("https://") || it.startsWith("http://") }.orEmpty(),
                                freeAccess = true,
                                published = true
                            )
                        )
                        title = ""; summary = ""; resourceUrl = ""
                    }
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isHindi) "नोट्स जोड़ें" else "Save Material")
            }
        }
    }
}

@Composable
private fun TestAdminForm(isHindi: Boolean, isBusy: Boolean, onCreate: (MockTest) -> Unit) {
    var title by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("15") }
    var neg by remember { mutableStateOf("0.25") }
    var testType by remember { mutableStateOf(TestType.DAILY_MCQ) }
    var category by remember { mutableStateOf(ExamCategory.BPSC) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(if (isHindi) "नया मॉक टेस्ट बनाएं" else "Create MCQ Test", style = MaterialTheme.typography.titleMedium)
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Test Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = duration, onValueChange = { duration = it.filter(Char::isDigit) }, label = { Text("Minutes") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = neg, onValueChange = { neg = it }, label = { Text("Negative Mark") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(TestType.entries) { tt -> FilterChip(selected = testType == tt, onClick = { testType = tt }, label = { Text(tt.name) }) }
            }
            Button(
                onClick = {
                    if (title.trim().length >= 2) {
                        val qCount = when (testType) { TestType.MOCK_50 -> 50L; TestType.MOCK_100 -> 100L; else -> 10L }
                        onCreate(
                            MockTest(
                                title = title,
                                category = category.name,
                                subject = SubjectArea.GENERAL_STUDIES.name,
                                testType = testType.name,
                                durationMinutes = duration.toLongOrNull()?.coerceIn(1L, 300L) ?: 15L,
                                questionCount = qCount,
                                totalMarks = qCount,
                                negativeMarking = neg.toDoubleOrNull()?.coerceIn(0.0, 5.0) ?: 0.25,
                                freeAccess = true,
                                published = true
                            )
                        )
                        title = ""
                    }
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isHindi) "टेस्ट बनाएं" else "Create Test")
            }
        }
    }
}

@Composable
private fun QuestionAdminForm(isHindi: Boolean, isBusy: Boolean, tests: List<MockTest>, onCreate: (TestQuestion) -> Unit) {
    var selectedTestId by remember(tests) { mutableStateOf(tests.firstOrNull()?.id.orEmpty()) }
    var qEn by remember { mutableStateOf("") }
    var qHi by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isHindi) "MCQ प्रश्न और उत्तर जोड़ें" else "Add MCQ Question", style = MaterialTheme.typography.titleMedium)
            if (tests.isEmpty()) {
                Text(if (isHindi) "पहले कोई मॉक टेस्ट बनाएं।" else "Create a test first.", style = MaterialTheme.typography.bodySmall)
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tests, key = { it.id }) { t ->
                        FilterChip(selected = selectedTestId == t.id, onClick = { selectedTestId = t.id }, label = { Text(t.title.take(18)) })
                    }
                }
                OutlinedTextField(value = qEn, onValueChange = { qEn = it }, label = { Text("Question (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = qHi, onValueChange = { qHi = it }, label = { Text("प्रश्न (हिन्दी)") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("A") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("B") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("C") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("D") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isHindi) "सही उत्तर:" else "Correct:", style = MaterialTheme.typography.labelLarge)
                    listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                        FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation / व्याख्या") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (selectedTestId.isNotBlank() && qEn.trim().length >= 2 && optA.isNotBlank() && optB.isNotBlank()) {
                            onCreate(
                                TestQuestion(
                                    testId = selectedTestId,
                                    questionOrder = 1,
                                    questionText = qEn,
                                    questionTextHi = qHi,
                                    options = listOf(optA, optB, optC.ifBlank { "-" }, optD.ifBlank { "-" }),
                                    correctOptionIndex = correctIdx.toLong(),
                                    explanation = explanation,
                                    subject = "General Studies",
                                    published = true
                                )
                            )
                            qEn = ""; qHi = ""; optA = ""; optB = ""; optC = ""; optD = ""; explanation = ""
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isHindi) "प्रश्न जोड़ें" else "Save Question")
                }
            }
        }
    }
}
