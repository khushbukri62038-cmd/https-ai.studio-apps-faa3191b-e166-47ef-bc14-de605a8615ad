package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocalPolice
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Announcement
import com.example.data.Course
import com.example.data.Enrollment
import com.example.data.ExamCategory
import com.example.data.UiState
import com.example.ui.components.CourseCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.LoadingStatePanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.TagPill
import com.example.ui.theme.AcademyBlue
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AcademicGoldContainer
import com.example.ui.theme.AcademicGoldOnContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@Composable
fun HomeScreen(
    isHindi: Boolean,
    isAdmin: Boolean,
    searchQuery: String,
    coursesState: UiState<List<Course>>,
    announcementsState: UiState<List<Announcement>>,
    enrollmentsState: UiState<List<Enrollment>>,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (ExamCategory) -> Unit,
    onOpenCourse: (Course) -> Unit,
    onNavigateToCourses: (String) -> Unit,
    onNavigateToTests: () -> Unit,
    onNavigateToMaterials: () -> Unit,
    onSeedCatalog: () -> Unit,
) {
    val enrolledIds = (enrollmentsState as? UiState.Success)?.data
        ?.map { it.courseId }?.toSet() ?: emptySet()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Banner with custom illustration
            item {
                HeroBannerCard(
                    isHindi = isHindi,
                    onExploreCourses = { onNavigateToCourses("ALL") },
                    onStartTest = onNavigateToTests
                )
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                    placeholder = {
                        Text(
                            if (isHindi) "कोर्स, BPSC, इतिहास, विज्ञान खोजें..."
                            else "Search courses, BPSC, Polity, Science..."
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // Quick Action Shortcuts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionCard(
                        title = if (isHindi) "कोर्स" else "Courses",
                        icon = Icons.Outlined.School,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateToCourses("ALL") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = if (isHindi) "टेस्ट सीरीज" else "Test Series",
                        icon = Icons.Outlined.Quiz,
                        containerColor = AcademicGoldContainer,
                        contentColor = AcademicGoldOnContainer,
                        onClick = onNavigateToTests,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = if (isHindi) "PDF नोट्स" else "Notes",
                        icon = Icons.Outlined.Description,
                        containerColor = SuccessGreenContainer,
                        contentColor = SuccessGreen,
                        onClick = onNavigateToMaterials,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Exam Categories Horizontal Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = if (isHindi) "परीक्षा श्रेणियां" else "Exam Categories",
                        actionLabel = if (isHindi) "सभी देखें" else "See All",
                        onAction = { onNavigateToCourses("ALL") }
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(ExamCategory.entries) { category ->
                            ExamCategoryTile(
                                category = category,
                                isHindi = isHindi,
                                icon = examCategoryIcon(category),
                                onClick = { onSelectCategory(category) }
                            )
                        }
                    }
                }
            }

            // Latest Announcements
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = if (isHindi) "ताज़ा घोषणाएं" else "Latest Announcements"
                    )
                    when (announcementsState) {
                        UiState.Loading -> LoadingStatePanel(if (isHindi) "घोषणाएं लोड हो रही हैं..." else "Loading announcements...")
                        is UiState.Error -> ErrorStatePanel(announcementsState.message)
                        is UiState.Success -> {
                            val list = announcementsState.data.take(3)
                            if (list.isEmpty()) {
                                EmptyStatePanel(
                                    title = if (isHindi) "अभी कोई नई घोषणा नहीं" else "No announcements yet",
                                    subtitle = if (isHindi) "परीक्षा अपडेट और नए बैच की सूचनाएं यहां दिखाई देंगी।"
                                    else "Exam alerts and batch updates will appear here.",
                                    icon = Icons.Outlined.Campaign
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    list.forEach { ann ->
                                        AnnouncementCard(ann = ann, isHindi = isHindi)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Courses Sections (Popular, Free, Paid)
            when (coursesState) {
                UiState.Loading -> item {
                    LoadingStatePanel(if (isHindi) "कोर्स लोड हो रहे हैं..." else "Loading courses...")
                }
                is UiState.Error -> item {
                    ErrorStatePanel(coursesState.message)
                }
                is UiState.Success -> {
                    val all = coursesState.data.filter { it.published }
                    val q = searchQuery.trim().lowercase()
                    val filtered = if (q.isEmpty()) all else all.filter {
                        it.title.lowercase().contains(q) ||
                            it.titleHi.lowercase().contains(q) ||
                            it.category.lowercase().contains(q) ||
                            it.subject.lowercase().contains(q) ||
                            it.description.lowercase().contains(q)
                    }

                    if (all.isEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                EmptyStatePanel(
                                    title = if (isHindi) "अभी कोई कोर्स प्रकाशित नहीं है" else "No courses published yet",
                                    subtitle = if (isAdmin) {
                                        if (isHindi) "नीचे बटन दबाकर Khushbu Study Academy का मूल पाठ्यक्रम, क्लास, नोट्स और मॉक टेस्ट जोड़ें।"
                                        else "Tap below to load the original starter curriculum, video lessons, notes, and mock tests into Firestore."
                                    } else {
                                        if (isHindi) "जल्द ही नए बैच प्रकाशित होंगे। कृपया बाद में पुनः देखें।"
                                        else "New batches will be published soon by the academy admin."
                                    }
                                )
                                if (isAdmin) {
                                    Button(
                                        onClick = onSeedCatalog,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("home_seed_catalog_button"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            if (isHindi) "प्रारंभिक पाठ्यक्रम डेटा लोड करें"
                                            else "Publish Original Starter Curriculum"
                                        )
                                    }
                                }
                            }
                        }
                    } else if (filtered.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = if (isHindi) "खोज से मेल खाता कोई कोर्स नहीं" else "No matching courses found",
                                subtitle = if (isHindi) "कृपया कोई अन्य शब्द आज़माएं जैसे BPSC, Polity, Bihar GK।"
                                else "Try another keyword such as BPSC, Polity, or Bihar GK."
                            )
                        }
                    } else {
                        val popularCourses = filtered.filter { it.popular }.ifEmpty { filtered.take(4) }
                        val freeCourses = filtered.filter { it.isFree() }
                        val paidCourses = filtered.filter { !it.isFree() }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(
                                    title = if (isHindi) "लोकप्रिय कोर्स" else "Popular Courses",
                                    actionLabel = if (isHindi) "सभी" else "View All",
                                    onAction = { onNavigateToCourses("ALL") }
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(popularCourses, key = { it.id }) { course ->
                                        CourseCard(
                                            course = course,
                                            isHindi = isHindi,
                                            isEnrolled = course.id in enrolledIds,
                                            onClick = { onOpenCourse(course) },
                                            modifier = Modifier.width(292.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (freeCourses.isNotEmpty()) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SectionHeader(
                                        title = if (isHindi) "निःशुल्क कोर्स (Free)" else "Free Courses",
                                        actionLabel = if (isHindi) "सभी फ्री" else "All Free",
                                        onAction = { onNavigateToCourses("FREE") }
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        items(freeCourses, key = { it.id }) { course ->
                                            CourseCard(
                                                course = course,
                                                isHindi = isHindi,
                                                isEnrolled = course.id in enrolledIds,
                                                onClick = { onOpenCourse(course) },
                                                modifier = Modifier.width(292.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (paidCourses.isNotEmpty()) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SectionHeader(
                                        title = if (isHindi) "प्रीमियम बैच (Paid)" else "Premium Paid Courses",
                                        actionLabel = if (isHindi) "सभी बैच" else "All Paid",
                                        onAction = { onNavigateToCourses("PAID") }
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        paidCourses.take(4).forEach { course ->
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
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    isHindi: Boolean,
    onExploreCourses: () -> Unit,
    onStartTest: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner_1798352939484)
    } else null

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp,
        color = AcademyBlue
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_hero_banner_1798352939484,
                contentDescription = "Khushbu Study Academy banner",
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                AcademyBlue.copy(alpha = 0.94f),
                                AcademyBlue.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AcademicGold
                ) {
                    Text(
                        text = if (isHindi) "70वीं • 71वीं • 72वीं BPSC विशेष" else "BPSC 70th • 71st • 72nd Special",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF0F172A),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(0.76f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isHindi) "सरकारी नौकरी की तैयारी\nअब सही दिशा में"
                        else "Smart Prep for India's\nTop Govt. Exams",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 2
                    )
                    Text(
                        text = if (isHindi) "वीडियो क्लास • PDF नोट्स • ऑनलाइन मॉक टेस्ट"
                        else "Video Classes • PDF Notes • Mock Tests",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onExploreCourses,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = AcademyBlue
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("hero_explore_courses_button")
                    ) {
                        Text(
                            if (isHindi) "कोर्स देखें" else "Explore",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onStartTest)
                            .testTag("hero_start_test_button"),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (isHindi) "फ्री मॉक टेस्ट" else "Free Mock",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = title, tint = contentColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExamCategoryTile(
    category: ExamCategory,
    isHindi: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(126.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("exam_category_${category.name}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = category.label(isHindi),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = category.label(isHindi),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnnouncementCard(ann: Announcement, isHindi: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TagPill(label = annTagLabel(ann.tag, isHindi))
                }
                Text(
                    text = ann.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = ann.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun examCategoryIcon(category: ExamCategory): ImageVector = when (category) {
    ExamCategory.BPSC -> Icons.Outlined.AccountBalance
    ExamCategory.UPSC -> Icons.Outlined.School
    ExamCategory.BIHAR_POLICE -> Icons.Outlined.LocalPolice
    ExamCategory.SSC -> Icons.Outlined.WorkOutline
    ExamCategory.RRB_NTPC -> Icons.Outlined.Train
    ExamCategory.BSSC -> Icons.Outlined.Description
    ExamCategory.BIHAR_TEACHER -> Icons.Outlined.MenuBook
}

private fun annTagLabel(tag: String, isHindi: Boolean): String = when (tag) {
    "NEW_BATCH" -> if (isHindi) "नया बैच" else "New Batch"
    "TEST_SERIES" -> if (isHindi) "टेस्ट सीरीज" else "Test Series"
    "FREE_CLASS" -> if (isHindi) "निःशुल्क क्लास" else "Free Class"
    "RESULT" -> if (isHindi) "परिणाम" else "Result"
    else -> if (isHindi) "परीक्षा अपडेट" else "Exam Update"
}
