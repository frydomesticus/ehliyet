package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Ders
import com.example.data.model.SinavSonucu
import com.example.ui.components.AppleCard
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillBadge
import com.example.ui.components.dersAccentColor
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.AppleRed
import com.example.ui.theme.AppleTeal
import com.example.ui.theme.LocalEhliyetimColors
import com.example.ui.viewmodel.HomeStats
import com.example.ui.viewmodel.SubjectProgress
import com.example.utils.DateAndScoringUtils

@Composable
fun HomeScreen(
    stats: HomeStats,
    onQuickStart: () -> Unit,
    onSubjectClick: (Ders) -> Unit,
    onStartFirstExam: () -> Unit,
    onOpenExamResult: (SinavSonucu) -> Unit,
    onOpenGarage: () -> Unit
) {
    val extra = LocalEhliyetimColors.current
    val todayFormatted = remember { DateAndScoringUtils.formatTodayTurkish() }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting Header
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = todayFormatted,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Merhaba 👋",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }

            // Hero Overall Accuracy Ring Card + Quick Start
            item {
                HeroAccuracyCard(
                    accuracyPercent = stats.overallAccuracyPercent,
                    totalAttempts = stats.totalAttempts,
                    onQuickStart = onQuickStart
                )
            }

            // 2x2 Subject Progress Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Ders İlerlemesi",
                        style = MaterialTheme.typography.titleLarge
                    )
                    val rows = stats.subjectProgress.chunked(2)
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { sp ->
                                SubjectProgressCard(
                                    progress = sp,
                                    onClick = { onSubjectClick(sp.ders) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Streak Card
            item {
                StreakCard(
                    streakDays = stats.streakInfo.currentStreakDays,
                    weekActive = stats.streakInfo.weekDaysActive
                )
            }

            // 3D Garage Spotlight Banner
            item {
                AppleCard(
                    onClick = onOpenGarage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_garage_shortcut")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(AppleBlue, AppleTeal))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = "3D Garaj",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "3D Garaj ile Parçaları Keşfet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Motor, fren, röntgen ve patlatılmış görünümle sınav notlarını öğren",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.mutedText
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = extra.mutedText
                        )
                    }
                }
            }

            // Recent Exams Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Son Sınavlar",
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (stats.recentExams.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Rounded.EmojiEvents,
                            title = "Henüz deneme sınavı çözmedin",
                            subtitle = "50 soruluk gerçek e-sınav provasına girerek eksiklerini hemen gör.",
                            actionLabel = "Sınava Başla",
                            onAction = onStartFirstExam
                        )
                    } else {
                        AppleCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            stats.recentExams.forEachIndexed { idx, exam ->
                                RecentExamRow(
                                    exam = exam,
                                    onClick = { onOpenExamResult(exam) }
                                )
                                if (idx < stats.recentExams.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                            .height(0.5.dp)
                                            .background(MaterialTheme.colorScheme.outlineVariant)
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

@Composable
private fun HeroAccuracyCard(
    accuracyPercent: Int,
    totalAttempts: Int,
    onQuickStart: () -> Unit
) {
    val extra = LocalEhliyetimColors.current
    val animatedSweep by animateFloatAsState(
        targetValue = (accuracyPercent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "accuracy_ring"
    )
    val trackColor = extra.subtleSurface
    val ringColor = when {
        accuracyPercent >= 70 -> AppleGreen
        accuracyPercent >= 45 -> AppleOrange
        totalAttempts == 0 -> AppleBlue
        else -> AppleRed
    }

    AppleCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(124.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val strokeWidth = 13.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    if (animatedSweep > 0.5f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(AppleBlue, ringColor, ringColor)
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%$accuracyPercent",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Başarı",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (totalAttempts == 0) "Hazırlığa Başla" else "Genel Başarı Oranın",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (totalAttempts == 0) {
                        "İlk 10 soruluk hızlı testle seviyeni ölç."
                    } else {
                        "Toplam $totalAttempts cevap kaydedildi. Hedef en az %70!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.mutedText
                )
                Spacer(modifier = Modifier.height(14.dp))
                ApplePrimaryButton(
                    text = "Hızlı Başla",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onQuickStart,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_quick_start_btn"
                )
            }
        }
    }
}

@Composable
private fun SubjectProgressCard(
    progress: SubjectProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalEhliyetimColors.current
    val accent = dersAccentColor(progress.ders)
    val icon: ImageVector = when (progress.ders) {
        Ders.ILKYARDIM -> Icons.Rounded.LocalHospital
        Ders.TRAFIK -> Icons.Rounded.Traffic
        Ders.MOTOR -> Icons.Rounded.Build
        Ders.ADAP -> Icons.Rounded.Handshake
    }

    AppleCard(
        onClick = onClick,
        modifier = modifier.testTag("subject_card_${progress.ders.key}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = progress.ders.label,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = "${progress.correctUnique}/${progress.totalQuestions}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = progress.ders.label,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress.progressFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = accent,
            trackColor = extra.subtleSurface
        )
    }
}

@Composable
private fun StreakCard(
    streakDays: Int,
    weekActive: List<Boolean>
) {
    val extra = LocalEhliyetimColors.current
    val dayLabels = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

    AppleCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AppleOrange.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = "Çalışma Serisi",
                        tint = AppleOrange,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Çalışma Serisi",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (streakDays == 0) "Bugün bir soru çözerek seriyi başlat" else "Harika gidiyorsun!",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                }
            }
            Text(
                text = "$streakDays gün",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = AppleOrange
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dayLabels.forEachIndexed { idx, label ->
                val active = weekActive.getOrElse(idx) { false }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (active) AppleOrange else extra.subtleSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (active) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) MaterialTheme.colorScheme.onSurface else extra.mutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentExamRow(
    exam: SinavSonucu,
    onClick: () -> Unit
) {
    val extra = LocalEhliyetimColors.current
    val passed = exam.puan >= 70

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${exam.puan} Puan",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${DateAndScoringUtils.formatShortDateTime(exam.tarih)} • ${exam.dogru}D ${exam.yanlis}Y ${exam.bos}B",
                style = MaterialTheme.typography.bodySmall,
                color = extra.mutedText
            )
        }
        PillBadge(
            text = if (passed) "Geçti" else "Kaldı",
            color = if (passed) AppleGreen else AppleRed
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Detay",
            tint = extra.mutedText,
            modifier = Modifier.size(20.dp)
        )
    }
}
