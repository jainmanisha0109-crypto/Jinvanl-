package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.firebase.QuizQuestion
import com.example.data.firebase.QuizStats
import com.example.ui.QuizSessionState
import com.example.ui.components.SacredCard
import com.example.ui.components.SacredTitlePill
import com.example.ui.components.SaffronGradientBrush
import com.example.ui.theme.AuspiciousGreen
import com.example.ui.theme.AuspiciousGreenBg
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InauspiciousRed
import com.example.ui.theme.InauspiciousRedBg
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NotoDevanagariFamily
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftCreamTile
import com.example.ui.theme.SoftSaffronTile
import com.example.ui.theme.WarmBorder

@Composable
fun QuizScreen(
    questions: List<QuizQuestion>,
    session: QuizSessionState,
    quizPrefs: QuizStats,
    showHindi: Boolean,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SacredTitlePill(
            text = "Daily Jain Quiz",
            icon = Icons.Rounded.HelpOutline
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = SoftSaffronTile,
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "${quizPrefs.streakCount} Day Streak",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = SaffronPrimary
                    )
                }
            }

            if (questions.isNotEmpty() && !session.isFinished) {
                Text(
                    text = "Score: ${session.score}/${questions.size}",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GoldAccent
                )
            }
        }

        if (questions.isEmpty()) {
            SacredCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "No quiz questions available",
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = InkPrimary
                    )
                    Text(
                        text = "Add Jain quiz questions in the Admin Dashboard.",
                        fontFamily = NunitoFamily,
                        fontSize = 13.5.sp,
                        color = InkMuted
                    )
                }
            }
            return
        }

        if (session.isFinished) {
            QuizCompletionCard(
                score = session.score,
                total = questions.size,
                streak = quizPrefs.streakCount.toInt().coerceAtLeast(1),
                onRestart = onRestart
            )
            return
        }

        val currentQ = questions[session.currentIndex.coerceIn(0, questions.lastIndex)]
        val progress = (session.currentIndex + 1).toFloat() / questions.size.toFloat()

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Question ${session.currentIndex + 1} of ${questions.size}",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = InkSecondary
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = SaffronPrimary
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                color = SaffronPrimary,
                trackColor = SoftSaffronTile,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )
        }

        SacredCard(modifier = Modifier.testTag("quiz_question_card")) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = currentQ.questionEn,
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    lineHeight = 29.sp,
                    color = InkPrimary
                )
                if (showHindi && currentQ.questionHi.isNotBlank()) {
                    Text(
                        text = currentQ.questionHi,
                        fontFamily = NotoDevanagariFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.5.sp,
                        lineHeight = 22.sp,
                        color = GoldAccent
                    )
                }

                Spacer(Modifier.height(4.dp))

                val options = listOf(currentQ.optionA, currentQ.optionB, currentQ.optionC, currentQ.optionD)
                val optionLetters = listOf("A", "B", "C", "D")

                options.forEachIndexed { idx, optionText ->
                    val answered = session.selectedOption != null
                    val isSelected = session.selectedOption == idx
                    val isCorrect = currentQ.correctIndex.toInt() == idx

                    val bgColor = when {
                        !answered -> SoftCreamTile
                        isCorrect -> AuspiciousGreenBg
                        isSelected && !isCorrect -> InauspiciousRedBg
                        else -> CardWhite
                    }
                    val borderColor = when {
                        !answered -> WarmBorder
                        isCorrect -> AuspiciousGreen
                        isSelected && !isCorrect -> InauspiciousRed
                        else -> WarmBorder
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = bgColor,
                        border = BorderStroke(1.2.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = !answered) { onSelectOption(idx) }
                            .testTag("quiz_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            answered && isCorrect -> AuspiciousGreen
                                            answered && isSelected -> InauspiciousRed
                                            else -> CardWhite
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = optionLetters[idx],
                                    fontFamily = NunitoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (answered && (isCorrect || isSelected)) Color.White else SaffronPrimary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = optionText,
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (answered && isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct",
                                    tint = AuspiciousGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else if (answered && isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Incorrect",
                                    tint = InauspiciousRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = session.selectedOption != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftCreamTile,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Text(
                                text = currentQ.explanation,
                                fontFamily = NunitoFamily,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                color = InkSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .shadow(6.dp, RoundedCornerShape(50), spotColor = SaffronPrimary.copy(alpha = 0.35f))
                                .clip(RoundedCornerShape(50))
                                .background(SaffronGradientBrush)
                                .clickable(onClick = onNextQuestion)
                                .testTag("quiz_next_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (session.currentIndex + 1 >= questions.size) "View Final Score" else "Next Question",
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizCompletionCard(
    score: Int,
    total: Int,
    streak: Int,
    onRestart: () -> Unit
) {
    val blessing = when {
        score == total -> "Samyak Jnana! Perfect score — remarkable Jain wisdom!"
        score >= (total * 0.6f) -> "Anumodana! Wonderful reflection on Jin Vani."
        else -> "Keep exploring Pathshala every day — every step deepens wisdom."
    }

    SacredCard(modifier = Modifier.testTag("quiz_result_card")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(SaffronGradientBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }

            Text(
                text = "Daily Quiz Complete!",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = InkPrimary
            )

            Text(
                text = "$score / $total",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 52.sp,
                color = SaffronPrimary
            )

            Text(
                text = blessing,
                fontFamily = NunitoFamily,
                fontSize = 14.5.sp,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = SoftSaffronTile,
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Active Streak: $streak ${if (streak == 1) "Day" else "Days"}",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = SaffronPrimary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(50))
                    .background(SaffronGradientBrush)
                    .clickable(onClick = onRestart)
                    .testTag("quiz_restart_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                    Text(
                        text = "Practice Again",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}
