package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.ui.components.SacredCard
import com.example.ui.components.SaffronGradientBrush
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InauspiciousRed
import com.example.ui.theme.InauspiciousRedBg
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoDevanagariFamily
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftSaffronTile
import com.example.ui.theme.WarmBorder

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingAuto by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingAuto = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingAuto = false
            },
            scope = scope
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Sacred Brand Emblem
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .shadow(14.dp, RoundedCornerShape(28.dp), spotColor = SaffronPrimary.copy(alpha = 0.45f))
                    .clip(RoundedCornerShape(28.dp))
                    .background(SaffronGradientBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Jin Vani Pathshala",
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Jin Vani Pathshala",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "जिन वाणी पाठशाला",
                    fontFamily = NotoDevanagariFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = GoldAccent
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Your sacred daily companion for Jain wisdom, Jap Mala, Bhakti, Reels, Quiz & Tambola.",
                    fontFamily = NunitoFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
            }

            SacredCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    AuthFeatureRow(
                        icon = Icons.Rounded.Loop,
                        title = "Synced Jap Mala & Streaks",
                        subtitle = "Keep your 108-bead mala counts and daily quiz streaks safely backed up in the cloud."
                    )
                    AuthFeatureRow(
                        icon = Icons.Rounded.MenuBook,
                        title = "Live Pathshala, Bhakti & Tambola",
                        subtitle = "Explore curated bilingual lessons, devotional recitations, spiritual reels, and daily Jain housie."
                    )
                    AuthFeatureRow(
                        icon = Icons.Rounded.CloudDone,
                        title = "Firebase Cloud Sync",
                        subtitle = "Sign in with Google to unlock personalized bookmarks, likes, and live cloud updates."
                    )
                }
            }

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = InauspiciousRedBg,
                    border = BorderStroke(1.dp, InauspiciousRed.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        fontFamily = NunitoFamily,
                        fontSize = 13.sp,
                        color = InauspiciousRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(10.dp, RoundedCornerShape(50), spotColor = SaffronPrimary.copy(alpha = 0.4f))
                    .clip(RoundedCornerShape(50))
                    .background(SaffronGradientBrush)
                    .clickable(enabled = !isLoading && !isCheckingAuto) {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    }
                    .testTag("google_sign_in_button"),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading || isCheckingAuto) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = "Sign in with Google",
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }
            }

            Text(
                text = "णमो अरिहंताणं · Jai Jinendra",
                fontFamily = NotoDevanagariFamily,
                fontSize = 13.sp,
                color = InkMuted
            )
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(SoftSaffronTile),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SaffronPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = InkPrimary
            )
            Text(
                text = subtitle,
                fontFamily = NunitoFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = InkSecondary
            )
        }
    }
}
