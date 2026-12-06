package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SuvicharEntity
import com.example.ui.components.MainTab
import com.example.ui.components.SacredCard
import com.example.ui.components.SaffronGradientBrush
import com.example.ui.theme.AuspiciousGreen
import com.example.ui.theme.AuspiciousGreenBg
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.IconBgGold
import com.example.ui.theme.IconBgRose
import com.example.ui.theme.IconBgSaffron
import com.example.ui.theme.InauspiciousRed
import com.example.ui.theme.InauspiciousRedBg
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoDevanagariFamily
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftCreamTile
import com.example.ui.theme.SoftNeutralTile
import com.example.ui.theme.SoftSaffronTile
import com.example.ui.theme.WarmBorder
import com.example.util.PanchangCalculator
import com.example.util.PanchangInfo
import kotlinx.coroutines.delay

private data class QuickAccessItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val tab: MainTab
)

@Composable
fun HomeScreen(
    dailySuvichar: SuvicharEntity?,
    showHindi: Boolean,
    isSpeakingSuvichar: Boolean,
    onShareSuvichar: (SuvicharEntity) -> Unit,
    onListenSuvichar: (SuvicharEntity) -> Unit,
    onNavigateTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    var panchang by remember { mutableStateOf(PanchangCalculator.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            panchang = PanchangCalculator.now()
            delay(1000L)
        }
    }

    val quickItems = remember {
        listOf(
            QuickAccessItem("Jap Mala", "Count your mantras", Icons.Rounded.Loop, SaffronPrimary, IconBgSaffron, MainTab.JAP_MALA),
            QuickAccessItem("Pathshala", "Explore Jain gyan", Icons.Rounded.MenuBook, GoldAccent, IconBgGold, MainTab.PATHSHALA),
            QuickAccessItem("Bhakti", "Listen with devotion", Icons.Rounded.MusicNote, SaffronPrimary, IconBgRose, MainTab.BHAKTI),
            QuickAccessItem("Reels", "Watch spiritual reels", Icons.Rounded.Videocam, SaffronPrimary, IconBgSaffron, MainTab.REELS),
            QuickAccessItem("Daily Quiz", "5 fresh questions every day", Icons.Rounded.HelpOutline, GoldAccent, IconBgGold, MainTab.QUIZ),
            QuickAccessItem("Jain Tambola", "Play daily Jain housie", Icons.Rounded.ConfirmationNumber, SaffronPrimary, IconBgRose, MainTab.TAMBOLA)
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            DailySuvicharHeroCard(
                suvichar = dailySuvichar ?: SuvicharEntity(
                    hindiText = "अहिंसा सबसे बड़ा धर्म है",
                    englishText = "Non-violence is the highest religion.",
                    author = "Bhagwan Mahavira"
                ),
                showHindi = showHindi,
                isSpeaking = isSpeakingSuvichar,
                onShare = onShareSuvichar,
                onListen = onListenSuvichar
            )
        }

        item {
            TodaysPanchangCard(panchang = panchang)
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = stringResource(R.string.quick_access),
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = InkPrimary
                )
                Text(
                    text = stringResource(R.string.explore_practice),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = InkMuted
                )
            }
        }

        itemsIndexed(quickItems) { _, item ->
            QuickAccessCard(
                item = item,
                onClick = { onNavigateTab(item.tab) }
            )
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun DailySuvicharHeroCard(
    suvichar: SuvicharEntity,
    showHindi: Boolean,
    isSpeaking: Boolean,
    onShare: (SuvicharEntity) -> Unit,
    onListen: (SuvicharEntity) -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "live_dot")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dot_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp), spotColor = SaffronPrimary.copy(alpha = 0.35f))
            .clip(RoundedCornerShape(28.dp))
            .background(SaffronGradientBrush)
            .padding(20.dp)
            .testTag("daily_suvichar_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.daily_suvichar),
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF3C4).copy(alpha = dotAlpha))
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroActionPill(
                        label = stringResource(R.string.share),
                        icon = Icons.Rounded.Share,
                        onClick = { onShare(suvichar) },
                        testTag = "suvichar_share_button"
                    )
                    HeroActionPill(
                        label = if (isSpeaking) stringResource(R.string.stop) else stringResource(R.string.listen),
                        icon = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        onClick = { onListen(suvichar) },
                        testTag = "suvichar_listen_button"
                    )
                }
            }

            if (showHindi) {
                Text(
                    text = suvichar.hindiText,
                    fontFamily = NotoDevanagariFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    lineHeight = 32.sp,
                    color = Color.White
                )
            }

            Text(
                text = "“${suvichar.englishText}”",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.SemiBold,
                fontStyle = FontStyle.Italic,
                fontSize = 21.sp,
                lineHeight = 27.sp,
                color = Color.White.copy(alpha = 0.96f)
            )

            Text(
                text = "— ${suvichar.author}",
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun HeroActionPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = Color.White
            )
        }
    }
}

@Composable
private fun TodaysPanchangCard(panchang: PanchangInfo) {
    SacredCard(modifier = Modifier.testTag("panchang_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftSaffronTile),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.todays_panchang),
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = panchang.formattedDate,
                        fontFamily = NunitoFamily,
                        fontSize = 13.sp,
                        color = InkSecondary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = SoftCreamTile,
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = panchang.liveClock,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = InkPrimary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PanchangTile(
                        label = "SUNRISE",
                        value = panchang.sunrise,
                        icon = Icons.Outlined.WbSunny,
                        iconTint = SaffronPrimary,
                        containerColor = SoftSaffronTile,
                        modifier = Modifier.weight(1f)
                    )
                    PanchangTile(
                        label = "SUNSET",
                        value = panchang.sunset,
                        icon = Icons.Outlined.DarkMode,
                        iconTint = InkSecondary,
                        containerColor = SoftNeutralTile,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PanchangTile(
                        label = "TITHI",
                        value = panchang.tithiHindi,
                        icon = null,
                        iconTint = GoldAccent,
                        containerColor = SoftCreamTile,
                        isDevanagariValue = true,
                        modifier = Modifier.weight(1f)
                    )
                    PanchangChoghadiyaTile(
                        panchang = panchang,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PanchangTile(
    label: String,
    value: String,
    icon: ImageVector?,
    iconTint: Color,
    containerColor: Color,
    isDevanagariValue: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = InkSecondary
                )
            }
            Text(
                text = value,
                fontFamily = if (isDevanagariValue) NotoDevanagariFamily else CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isDevanagariValue) 18.sp else 20.sp,
                color = InkPrimary
            )
        }
    }
}

@Composable
private fun PanchangChoghadiyaTile(
    panchang: PanchangInfo,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SoftSaffronTile,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = SaffronPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "CHOGHADIYA",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = InkSecondary
                )
            }
            Text(
                text = panchang.choghadiyaHindi,
                fontFamily = NotoDevanagariFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InkPrimary
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (panchang.isAuspicious) AuspiciousGreenBg else InauspiciousRedBg
            ) {
                Text(
                    text = panchang.choghadiyaQuality,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (panchang.isAuspicious) AuspiciousGreen else InauspiciousRed,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAccessCard(
    item: QuickAccessItem,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, WarmBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("quick_access_${item.tab.route}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(item.iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = item.iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InkPrimary
                )
                Text(
                    text = item.subtitle,
                    fontFamily = NunitoFamily,
                    fontSize = 13.sp,
                    color = InkSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = InkMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
