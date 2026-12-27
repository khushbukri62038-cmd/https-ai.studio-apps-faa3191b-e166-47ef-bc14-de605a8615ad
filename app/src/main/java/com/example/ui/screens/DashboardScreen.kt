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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.Course
import com.example.data.Enrollment
import com.example.data.ExamCategory
import com.example.data.MaterialType
import com.example.data.PaymentOrder
import com.example.data.SavedNote
import com.example.data.TestAttempt
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatTile
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademyBlue
import com.example.ui.theme.AcademicGoldContainer
import com.example.ui.theme.AcademicGoldOnContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@Composable
fun DashboardScreen(
    isHindi: Boolean,
    isAdmin: Boolean,
    userEmail: String,
    profileState: UiState<UserProfile?>,
    coursesState: UiState<List<Course>>,
    enrollmentsState: UiState<List<Enrollment>>,
    savedNotesState: UiState<List<SavedNote>>,
    attemptsState: UiState<List<TestAttempt>>,
    ordersState: UiState<List<PaymentOrder>>,
    onUpdateProfile: (String, String) -> Unit,
    onOpenCourse: (Course) -> Unit,
    onRemoveSavedNote: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
) {
    val profile = (profileState as? UiState.Success)?.data
    val courses = (coursesState as? UiState.Success)?.data ?: emptyList()
    val enrollments = (enrollmentsState as? UiState.Success)?.data ?: emptyList()
    val savedNotes = (savedNotesState as? UiState.Success)?.data ?: emptyList()
    val attempts = (attemptsState as? UiState.Success)?.data ?: emptyList()
    val orders = (ordersState as? UiState.Success)?.data ?: emptyList()

    var showEditProfile by remember { mutableStateOf(false) }

    if (showEditProfile) {
        var name by remember { mutableStateOf(profile?.displayName.orEmpty()) }
        var target by remember { mutableStateOf(ExamCategory.fromRaw(profile?.targetExam ?: ExamCategory.BPSC.name)) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text(if (isHindi) "प्रोफ़ाइल संपादित करें" else "Edit Student Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (isHindi) "पूरा नाम" else "Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (isHindi) "लक्ष्य परीक्षा:" else "Target Exam:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ExamCategory.entries) { cat ->
                            FilterChip(
                                selected = target == cat,
                                onClick = { target = cat },
                                label = { Text(cat.name.replace("_", " ")) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.trim().isNotEmpty()) {
                        onUpdateProfile(name.trim(), target.name)
                        showEditProfile = false
                    }
                }) {
                    Text(if (isHindi) "सहेजें" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfile = false }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Header Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AcademyBlue
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Student avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.displayName?.ifBlank { "Student" } ?: "Student",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = profile?.email?.ifBlank { userEmail } ?: userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(Modifier.height(4.dp))
                                StatusBadge(
                                    text = "${ExamCategory.fromRaw(profile?.targetExam ?: ExamCategory.BPSC.name).label(isHindi)} • ${if (isAdmin) "ADMIN" else "STUDENT"}",
                                    containerColor = Color.White.copy(alpha = 0.2f),
                                    contentColor = Color.White
                                )
                            }
                            IconButton(
                                onClick = { showEditProfile = true },
                                modifier = Modifier.testTag("edit_profile_button")
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit profile", tint = Color.White)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isAdmin) {
                                Button(
                                    onClick = onOpenAdminPanel,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_admin_panel_button"),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = AcademyBlue
                                    )
                                ) {
                                    Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isHindi) "एडमिन पैनल" else "Admin Panel")
                                }
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isHindi) "लॉगआउट" else "Sign Out", color = Color.White)
                            }
                        }
                    }
                }
            }

            // KPI Summary
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(if (isHindi) "नामांकित बैच" else "Enrolled", "${enrollments.size}", Icons.Outlined.School, AcademyBlue, Modifier.weight(1f))
                    StatTile(if (isHindi) "टेस्ट प्रयास" else "Tests", "${attempts.size}", Icons.Outlined.Quiz, SuccessGreen, Modifier.weight(1f))
                    StatTile(if (isHindi) "सहेजे नोट्स" else "Notes", "${savedNotes.size}", Icons.Outlined.Description, AcademicGoldOnContainer, Modifier.weight(1f))
                }
            }

            // Enrolled Courses & Progress Tracking
            item {
                Text(
                    text = if (isHindi) "मेरे कोर्स एवं प्रगति (My Courses)" else "Enrolled Courses & Progress",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            if (enrollments.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = if (isHindi) "अभी कोई बैच नामांकित नहीं" else "No enrolled courses yet",
                        subtitle = if (isHindi) "फ्री बैच से शुरुआत करें या पसंदीदा कोर्स का चयन करें।"
                        else "Start with a free Bihar Special GK or Current Affairs batch.",
                        icon = Icons.Outlined.School
                    )
                }
            } else {
                items(enrollments, key = { it.courseId }) { enr ->
                    val linkedCourse = courses.firstOrNull { it.id == enr.courseId }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { if (linkedCourse != null) onOpenCourse(linkedCourse) },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = enr.courseTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusBadge(
                                    text = if (enr.accessType == "FREE") (if (isHindi) "निःशुल्क" else "FREE") else (if (isHindi) "सत्यापित" else "PAID"),
                                    containerColor = SuccessGreenContainer,
                                    contentColor = SuccessGreen
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${enr.completedLessons.size} ${if (isHindi) "क्लास पूरी" else "lessons done"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${enr.progressPercent}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { enr.progressPercent.coerceIn(0L, 100L) / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = SuccessGreen,
                                trackColor = SuccessGreenContainer
                            )
                        }
                    }
                }
            }

            // Test History
            item {
                Text(
                    text = if (isHindi) "मेरा टेस्ट इतिहास (Test History)" else "My Test History",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            if (attempts.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = if (isHindi) "कोई टेस्ट इतिहास नहीं" else "No test attempts yet",
                        subtitle = if (isHindi) "टेस्ट सीरीज टैब में जाकर पहला मॉक टेस्ट दें।"
                        else "Head to the Test Series tab to attempt your first mock test.",
                        icon = Icons.Outlined.History
                    )
                }
            } else {
                items(attempts.take(6), key = { it.id }) { att ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(att.testTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${if (isHindi) "सही" else "Correct"}: ${att.correctCount} • ${if (isHindi) "गलत" else "Wrong"}: ${att.incorrectCount} • ${att.accuracyPercent}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${att.score}/${att.totalMarks}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Saved Notes
            item {
                Text(
                    text = if (isHindi) "सहेजे गए नोट्स (Saved Notes)" else "Saved Study Notes",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            if (savedNotes.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = if (isHindi) "कोई नोट सहेजा नहीं गया" else "No saved notes yet",
                        subtitle = if (isHindi) "नोट्स टैब में बुकमार्क आइकन दबाकर महत्वपूर्ण PDF यहां सहेजें।"
                        else "Bookmark notes in the Study Material tab to access them quickly here."
                    )
                }
            } else {
                items(savedNotes, key = { it.materialId }) { note ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(note.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${MaterialType.fromRaw(note.materialType).label(isHindi)} • ${ExamCategory.fromRaw(note.category).label(isHindi)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onRemoveSavedNote(note.materialId) }) {
                                Icon(Icons.Outlined.BookmarkRemove, contentDescription = "Remove note")
                            }
                        }
                    }
                }
            }

            // Payment History
            item {
                Text(
                    text = if (isHindi) "भुगतान इतिहास (Payment History)" else "Payment History",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            if (orders.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = if (isHindi) "कोई भुगतान ऑर्डर नहीं" else "No payment orders",
                        subtitle = if (isHindi) "पेड कोर्स के ऑर्डर और उनकी वास्तविक सत्यापन स्थिति यहां दिखेगी।"
                        else "Paid course orders and their genuine verification statuses appear here.",
                        icon = Icons.Outlined.Payments
                    )
                }
            } else {
                items(orders, key = { it.id }) { order ->
                    PaymentOrderRow(
                        order = order,
                        isHindi = isHindi,
                        onCancel = { onCancelOrder(order.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentOrderRow(
    order: PaymentOrder,
    isHindi: Boolean,
    onCancel: () -> Unit,
) {
    val (bg, fg, label) = when (order.status) {
        "VERIFIED" -> Triple(SuccessGreenContainer, SuccessGreen, if (isHindi) "सत्यापित" else "VERIFIED")
        "CANCELLED" -> Triple(ErrorRedContainer, ErrorRed, if (isHindi) "रद्द" else "CANCELLED")
        else -> Triple(AcademicGoldContainer, AcademicGoldOnContainer, if (isHindi) "सत्यापन लंबित" else "PENDING")
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.courseTitle, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                StatusBadge(text = label, containerColor = bg, contentColor = fg)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹${order.amountInr} • Ref: ${order.gatewayRef}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (order.status == "PENDING_GATEWAY_VERIFICATION") {
                    TextButton(onClick = onCancel) {
                        Text(if (isHindi) "रद्द करें" else "Cancel", color = ErrorRed)
                    }
                }
            }
        }
    }
}
