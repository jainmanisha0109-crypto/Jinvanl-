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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.firebase.PathshalaLesson
import com.example.data.local.SeedData
import com.example.ui.components.SacredCard
import com.example.ui.components.SacredTitlePill
import com.example.ui.components.SaffronGradientBrush
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoDevanagariFamily
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftBeigePill
import com.example.ui.theme.SoftCreamTile
import com.example.ui.theme.SoftSaffronTile
import com.example.ui.theme.WarmBorder

@Composable
fun PathshalaScreen(
    lessons: List<PathshalaLesson>,
    bookmarkedLessonIds: Set<String>,
    showHindi: Boolean,
    isSpeaking: Boolean,
    onToggleBookmark: (PathshalaLesson) -> Unit,
    onListenLesson: (PathshalaLesson) -> Unit,
    onShareLesson: (PathshalaLesson) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var openedLessonId by remember { mutableStateOf<String?>(null) }

    val openedLesson = lessons.firstOrNull { it.id == openedLessonId }

    if (openedLesson != null) {
        BackHandler { openedLessonId = null }
        LessonDetailView(
            lesson = openedLesson,
            isBookmarked = openedLesson.id in bookmarkedLessonIds,
            showHindi = showHindi,
            isSpeaking = isSpeaking,
            onBack = { openedLessonId = null },
            onToggleBookmark = { onToggleBookmark(openedLesson) },
            onListen = { onListenLesson(openedLesson) },
            onShare = { onShareLesson(openedLesson) },
            modifier = modifier
        )
        return
    }

    val filtered = remember(lessons, selectedCategory, searchQuery) {
        lessons.filter { lesson ->
            val catOk = selectedCategory == "All" || lesson.category.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim()
            val queryOk = q.isEmpty() ||
                lesson.titleEn.contains(q, ignoreCase = true) ||
                lesson.titleHi.contains(q, ignoreCase = true) ||
                lesson.summary.contains(q, ignoreCase = true) ||
                lesson.content.contains(q, ignoreCase = true)
            catOk && queryOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SacredTitlePill(
                    text = "Pathshala · ज्ञान भंडार",
                    icon = Icons.Rounded.MenuBook
                )
                Text(
                    text = "Explore Jain philosophy, Tirthankaras, vows & stories",
                    fontFamily = NunitoFamily,
                    fontSize = 13.sp,
                    color = InkSecondary
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        "Search lessons, Tattva, Tirthankaras...",
                        fontFamily = NunitoFamily,
                        fontSize = 14.sp,
                        color = InkMuted
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = SaffronPrimary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = InkMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardWhite,
                    unfocusedContainerColor = CardWhite,
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = WarmBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pathshala_search_input")
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SeedData.pathshalaCategories) { category ->
                    val active = category == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) SaffronPrimary else CardWhite,
                        border = BorderStroke(1.dp, if (active) SaffronPrimary else WarmBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedCategory = category }
                            .testTag("pathshala_cat_$category")
                    ) {
                        Text(
                            text = category,
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (active) Color.White else InkSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                SacredCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No matching lessons found",
                            fontFamily = CormorantGaramondFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = InkPrimary
                        )
                        Text(
                            text = "Try another category or add lessons in Admin Dashboard.",
                            fontFamily = NunitoFamily,
                            fontSize = 13.sp,
                            color = InkMuted
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { lesson ->
                LessonSummaryCard(
                    lesson = lesson,
                    isBookmarked = lesson.id in bookmarkedLessonIds,
                    showHindi = showHindi,
                    onClick = { openedLessonId = lesson.id },
                    onToggleBookmark = { onToggleBookmark(lesson) }
                )
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun LessonSummaryCard(
    lesson: PathshalaLesson,
    isBookmarked: Boolean,
    showHindi: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, WarmBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("pathshala_lesson_${lesson.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SoftSaffronTile
                ) {
                    Text(
                        text = lesson.category,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = SaffronPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${lesson.readMinutes} min",
                        fontFamily = NunitoFamily,
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) SaffronPrimary else InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = lesson.titleEn,
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 25.sp,
                color = InkPrimary
            )

            if (showHindi && lesson.titleHi.isNotBlank()) {
                Text(
                    text = lesson.titleHi,
                    fontFamily = NotoDevanagariFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp,
                    color = GoldAccent
                )
            }

            Text(
                text = lesson.summary,
                fontFamily = NunitoFamily,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = InkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: PathshalaLesson,
    isBookmarked: Boolean,
    showHindi: Boolean,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onListen: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = CardWhite,
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("lesson_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = InkPrimary
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSpeaking) SaffronPrimary else CardWhite,
                    border = BorderStroke(1.dp, if (isSpeaking) SaffronPrimary else WarmBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onListen)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Listen",
                            tint = if (isSpeaking) Color.White else SaffronPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isSpeaking) "Stop" else "Listen",
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (isSpeaking) Color.White else InkPrimary
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder)
                ) {
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share", tint = InkPrimary, modifier = Modifier.size(19.dp))
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder)
                ) {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) SaffronPrimary else InkPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        SacredCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SoftSaffronTile
                ) {
                    Text(
                        text = "${lesson.category} · ${lesson.readMinutes} min read",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = SaffronPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = lesson.titleEn,
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 27.sp,
                    lineHeight = 32.sp,
                    color = InkPrimary
                )

                if (showHindi && lesson.titleHi.isNotBlank()) {
                    Text(
                        text = lesson.titleHi,
                        fontFamily = NotoDevanagariFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = GoldAccent
                    )
                }

                if (lesson.shloka.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(SaffronGradientBrush)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = lesson.shloka,
                            fontFamily = NotoDevanagariFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = Color.White
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftCreamTile,
                    border = BorderStroke(1.dp, WarmBorder)
                ) {
                    Text(
                        text = lesson.summary,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = InkPrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Text(
                    text = lesson.content,
                    fontFamily = NunitoFamily,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = InkSecondary
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
