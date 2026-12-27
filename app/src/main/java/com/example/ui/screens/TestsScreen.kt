package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.ExamCategory
import com.example.data.MockTest
import com.example.data.SubjectArea
import com.example.data.TestAttempt
import com.example.data.TestType
import com.example.data.UiState
import com.example.ui.ActiveTestSession
import com.example.ui.TestResultDetail
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.LoadingStatePanel
import com.example.ui.components.StatTile
import com.example.ui.components.StatusBadge
import com.example.ui.components.TagPill
import com.example.ui.theme.AcademyBlue
import com.example.ui.theme.AcademicGoldContainer
import com.example.ui.theme.AcademicGoldOnContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@Composable
fun TestsScreen(
    isHindi: Boolean,
    isBusy: Boolean,
    testsState: UiState<List<MockTest>>,
    attemptsState: UiState<List<TestAttempt>>,
    activeSession: ActiveTestSession?,
    resultDetail: TestResultDetail?,
    onStartTest: (MockTest) -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onClearAnswer: (Int) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onSubmitTest: () -> Unit,
    onExitTest: () -> Unit,
    onDismissResult: () -> Unit,
) {
    if (activeSession != null) {
        ActiveTestRunnerScreen(
            session = activeSession,
            isHindi = isHindi,
            onSelectAnswer = onSelectAnswer,
            onClearAnswer = onClearAnswer,
            onGoToQuestion = onGoToQuestion,
            onSubmit = onSubmitTest,
            onExit = onExitTest
        )
        return
    }

    if (resultDetail != null) {
        TestResultAnalysisScreen(
            detail = resultDetail,
            isHindi = isHindi,
            onDone = onDismissResult
        )
        return
    }

    var selectedType by remember { mutableStateOf<TestType?>(null) }
    val attempts = (attemptsState as? UiState.Success)?.data ?: emptyList()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isHindi) "ऑनलाइन टेस्ट सीरीज" else "Online Test Series",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = if (isHindi) "टाइमर, स्वचालित स्कोरिंग और सही/गलत उत्तर विश्लेषण सहित।"
                        else "Real countdown timer, negative marking, auto scoring & detailed answer analysis.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (attempts.isNotEmpty()) {
                item {
                    val avgAcc = attempts.map { it.accuracyPercent }.average().toInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile(
                            label = if (isHindi) "कुल प्रयास" else "Attempts",
                            value = "${attempts.size}",
                            icon = Icons.Outlined.Quiz,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = if (isHindi) "औसत सटीकता" else "Avg Accuracy",
                            value = "$avgAcc%",
                            icon = Icons.Outlined.TrendingUp,
                            tint = SuccessGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedType == null,
                            onClick = { selectedType = null },
                            label = { Text(if (isHindi) "सभी टेस्ट" else "All Tests") }
                        )
                    }
                    items(TestType.entries) { tt ->
                        FilterChip(
                            selected = selectedType == tt,
                            onClick = { selectedType = if (selectedType == tt) null else tt },
                            label = { Text(tt.label(isHindi)) }
                        )
                    }
                }
            }

            when (testsState) {
                UiState.Loading -> item { LoadingStatePanel(if (isHindi) "टेस्ट लोड हो रहे हैं..." else "Loading tests...") }
                is UiState.Error -> item { ErrorStatePanel(testsState.message) }
                is UiState.Success -> {
                    val filtered = testsState.data.filter {
                        it.published && (selectedType == null || it.testType == selectedType?.name)
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = if (isHindi) "कोई मॉक टेस्ट उपलब्ध नहीं" else "No mock tests available",
                                subtitle = if (isHindi) "अन्य प्रकार चुनें या एडमिन पैनल से नया टेस्ट जोड़ें।"
                                else "Try a different filter or create a test in the Admin Panel.",
                                icon = Icons.Outlined.Quiz
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { test ->
                            val lastAttempt = attempts.firstOrNull { it.testId == test.id }
                            MockTestCard(
                                test = test,
                                isHindi = isHindi,
                                isBusy = isBusy,
                                lastAttempt = lastAttempt,
                                onStart = { onStartTest(test) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MockTestCard(
    test: MockTest,
    isHindi: Boolean,
    isBusy: Boolean,
    lastAttempt: TestAttempt?,
    onStart: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TagPill(label = TestType.fromRaw(test.testType).label(isHindi))
                    TagPill(
                        label = ExamCategory.fromRaw(test.category).name.replace("_", " "),
                        color = AcademicGoldOnContainer,
                        bgColor = AcademicGoldContainer
                    )
                }
                StatusBadge(
                    text = if (test.freeAccess) (if (isHindi) "निःशुल्क" else "FREE") else "PRO",
                    containerColor = if (test.freeAccess) SuccessGreenContainer else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (test.freeAccess) SuccessGreen else MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = test.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${SubjectArea.fromRaw(test.subject).label(isHindi)} • ${test.questionCount} ${if (isHindi) "प्रश्न" else "Qs"} • ${test.durationMinutes} ${if (isHindi) "मिनट" else "min"} • ${test.totalMarks} ${if (isHindi) "अंक" else "marks"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (test.negativeMarking > 0.0) {
                Text(
                    text = if (isHindi) "नकारात्मक अंकन: -${test.negativeMarking} प्रति गलत उत्तर"
                    else "Negative marking: -${test.negativeMarking} per wrong answer",
                    style = MaterialTheme.typography.labelSmall,
                    color = ErrorRed
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (lastAttempt != null) {
                    Text(
                        text = if (isHindi) "पिछला स्कोर: ${lastAttempt.score}/${lastAttempt.totalMarks} (${lastAttempt.accuracyPercent}%)"
                        else "Last Score: ${lastAttempt.score}/${lastAttempt.totalMarks} (${lastAttempt.accuracyPercent}%)",
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessGreen
                    )
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                Button(
                    onClick = onStart,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("start_test_${test.id}")
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHindi) "टेस्ट शुरू करें" else "Start Test")
                }
            }
        }
    }
}

@Composable
private fun ActiveTestRunnerScreen(
    session: ActiveTestSession,
    isHindi: Boolean,
    onSelectAnswer: (Int, Int) -> Unit,
    onClearAnswer: (Int) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit,
) {
    var confirmExit by remember { mutableStateOf(false) }
    var confirmSubmit by remember { mutableStateOf(false) }
    var showHindiQuestion by remember { mutableStateOf(isHindi) }
    BackHandler { confirmExit = true }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text(if (isHindi) "टेस्ट छोड़ें?" else "Exit Test?") },
            text = {
                Text(
                    if (isHindi) "टेस्ट बंद करने पर आपके चुने हुए उत्तर सहेजे नहीं जाएंगे।"
                    else "Your current progress will be discarded if you leave before submitting."
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmExit = false; onExit() }) {
                    Text(if (isHindi) "बाहर निकलें" else "Exit", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmExit = false }) {
                    Text(if (isHindi) "जारी रखें" else "Continue")
                }
            }
        )
    }

    if (confirmSubmit) {
        val answered = session.selectedAnswers.size
        val total = session.questions.size
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            title = { Text(if (isHindi) "टेस्ट सबमिट करें?" else "Submit Test?") },
            text = {
                Text(
                    if (isHindi) "आपने $total में से $answered प्रश्नों के उत्तर दिए हैं। सबमिट करने के बाद परिणाम और व्याख्या दिखेगी।"
                    else "You answered $answered of $total questions. Submit now to see your score and explanations?"
                )
            },
            confirmButton = {
                Button(onClick = { confirmSubmit = false; onSubmit() }) {
                    Text(if (isHindi) "सबमिट करें" else "Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmSubmit = false }) {
                    Text(if (isHindi) "वापस जाएं" else "Review")
                }
            }
        )
    }

    val mins = session.remainingSeconds / 60
    val secs = session.remainingSeconds % 60
    val formattedTimer = "%02d:%02d".format(mins, secs)
    val qIndex = session.currentIndex.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0))
    val question = session.questions.getOrNull(qIndex) ?: return
    val pickedOption = session.selectedAnswers[qIndex]

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar with Timer
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AcademyBlue
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { confirmExit = true }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Exit", tint = Color.White)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Timer, contentDescription = null, tint = if (session.remainingSeconds < 60) Color(0xFFFCA5A5) else Color.White)
                        Text(
                            text = formattedTimer,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (session.remainingSeconds < 60) Color(0xFFFCA5A5) else Color.White
                        )
                    }
                    TextButton(onClick = { showHindiQuestion = !showHindiQuestion }) {
                        Text(if (showHindiQuestion) "EN" else "हिन्दी", color = Color.White)
                    }
                }
            }

            // Question Palette Strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(session.questions) { idx, _ ->
                    val isCurrent = idx == qIndex
                    val isAnswered = session.selectedAnswers.containsKey(idx)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> AcademyBlue
                                    isAnswered -> SuccessGreen
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                            .clickable { onGoToQuestion(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCurrent || isAnswered) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (qIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )

            // Question & Options Body
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                                text = "${if (isHindi) "प्रश्न" else "Question"} ${qIndex + 1}/${session.questions.size} • ${question.subject}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = question.displayQuestion(showHindiQuestion),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                itemsIndexed(question.options) { optIdx, optText ->
                    val selected = pickedOption == optIdx
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectAnswer(qIndex, optIdx) }
                            .testTag("option_${qIndex}_$optIdx"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) AcademyBlue else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ('A' + optIdx).toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                if (pickedOption != null) {
                    item {
                        TextButton(onClick = { onClearAnswer(qIndex) }) {
                            Text(if (isHindi) "चयन साफ़ करें" else "Clear Selection")
                        }
                    }
                }
            }

            // Bottom Navigation Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onGoToQuestion(qIndex - 1) },
                    enabled = qIndex > 0,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHindi) "पिछला" else "Prev")
                }
                if (qIndex < session.questions.lastIndex) {
                    Button(
                        onClick = { onGoToQuestion(qIndex + 1) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(if (isHindi) "अगला" else "Next")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = { confirmSubmit = true },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("submit_test_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    ) {
                        Text(if (isHindi) "सबमिट करें" else "Submit Test")
                    }
                }
            }
            if (qIndex < session.questions.lastIndex) {
                OutlinedButton(
                    onClick = { confirmSubmit = true },
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text(if (isHindi) "टेस्ट समाप्त व सबमिट करें" else "Finish & Submit Test")
                }
            }
        }
    }
}

@Composable
private fun TestResultAnalysisScreen(
    detail: TestResultDetail,
    isHindi: Boolean,
    onDone: () -> Unit,
) {
    BackHandler(onBack = onDone)
    val a = detail.attempt
    val mins = a.timeTakenSeconds / 60
    val secs = a.timeTakenSeconds % 60

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AcademyBlue
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isHindi) "टेस्ट परिणाम एवं विश्लेषण" else "Result & Performance Analysis",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "${a.score} / ${a.totalMarks}",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Text(
                            text = "${detail.test.title}  •  ${"%02d:%02d".format(mins, secs)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(if (isHindi) "सही" else "Correct", "${a.correctCount}", Icons.Outlined.CheckCircle, SuccessGreen, Modifier.weight(1f))
                    StatTile(if (isHindi) "गलत" else "Wrong", "${a.incorrectCount}", Icons.Outlined.Cancel, ErrorRed, Modifier.weight(1f))
                    StatTile(if (isHindi) "सटीकता" else "Accuracy", "${a.accuracyPercent}%", Icons.Outlined.TrendingUp, AcademyBlue, Modifier.weight(1f))
                }
            }

            item {
                Text(
                    text = if (isHindi) "प्रत्येक प्रश्न का समाधान" else "Question-wise Answer Review",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            itemsIndexed(detail.questions) { idx, q ->
                val picked = detail.selectedAnswers[idx]
                val correctIdx = q.correctOptionIndex.toInt()
                val isCorrect = picked == correctIdx
                val wasSkipped = picked == null

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        when {
                            wasSkipped -> MaterialTheme.colorScheme.outlineVariant
                            isCorrect -> SuccessGreen.copy(alpha = 0.5f)
                            else -> ErrorRed.copy(alpha = 0.5f)
                        }
                    )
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
                            Text(
                                text = "Q${idx + 1} • ${q.subject}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatusBadge(
                                text = when {
                                    wasSkipped -> if (isHindi) "छोड़ा गया" else "SKIPPED"
                                    isCorrect -> if (isHindi) "सही" else "CORRECT"
                                    else -> if (isHindi) "गलत" else "INCORRECT"
                                },
                                containerColor = when {
                                    wasSkipped -> MaterialTheme.colorScheme.surfaceVariant
                                    isCorrect -> SuccessGreenContainer
                                    else -> ErrorRedContainer
                                },
                                contentColor = when {
                                    wasSkipped -> MaterialTheme.colorScheme.onSurfaceVariant
                                    isCorrect -> SuccessGreen
                                    else -> ErrorRed
                                }
                            )
                        }
                        Text(
                            text = q.displayQuestion(isHindi),
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (picked != null && picked in q.options.indices && !isCorrect) {
                            Text(
                                text = "${if (isHindi) "आपका उत्तर:" else "Your Answer:"} ${q.options[picked]}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed
                            )
                        }
                        if (correctIdx in q.options.indices) {
                            Text(
                                text = "${if (isHindi) "सही उत्तर:" else "Correct Answer:"} ${q.options[correctIdx]}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SuccessGreen
                            )
                        }
                        if (q.explanation.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = "${if (isHindi) "व्याख्या: " else "Explanation: "}${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isHindi) "टेस्ट सीरीज पर वापस जाएं" else "Back to Test Series")
                }
            }
        }
    }
}
