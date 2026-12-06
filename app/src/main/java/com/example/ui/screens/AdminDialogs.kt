package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BhajanEntity
import com.example.data.local.PathshalaLessonEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.ReelEntity
import com.example.data.local.SuvicharEntity
import com.example.data.local.TambolaTermEntity
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronPrimary

@Composable
fun SuvicharEditDialog(
    initial: SuvicharEntity?,
    onDismiss: () -> Unit,
    onSave: (SuvicharEntity) -> Unit
) {
    var hindi by remember { mutableStateOf(initial?.hindiText.orEmpty()) }
    var english by remember { mutableStateOf(initial?.englishText.orEmpty()) }
    var author by remember { mutableStateOf(initial?.author.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initial == null) "Add Daily Suvichar" else "Edit Suvichar",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = hindi, onValueChange = { hindi = it }, label = { Text("Hindi Quote") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = english, onValueChange = { english = it }, label = { Text("English Translation") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (english.isNotBlank() || hindi.isNotBlank()) {
                        onSave(
                            (initial ?: SuvicharEntity(hindiText = "", englishText = "", author = "")).copy(
                                hindiText = hindi.trim(),
                                englishText = english.trim(),
                                author = author.trim().ifBlank { "Jain Wisdom" }
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(50)
            ) {
                Text("Save", fontFamily = NunitoFamily, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = InkMuted) }
        }
    )
}

@Composable
fun LessonEditDialog(
    initial: PathshalaLessonEntity?,
    onDismiss: () -> Unit,
    onSave: (PathshalaLessonEntity) -> Unit
) {
    var category by remember { mutableStateOf(initial?.category ?: "Tattva") }
    var titleEn by remember { mutableStateOf(initial?.titleEn.orEmpty()) }
    var titleHi by remember { mutableStateOf(initial?.titleHi.orEmpty()) }
    var shloka by remember { mutableStateOf(initial?.shloka.orEmpty()) }
    var summary by remember { mutableStateOf(initial?.summary.orEmpty()) }
    var content by remember { mutableStateOf(initial?.content.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initial == null) "Add Pathshala Lesson" else "Edit Lesson",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (Tattva, Tirthankaras, Vrat, Granth, Stories, Glossary)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Title (Hindi)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shloka, onValueChange = { shloka = it }, label = { Text("Sacred Shloka (optional)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Short Summary") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Full Lesson Text") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleEn.isNotBlank() && content.isNotBlank()) {
                        onSave(
                            (initial ?: PathshalaLessonEntity(
                                category = "Tattva", titleEn = "", titleHi = "", shloka = "", summary = "", content = ""
                            )).copy(
                                category = category.trim().ifBlank { "Tattva" },
                                titleEn = titleEn.trim(),
                                titleHi = titleHi.trim(),
                                shloka = shloka.trim(),
                                summary = summary.trim().ifBlank { content.take(90) },
                                content = content.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(50)
            ) { Text("Save", fontFamily = NunitoFamily, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = InkMuted) } }
    )
}

@Composable
fun BhajanEditDialog(
    initial: BhajanEntity?,
    onDismiss: () -> Unit,
    onSave: (BhajanEntity) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var titleHi by remember { mutableStateOf(initial?.titleHi.orEmpty()) }
    var artist by remember { mutableStateOf(initial?.artist.orEmpty()) }
    var audioUri by remember { mutableStateOf(initial?.audioUri.orEmpty()) }
    var lyricsHi by remember { mutableStateOf(initial?.lyricsHi.orEmpty()) }
    var lyricsEn by remember { mutableStateOf(initial?.lyricsEn.orEmpty()) }

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            audioUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initial == null) "Add Bhajan Track" else "Edit Bhajan",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Track Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Hindi Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Artist / Composer") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (audioUri.isBlank()) "Pick Audio File (optional)" else "Audio Attached ✓",
                        color = SaffronPrimary,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedTextField(value = lyricsHi, onValueChange = { lyricsHi = it }, label = { Text("Hindi Lyrics") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = lyricsEn, onValueChange = { lyricsEn = it }, label = { Text("English Meaning / Lyrics") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            (initial ?: BhajanEntity(
                                title = "", titleHi = "", artist = "", durationSeconds = 90, lyricsHi = "", lyricsEn = ""
                            )).copy(
                                title = title.trim(),
                                titleHi = titleHi.trim(),
                                artist = artist.trim().ifBlank { "Sacred Jin Vani" },
                                audioUri = audioUri,
                                lyricsHi = lyricsHi.trim(),
                                lyricsEn = lyricsEn.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(50)
            ) { Text("Save", fontFamily = NunitoFamily, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = InkMuted) } }
    )
}

@Composable
fun ReelEditDialog(
    initial: ReelEntity?,
    onDismiss: () -> Unit,
    onSave: (ReelEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var titleHi by remember { mutableStateOf(initial?.titleHi.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var caption by remember { mutableStateOf(initial?.caption.orEmpty()) }
    var videoUri by remember { mutableStateOf(initial?.videoUri.orEmpty()) }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            videoUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initial == null) "Add Spiritual Reel" else "Edit Reel",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Reel Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Hindi Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Spiritual Message / Caption") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (videoUri.isBlank()) "Select Video from Gallery (optional)" else "Video Selected ✓",
                        color = SaffronPrimary,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            (initial ?: ReelEntity(
                                title = "", titleHi = "", subtitle = "", caption = ""
                            )).copy(
                                title = title.trim(),
                                titleHi = titleHi.trim(),
                                subtitle = subtitle.trim().ifBlank { "Jain Reflection" },
                                caption = caption.trim(),
                                videoUri = videoUri
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(50)
            ) { Text("Save", fontFamily = NunitoFamily, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = InkMuted) } }
    )
}

@Composable
fun QuizEditDialog(
    initial: QuizQuestionEntity?,
    onDismiss: () -> Unit,
    onSave: (QuizQuestionEntity) -> Unit
) {
    var qEn by remember { mutableStateOf(initial?.questionEn.orEmpty()) }
    var qHi by remember { mutableStateOf(initial?.questionHi.orEmpty()) }
    var a by remember { mutableStateOf(initial?.optionA.orEmpty()) }
    var b by remember { mutableStateOf(initial?.optionB.orEmpty()) }
    var c by remember { mutableStateOf(initial?.optionC.orEmpty()) }
    var d by remember { mutableStateOf(initial?.optionD.orEmpty()) }
    var correctIdx by remember { mutableIntStateOf(initial?.correctIndex ?: 0) }
    var explanation by remember { mutableStateOf(initial?.explanation.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initial == null) "Add Quiz Question" else "Edit Question",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = qEn, onValueChange = { qEn = it }, label = { Text("Question (English)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = qHi, onValueChange = { qHi = it }, label = { Text("Question (Hindi)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = b, onValueChange = { b = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = c, onValueChange = { c = it }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = d, onValueChange = { d = it }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Correct Answer:", fontFamily = NunitoFamily, fontWeight = FontWeight.Bold, color = InkPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { idx, letter ->
                        Button(
                            onClick = { correctIdx = idx },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (correctIdx == idx) SaffronPrimary else Color(0xFFF3EAE0),
                                contentColor = if (correctIdx == idx) Color.White else InkPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text(letter) }
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (qEn.isNotBlank() && a.isNotBlank() && b.isNotBlank()) {
                        onSave(
                            (initial ?: QuizQuestionEntity(
                                questionEn = "", questionHi = "", optionA = "", optionB = "", optionC = "", optionD = "", correctIndex = 0, explanation = ""
                            )).copy(
                                questionEn = qEn.trim(),
                                questionHi = qHi.trim(),
                                optionA = a.trim(),
                                optionB = b.trim(),
                                optionC = c.trim(),
                                optionD = d.trim(),
                                correctIndex = correctIdx,
                                explanation = explanation.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(50)
            ) { Text("Save", fontFamily = NunitoFamily, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = InkMuted) } }
    )
}

@Composable
fun TambolaTermEditDialog(
    initial: TambolaTermEntity?,
    onDismiss: () -> Unit,
    onSave: (TambolaTermEntity) -> Unit
) {
    var term by remember { mutableStateOf(initial?.term.orEmpty()) }
    var termHi by remember { mutableStateOf(initial?.termHi.orEmpty()) }
    var meaning by remember { mutableStateOf(initial?.meaning.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initial == null) "Add Tambola Term" else "Edit Tambola Term",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("Jain Concept Term") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = termHi, onValueChange = { termHi = it }, label = { Text("Hindi Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = meaning, onValueChange = { meaning = it }, label = { Text("Short Meaning") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (term.isNotBlank()) {
                        onSave(
                            (initial ?: TambolaTermEntity(term = "", termHi = "", meaning = "")).copy(
                                term = term.trim(),
                                termHi = termHi.trim(),
                                meaning = meaning.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                shape = RoundedCornerShape(50)
            ) { Text("Save", fontFamily = NunitoFamily, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = InkMuted) } }
    )
}
