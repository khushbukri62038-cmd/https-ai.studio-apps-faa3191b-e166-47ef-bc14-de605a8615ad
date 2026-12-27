package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ExamCategory
import com.example.data.MaterialType
import com.example.data.SavedNote
import com.example.data.StudyMaterial
import com.example.data.SubjectArea
import com.example.data.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.LoadingStatePanel
import com.example.ui.components.StatusBadge
import com.example.ui.components.TagPill
import com.example.ui.theme.AcademicGoldContainer
import com.example.ui.theme.AcademicGoldOnContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@Composable
fun MaterialsScreen(
    isHindi: Boolean,
    materialsState: UiState<List<StudyMaterial>>,
    savedNotesState: UiState<List<SavedNote>>,
    onToggleSave: (StudyMaterial, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf<MaterialType?>(null) }
    var selectedSubject by remember { mutableStateOf<SubjectArea?>(null) }
    val savedIds = (savedNotesState as? UiState.Success)?.data
        ?.map { it.materialId }?.toSet() ?: emptySet()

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
                        text = if (isHindi) "अध्ययन सामग्री व नोट्स" else "Study Material & Notes",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isHindi) "अध्यायवार नोट्स, PDF, PYQs, प्रैक्टिस सेट और दैनिक करेंट अफेयर्स।"
                        else "Chapter-wise notes, PDFs, previous year questions, practice sets, and daily current affairs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedType == null,
                            onClick = { selectedType = null },
                            label = { Text(if (isHindi) "सभी प्रकार" else "All Types") }
                        )
                    }
                    items(MaterialType.entries) { mt ->
                        FilterChip(
                            selected = selectedType == mt,
                            onClick = { selectedType = if (selectedType == mt) null else mt },
                            label = { Text(mt.label(isHindi)) }
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSubject == null,
                            onClick = { selectedSubject = null },
                            label = { Text(if (isHindi) "सभी विषय" else "All Subjects") }
                        )
                    }
                    items(SubjectArea.entries.filter { it != SubjectArea.ALL_SUBJECTS }) { sub ->
                        FilterChip(
                            selected = selectedSubject == sub,
                            onClick = { selectedSubject = if (selectedSubject == sub) null else sub },
                            label = { Text(sub.label(isHindi)) }
                        )
                    }
                }
            }

            when (materialsState) {
                UiState.Loading -> item { LoadingStatePanel(if (isHindi) "नोट्स लोड हो रहे हैं..." else "Loading study materials...") }
                is UiState.Error -> item { ErrorStatePanel(materialsState.message) }
                is UiState.Success -> {
                    val filtered = materialsState.data.filter { m ->
                        m.published &&
                            (selectedType == null || m.materialType == selectedType?.name) &&
                            (selectedSubject == null || m.subject == selectedSubject?.name)
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                title = if (isHindi) "कोई अध्ययन सामग्री नहीं मिली" else "No study material found",
                                subtitle = if (isHindi) "अन्य श्रेणी या विषय चुनकर देखें।" else "Try selecting a different material type or subject."
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { mat ->
                            val saved = mat.id in savedIds
                            val hasUrl = mat.resourceUrl.startsWith("https://") || mat.resourceUrl.startsWith("http://")
                            MaterialCard(
                                material = mat,
                                isHindi = isHindi,
                                isSaved = saved,
                                hasUrl = hasUrl,
                                onToggleSave = { onToggleSave(mat, saved) },
                                onOpenUrl = {
                                    if (hasUrl) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mat.resourceUrl)))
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
private fun MaterialCard(
    material: StudyMaterial,
    isHindi: Boolean,
    isSaved: Boolean,
    hasUrl: Boolean,
    onToggleSave: () -> Unit,
    onOpenUrl: () -> Unit,
) {
    val type = MaterialType.fromRaw(material.materialType)
    val icon: ImageVector = when (type) {
        MaterialType.PDF -> Icons.Outlined.PictureAsPdf
        MaterialType.PYQ -> Icons.Outlined.HistoryEdu
        MaterialType.CURRENT_AFFAIRS -> Icons.Outlined.Newspaper
        MaterialType.PRACTICE_SET -> Icons.Outlined.Article
        MaterialType.NOTES -> Icons.Outlined.Description
    }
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
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TagPill(label = type.label(isHindi))
                        StatusBadge(
                            text = if (material.freeAccess) (if (isHindi) "निःशुल्क" else "FREE") else (if (isHindi) "बैच" else "PRO"),
                            containerColor = if (material.freeAccess) SuccessGreenContainer else AcademicGoldContainer,
                            contentColor = if (material.freeAccess) SuccessGreen else AcademicGoldOnContainer
                        )
                    }
                    Text(
                        text = material.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${ExamCategory.fromRaw(material.category).label(isHindi)} • ${SubjectArea.fromRaw(material.subject).label(isHindi)} • ${material.pages} ${if (isHindi) "पृष्ठ" else "pages"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("save_note_${material.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove bookmark" else "Save note",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = material.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (hasUrl) {
                OutlinedButton(
                    onClick = onOpenUrl,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isHindi) "PDF / लिंक खोलें" else "Open PDF / Link")
                }
            } else {
                Text(
                    text = if (isHindi) "डैशबोर्ड में सहेजें • PDF लिंक एडमिन द्वारा अपडेट किया जाएगा"
                    else "Bookmark to dashboard • External PDF link awaiting admin upload",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
