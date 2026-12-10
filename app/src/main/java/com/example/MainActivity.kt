package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppTab
import com.example.ui.components.FloatingPillTabBar
import com.example.ui.components.ToastOverlay
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuestionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.EhliyetimTheme
import com.example.ui.viewmodel.EhliyetimViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EhliyetimApp()
        }
    }
}

@Composable
fun EhliyetimApp(
    viewModel: EhliyetimViewModel = viewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val homeStats by viewModel.homeStats.collectAsStateWithLifecycle()
    val sorular by viewModel.sorular.collectAsStateWithLifecycle()
    val cevaplar by viewModel.cevaplar.collectAsStateWithLifecycle()
    val sinavlar by viewModel.sinavlar.collectAsStateWithLifecycle()
    val modeller by viewModel.modeller.collectAsStateWithLifecycle()
    val practiceSession by viewModel.practiceSession.collectAsStateWithLifecycle()
    val activeExam by viewModel.activeExam.collectAsStateWithLifecycle()
    val latestExamResult by viewModel.latestExamResult.collectAsStateWithLifecycle()
    val garageState by viewModel.garageState.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()

    // Navigate back to Home when pressing system back on other top-level tabs
    BackHandler(enabled = selectedTab != AppTab.HOME && activeExam == null && practiceSession == null) {
        viewModel.selectTab(AppTab.HOME)
    }

    EhliyetimTheme(themeMode = settings.themeMode) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // 250ms horizontal slide + fade screen transition
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val enterSlide = slideInHorizontally(animationSpec = tween(250)) { width ->
                        if (forward) width / 5 else -width / 5
                    } + fadeIn(animationSpec = tween(250))
                    val exitSlide = slideOutHorizontally(animationSpec = tween(250)) { width ->
                        if (forward) -width / 5 else width / 5
                    } + fadeOut(animationSpec = tween(200))
                    enterSlide togetherWith exitSlide
                },
                label = "tab_transition",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        stats = homeStats,
                        onQuickStart = viewModel::startQuickStart,
                        onSubjectClick = viewModel::startSubjectQuickPractice,
                        onStartFirstExam = {
                            viewModel.selectTab(AppTab.EXAM)
                            viewModel.startExam()
                        },
                        onOpenExamResult = viewModel::inspectSavedExamResult,
                        onOpenGarage = { viewModel.selectTab(AppTab.GARAGE) }
                    )

                    AppTab.QUESTIONS -> QuestionsScreen(
                        sorular = sorular,
                        cevaplar = cevaplar,
                        practiceSession = practiceSession,
                        onStartPractice = viewModel::startPractice,
                        onAnswerPractice = viewModel::answerPracticeQuestion,
                        onNextPractice = viewModel::nextPracticeQuestion,
                        onClosePractice = viewModel::closePracticeSession,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onSaveQuestion = viewModel::saveQuestion,
                        onDeleteQuestion = viewModel::deleteQuestion,
                        onBulkImport = viewModel::importQuestionsBulk,
                        onShowToast = viewModel::showToast
                    )

                    AppTab.EXAM -> ExamScreen(
                        settings = settings,
                        totalBankCount = sorular.size,
                        recentExams = sinavlar,
                        activeExam = activeExam,
                        latestResult = latestExamResult,
                        onStartExam = viewModel::startExam,
                        onSelectAnswer = viewModel::selectExamAnswer,
                        onToggleFlag = viewModel::toggleExamFlag,
                        onJumpToQuestion = viewModel::jumpToExamQuestion,
                        onFinishExam = { viewModel.finishExam(autoSubmitted = false) },
                        onDismissResult = viewModel::dismissExamResult,
                        onOpenSavedResult = viewModel::inspectSavedExamResult
                    )

                    AppTab.GARAGE -> GarageScreen(
                        modeller = modeller,
                        modelsDir = viewModel.repository.getModelsDir(),
                        garageState = garageState,
                        onSelectModel = viewModel::selectGarageModel,
                        onMeshesLoaded = viewModel::onSceneMeshesLoaded,
                        onMeshTapped = viewModel::onSceneMeshTapped,
                        onCameraPreset = viewModel::setGarageCameraPreset,
                        onCategoryFilter = viewModel::setGarageCategoryFilter,
                        onExplodeChange = viewModel::setGarageExplode,
                        onToggleExplode = viewModel::toggleGarageExplode,
                        onToggleXray = viewModel::toggleGarageXray,
                        onToggleAllHinges = viewModel::toggleAllHinges,
                        onToggleSingleHinge = viewModel::toggleHingeOpen,
                        onAssignPart = viewModel::assignPartToMesh,
                        onSaveHinge = viewModel::saveMeshHinge,
                        onStartPartQuiz = viewModel::startPartQuiz,
                        onStopPartQuiz = viewModel::stopPartQuiz,
                        onImportModel = viewModel::importVehicleModel,
                        onDeleteModel = viewModel::deleteVehicleModel,
                        onModelError = { msg -> viewModel.showToast("3D model hatası: $msg", isError = true) }
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        totalQuestions = sorular.size,
                        totalAnswers = cevaplar.size,
                        totalExams = sinavlar.size,
                        onThemeChange = viewModel::setThemeMode,
                        onVibrationChange = viewModel::setVibrationEnabled,
                        onSoundChange = viewModel::setSoundEnabled,
                        onExamDurationChange = viewModel::setExamDurationMin,
                        onExamQuestionCountChange = viewModel::setExamQuestionCount,
                        onExportBackup = viewModel::exportBackupToUri,
                        onRestoreBackup = viewModel::restoreBackupFromUri,
                        onResetProgress = viewModel::resetProgress
                    )
                }
            }

            // Floating Frosted Capsule Tab Bar (hidden only during live timed exam to prevent accidental exits)
            if (activeExam == null) {
                FloatingPillTabBar(
                    selectedTab = selectedTab,
                    onSelectTab = viewModel::selectTab,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Floating Toast Notification Banner
            ToastOverlay(
                message = toast?.text,
                isError = toast?.isError == true,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp)
            )
        }
    }
}
