package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.ThemeMode
import com.example.ui.components.AppleCard
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleRed
import com.example.ui.theme.LocalEhliyetimColors
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
    totalQuestions: Int,
    totalAnswers: Int,
    totalExams: Int,
    onThemeChange: (ThemeMode) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onExamDurationChange: (Int) -> Unit,
    onExamQuestionCountChange: (Int) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onRestoreBackup: (Uri) -> Unit,
    onResetProgress: () -> Unit
) {
    val extra = LocalEhliyetimColors.current
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) onExportBackup(uri)
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) onRestoreBackup(uri)
    }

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
                    Text(text = "Ayarlar", style = MaterialTheme.typography.headlineLarge)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$totalQuestions soru • $totalAnswers cevap • $totalExams sınav cihazda saklı",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                }
            }

            // Theme Card
            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Görünüm Teması", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extra.subtleSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = settings.themeMode == mode
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) extra.cardSurface else Color.Transparent,
                                    shadowElevation = if (selected) 2.dp else 0.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onThemeChange(mode) }
                                        .testTag("theme_${mode.key}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            color = if (selected) AppleBlue else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Feedback Toggles
            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Geri Bildirim", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = null,
                            tint = AppleBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Titreşim", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "Soru ve parça seçimlerinde dokunsal geri bildirim",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.mutedText
                            )
                        }
                        Switch(
                            checked = settings.vibrationEnabled,
                            onCheckedChange = onVibrationChange,
                            modifier = Modifier.testTag("settings_vibration_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = AppleBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Ses Efektleri", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "Doğru ve yanlış cevaplarda kısa uyarı tonu",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.mutedText
                            )
                        }
                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onSoundChange,
                            modifier = Modifier.testTag("settings_sound_switch")
                        )
                    }
                }
            }

            // Exam Preferences
            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "E-Sınav Tercihleri", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Sınav Süresi", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "${settings.examDurationMin} dakika",
                            style = MaterialTheme.typography.labelLarge,
                            color = AppleBlue
                        )
                    }
                    Slider(
                        value = settings.examDurationMin.toFloat(),
                        onValueChange = { onExamDurationChange((it / 5f).roundToInt() * 5) },
                        valueRange = 10f..90f,
                        steps = 15
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Soru Sayısı", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "${settings.examQuestionCount} soru",
                            style = MaterialTheme.typography.labelLarge,
                            color = AppleBlue
                        )
                    }
                    Slider(
                        value = settings.examQuestionCount.toFloat(),
                        onValueChange = { onExamQuestionCountChange((it / 5f).roundToInt() * 5) },
                        valueRange = 10f..100f,
                        steps = 17
                    )

                    Text(
                        text = "Varsayılan MEB e-sınav standardı: 45 dakika / 50 soru.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                }
            }

            // Backup & Restore Card
            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Yedekleme ve Geri Yükleme", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AppleBlue.copy(alpha = if (extra.isDark) 0.16f else 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = AppleBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tüm sorular, cevap geçmişi, sınav sonuçları ve 3D parça eşleşmeleri tek bir JSON dosyasına kaydedilir. 3D model (.glb/.gltf) dosyaları boyutu nedeniyle yedeğe dahil edilmez.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    ApplePrimaryButton(
                        text = "Yedeği JSON Olarak İndir",
                        icon = Icons.Rounded.Download,
                        onClick = { exportLauncher.launch("ehliyetim_yedek.json") },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_export_backup_btn"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AppleSecondaryButton(
                        text = "JSON Yedeğinden Geri Yükle",
                        icon = Icons.Rounded.Upload,
                        onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_restore_backup_btn"
                    )
                }
            }

            // Reset Progress Card
            item {
                AppleCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = extra.cardSurface
                ) {
                    Text(
                        text = "İlerlemeyi Sıfırla",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppleRed
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tüm cevap geçmişiniz, çalışma seriniz ve sınav sonuçlarınız temizlenir. Soru bankanız korunur.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AppleRed.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, AppleRed.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showResetConfirm = true }
                            .testTag("settings_reset_progress_btn")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                tint = AppleRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "İlerlemeyi Sıfırla",
                                style = MaterialTheme.typography.labelLarge,
                                color = AppleRed
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("İlerlemeyi Sıfırla") },
            text = { Text("Tüm cevap geçmişiniz ve sınav sonuçlarınız kalıcı olarak silinecek. Devam etmek istiyor musunuz?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    modifier = Modifier.testTag("confirm_reset_progress_btn")
                ) {
                    Text("Evet, Sıfırla", color = AppleRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}
