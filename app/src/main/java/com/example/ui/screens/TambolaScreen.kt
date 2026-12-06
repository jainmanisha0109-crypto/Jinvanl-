package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TambolaTermEntity
import com.example.ui.TambolaPrize
import com.example.ui.TambolaUiState
import com.example.ui.components.SacredCard
import com.example.ui.components.SacredTitlePill
import com.example.ui.components.SaffronGradientBrush
import com.example.ui.theme.AuspiciousGreen
import com.example.ui.theme.AuspiciousGreenBg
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TambolaScreen(
    ticket: List<TambolaTermEntity>,
    allTerms: List<TambolaTermEntity>,
    state: TambolaUiState,
    showHindi: Boolean,
    onNextCall: () -> Unit,
    onToggleAuto: () -> Unit,
    onToggleVoice: () -> Unit,
    onTapCell: (TambolaTermEntity) -> Unit,
    onResetGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calledHistoryTerms = state.calledTermIds.reversed().mapNotNull { id ->
        allTerms.firstOrNull { it.id == id }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SacredTitlePill(
            text = stringResource(R.string.tambola_title),
            icon = Icons.Rounded.ConfirmationNumber
        )

        Text(
            text = stringResource(R.string.tambola_subtitle),
            fontFamily = NunitoFamily,
            fontSize = 14.sp,
            color = InkSecondary,
            textAlign = TextAlign.Center
        )

        // Prize chips matching reference layout
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TambolaPrize.entries.forEach { prize ->
                val won = prize in state.wonPrizes
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (won) AuspiciousGreenBg else CardWhite,
                    border = BorderStroke(1.dp, if (won) AuspiciousGreen else WarmBorder),
                    modifier = Modifier.testTag("tambola_prize_${prize.name}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (won) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Won",
                                tint = AuspiciousGreen,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = prize.label,
                            fontFamily = NunitoFamily,
                            fontWeight = if (won) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = if (won) AuspiciousGreen else InkMuted
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = state.announcement != null) {
            state.announcement?.let { msg ->
                val isWin = msg.startsWith("Congratulations") || msg.startsWith("Full House")
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isWin) AuspiciousGreenBg else SoftSaffronTile,
                    border = BorderStroke(1.dp, if (isWin) AuspiciousGreen else SaffronPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = if (isWin) AuspiciousGreen else SaffronPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Big orange call card matching screenshot 3
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(26.dp), spotColor = SaffronPrimary.copy(alpha = 0.38f))
                .clip(RoundedCornerShape(26.dp))
                .background(SaffronGradientBrush)
                .padding(horizontal = 20.dp, vertical = 26.dp)
                .testTag("tambola_call_card"),
            contentAlignment = Alignment.Center
        ) {
            val current = state.currentCall
            if (current == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = stringResource(R.string.tambola_press_begin),
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "CALL ${state.calledTermIds.size} OF ${allTerms.size}",
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp,
                                color = Color.White
                            )
                        }
                    }

                    Text(
                        text = current.term,
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    if (showHindi && current.termHi.isNotBlank()) {
                        Text(
                            text = current.termHi,
                            fontFamily = NotoDevanagariFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = Color(0xFFFFF3C4)
                        )
                    }

                    Text(
                        text = current.meaning,
                        fontFamily = NunitoFamily,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Controls row: Next Call | Auto | Sound
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .shadow(6.dp, RoundedCornerShape(50), spotColor = SaffronPrimary.copy(alpha = 0.35f))
                    .clip(RoundedCornerShape(50))
                    .background(SaffronGradientBrush)
                    .clickable(onClick = onNextCall)
                    .testTag("tambola_next_call_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.next_call),
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = Color.White
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (state.autoCallEnabled) SaffronPrimary else SoftBeigePill,
                border = BorderStroke(1.dp, if (state.autoCallEnabled) SaffronPrimary else WarmBorder),
                modifier = Modifier
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onToggleAuto)
                    .testTag("tambola_auto_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = if (state.autoCallEnabled) "Stop" else stringResource(R.string.auto),
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (state.autoCallEnabled) Color.White else GoldAccent
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, WarmBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onToggleVoice)
                    .testTag("tambola_voice_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (state.voiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = "Toggle voice announcement",
                        tint = if (state.voiceEnabled) SaffronPrimary else InkMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Your Daily Ticket (3 x 5 grid)
        SacredCard(
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("tambola_ticket_card")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.your_daily_ticket),
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = InkPrimary
                        )
                    }

                    IconButton(
                        onClick = onResetGame,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("tambola_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset Tambola",
                            tint = InkMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                if (ticket.size < 15) {
                    Text(
                        text = "Add at least 15 terms in Admin Dashboard to generate a full 3×5 ticket.",
                        fontFamily = NunitoFamily,
                        fontSize = 13.sp,
                        color = InkMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (row in 0 until 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                for (col in 0 until 5) {
                                    val term = ticket[row * 5 + col]
                                    val isMarked = term.id in state.markedTermIds
                                    val isCalled = term.id in state.calledTermIds

                                    val cellShape = RoundedCornerShape(14.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(66.dp)
                                            .clip(cellShape)
                                            .then(
                                                if (isMarked) {
                                                    Modifier.background(SaffronGradientBrush)
                                                } else {
                                                    Modifier.background(
                                                        if (isCalled) SoftSaffronTile else SoftCreamTile
                                                    )
                                                }
                                            )
                                            .clickable { onTapCell(term) }
                                            .testTag("tambola_cell_${term.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            color = Color.Transparent,
                                            shape = cellShape,
                                            border = BorderStroke(
                                                width = if (isCalled && !isMarked) 1.5.dp else 1.dp,
                                                color = when {
                                                    isMarked -> SaffronPrimary
                                                    isCalled -> SaffronPrimary.copy(alpha = 0.7f)
                                                    else -> WarmBorder
                                                }
                                            ),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = term.term,
                                                    fontFamily = NunitoFamily,
                                                    fontWeight = if (isMarked) FontWeight.Bold else FontWeight.SemiBold,
                                                    fontSize = 10.sp,
                                                    lineHeight = 12.sp,
                                                    color = if (isMarked) Color.White else InkPrimary,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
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

        // Recent calls strip
        if (calledHistoryTerms.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Called Concepts (${calledHistoryTerms.size})",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = InkSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(calledHistoryTerms, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CardWhite,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Text(
                                text = item.term,
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = InkPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
