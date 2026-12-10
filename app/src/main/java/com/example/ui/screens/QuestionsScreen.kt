package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FiberNew
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BulkImportResult
import com.example.data.model.Cevap
import com.example.data.model.Ders
import com.example.data.model.Soru
import com.example.ui.components.AppleCard
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillBadge
import com.example.ui.components.dersAccentColor
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.ApplePurple
import com.example.ui.theme.AppleRed
import com.example.ui.theme.LocalEhliyetimColors
import com.example.ui.viewmodel.PracticeMode
import com.example.ui.viewmodel.PracticeSessionState

@Composable
fun QuestionsScreen(
    sorular: List<Soru>,
    cevaplar: List<Cevap>,
    practiceSession: PracticeSessionState?,
    onStartPractice: (PracticeMode, Ders?) -> Unit,
    onAnswerPractice: (Int) -> Unit,
    onNextPractice: () -> Unit,
    onClosePractice: () -> Unit,
    onToggleFavorite: (Soru) -> Unit,
    onSaveQuestion: (Soru, Boolean) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onBulkImport: (String, (BulkImportResult) -> Unit) -> Unit,
    onShowToast: (String, Boolean) -> Unit
) {
    var selectedDers by remember { mutableStateOf<Ders?>(null) }
    var isManageMode by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<Soru?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showBulkImportSheet by remember { mutableStateOf(false) }
    var fullscreenImage by remember { mutableStateOf<String?>(null) }

    // Sub-screen 1: Active Practice Session
    if (practiceSession != null) {
        BackHandler { onClosePractice() }
        PracticeSessionView(
            session = practiceSession,
            onAnswer = onAnswerPractice,
            onNext = onNextPractice,
            onToggleFavorite = onToggleFavorite,
            onClose = onClosePractice,
            onOpenFullscreenImage = { fullscreenImage = it }
        )
    } else if (isManageMode) {
        // Sub-screen 2: Question Bank Management
        BackHandler { isManageMode = false }
        QuestionBankManageView(
            sorular = sorular,
            selectedDers = selectedDers,
            onSelectDers = { selectedDers = it },
            onBack = { isManageMode = false },
            onAddNew = {
                editingQuestion = null
                showCreateSheet = true
            },
            onBulkImportClick = { showBulkImportSheet = true },
            onEdit = {
                editingQuestion = it
                showCreateSheet = true
            },
            onDelete = onDeleteQuestion
        )
    } else {
        // Main Questions Hub
        QuestionsHubView(
            sorular = sorular,
            cevaplar = cevaplar,
            selectedDers = selectedDers,
            onSelectDers = { selectedDers = it },
            onStartPractice = { mode -> onStartPractice(mode, selectedDers) },
            onOpenManage = { isManageMode = true },
            onOpenAddQuestion = {
                editingQuestion = null
                showCreateSheet = true
            },
            onOpenBulkImport = { showBulkImportSheet = true }
        )
    }

    if (showCreateSheet) {
        QuestionEditorSheet(
            initialSoru = editingQuestion,
            onDismiss = {
                showCreateSheet = false
                editingQuestion = null
            },
            onSave = onSaveQuestion,
            onShowError = { onShowToast(it, true) }
        )
    }

    if (showBulkImportSheet) {
        BulkImportSheet(
            onDismiss = { showBulkImportSheet = false },
            onImport = onBulkImport,
            onCopiedTemplate = { onShowToast("Örnek JSON şablonu panoya kopyalandı.", false) },
            onShowError = { onShowToast(it, true) }
        )
    }

    fullscreenImage?.let { img ->
        FullscreenImageDialog(
            imageData = img,
            onDismiss = { fullscreenImage = null }
        )
    }
}

@Composable
private fun SubjectSegmentBar(
    selectedDers: Ders?,
    onSelectDers: (Ders?) -> Unit
) {
    val extra = LocalEhliyetimColors.current
    val options: List<Pair<Ders?, String>> = listOf(
        null to "Tümü",
        Ders.ILKYARDIM to "İlk Yardım",
        Ders.TRAFIK to "Trafik ve Çevre",
        Ders.MOTOR to "Motor ve Araç Tekniği",
        Ders.ADAP to "Trafik Adabı"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (ders, label) ->
            val selected = ders == selectedDers
            Surface(
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.primary else extra.cardSurface,
                border = if (selected) null else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSelectDers(ders) }
                    .testTag("segment_${ders?.key ?: "all"}")
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun QuestionsHubView(
    sorular: List<Soru>,
    cevaplar: List<Cevap>,
    selectedDers: Ders?,
    onSelectDers: (Ders?) -> Unit,
    onStartPractice: (PracticeMode) -> Unit,
    onOpenManage: () -> Unit,
    onOpenAddQuestion: () -> Unit,
    onOpenBulkImport: () -> Unit
) {
    val extra = LocalEhliyetimColors.current
    val filtered = remember(sorular, selectedDers) {
        if (selectedDers == null) sorular else sorular.filter { it.ders == selectedDers }
    }
    val wrongIds = remember(cevaplar) { cevaplar.filter { !it.dogruMu }.map { it.soruId }.toSet() }
    val answeredIds = remember(cevaplar) { cevaplar.map { it.soruId }.toSet() }

    val counts = mapOf(
        PracticeMode.SUBJECT_PRACTICE to filtered.size,
        PracticeMode.WRONG_ANSWERS to filtered.count { it.id in wrongIds },
        PracticeMode.FAVORITES to filtered.count { it.favori },
        PracticeMode.UNSOLVED to filtered.count { it.id !in answeredIds },
        PracticeMode.RANDOM_10 to filtered.size.coerceAtMost(10)
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Sorular", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            text = "${filtered.size} soru hazır",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = extra.cardSurface,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenManage)
                            .testTag("open_question_bank_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryBooks,
                                contentDescription = "Soru Bankası",
                                tint = AppleBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Yönet",
                                style = MaterialTheme.typography.labelLarge,
                                color = AppleBlue
                            )
                        }
                    }
                }
            }

            item {
                SubjectSegmentBar(selectedDers = selectedDers, onSelectDers = onSelectDers)
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.MenuBook,
                        title = "Bu derste henüz soru yok",
                        subtitle = "Yeni soru ekleyebilir veya toplu JSON içe aktarma ile kendi soru bankanı oluşturabilirsin.",
                        actionLabel = "Soru Ekle",
                        onAction = onOpenAddQuestion
                    )
                }
            } else {
                items(PracticeMode.entries) { mode ->
                    val (icon, tint) = when (mode) {
                        PracticeMode.SUBJECT_PRACTICE -> Icons.Rounded.MenuBook to AppleBlue
                        PracticeMode.WRONG_ANSWERS -> Icons.Rounded.ErrorOutline to AppleRed
                        PracticeMode.FAVORITES -> Icons.Rounded.Star to AppleOrange
                        PracticeMode.UNSOLVED -> Icons.Rounded.FiberNew to AppleGreen
                        PracticeMode.RANDOM_10 -> Icons.Rounded.Shuffle to ApplePurple
                    }
                    PracticeModeCard(
                        mode = mode,
                        count = counts[mode] ?: 0,
                        icon = icon,
                        tint = tint,
                        onClick = { onStartPractice(mode) }
                    )
                }
            }

            // Quick Management Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppleSecondaryButton(
                        text = "Soru Ekle",
                        icon = Icons.Rounded.Add,
                        onClick = onOpenAddQuestion,
                        modifier = Modifier.weight(1f),
                        testTag = "questions_add_btn"
                    )
                    AppleSecondaryButton(
                        text = "JSON İçe Aktar",
                        icon = Icons.Rounded.FileUpload,
                        onClick = onOpenBulkImport,
                        modifier = Modifier.weight(1f),
                        testTag = "questions_bulk_import_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeModeCard(
    mode: PracticeMode,
    count: Int,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    val extra = LocalEhliyetimColors.current
    AppleCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("practice_mode_${mode.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = mode.label,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = mode.label, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.mutedText
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            PillBadge(text = "$count", color = tint)
        }
    }
}

@Composable
private fun PracticeSessionView(
    session: PracticeSessionState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onToggleFavorite: (Soru) -> Unit,
    onClose: () -> Unit,
    onOpenFullscreenImage: (String) -> Unit
) {
    val extra = LocalEhliyetimColors.current

    if (session.isFinished) {
        val total = session.questions.size.coerceAtLeast(1)
        val pct = (session.correctCount * 100) / total
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            AppleCard(modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(AppleGreen.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Tamamlandı",
                            tint = AppleGreen,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Pratik Tamamlandı!", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${session.correctCount} Doğru • ${session.wrongCount} Yanlış • %$pct Başarı",
                        style = MaterialTheme.typography.bodyLarge,
                        color = extra.mutedText
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    ApplePrimaryButton(
                        text = "Sorulara Dön",
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        return
    }

    val question = session.questions.getOrNull(session.currentIndex) ?: return
    val progress = (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1).toFloat()
    val optionLetters = listOf("A", "B", "C", "D")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar: Close, 12 / 40, Favorite Star
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("practice_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Kapat"
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${session.currentIndex + 1} / ${session.questions.size}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onToggleFavorite(question) },
                            modifier = Modifier.testTag("practice_favorite_btn")
                        ) {
                            Icon(
                                imageVector = if (question.favori) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Favori",
                                tint = if (question.favori) AppleOrange else extra.mutedText
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = AppleBlue,
                        trackColor = extra.subtleSurface
                    )
                }
            }

            // Question Card
            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    PillBadge(
                        text = question.ders.label,
                        color = dersAccentColor(question.ders)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = question.metin,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                    )
                    question.gorsel?.let { img ->
                        Spacer(modifier = Modifier.height(12.dp))
                        QuestionImageView(
                            imageData = img,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            onClick = { onOpenFullscreenImage(img) }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tam ekran görmek için görsele dokun",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.mutedText
                        )
                    }
                }
            }

            // 4 Option Cards
            items(question.siklar.indices.toList()) { idx ->
                val selected = session.selectedOption
                val isAnswered = selected != null
                val isCorrectOption = idx == question.dogru
                val isPickedWrong = isAnswered && selected == idx && !isCorrectOption

                val borderColor = when {
                    isAnswered && isCorrectOption -> AppleGreen
                    isPickedWrong -> AppleRed
                    else -> Color.Transparent
                }
                val bgColor = when {
                    isAnswered && isCorrectOption -> AppleGreen.copy(alpha = 0.14f)
                    isPickedWrong -> AppleRed.copy(alpha = 0.14f)
                    else -> extra.cardSurface
                }
                val letterBg = when {
                    isAnswered && isCorrectOption -> AppleGreen
                    isPickedWrong -> AppleRed
                    else -> extra.subtleSurface
                }
                val letterFg = when {
                    isAnswered && (isCorrectOption || isPickedWrong) -> Color.White
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bgColor,
                    border = if (borderColor != Color.Transparent) BorderStroke(1.5.dp, borderColor) else null,
                    shadowElevation = if (extra.isDark) 0.dp else 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !isAnswered) { onAnswer(idx) }
                        .testTag("practice_option_$idx")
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
                                .background(letterBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLetters.getOrElse(idx) { "" },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = letterFg
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = question.siklar[idx],
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Explanation Card + Next Button
            item {
                AnimatedVisibility(
                    visible = session.selectedOption != null,
                    enter = expandVertically() + fadeIn()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (question.aciklama.isNotBlank()) {
                            AppleCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = AppleBlue.copy(alpha = if (extra.isDark) 0.18f else 0.08f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = AppleBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Açıklama",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AppleBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = question.aciklama,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        ApplePrimaryButton(
                            text = if (session.currentIndex + 1 == session.questions.size) "Sonucu Gör" else "Sonraki",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = onNext,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "practice_next_btn"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionBankManageView(
    sorular: List<Soru>,
    selectedDers: Ders?,
    onSelectDers: (Ders?) -> Unit,
    onBack: () -> Unit,
    onAddNew: () -> Unit,
    onBulkImportClick: () -> Unit,
    onEdit: (Soru) -> Unit,
    onDelete: (String) -> Unit
) {
    val extra = LocalEhliyetimColors.current
    var query by remember { mutableStateOf("") }
    var deleteCandidate by remember { mutableStateOf<Soru?>(null) }

    val list = remember(sorular, selectedDers, query) {
        sorular.filter { s ->
            (selectedDers == null || s.ders == selectedDers) &&
                (query.isBlank() || s.metin.contains(query, ignoreCase = true) ||
                    s.siklar.any { it.contains(query, ignoreCase = true) })
        }
    }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri"
                        )
                    }
                    Text(
                        text = "Soru Bankası (${list.size})",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onAddNew, modifier = Modifier.testTag("manage_add_btn")) {
                        Icon(Icons.Rounded.Add, contentDescription = "Soru Ekle", tint = AppleBlue)
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Soru veya şık ara...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("question_search_input")
                )
            }

            item {
                SubjectSegmentBar(selectedDers = selectedDers, onSelectDers = onSelectDers)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ApplePrimaryButton(
                        text = "Yeni Soru",
                        icon = Icons.Rounded.Add,
                        onClick = onAddNew,
                        modifier = Modifier.weight(1f)
                    )
                    AppleSecondaryButton(
                        text = "JSON İçe Aktar",
                        icon = Icons.Rounded.FileUpload,
                        onClick = onBulkImportClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (list.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Search,
                        title = "Eşleşen soru bulunamadı",
                        subtitle = "Arama filtresini temizleyebilir veya yeni soru ekleyebilirsiniz.",
                        actionLabel = "Filtreyi Temizle",
                        onAction = {
                            query = ""
                            onSelectDers(null)
                        }
                    )
                }
            } else {
                items(list, key = { it.id }) { soru ->
                    AppleCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PillBadge(
                                text = soru.ders.shortLabel,
                                color = dersAccentColor(soru.ders)
                            )
                            Row {
                                IconButton(onClick = { onEdit(soru) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Düzenle",
                                        tint = AppleBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { deleteCandidate = soru }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Sil",
                                        tint = AppleRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = soru.metin,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Doğru: ${listOf("A", "B", "C", "D").getOrElse(soru.dogru) { "" }}) ${soru.siklar.getOrElse(soru.dogru) { "" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppleGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    deleteCandidate?.let { q ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Soruyu Sil") },
            text = { Text("Bu soruyu soru bankasından kalıcı olarak silmek istiyor musunuz?") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(q.id)
                    deleteCandidate = null
                }) {
                    Text("Sil", color = AppleRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}
