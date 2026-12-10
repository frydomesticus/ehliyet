package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.Ders
import com.example.data.model.SinavSonucu
import com.example.ui.components.AppleCard
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillBadge
import com.example.ui.components.dersAccentColor
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.AppleRed
import com.example.ui.theme.AppleTeal
import com.example.ui.theme.LocalEhliyetimColors
import com.example.ui.viewmodel.ActiveExamState
import com.example.utils.DateAndScoringUtils
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ExamScreen(
    settings: AppSettings,
    totalBankCount: Int,
    recentExams: List<SinavSonucu>,
    activeExam: ActiveExamState?,
    latestResult: SinavSonucu?,
    onStartExam: () -> Unit,
    onSelectAnswer: (String, Int) -> Unit,
    onToggleFlag: (String) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onFinishExam: () -> Unit,
    onDismissResult: () -> Unit,
    onOpenSavedResult: (SinavSonucu) -> Unit
) {
    when {
        activeExam != null -> {
            ActiveExamView(
                exam = activeExam,
                onSelectAnswer = onSelectAnswer,
                onToggleFlag = onToggleFlag,
                onJumpToQuestion = onJumpToQuestion,
                onFinishExam = onFinishExam
            )
        }
        latestResult != null -> {
            BackHandler { onDismissResult() }
            ExamResultView(
                result = latestResult,
                onClose = onDismissResult,
                onRetry = onStartExam
            )
        }
        else -> {
            ExamLobbyView(
                settings = settings,
                totalBankCount = totalBankCount,
                recentExams = recentExams,
                onStartExam = onStartExam,
                onOpenSavedResult = onOpenSavedResult
            )
        }
    }
}

@Composable
private fun ExamLobbyView(
    settings: AppSettings,
    totalBankCount: Int,
    recentExams: List<SinavSonucu>,
    onStartExam: () -> Unit,
    onOpenSavedResult: (SinavSonucu) -> Unit
) {
    val extra = LocalEhliyetimColors.current
    val dist = listOf(
        Triple(Ders.ILKYARDIM, "İlk Yardım", "12 soru (%24)"),
        Triple(Ders.TRAFIK, "Trafik ve Çevre", "23 soru (%46)"),
        Triple(Ders.MOTOR, "Motor ve Araç Tekniği", "9 soru (%18)"),
        Triple(Ders.ADAP, "Trafik Adabı", "6 soru (%12)")
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(text = "E-Sınav Simülasyonu", style = MaterialTheme.typography.headlineLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Gerçek MEB B sınıfı e-sınav kurallarıyla deneme çöz",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                }
            }

            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ExamStatPill("Soru", "${settings.examQuestionCount}", AppleBlue, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        ExamStatPill("Süre", "${settings.examDurationMin} dk", AppleOrange, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        ExamStatPill("Baraj", "70 Puan", AppleGreen, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Standart Dağılım (50 Soru Baz)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    dist.forEach { (ders, title, quota) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dersAccentColor(ders))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = title, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(
                                text = quota,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.mutedText
                            )
                        }
                    }

                    if (totalBankCount < settings.examQuestionCount) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AppleOrange.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Soru bankasında şu an $totalBankCount soru bulunuyor. Eksik kalan ders soruları mevcut sorulardan otomatik tamamlanır.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AppleOrange,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    ApplePrimaryButton(
                        text = "E-Sınavı Başlat",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onStartExam,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "start_exam_btn"
                    )
                }
            }

            item {
                Text(text = "Sınav Geçmişi", style = MaterialTheme.typography.titleLarge)
            }

            if (recentExams.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Timer,
                        title = "Sınav kaydı yok",
                        subtitle = "Tamamladığınız tüm deneme sınavları burada puan ve ders analiziyle saklanır."
                    )
                }
            } else {
                items(recentExams, key = { it.id }) { exam ->
                    val passed = exam.puan >= 70
                    AppleCard(
                        onClick = { onOpenSavedResult(exam) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "${exam.puan} Puan",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${DateAndScoringUtils.formatShortDateTime(exam.tarih)} • ${exam.dogru}D ${exam.yanlis}Y ${exam.bos}B",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.mutedText
                                )
                            }
                            PillBadge(
                                text = if (passed) "GEÇTİ" else "KALDI",
                                color = if (passed) AppleGreen else AppleRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamStatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val extra = LocalEhliyetimColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(extra.subtleSurface)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveExamView(
    exam: ActiveExamState,
    onSelectAnswer: (String, Int) -> Unit,
    onToggleFlag: (String) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onFinishExam: () -> Unit
) {
    val extra = LocalEhliyetimColors.current
    var showGridSheet by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var fullscreenImage by remember { mutableStateOf<String?>(null) }

    BackHandler { showFinishDialog = true }

    val currentQuestion = exam.questions.getOrNull(exam.currentIndex) ?: return
    val selectedOpt = exam.answers[currentQuestion.id]
    val isFlagged = currentQuestion.id in exam.flaggedIds
    val emptyCount = exam.questions.size - exam.answers.size

    // Countdown visual warning states: <= 5 min orange, <= 1 min blinking red
    val isCritical = exam.remainingSec <= 60
    val isWarning = exam.remainingSec in 61..300
    val blinkAlpha = if (isCritical) {
        val infinite = rememberInfiniteTransition(label = "timer_blink")
        val a by infinite.animateFloat(
            initialValue = 1f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(tween(450, easing = LinearEasing), RepeatMode.Reverse),
            label = "blink_alpha"
        )
        a
    } else 1f

    val timerColor = when {
        isCritical -> AppleRed
        isWarning -> AppleOrange
        else -> AppleBlue
    }

    val letters = listOf("A", "B", "C", "D")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Exam HUD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = timerColor.copy(alpha = 0.16f),
                    modifier = Modifier.alpha(blinkAlpha)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Kalan Süre",
                            tint = timerColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = DateAndScoringUtils.formatCountdown(exam.remainingSec),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = timerColor
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = extra.cardSurface,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showGridSheet = true }
                        .testTag("exam_grid_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = "Soru Haritası",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${exam.currentIndex + 1}/${exam.questions.size}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = AppleRed.copy(alpha = 0.14f),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showFinishDialog = true }
                        .testTag("exam_finish_top_btn")
                ) {
                    Text(
                        text = "Bitir",
                        style = MaterialTheme.typography.labelLarge,
                        color = AppleRed,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            // Question Body
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AppleCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PillBadge(
                                text = currentQuestion.ders.label,
                                color = dersAccentColor(currentQuestion.ders)
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (isFlagged) AppleOrange.copy(alpha = 0.18f) else extra.subtleSurface,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onToggleFlag(currentQuestion.id) }
                                    .testTag("exam_flag_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isFlagged) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Sonra Bak",
                                        tint = if (isFlagged) AppleOrange else extra.mutedText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Sonra Bak",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isFlagged) AppleOrange else extra.mutedText
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${exam.currentIndex + 1}. ${currentQuestion.metin}",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                        )
                        currentQuestion.gorsel?.let { img ->
                            Spacer(modifier = Modifier.height(12.dp))
                            QuestionImageView(
                                imageData = img,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                onClick = { fullscreenImage = img }
                            )
                        }
                    }
                }

                // 4 Selectable Options (NO right/wrong reveal during exam)
                items(currentQuestion.siklar.indices.toList()) { idx ->
                    val isPicked = selectedOpt == idx
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isPicked) AppleBlue.copy(alpha = 0.14f) else extra.cardSurface,
                        border = if (isPicked) BorderStroke(1.5.dp, AppleBlue) else null,
                        shadowElevation = if (extra.isDark) 0.dp else 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectAnswer(currentQuestion.id, idx) }
                            .testTag("exam_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isPicked) AppleBlue else extra.subtleSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letters.getOrElse(idx) { "" },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isPicked) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = currentQuestion.siklar[idx],
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Prev / Next row
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppleSecondaryButton(
                            text = "Önceki",
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            onClick = { onJumpToQuestion(exam.currentIndex - 1) },
                            modifier = Modifier.weight(1f)
                        )
                        if (exam.currentIndex + 1 < exam.questions.size) {
                            ApplePrimaryButton(
                                text = "Sonraki",
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                onClick = { onJumpToQuestion(exam.currentIndex + 1) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            ApplePrimaryButton(
                                text = "Sınavı Bitir",
                                containerColor = AppleGreen,
                                onClick = { showFinishDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGridSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGridSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = extra.cardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(text = "Soru Haritası", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    LegendDot(AppleBlue, "Cevaplanan (${exam.answers.size})")
                    LegendDot(AppleOrange, "Sonra Bak (${exam.flaggedIds.size})")
                    LegendDot(extra.mutedText, "Boş ($emptyCount)")
                }
                Spacer(modifier = Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                ) {
                    items(exam.questions.size) { idx ->
                        val q = exam.questions[idx]
                        val answered = exam.answers.containsKey(q.id)
                        val flagged = q.id in exam.flaggedIds
                        val isCurrent = idx == exam.currentIndex

                        val cellBg = when {
                            flagged -> AppleOrange
                            answered -> AppleBlue
                            else -> extra.subtleSurface
                        }
                        val cellFg = if (flagged || answered) Color.White else MaterialTheme.colorScheme.onSurface

                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(cellBg)
                                .then(
                                    if (isCurrent) Modifier.padding(2.dp) else Modifier
                                )
                                .clickable {
                                    onJumpToQuestion(idx)
                                    showGridSheet = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = cellFg
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Sınavı Bitir") },
            text = {
                Text(
                    buildString {
                        append("Sınavı tamamlamak istediğinize emin misiniz?\n\n")
                        append("• Cevaplanan: ${exam.answers.size}\n")
                        append("• Boş bırakılan: $emptyCount\n")
                        if (exam.flaggedIds.isNotEmpty()) {
                            append("• İşaretlenen (Sonra Bak): ${exam.flaggedIds.size}")
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFinishDialog = false
                        onFinishExam()
                    },
                    modifier = Modifier.testTag("confirm_finish_exam_btn")
                ) {
                    Text("Evet, Bitir", color = AppleBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text("Devam Et")
                }
            }
        )
    }

    fullscreenImage?.let { img ->
        FullscreenImageDialog(imageData = img, onDismiss = { fullscreenImage = null })
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ExamResultView(
    result: SinavSonucu,
    onClose: () -> Unit,
    onRetry: () -> Unit
) {
    val extra = LocalEhliyetimColors.current
    val passed = result.puan >= 70
    var showReviewWrong by remember { mutableStateOf(false) }

    if (showReviewWrong) {
        BackHandler { showReviewWrong = false }
        WrongAnswersReviewView(
            result = result,
            onBack = { showReviewWrong = false }
        )
        return
    }

    val wrongOrEmptyCount = result.detaylar.count { it.secilen == null || it.secilen != it.dogru }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // Green celebratory confetti overlay when passed (>= 70)
        if (passed) {
            ConfettiOverlay(modifier = Modifier.fillMaxSize())
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background((if (passed) AppleGreen else AppleRed).copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (passed) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (passed) AppleGreen else AppleRed,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (passed) "GEÇTİNİZ" else "KALDINIZ",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (passed) AppleGreen else AppleRed
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${result.puan} / 100 Puan",
                            style = MaterialTheme.typography.displaySmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Süre: ${DateAndScoringUtils.formatCountdown(result.sureSn)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExamStatPill("Doğru", "${result.dogru}", AppleGreen, Modifier.weight(1f))
                            ExamStatPill("Yanlış", "${result.yanlis}", AppleRed, Modifier.weight(1f))
                            ExamStatPill("Boş", "${result.bos}", extra.mutedText, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Per-subject Breakdown Table
            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Ders Bazında Dağılım", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Ders", style = MaterialTheme.typography.labelMedium, color = extra.mutedText, modifier = Modifier.weight(1.8f))
                        Text("Doğru", style = MaterialTheme.typography.labelMedium, color = AppleGreen, textAlign = TextAlign.Center, modifier = Modifier.weight(0.7f))
                        Text("Yanlış", style = MaterialTheme.typography.labelMedium, color = AppleRed, textAlign = TextAlign.Center, modifier = Modifier.weight(0.7f))
                        Text("Boş", style = MaterialTheme.typography.labelMedium, color = extra.mutedText, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Ders.entries.forEach { ders ->
                        val skor = result.dersDagilimi[ders]
                        if (skor != null && skor.toplam > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ders.shortLabel,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    modifier = Modifier.weight(1.8f)
                                )
                                Text("${skor.dogru}", color = AppleGreen, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.7f))
                                Text("${skor.yanlis}", color = AppleRed, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.7f))
                                Text("${skor.bos}", color = extra.mutedText, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                            }
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (wrongOrEmptyCount > 0) {
                        ApplePrimaryButton(
                            text = "Yanlışları İncele ($wrongOrEmptyCount)",
                            containerColor = AppleOrange,
                            onClick = { showReviewWrong = true },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "review_wrong_answers_btn"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AppleSecondaryButton(
                            text = "Yeni Sınav",
                            onClick = onRetry,
                            modifier = Modifier.weight(1f)
                        )
                        ApplePrimaryButton(
                            text = "Tamam",
                            onClick = onClose,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WrongAnswersReviewView(
    result: SinavSonucu,
    onBack: () -> Unit
) {
    val extra = LocalEhliyetimColors.current
    val missed = remember(result) {
        result.detaylar.filter { it.secilen == null || it.secilen != it.dogru }
    }
    val letters = listOf("A", "B", "C", "D")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = extra.cardSurface,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onBack)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri",
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Yanlış ve Boş Sorular (${missed.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            items(missed) { item ->
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    PillBadge(text = item.ders.label, color = dersAccentColor(item.ders))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.soruMetni,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val yourAnswerText = item.secilen?.let { idx ->
                        "${letters.getOrElse(idx) { "" }}) ${item.siklar.getOrElse(idx) { "" }}"
                    } ?: "Boş bırakıldı"
                    val correctText = "${letters.getOrElse(item.dogru) { "" }}) ${item.siklar.getOrElse(item.dogru) { "" }}"

                    Text(
                        text = "Senin Cevabın: $yourAnswerText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleRed
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Doğru Cevap: $correctText",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = AppleGreen
                    )
                    if (item.aciklama.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.aciklama,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                    }
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val xFraction: Float,
    val speed: Float,
    val phase: Float,
    val widthDp: Float,
    val color: Color
)

@Composable
private fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val palette = listOf(AppleGreen, Color(0xFF30D158), AppleBlue, AppleTeal, Color(0xFFFFD60A))
    val pieces = remember {
        val rng = Random(42)
        List(44) {
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                speed = 0.35f + rng.nextFloat() * 0.65f,
                phase = rng.nextFloat(),
                widthDp = 6f + rng.nextFloat() * 6f,
                color = palette[it % palette.size]
            )
        }
    }
    val infinite = rememberInfiniteTransition(label = "confetti")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "confetti_t"
    )

    Canvas(modifier = modifier) {
        pieces.forEach { p ->
            val yFrac = (p.phase + progress * p.speed) % 1f
            val x = p.xFraction * size.width + sin((yFrac * 10f + p.phase * 6f).toDouble()).toFloat() * 24f
            val y = yFrac * size.height
            val w = p.widthDp.dp.toPx()
            rotate(degrees = yFrac * 360f + p.phase * 180f, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = 0.85f * (1f - yFrac * 0.5f)),
                    topLeft = Offset(x, y),
                    size = Size(w, w * 0.55f)
                )
            }
        }
    }
}
