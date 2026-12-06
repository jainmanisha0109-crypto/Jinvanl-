package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.firebase.SpiritualReel
import com.example.ui.components.SacredCard
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.NotoDevanagariFamily
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftSaffronTile

private val reelPalettes = listOf(
    listOf(Color(0xFF9E3A08), Color(0xFFE06B12), Color(0xFF4A1B08)),
    listOf(Color(0xFF5C3A06), Color(0xFFB57C18), Color(0xFF2B1904)),
    listOf(Color(0xFF7D2E18), Color(0xFFD96510), Color(0xFF3A140B)),
    listOf(Color(0xFF4E2A1A), Color(0xFFA85517), Color(0xFF24110A)),
    listOf(Color(0xFF8C410C), Color(0xFFCC781D), Color(0xFF381A06))
)

@Composable
fun ReelsScreen(
    reels: List<SpiritualReel>,
    likedReelIds: Set<String>,
    showHindi: Boolean,
    activeSpeechTag: String?,
    onToggleLike: (SpiritualReel) -> Unit,
    onListenReel: (SpiritualReel) -> Unit,
    onShareReel: (SpiritualReel) -> Unit,
    modifier: Modifier = Modifier
) {
    if (reels.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            SacredCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(SoftSaffronTile),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = "No spiritual reels yet",
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "Admin can upload spiritual videos from the Admin Dashboard.",
                        fontFamily = NunitoFamily,
                        fontSize = 13.5.sp,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { reels.size })

    VerticalPager(
        state = pagerState,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("reels_vertical_pager")
    ) { page ->
        val reel = reels[page]
        val palette = reelPalettes[reel.themeIndex.toInt().mod(reelPalettes.size)]
        val isSpeakingThis = activeSpeechTag == "reel_${reel.id}"
        val isLiked = reel.id in likedReelIds

        ReelPageCard(
            reel = reel,
            isLiked = isLiked,
            pageIndex = page,
            totalPages = reels.size,
            palette = palette,
            showHindi = showHindi,
            isSpeaking = isSpeakingThis,
            onToggleLike = { onToggleLike(reel) },
            onListen = { onListenReel(reel) },
            onShare = { onShareReel(reel) }
        )
    }
}

@Composable
private fun ReelPageCard(
    reel: SpiritualReel,
    isLiked: Boolean,
    pageIndex: Int,
    totalPages: Int,
    palette: List<Color>,
    showHindi: Boolean,
    isSpeaking: Boolean,
    onToggleLike: () -> Unit,
    onListen: () -> Unit,
    onShare: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "reel_glow")
    val ringScale by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.verticalGradient(palette))
            .testTag("reel_card_${reel.id}")
    ) {
        if (reel.videoUri.isNotBlank()) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.parse(reel.videoUri))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            start()
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.36f)
                val baseR = size.minDimension * 0.34f * ringScale
                drawCircle(
                    color = Color(0xFFFFE7B8).copy(alpha = 0.14f),
                    radius = baseR * 1.25f,
                    center = center
                )
                drawCircle(
                    color = Color(0xFFFFE7B8).copy(alpha = 0.24f),
                    radius = baseR,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = baseR * 0.68f,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        // Top row badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.28f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFFE6A7),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Jin Vani Reel",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.28f)
            ) {
                Text(
                    text = "${pageIndex + 1} / $totalPages",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Center sacred reflection when no custom video
        if (reel.videoUri.isBlank()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(start = 24.dp, end = 78.dp, bottom = 52.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showHindi && reel.titleHi.isNotBlank()) {
                    Text(
                        text = reel.titleHi,
                        fontFamily = NotoDevanagariFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 35.sp,
                        color = Color(0xFFFFF3D1)
                    )
                }
                Text(
                    text = reel.title,
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    lineHeight = 38.sp,
                    color = Color.White
                )
                Text(
                    text = reel.subtitle,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // Right floating action rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            ReelActionCircle(
                icon = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                label = reel.likesCount.toString(),
                tint = if (isLiked) Color(0xFFFF6B6B) else Color.White,
                onClick = onToggleLike,
                testTag = "reel_like_${reel.id}"
            )
            ReelActionCircle(
                icon = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                label = if (isSpeaking) "Stop" else "Listen",
                tint = if (isSpeaking) Color(0xFFFFE6A7) else Color.White,
                onClick = onListen,
                testTag = "reel_listen_${reel.id}"
            )
            ReelActionCircle(
                icon = Icons.Rounded.Share,
                label = "Share",
                tint = Color.White,
                onClick = onShare,
                testTag = "reel_share_${reel.id}"
            )
        }

        // Bottom caption overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 82.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = reel.caption,
                fontFamily = NunitoFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color.White.copy(alpha = 0.94f)
            )
            if (pageIndex < totalPages - 1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Swipe up for next reel",
                        fontFamily = NunitoFamily,
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReelActionCircle(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.32f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .testTag(testTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Text(
            text = label,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = Color.White
        )
    }
}
