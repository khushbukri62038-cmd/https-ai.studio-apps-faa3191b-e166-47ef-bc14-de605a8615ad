package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BatchType
import com.example.data.Course
import com.example.data.Enrollment
import com.example.data.ExamCategory
import com.example.data.Lesson
import com.example.data.PaymentOrder
import com.example.data.SubjectArea
import com.example.data.UiState
import com.example.ui.components.CourseCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.LoadingStatePanel
import com.example.ui.components.StatusBadge
import com.example.ui.components.TagPill
import com.example.ui.theme.AcademyBlue
import com.example.ui.theme.AcademicGoldContainer
import com.example.ui.theme.AcademicGoldOnContainer
import com.example.ui.theme.LivePulseRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@Composable
fun CoursesScreen(
    isHindi: Boolean,
    searchQuery: String,
    selectedCategory: ExamCategory?,
    selectedPriceFilter: String,
    coursesState: UiState<List<Course>>,
    enrollmentsState: UiState<List<Enrollment>>,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (ExamCategory?) -> Unit,
    onPriceFilterChange: (String) -> Unit,
    onOpenCourse: (Course) -> Unit,
) {
    var selectedBatch by remember { mutableStateOf<BatchType?>(null) }
    val enrolledIds = (enrollmentsState as? UiState.Success)?.data
        ?.map { it.courseId }?.toSet() ?: emptySet()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (isHindi) "सभी कोर्स एवं बैच" else "Courses & Batches",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("courses_search_input"),
                    placeholder = {
                        Text(if (isHindi) "बैच, विषय या शिक्षक खोजें..." else "Search batches, subjects, or exams...")
                    },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }

            // Free / Paid / All Filter
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val priceOptions = listOf(
                        "ALL" to (if (isHindi) "सभी कोर्स" else "All"),
                        "FREE" to (if (isHindi) "निःशुल्क" else "Free"),
                        "PAID" to (if (isHindi) "प्रीमियम" else "Paid")
                    )
                    items(priceOptions) { (key, label) ->
                        FilterChip(
                            selected = selectedPriceFilter == key,
                            onClick = { onPriceFilterChange(key) },
                            label = { Text(label) }
                        )
                    }
                    items(BatchType.entries) { batch ->
                        FilterChip(
                            selected = selectedBatch == batch,
                            onClick = { selectedBatch = if (selectedBatch == batch) null else batch },
                            label = { Text(batch.label(isHindi)) }
                        )
                    }
                }
            }

            // Exam Category Filter Row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onCategoryChange(null) },
                            label = { Text(if (isHindi) "सभी परीक्षाएं" else "All Exams") }
                        )
                    }
                    items(ExamCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onCategoryChange(if (selectedCategory == cat) null else cat) },
                            label = { Text(cat.label(isHindi)) }
                        )
                    }
                }
            }

            when (coursesState) {
                UiState.Loading -> item { LoadingStatePanel(if (isHindi) "कोर्स लोड हो रहे हैं..." else "Loading courses...") }
                is UiState.Error -> item { ErrorStatePanel(coursesState.message) }
                is UiState.Success -> {
                    val q = searchQuery.trim().lowercase()
                    val filtered = coursesState.data.filter { course ->
                        course.published &&
                            (selectedCategory == null || course.category == selectedCategory.name) &&
                            (selectedBatch == null || course.batchType == selectedBatch?.name) &&
                            when (selectedPriceFilter) {
                                "FREE" -> course.isFree()
                                "PAID" -> !course.isFree()
                                else -> true
                            } &&
                            (q.isEmpty() ||
                                course.title.lowercase().contains(q) ||
                                course.titleHi.lowercase().contains(q) ||
                                course.subject.lowercase().contains(q) ||
                                course.category.lowercase().contains(q))
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = if (isHindi) "इस फ़िल्टर में कोई कोर्स नहीं" else "No courses match these filters",
                                subtitle = if (isHindi) "अन्य परीक्षा या बैच प्रकार चुनकर पुनः प्रयास करें।"
                                else "Try clearing filters to view all available batches."
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { course ->
                            CourseCard(
                                course = course,
                                isHindi = isHindi,
                                isEnrolled = course.id in enrolledIds,
                                onClick = { onOpenCourse(course) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CourseDetailScreen(
    course: Course,
    isHindi: Boolean,
    isBusy: Boolean,
    lessonsState: UiState<List<Lesson>>,
    enrollment: Enrollment?,
    pendingOrder: PaymentOrder?,
    onBack: () -> Unit,
    onEnrollFree: () -> Unit,
    onCreatePaymentOrder: (String, () -> Unit) -> Unit,
    onToggleLessonComplete: (Lesson, Int) -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showPaymentDialog by remember { mutableStateOf(false) }
    var paymentNote by remember { mutableStateOf("") }
    var lockedLessonWarning by remember { mutableStateOf<Lesson?>(null) }

    val thumbRes = if (course.imageKey == "gs") R.drawable.img_course_gs_1798352943660
    else R.drawable.img_course_bpsc_1798352942041
    val previewPainter = if (LocalInspectionMode.current) painterResource(thumbRes) else null

    val isEnrolled = enrollment != null
    val completedSet = enrollment?.completedLessons?.toSet() ?: emptySet()

    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            icon = { Icon(Icons.Outlined.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = {
                Text(if (isHindi) "सुरक्षित भुगतान ऑर्डर (Payment)" else "Secure Payment Order")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHindi) {
                            "कोर्स शुल्क: ₹${course.priceInr}\n\nमहत्वपूर्ण सूचना: लाइव UPI / Razorpay पेमेंट गेटवे अभी सर्वर-साइड मर्चेंट कुंजी से जुड़ा नहीं है। इसलिए यह ऐप कोई नकली भुगतान सफलता नहीं दिखाएगा।"
                        } else {
                            "Course Fee: ₹${course.priceInr}\n\nImportant: Live UPI / Razorpay gateway webhook is not yet connected with a merchant secret key. No fake payment success is simulated."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isHindi) {
                            "आप 'सत्यापन लंबित' (Pending Verification) ऑर्डर दर्ज कर सकते हैं। भुगतान रसीद सत्यापित होने पर एडमिन पैनल से तुरंत कोर्स एक्सेस मिल जाएगा।"
                        } else {
                            "Submitting creates a real Pending Verification order in Firestore. Course access unlocks strictly after admin verification of your payment receipt."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = paymentNote,
                        onValueChange = { paymentNote = it },
                        label = {
                            Text(if (isHindi) "UPI संदर्भ संख्या / नोट (वैकल्पिक)" else "UPI Ref / Note (optional)")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreatePaymentOrder(paymentNote) {
                            showPaymentDialog = false
                            paymentNote = ""
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.testTag("confirm_pending_order_button")
                ) {
                    Text(if (isHindi) "लंबित ऑर्डर दर्ज करें" else "Record Pending Order")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentDialog = false }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }

    if (lockedLessonWarning != null) {
        val les = lockedLessonWarning!!
        AlertDialog(
            onDismissRequest = { lockedLessonWarning = null },
            icon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(if (isHindi) "क्लास लॉक है" else "Lesson Locked") },
            text = {
                Text(
                    if (isHindi) "'${les.title}' देखने के लिए कृपया इस बैच में नामांकन करें।"
                    else "Enroll in this course to unlock '${les.title}'."
                )
            },
            confirmButton = {
                TextButton(onClick = { lockedLessonWarning = null }) {
                    Text(if (isHindi) "ठीक है" else "OK")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("course_detail_back_button")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = if (isHindi) "कोर्स विवरण" else "Course Details",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    AsyncImage(
                        model = thumbRes,
                        contentDescription = course.displayTitle(isHindi),
                        placeholder = previewPainter,
                        error = previewPainter,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        StatusBadge(
                            text = ExamCategory.fromRaw(course.category).label(isHindi),
                            containerColor = AcademyBlue,
                            contentColor = Color.White
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TagPill(label = BatchType.fromRaw(course.batchType).label(isHindi))
                        TagPill(label = SubjectArea.fromRaw(course.subject).label(isHindi))
                    }
                    Text(
                        text = course.displayTitle(isHindi),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${if (isHindi) "शिक्षक:" else "Instructor:"} ${course.instructorName}  •  ${course.durationLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = course.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Enrollment / Progress / Honest Payment Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isEnrolled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = SuccessGreen)
                                    Text(
                                        text = if (isHindi) "आप इस बैच में नामांकित हैं" else "You are enrolled in this batch",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SuccessGreen
                                    )
                                }
                                Text(
                                    text = "${enrollment.progressPercent}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (enrollment.progressPercent.coerceIn(0L, 100L) / 100f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = SuccessGreen,
                                trackColor = SuccessGreenContainer
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (course.isFree()) (if (isHindi) "निःशुल्क" else "FREE") else "₹${course.priceInr}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (course.isFree()) SuccessGreen else MaterialTheme.colorScheme.primary
                                )
                                if (!course.isFree() && course.originalPriceInr > course.priceInr) {
                                    Text(
                                        text = "₹${course.originalPriceInr}",
                                        style = MaterialTheme.typography.titleMedium.copy(textDecoration = TextDecoration.LineThrough),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (pendingOrder != null && pendingOrder.status == "PENDING_GATEWAY_VERIFICATION") {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = AcademicGoldContainer
                                ) {
                                    Text(
                                        text = if (isHindi) {
                                            "आपका पेमेंट ऑर्डर (₹${pendingOrder.amountInr}) सत्यापन के लिए लंबित है। एडमिन अनुमोदन के बाद बैच अनलॉक होगा।"
                                        } else {
                                            "Your payment order (₹${pendingOrder.amountInr}) is pending admin verification. Access unlocks once verified."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AcademicGoldOnContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            if (course.isFree()) {
                                Button(
                                    onClick = onEnrollFree,
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("enroll_free_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                ) {
                                    Text(if (isHindi) "निःशुल्क नामांकन करें" else "Enroll for Free")
                                }
                            } else {
                                Button(
                                    onClick = { showPaymentDialog = true },
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("paid_enroll_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Outlined.Payments, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        if (isHindi) "₹${course.priceInr} — भुगतान ऑर्डर बनाएं"
                                        else "Proceed to Payment Order (₹${course.priceInr})"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Syllabus Highlights
            if (course.syllabusHighlights.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isHindi) "पाठ्यक्रम की प्रमुख बातें" else "What You Will Learn",
                                style = MaterialTheme.typography.titleMedium
                            )
                            course.syllabusHighlights.forEach { bullet ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                    )
                                    Text(text = bullet, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            // Chapter-wise Video Classes
            item {
                Text(
                    text = if (isHindi) "वीडियो कक्षाएं (अध्यायवार)" else "Chapter-wise Video Classes",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            when (lessonsState) {
                UiState.Loading -> item { LoadingStatePanel(if (isHindi) "कक्षाएं लोड हो रही हैं..." else "Loading lessons...") }
                is UiState.Error -> item { ErrorStatePanel(lessonsState.message) }
                is UiState.Success -> {
                    val lessons = lessonsState.data
                    if (lessons.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = if (isHindi) "अभी कोई वीडियो क्लास उपलब्ध नहीं" else "No video classes yet",
                                subtitle = if (isHindi) "एडमिन द्वारा जल्द ही अध्यायवार लेक्चर अपलोड किए जाएंगे।"
                                else "Chapter-wise video lectures will be added soon."
                            )
                        }
                    } else {
                        items(lessons, key = { it.id }) { lesson ->
                            val unlocked = isEnrolled || lesson.freePreview || course.isFree()
                            val completed = lesson.id in completedSet
                            LessonRowCard(
                                lesson = lesson,
                                isHindi = isHindi,
                                unlocked = unlocked,
                                completed = completed,
                                canToggleComplete = isEnrolled,
                                onToggleComplete = { onToggleLessonComplete(lesson, lessons.size) },
                                onOpenVideo = {
                                    if (!unlocked) {
                                        lockedLessonWarning = lesson
                                    } else if (lesson.videoUrl.startsWith("https://") || lesson.videoUrl.startsWith("http://")) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lesson.videoUrl)))
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonRowCard(
    lesson: Lesson,
    isHindi: Boolean,
    unlocked: Boolean,
    completed: Boolean,
    canToggleComplete: Boolean,
    onToggleComplete: () -> Unit,
    onOpenVideo: () -> Unit,
) {
    val hasValidUrl = lesson.videoUrl.startsWith("https://") || lesson.videoUrl.startsWith("http://")
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onOpenVideo),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (!unlocked) MaterialTheme.colorScheme.surfaceVariant
                        else if (lesson.videoType == "LIVE") LivePulseRed.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (!unlocked) Icons.Outlined.Lock else Icons.Outlined.PlayCircleOutline,
                    contentDescription = null,
                    tint = if (!unlocked) MaterialTheme.colorScheme.onSurfaceVariant
                    else if (lesson.videoType == "LIVE") LivePulseRed
                    else MaterialTheme.colorScheme.primary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = lesson.chapterTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (lesson.videoType == "LIVE") {
                        StatusBadge(
                            text = "LIVE",
                            containerColor = LivePulseRed.copy(alpha = 0.14f),
                            contentColor = LivePulseRed
                        )
                    } else if (lesson.freePreview) {
                        StatusBadge(
                            text = if (isHindi) "प्रीव्यू" else "PREVIEW",
                            containerColor = SuccessGreenContainer,
                            contentColor = SuccessGreen
                        )
                    }
                }
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${lesson.durationMinutes} min • ${lesson.scheduledLabel.ifBlank { if (lesson.videoType == "LIVE") "Live" else "Recorded" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (unlocked && !hasValidUrl) {
                    Text(
                        text = if (isHindi) "वीडियो लिंक एडमिन द्वारा जोड़ा जा रहा है" else "Video stream URL pending admin upload",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (canToggleComplete) {
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.testTag("lesson_complete_${lesson.id}")
                ) {
                    Icon(
                        imageVector = if (completed) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (completed) "Completed" else "Mark completed",
                        tint = if (completed) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (unlocked && hasValidUrl) {
                Icon(
                    imageVector = Icons.Outlined.OpenInNew,
                    contentDescription = "Open video",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
