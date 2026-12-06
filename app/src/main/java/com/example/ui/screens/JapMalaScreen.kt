package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.firebase.JapMalaProgress
import com.example.data.local.SeedData
import com.example.ui.components.SacredTitlePill
import com.example.ui.components.SaffronGradientBrush
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoDevanagariFamily
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronDeep
import com.example.ui.theme.SaffronGlow
import com.example.ui.theme.SaffronGlowSoft
import com.example.ui.theme.SaffronGradientEnd
import com.example.ui.theme.SaffronGradientStart
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftSaffronTile
import com.example.ui.theme.WarmBorder
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JapMalaScreen(
    prefs: JapMalaProgress,
    onBeadTap: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVibrate: () -> Unit,
    onReset: (resetMalas: Boolean) -> Unit,
    onSelectMantra: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMantraSheet by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var tapPulseTick by remember { mutableIntStateOf(0) }
    var malaCompletedBanner by remember { mutableStateOf(false) }

    val selectedMantraIdx = prefs.selectedMantraIndex.toInt().coerceIn(0, SeedData.mantras.lastIndex)
    val selectedMantra = SeedData.mantras[selectedMantraIdx]

    LaunchedEffect(malaCompletedBanner) {
        if (malaCompletedBanner) {
            delay(2600L)
            malaCompletedBanner = false
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val beadScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "bead_scale"
    )
    val glowPulse by animateFloatAsState(
        targetValue = if (tapPulseTick % 2 == 0) 1f else 1.05f,
        animationSpec = tween(220),
        label = "glow_pulse"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        SacredTitlePill(
            text = selectedMantra.displayTitle,
            icon = Icons.Rounded.AutoAwesome,
            isDevanagari = true,
            onClick = { showMantraSheet = true },
            modifier = Modifier.testTag("mantra_selector_pill")
        )

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val outerSize = min(maxWidth - 16.dp, 316.dp)
            val beadSize = outerSize - 46.dp
            val progress = prefs.beadCount.toFloat() / 108f

            Box(
                modifier = Modifier.size(outerSize),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(outerSize)
                        .scale(glowPulse)
                ) {
                    val strokePx = 10.dp.toPx()
                    drawCircle(
                        color = SaffronGlowSoft,
                        radius = size.minDimension / 2f
                    )
                    drawCircle(
                        color = SaffronGlow,
                        radius = (size.minDimension / 2f) - 10.dp.toPx(),
                        style = Stroke(width = strokePx)
                    )
                    if (progress > 0f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(SaffronGradientStart, SaffronPrimary, GoldAccent, SaffronGradientStart)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                            topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(
                                size.width - 20.dp.toPx(),
                                size.height - 20.dp.toPx()
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(beadSize)
                        .scale(beadScale)
                        .shadow(
                            elevation = 20.dp,
                            shape = CircleShape,
                            spotColor = SaffronDeep.copy(alpha = 0.55f),
                            ambientColor = SaffronPrimary.copy(alpha = 0.35f)
                        )
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFF6A154),
                                    SaffronGradientStart,
                                    SaffronPrimary,
                                    SaffronDeep
                                ),
                                center = Offset(240f, 190f),
                                radius = 640f
                            )
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                tapPulseTick++
                                if (prefs.beadCount + 1L >= 108L) {
                                    malaCompletedBanner = true
                                }
                                onBeadTap()
                            }
                        )
                        .testTag("jap_mala_bead"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = prefs.beadCount.toString(),
                            fontFamily = CormorantGaramondFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 72.sp,
                            lineHeight = 76.sp,
                            color = Color.White,
                            modifier = Modifier.testTag("jap_mala_count_text")
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.of_108),
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            letterSpacing = 2.5.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }

        if (malaCompletedBanner) {
            Surface(
                shape = RoundedCornerShape(50),
                color = SoftSaffronTile,
                border = BorderStroke(1.dp, SaffronPrimary.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "108 Complete · One Sacred Mala Offered!",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = SaffronDeep,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = CardWhite,
            border = BorderStroke(1.dp, WarmBorder),
            shadowElevation = 4.dp,
            modifier = Modifier.testTag("malas_completed_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 26.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.malas_completed),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = InkSecondary
                )
                Text(
                    text = prefs.malasCompleted.toString(),
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = GoldAccent
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            JapControlPill(
                label = stringResource(R.string.sound),
                icon = if (prefs.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                active = prefs.soundEnabled,
                onClick = onToggleSound,
                modifier = Modifier.weight(1f).testTag("jap_sound_toggle")
            )
            JapControlPill(
                label = stringResource(R.string.vibrate),
                icon = Icons.Rounded.Vibration,
                active = prefs.vibrateEnabled,
                onClick = onToggleVibrate,
                modifier = Modifier.weight(1f).testTag("jap_vibrate_toggle")
            )
            JapControlPill(
                label = stringResource(R.string.reset),
                icon = Icons.Rounded.Refresh,
                active = false,
                onClick = { showResetDialog = true },
                modifier = Modifier.weight(1f).testTag("jap_reset_button")
            )
        }

        Text(
            text = stringResource(R.string.jap_mala_helper),
            fontFamily = NunitoFamily,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            color = InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(Modifier.height(6.dp))
    }

    if (showMantraSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMantraSheet = false },
            containerColor = CreamBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Choose Sacred Mantra",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = InkPrimary
                )
                SeedData.mantras.forEachIndexed { index, option ->
                    val isSelected = index == selectedMantraIdx
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) SoftSaffronTile else CardWhite,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) SaffronPrimary else WarmBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onSelectMantra(index)
                                showMantraSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.displayTitle,
                                    fontFamily = NotoDevanagariFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "${option.subtitle} · ${option.meaning}",
                                    fontFamily = NunitoFamily,
                                    fontSize = 12.sp,
                                    color = InkSecondary
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = SaffronPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = CardWhite,
            title = {
                Text(
                    text = "Reset Jap Mala",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = InkPrimary
                )
            },
            text = {
                Text(
                    text = "Reset only the current bead count to 0, or clear completed malas too?",
                    fontFamily = NunitoFamily,
                    color = InkSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onReset(false)
                    showResetDialog = false
                }) {
                    Text("Reset Count", color = SaffronPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onReset(true)
                        showResetDialog = false
                    }) {
                        Text("Reset All", color = InkSecondary)
                    }
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("Cancel", color = InkMuted)
                    }
                }
            }
        )
    }
}

@Composable
private fun JapControlPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(50.dp)
            .shadow(if (active) 5.dp else 1.dp, shape, spotColor = SaffronPrimary.copy(alpha = 0.35f))
            .clip(shape)
            .then(
                if (active) {
                    Modifier.background(SaffronGradientBrush)
                } else {
                    Modifier
                        .background(CardWhite)
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color.Transparent,
            border = if (active) null else BorderStroke(1.dp, WarmBorder),
            shape = shape,
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) Color.White else InkPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = if (active) Color.White else InkPrimary,
                    maxLines = 1
                )
            }
        }
    }
}
