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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.firebase.BhajanTrack
import com.example.data.firebase.PathshalaLesson
import com.example.data.firebase.QuizQuestion
import com.example.data.firebase.SpiritualReel
import com.example.data.firebase.SuvicharItem
import com.example.data.firebase.TambolaTerm
import com.example.ui.components.SaffronGradientBrush
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.InauspiciousRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.WarmBorder

private enum class AdminSection(val label: String) {
    SUVICHAR("Suvichar"),
    PATHSHALA("Pathshala"),
    BHAKTI("Bhakti"),
    REELS("Reels"),
    QUIZ("Quiz"),
    TAMBOLA("Tambola")
}

@Composable
fun AdminDashboardScreen(
    suvicharList: List<SuvicharItem>,
    lessonsList: List<PathshalaLesson>,
    bhajansList: List<BhajanTrack>,
    reelsList: List<SpiritualReel>,
    quizList: List<QuizQuestion>,
    tambolaList: List<TambolaTerm>,
    onBack: () -> Unit,
    onSeedCloud: () -> Unit,
    onSaveSuvichar: (SuvicharItem) -> Unit,
    onDeleteSuvichar: (SuvicharItem) -> Unit,
    onSaveLesson: (PathshalaLesson) -> Unit,
    onDeleteLesson: (PathshalaLesson) -> Unit,
    onSaveBhajan: (BhajanTrack) -> Unit,
    onDeleteBhajan: (BhajanTrack) -> Unit,
    onSaveReel: (SpiritualReel) -> Unit,
    onDeleteReel: (SpiritualReel) -> Unit,
    onSaveQuiz: (QuizQuestion) -> Unit,
    onDeleteQuiz: (QuizQuestion) -> Unit,
    onSaveTambola: (TambolaTerm) -> Unit,
    onDeleteTambola: (TambolaTerm) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var activeSection by remember { mutableStateOf(AdminSection.SUVICHAR) }

    var editingSuvichar by remember { mutableStateOf<SuvicharItem?>(null) }
    var showSuvicharDialog by remember { mutableStateOf(false) }

    var editingLesson by remember { mutableStateOf<PathshalaLesson?>(null) }
    var showLessonDialog by remember { mutableStateOf(false) }

    var editingBhajan by remember { mutableStateOf<BhajanTrack?>(null) }
    var showBhajanDialog by remember { mutableStateOf(false) }

    var editingReel by remember { mutableStateOf<SpiritualReel?>(null) }
    var showReelDialog by remember { mutableStateOf(false) }

    var editingQuiz by remember { mutableStateOf<QuizQuestion?>(null) }
    var showQuizDialog by remember { mutableStateOf(false) }

    var editingTambola by remember { mutableStateOf<TambolaTerm?>(null) }
    var showTambolaDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                    }
                }
                Text(
                    text = "Admin Dashboard",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 25.sp,
                    color = InkPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder)
                ) {
                    IconButton(
                        onClick = onSeedCloud,
                        modifier = Modifier.testTag("admin_seed_cloud_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudUpload,
                            contentDescription = "Sync default seed data to Cloud Firestore",
                            tint = SaffronPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SaffronGradientBrush)
                        .clickable {
                            when (activeSection) {
                                AdminSection.SUVICHAR -> { editingSuvichar = null; showSuvicharDialog = true }
                                AdminSection.PATHSHALA -> { editingLesson = null; showLessonDialog = true }
                                AdminSection.BHAKTI -> { editingBhajan = null; showBhajanDialog = true }
                                AdminSection.REELS -> { editingReel = null; showReelDialog = true }
                                AdminSection.QUIZ -> { editingQuiz = null; showQuizDialog = true }
                                AdminSection.TAMBOLA -> { editingTambola = null; showTambolaDialog = true }
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                        .testTag("admin_add_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("Add New", fontFamily = NunitoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    }
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdminSection.entries) { sec ->
                val selected = sec == activeSection
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) SaffronPrimary else CardWhite,
                    border = BorderStroke(1.dp, if (selected) SaffronPrimary else WarmBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { activeSection = sec }
                        .testTag("admin_tab_${sec.name}")
                ) {
                    Text(
                        text = sec.label,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (selected) Color.White else InkSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (activeSection) {
                AdminSection.SUVICHAR -> items(suvicharList, key = { it.id }) { item ->
                    AdminItemRow(
                        title = item.englishText.ifBlank { item.hindiText },
                        subtitle = "${item.hindiText} · ${item.author}",
                        onEdit = { editingSuvichar = item; showSuvicharDialog = true },
                        onDelete = { onDeleteSuvichar(item) }
                    )
                }

                AdminSection.PATHSHALA -> items(lessonsList, key = { it.id }) { item ->
                    AdminItemRow(
                        title = item.titleEn,
                        subtitle = "${item.category} · ${item.titleHi}",
                        onEdit = { editingLesson = item; showLessonDialog = true },
                        onDelete = { onDeleteLesson(item) }
                    )
                }

                AdminSection.BHAKTI -> items(bhajansList, key = { it.id }) { item ->
                    AdminItemRow(
                        title = item.title,
                        subtitle = "${item.artist}${if (item.audioUri.isNotBlank()) " · Audio attached" else ""}",
                        onEdit = { editingBhajan = item; showBhajanDialog = true },
                        onDelete = { onDeleteBhajan(item) }
                    )
                }

                AdminSection.REELS -> items(reelsList, key = { it.id }) { item ->
                    AdminItemRow(
                        title = item.title,
                        subtitle = "${item.likesCount} likes${if (item.videoUri.isNotBlank()) " · Video attached" else ""}",
                        onEdit = { editingReel = item; showReelDialog = true },
                        onDelete = { onDeleteReel(item) }
                    )
                }

                AdminSection.QUIZ -> items(quizList, key = { it.id }) { item ->
                    AdminItemRow(
                        title = item.questionEn,
                        subtitle = "Correct: ${listOf(item.optionA, item.optionB, item.optionC, item.optionD).getOrElse(item.correctIndex.toInt()) { "" }}",
                        onEdit = { editingQuiz = item; showQuizDialog = true },
                        onDelete = { onDeleteQuiz(item) }
                    )
                }

                AdminSection.TAMBOLA -> items(tambolaList, key = { it.id }) { item ->
                    AdminItemRow(
                        title = "${item.term} (${item.termHi})",
                        subtitle = item.meaning,
                        onEdit = { editingTambola = item; showTambolaDialog = true },
                        onDelete = { onDeleteTambola(item) }
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    if (showSuvicharDialog) {
        SuvicharEditDialog(
            initial = editingSuvichar,
            onDismiss = { showSuvicharDialog = false },
            onSave = { onSaveSuvichar(it); showSuvicharDialog = false }
        )
    }
    if (showLessonDialog) {
        LessonEditDialog(
            initial = editingLesson,
            onDismiss = { showLessonDialog = false },
            onSave = { onSaveLesson(it); showLessonDialog = false }
        )
    }
    if (showBhajanDialog) {
        BhajanEditDialog(
            initial = editingBhajan,
            onDismiss = { showBhajanDialog = false },
            onSave = { onSaveBhajan(it); showBhajanDialog = false }
        )
    }
    if (showReelDialog) {
        ReelEditDialog(
            initial = editingReel,
            onDismiss = { showReelDialog = false },
            onSave = { onSaveReel(it); showReelDialog = false }
        )
    }
    if (showQuizDialog) {
        QuizEditDialog(
            initial = editingQuiz,
            onDismiss = { showQuizDialog = false },
            onSave = { onSaveQuiz(it); showQuizDialog = false }
        )
    }
    if (showTambolaDialog) {
        TambolaTermEditDialog(
            initial = editingTambola,
            onDismiss = { showTambolaDialog = false },
            onSave = { onSaveTambola(it); showTambolaDialog = false }
        )
    }
}

@Composable
private fun AdminItemRow(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, WarmBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = NunitoFamily,
                    fontSize = 12.sp,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = SaffronPrimary, modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = InauspiciousRed, modifier = Modifier.size(19.dp))
            }
        }
    }
}
