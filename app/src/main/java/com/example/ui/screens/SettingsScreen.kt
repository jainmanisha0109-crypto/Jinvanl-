package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettingsPrefs
import com.example.ui.components.SacredCard
import com.example.ui.components.SaffronGradientBrush
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.InauspiciousRed
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftSaffronTile
import com.example.ui.theme.WarmBorder
import java.util.Locale

@Composable
fun SettingsScreen(
    prefs: AppSettingsPrefs,
    onBack: () -> Unit,
    onToggleShowHindi: (Boolean) -> Unit,
    onChangeTtsRate: (Float) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CardWhite,
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                }
            }
            Text(
                text = "Settings & Admin",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                color = InkPrimary
            )
        }

        SacredCard {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(SoftSaffronTile),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = SaffronPrimary)
                        }
                        Column {
                            Text(
                                text = "Bilingual Display (Hindi + English)",
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = InkPrimary
                            )
                            Text(
                                text = "Show Devanagari script across quotes, lessons & quiz",
                                fontFamily = NunitoFamily,
                                fontSize = 12.5.sp,
                                color = InkSecondary
                            )
                        }
                    }
                    Switch(
                        checked = prefs.showHindi,
                        onCheckedChange = onToggleShowHindi,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SaffronPrimary
                        ),
                        modifier = Modifier.testTag("settings_hindi_switch")
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(WarmBorder)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Recitation Voice Speed",
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = InkPrimary
                            )
                        }
                        Text(
                            text = String.format(Locale.ENGLISH, "%.1fx", prefs.ttsSpeechRate),
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = SaffronPrimary
                        )
                    }
                    Slider(
                        value = prefs.ttsSpeechRate,
                        onValueChange = onChangeTtsRate,
                        valueRange = 0.6f..1.4f,
                        colors = SliderDefaults.colors(
                            thumbColor = SaffronPrimary,
                            activeTrackColor = SaffronPrimary,
                            inactiveTrackColor = SoftSaffronTile
                        )
                    )
                }
            }
        }

        // Admin Dashboard Unlock Card
        SacredCard(modifier = Modifier.testTag("admin_unlock_card")) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SaffronGradientBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Admin Dashboard",
                            fontFamily = CormorantGaramondFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            color = InkPrimary
                        )
                        Text(
                            text = "Manage Suvichar, Pathshala, Bhakti, Reels, Quiz & Tambola",
                            fontFamily = NunitoFamily,
                            fontSize = 12.5.sp,
                            color = InkSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it.take(8)
                        pinError = null
                    },
                    label = { Text("Admin PIN", fontFamily = NunitoFamily) },
                    placeholder = { Text("Enter PIN (default 1080)", fontFamily = NunitoFamily) },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = SaffronPrimary) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = WarmBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )

                if (pinError != null) {
                    Text(
                        text = pinError!!,
                        fontFamily = NunitoFamily,
                        fontSize = 12.5.sp,
                        color = InauspiciousRed
                    )
                } else {
                    Text(
                        text = "Stored locally on device · Default admin PIN: 1080",
                        fontFamily = NunitoFamily,
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(50))
                        .background(SaffronGradientBrush)
                        .clickable {
                            if (pinInput.trim() == prefs.adminPin) {
                                pinInput = ""
                                pinError = null
                                onOpenAdminDashboard()
                            } else {
                                pinError = "Incorrect PIN. Try 1080 or your updated admin PIN."
                            }
                        }
                        .testTag("admin_unlock_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Unlock Admin Dashboard",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
