package com.example.ui.screens

import android.media.MediaPlayer
import android.net.Uri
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.firebase.BhajanTrack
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
import com.example.ui.theme.SoftCreamTile
import com.example.ui.theme.SoftSaffronTile
import com.example.ui.theme.WarmBorder
import com.example.util.DevotionalFeedback
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun BhaktiScreen(
    bhajans: List<BhajanTrack>,
    showHindi: Boolean,
    feedback: DevotionalFeedback,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var progressFraction by remember { mutableFloatStateOf(0f) }
    var durationSec by remember { mutableIntStateOf(90) }
    var showLyrics by remember { mutableStateOf(true) }

    val mediaPlayerRef = remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopAllPlayback() {
        mediaPlayerRef.value?.let {
            try {
                if (it.isPlaying) it.stop()
                it.release()
            } catch (_: Exception) {}
        }
        mediaPlayerRef.value = null
        feedback.stopSpeaking()
        isPlaying = false
    }

    DisposableEffect(Unit) {
        onDispose {
            stopAllPlayback()
        }
    }

    val safeIndex = if (bhajans.isEmpty()) 0 else currentIndex.coerceIn(0, bhajans.lastIndex)
    val currentTrack = bhajans.getOrNull(safeIndex)

    fun startTrack(track: BhajanTrack) {
        stopAllPlayback()
        progressFraction = 0f
        durationSec = track.durationSeconds.toInt().coerceAtLeast(10)
        if (track.audioUri.isNotBlank()) {
            try {
                val mp = MediaPlayer().apply {
                    setDataSource(context, Uri.parse(track.audioUri))
                    prepare()
                    durationSec = (duration / 1000).coerceAtLeast(1)
                    setOnCompletionListener {
                        isPlaying = false
                        progressFraction = 1f
                    }
                    start()
                }
                mediaPlayerRef.value = mp
                isPlaying = true
                return
            } catch (_: Exception) {
                // Fall back to devotional recitation if URI permission expired
            }
        }
        val speechText = if (track.lyricsHi.isNotBlank()) track.lyricsHi else track.lyricsEn
        feedback.speak(speechText, tag = "bhajan_${track.id}", preferHindi = track.lyricsHi.isNotBlank())
        isPlaying = true
    }

    fun togglePlayPause() {
        val track = currentTrack ?: return
        val mp = mediaPlayerRef.value
        if (mp != null) {
            if (isPlaying) {
                mp.pause()
                isPlaying = false
            } else {
                mp.start()
                isPlaying = true
            }
        } else {
            if (isPlaying) {
                feedback.stopSpeaking()
                isPlaying = false
            } else {
                startTrack(track)
            }
        }
    }

    LaunchedEffect(isPlaying, safeIndex) {
        while (isPlaying) {
            val mp = mediaPlayerRef.value
            if (mp != null) {
                val dur = mp.duration.coerceAtLeast(1)
                progressFraction = (mp.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            } else {
                val step = 0.5f / durationSec.coerceAtLeast(1)
                val next = progressFraction + step
                if (next >= 1f) {
                    progressFraction = 0f
                    isPlaying = false
                } else {
                    progressFraction = next
                }
            }
            delay(500L)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SacredTitlePill(
                    text = stringResource(R.string.bhakti_title),
                    icon = Icons.Rounded.MusicNote
                )
                Text(
                    text = stringResource(R.string.bhakti_subtitle),
                    fontFamily = NunitoFamily,
                    fontSize = 14.sp,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (bhajans.isEmpty()) {
            item {
                BhaktiEmptyStateCard()
            }
        } else {
            currentTrack?.let { track ->
                item {
                    BhaktiPlayerCard(
                        track = track,
                        showHindi = showHindi,
                        isPlaying = isPlaying,
                        progressFraction = progressFraction,
                        durationSec = durationSec,
                        onSeek = { frac ->
                            progressFraction = frac
                            mediaPlayerRef.value?.let { mp ->
                                mp.seekTo((frac * mp.duration).toInt())
                            }
                        },
                        onPlayPause = { togglePlayPause() },
                        onPrevious = {
                            if (bhajans.isNotEmpty()) {
                                currentIndex = if (safeIndex == 0) bhajans.lastIndex else safeIndex - 1
                                startTrack(bhajans[currentIndex])
                            }
                        },
                        onNext = {
                            if (bhajans.isNotEmpty()) {
                                currentIndex = (safeIndex + 1) % bhajans.size
                                startTrack(bhajans[currentIndex])
                            }
                        }
                    )
                }

                if (track.lyricsHi.isNotBlank() || track.lyricsEn.isNotBlank()) {
                    item {
                        SacredCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Sacred Lyrics & Meaning",
                                        fontFamily = CormorantGaramondFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = if (showLyrics) "Hide" else "Show",
                                        fontFamily = NunitoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = SaffronPrimary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { showLyrics = !showLyrics }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (showLyrics) {
                                    if (showHindi && track.lyricsHi.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = SoftCreamTile,
                                            border = BorderStroke(1.dp, WarmBorder)
                                        ) {
                                            Text(
                                                text = track.lyricsHi,
                                                fontFamily = NotoDevanagariFamily,
                                                fontSize = 14.5.sp,
                                                lineHeight = 24.sp,
                                                color = InkPrimary,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp)
                                            )
                                        }
                                    }
                                    if (track.lyricsEn.isNotBlank()) {
                                        Text(
                                            text = track.lyricsEn,
                                            fontFamily = NunitoFamily,
                                            fontSize = 13.5.sp,
                                            lineHeight = 20.sp,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Devotional Tracks (${bhajans.size})",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = InkPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            itemsIndexed(bhajans, key = { _, b -> b.id }) { idx, track ->
                val isCurrent = idx == safeIndex
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isCurrent) SoftSaffronTile else CardWhite,
                    border = BorderStroke(1.dp, if (isCurrent) SaffronPrimary else WarmBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            currentIndex = idx
                            startTrack(track)
                        }
                        .testTag("bhajan_track_${track.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isCurrent) SaffronPrimary else SoftCreamTile),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCurrent && isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = if (isCurrent) Color.White else SaffronPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                fontFamily = CormorantGaramondFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = InkPrimary
                            )
                            Text(
                                text = if (showHindi && track.titleHi.isNotBlank()) "${track.titleHi} · ${track.artist}" else track.artist,
                                fontFamily = NotoDevanagariFamily,
                                fontSize = 12.sp,
                                color = InkSecondary
                            )
                        }
                        Text(
                            text = formatDuration(track.durationSeconds.toInt()),
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun BhaktiEmptyStateCard() {
    SacredCard(
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 48.dp),
        modifier = Modifier.testTag("bhakti_empty_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(SoftSaffronTile),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = SaffronPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.no_bhajans_title),
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InkPrimary
            )
            Text(
                text = stringResource(R.string.no_bhajans_subtitle),
                fontFamily = NunitoFamily,
                fontSize = 14.sp,
                color = InkMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BhaktiPlayerCard(
    track: BhajanTrack,
    showHindi: Boolean,
    isPlaying: Boolean,
    progressFraction: Float,
    durationSec: Int,
    onSeek: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    SacredCard(modifier = Modifier.testTag("bhakti_player_card")) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .shadow(8.dp, CircleShape, spotColor = SaffronPrimary.copy(alpha = 0.4f))
                    .clip(CircleShape)
                    .background(SaffronGradientBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = track.title,
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )

            if (showHindi && track.titleHi.isNotBlank()) {
                Text(
                    text = track.titleHi,
                    fontFamily = NotoDevanagariFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = GoldAccent
                )
            }

            Text(
                text = track.artist,
                fontFamily = NunitoFamily,
                fontSize = 13.sp,
                color = InkMuted
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = progressFraction,
                    onValueChange = onSeek,
                    colors = SliderDefaults.colors(
                        thumbColor = SaffronPrimary,
                        activeTrackColor = SaffronPrimary,
                        inactiveTrackColor = SoftSaffronTile
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDuration((progressFraction * durationSec).toInt()),
                        fontFamily = NunitoFamily,
                        fontSize = 11.5.sp,
                        color = InkMuted
                    )
                    Text(
                        text = formatDuration(durationSec),
                        fontFamily = NunitoFamily,
                        fontSize = 11.5.sp,
                        color = InkMuted
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("bhakti_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = InkPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .shadow(10.dp, CircleShape, spotColor = SaffronPrimary.copy(alpha = 0.45f))
                        .clip(CircleShape)
                        .background(SaffronGradientBrush)
                        .clickable(onClick = onPlayPause)
                        .testTag("bhakti_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("bhakti_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = InkPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

private fun formatDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return String.format(Locale.ENGLISH, "%d:%02d", safe / 60, safe % 60)
}
