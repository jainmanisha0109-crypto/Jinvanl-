package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.JinVaniDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.JinVaniRepository
import com.example.ui.JinVaniViewModel
import com.example.ui.components.JinVaniBottomBar
import com.example.ui.components.JinVaniTopBar
import com.example.ui.components.MainTab
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.BhaktiScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JapMalaScreen
import com.example.ui.screens.PathshalaScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TambolaScreen
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JinVaniTheme
import com.example.ui.theme.NunitoFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftSaffronTile
import com.example.util.DevotionalFeedback

private enum class OverlayRoute {
    NONE, SETTINGS, ADMIN
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )

        val db = JinVaniDatabase.getInstance(applicationContext)
        val prefs = PreferencesManager(applicationContext)
        val repository = JinVaniRepository(db.jinVaniDao(), prefs)

        setContent {
            JinVaniTheme {
                val vm: JinVaniViewModel = viewModel(
                    factory = JinVaniViewModel.Factory(repository)
                )
                val feedback = remember { DevotionalFeedback(applicationContext) }
                DisposableEffect(Unit) {
                    onDispose { feedback.release() }
                }

                JinVaniApp(viewModel = vm, feedback = feedback)
            }
        }
    }
}

@Composable
private fun JinVaniApp(
    viewModel: JinVaniViewModel,
    feedback: DevotionalFeedback
) {
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var overlayRoute by remember { mutableStateOf(OverlayRoute.NONE) }

    val dailySuvichar by viewModel.dailySuvichar.collectAsStateWithLifecycle()
    val suvicharList by viewModel.suvicharList.collectAsStateWithLifecycle()
    val lessonsList by viewModel.lessonsList.collectAsStateWithLifecycle()
    val bhajansList by viewModel.bhajansList.collectAsStateWithLifecycle()
    val reelsList by viewModel.reelsList.collectAsStateWithLifecycle()
    val quizAllList by viewModel.quizQuestionsList.collectAsStateWithLifecycle()
    val dailyQuizList by viewModel.dailyQuizQuestions.collectAsStateWithLifecycle()
    val tambolaAllTerms by viewModel.tambolaTermsList.collectAsStateWithLifecycle()
    val dailyTambolaTicket by viewModel.dailyTambolaTicket.collectAsStateWithLifecycle()

    val japMalaPrefs by viewModel.japMalaPrefs.collectAsStateWithLifecycle()
    val quizPrefs by viewModel.quizPrefs.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettingsPrefs.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val tambolaState by viewModel.tambolaState.collectAsStateWithLifecycle()

    val isSpeaking by feedback.isSpeaking.collectAsStateWithLifecycle()
    val activeSpeechTag by feedback.activeUtteranceTag.collectAsStateWithLifecycle()

    LaunchedEffect(appSettings.ttsSpeechRate) {
        feedback.updateSpeechRate(appSettings.ttsSpeechRate)
    }

    // Return to Home on system back from non-home tabs
    if (overlayRoute == OverlayRoute.NONE && currentTab != MainTab.HOME) {
        BackHandler {
            feedback.stopSpeaking()
            viewModel.stopTambolaAuto()
            currentTab = MainTab.HOME
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = CreamBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                JinVaniTopBar(
                    onBrandClick = {
                        feedback.stopSpeaking()
                        overlayRoute = OverlayRoute.NONE
                        currentTab = MainTab.HOME
                    },
                    onSettingsClick = {
                        feedback.stopSpeaking()
                        viewModel.stopTambolaAuto()
                        overlayRoute = if (overlayRoute == OverlayRoute.SETTINGS) {
                            OverlayRoute.NONE
                        } else {
                            OverlayRoute.SETTINGS
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavigationRail && overlayRoute == OverlayRoute.NONE) {
                    JinVaniBottomBar(
                        currentTab = currentTab,
                        onTabSelected = { tab ->
                            if (tab != currentTab) {
                                feedback.stopSpeaking()
                                if (tab != MainTab.TAMBOLA) viewModel.stopTambolaAuto()
                                currentTab = tab
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail && overlayRoute == OverlayRoute.NONE) {
                    NavigationRail(
                        containerColor = CardWhite,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    feedback.stopSpeaking()
                                    if (tab != MainTab.TAMBOLA) viewModel.stopTambolaAuto()
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        fontFamily = NunitoFamily,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = SaffronPrimary,
                                    indicatorColor = SaffronPrimary,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)

                    AnimatedContent(
                        targetState = Pair(overlayRoute, currentTab),
                        transitionSpec = {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                        },
                        label = "screen_transition",
                        modifier = contentModifier
                    ) { (overlay, tab) ->
                        when (overlay) {
                            OverlayRoute.SETTINGS -> SettingsScreen(
                                prefs = appSettings,
                                onBack = { overlayRoute = OverlayRoute.NONE },
                                onToggleShowHindi = viewModel::setShowHindi,
                                onChangeTtsRate = viewModel::setTtsRate,
                                onOpenAdminDashboard = { overlayRoute = OverlayRoute.ADMIN }
                            )

                            OverlayRoute.ADMIN -> AdminDashboardScreen(
                                suvicharList = suvicharList,
                                lessonsList = lessonsList,
                                bhajansList = bhajansList,
                                reelsList = reelsList,
                                quizList = quizAllList,
                                tambolaList = tambolaAllTerms,
                                onBack = { overlayRoute = OverlayRoute.SETTINGS },
                                onSaveSuvichar = viewModel::saveSuvichar,
                                onDeleteSuvichar = viewModel::deleteSuvichar,
                                onSaveLesson = viewModel::saveLesson,
                                onDeleteLesson = viewModel::deleteLesson,
                                onSaveBhajan = viewModel::saveBhajan,
                                onDeleteBhajan = viewModel::deleteBhajan,
                                onSaveReel = viewModel::saveReel,
                                onDeleteReel = viewModel::deleteReel,
                                onSaveQuiz = viewModel::saveQuizQuestion,
                                onDeleteQuiz = viewModel::deleteQuizQuestion,
                                onSaveTambola = viewModel::saveTambolaTerm,
                                onDeleteTambola = viewModel::deleteTambolaTerm
                            )

                            OverlayRoute.NONE -> when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    dailySuvichar = dailySuvichar,
                                    showHindi = appSettings.showHindi,
                                    isSpeakingSuvichar = isSpeaking && activeSpeechTag == "suvichar",
                                    onShareSuvichar = { quote ->
                                        feedback.shareText(
                                            "Daily Suvichar — Jin Vani Pathshala",
                                            "${quote.hindiText}\n\n“${quote.englishText}”\n— ${quote.author}\n\nShared via Jin Vani Pathshala"
                                        )
                                    },
                                    onListenSuvichar = { quote ->
                                        val speech = if (appSettings.showHindi) {
                                            "${quote.hindiText}. ${quote.englishText}. By ${quote.author}."
                                        } else {
                                            "${quote.englishText}. By ${quote.author}."
                                        }
                                        feedback.speak(speech, tag = "suvichar", preferHindi = appSettings.showHindi)
                                    },
                                    onNavigateTab = { target ->
                                        feedback.stopSpeaking()
                                        currentTab = target
                                    }
                                )

                                MainTab.JAP_MALA -> JapMalaScreen(
                                    prefs = japMalaPrefs,
                                    onBeadTap = {
                                        viewModel.onBeadTapped { completedMala ->
                                            if (japMalaPrefs.soundEnabled) {
                                                feedback.playBeadTick(completedMala)
                                            }
                                            if (japMalaPrefs.vibrateEnabled) {
                                                feedback.vibrateBead(completedMala)
                                            }
                                        }
                                    },
                                    onToggleSound = viewModel::toggleJapSound,
                                    onToggleVibrate = viewModel::toggleJapVibrate,
                                    onReset = viewModel::resetBeadCount,
                                    onSelectMantra = viewModel::selectMantra
                                )

                                MainTab.PATHSHALA -> PathshalaScreen(
                                    lessons = lessonsList,
                                    showHindi = appSettings.showHindi,
                                    isSpeaking = isSpeaking && (activeSpeechTag?.startsWith("lesson_") == true),
                                    onToggleBookmark = viewModel::toggleBookmarkLesson,
                                    onListenLesson = { lesson ->
                                        feedback.speak(
                                            "${lesson.titleEn}. ${lesson.summary}. ${lesson.content}",
                                            tag = "lesson_${lesson.id}",
                                            preferHindi = false
                                        )
                                    },
                                    onShareLesson = { lesson ->
                                        feedback.shareText(
                                            lesson.titleEn,
                                            "${lesson.titleEn} (${lesson.titleHi})\n\n${lesson.shloka}\n\n${lesson.summary}\n\nShared via Jin Vani Pathshala"
                                        )
                                    }
                                )

                                MainTab.BHAKTI -> BhaktiScreen(
                                    bhajans = bhajansList,
                                    showHindi = appSettings.showHindi,
                                    feedback = feedback
                                )

                                MainTab.REELS -> ReelsScreen(
                                    reels = reelsList,
                                    showHindi = appSettings.showHindi,
                                    activeSpeechTag = activeSpeechTag,
                                    onToggleLike = viewModel::toggleLikeReel,
                                    onListenReel = { reel ->
                                        feedback.speak(
                                            "${reel.title}. ${reel.caption}",
                                            tag = "reel_${reel.id}",
                                            preferHindi = false
                                        )
                                    },
                                    onShareReel = { reel ->
                                        feedback.shareText(
                                            reel.title,
                                            "${reel.titleHi}\n${reel.title}\n\n${reel.caption}\n\nShared via Jin Vani Pathshala"
                                        )
                                    }
                                )

                                MainTab.QUIZ -> QuizScreen(
                                    questions = dailyQuizList,
                                    session = quizSession,
                                    quizPrefs = quizPrefs,
                                    showHindi = appSettings.showHindi,
                                    onSelectOption = viewModel::selectQuizOption,
                                    onNextQuestion = viewModel::nextQuizQuestion,
                                    onRestart = viewModel::restartQuiz
                                )

                                MainTab.TAMBOLA -> TambolaScreen(
                                    ticket = dailyTambolaTicket,
                                    allTerms = tambolaAllTerms,
                                    state = tambolaState,
                                    showHindi = appSettings.showHindi,
                                    onNextCall = {
                                        viewModel.callNextTambolaTerm { called ->
                                            feedback.speak(
                                                "${called.term}. ${called.meaning}",
                                                tag = "tambola_${called.id}",
                                                preferHindi = false
                                            )
                                        }
                                    },
                                    onToggleAuto = {
                                        viewModel.toggleTambolaAuto { called ->
                                            feedback.speak(
                                                "${called.term}. ${called.meaning}",
                                                tag = "tambola_${called.id}",
                                                preferHindi = false
                                            )
                                        }
                                    },
                                    onToggleVoice = viewModel::toggleTambolaVoice,
                                    onTapCell = viewModel::tapTambolaCell,
                                    onResetGame = viewModel::resetTambolaGame
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
