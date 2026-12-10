package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BulkImportResult
import com.example.data.model.Ders
import com.example.data.model.Soru
import com.example.ui.components.AppleCard
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.AppleRed
import com.example.ui.theme.LocalEhliyetimColors
import com.example.utils.JsonCodecs
import java.io.ByteArrayOutputStream
import java.util.UUID

@Composable
fun QuestionImageView(
    imageData: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val bitmap = remember(imageData) { decodeBase64ToBitmap(imageData) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Soru görseli",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        )
    }
}

@Composable
fun FullscreenImageDialog(
    imageData: String,
    onDismiss: () -> Unit
) {
    val bitmap = remember(imageData) { decodeBase64ToBitmap(imageData) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Tam ekran soru görseli",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Kapat",
                    tint = Color.White
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionEditorSheet(
    initialSoru: Soru?,
    onDismiss: () -> Unit,
    onSave: (Soru, Boolean) -> Unit,
    onShowError: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var ders by remember { mutableStateOf(initialSoru?.ders ?: Ders.TRAFIK) }
    var metin by remember { mutableStateOf(initialSoru?.metin ?: "") }
    var gorsel by remember { mutableStateOf(initialSoru?.gorsel) }
    var sikA by remember { mutableStateOf(initialSoru?.siklar?.getOrElse(0) { "" } ?: "") }
    var sikB by remember { mutableStateOf(initialSoru?.siklar?.getOrElse(1) { "" } ?: "") }
    var sikC by remember { mutableStateOf(initialSoru?.siklar?.getOrElse(2) { "" } ?: "") }
    var sikD by remember { mutableStateOf(initialSoru?.siklar?.getOrElse(3) { "" } ?: "") }
    var dogru by remember { mutableIntStateOf(initialSoru?.dogru ?: 0) }
    var aciklama by remember { mutableStateOf(initialSoru?.aciklama ?: "") }

    // Play-policy compliant zero-permission Android Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val encoded = encodeUriToBase64(context, uri)
            if (encoded != null) {
                gorsel = encoded
            } else {
                onShowError("Görsel işlenemedi.")
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LocalEhliyetimColors.current.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initialSoru == null) "Yeni Soru Ekle" else "Soruyu Düzenle",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(text = "Ders", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Ders.entries.forEach { d ->
                    FilterChip(
                        selected = ders == d,
                        onClick = { ders = d },
                        label = { Text(d.shortLabel, maxLines = 1, fontSize = 12.sp) }
                    )
                }
            }

            OutlinedTextField(
                value = metin,
                onValueChange = { metin = it },
                label = { Text("Soru Metni") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_question_text")
            )

            // Image Upload / Preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppleSecondaryButton(
                    text = if (gorsel == null) "Görsel Ekle" else "Görseli Değiştir",
                    icon = Icons.Rounded.AddPhotoAlternate,
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                if (gorsel != null) {
                    IconButton(onClick = { gorsel = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Görseli Kaldır",
                            tint = AppleRed
                        )
                    }
                }
            }

            gorsel?.let { img ->
                QuestionImageView(
                    imageData = img,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
            }

            Text(text = "Şıklar ve Doğru Cevap", style = MaterialTheme.typography.labelLarge)
            val labels = listOf("A", "B", "C", "D")
            val values = listOf(sikA, sikB, sikC, sikD)
            val setters = listOf<(String) -> Unit>(
                { sikA = it },
                { sikB = it },
                { sikC = it },
                { sikD = it }
            )
            labels.forEachIndexed { idx, letter ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = dogru == idx,
                        onClick = { dogru = idx }
                    )
                    OutlinedTextField(
                        value = values[idx],
                        onValueChange = setters[idx],
                        label = { Text("$letter Şıkkı${if (dogru == idx) " (Doğru)" else ""}") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = aciklama,
                onValueChange = { aciklama = it },
                label = { Text("Açıklama (İsteğe bağlı)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))
            ApplePrimaryButton(
                text = if (initialSoru == null) "Soruyu Kaydet" else "Değişiklikleri Kaydet",
                onClick = {
                    val trimmedText = metin.trim()
                    val opts = listOf(sikA.trim(), sikB.trim(), sikC.trim(), sikD.trim())
                    when {
                        trimmedText.length < 5 -> onShowError("Soru metni en az 5 karakter olmalıdır.")
                        opts.any { it.isEmpty() } -> onShowError("Tüm 4 şıkkı doldurmalısınız.")
                        else -> {
                            val soru = Soru(
                                id = initialSoru?.id ?: "q_${UUID.randomUUID().toString().take(8)}",
                                ders = ders,
                                metin = trimmedText,
                                gorsel = gorsel,
                                siklar = opts,
                                dogru = dogru,
                                aciklama = aciklama.trim(),
                                favori = initialSoru?.favori ?: false
                            )
                            onSave(soru, initialSoru == null)
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "editor_save_btn"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulkImportSheet(
    onDismiss: () -> Unit,
    onImport: (String, (BulkImportResult) -> Unit) -> Unit,
    onCopiedTemplate: () -> Unit,
    onShowError: (String) -> Unit
) {
    val context = LocalContext.current
    val extra = LocalEhliyetimColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var jsonText by remember { mutableStateOf("") }
    var lastResult by remember { mutableStateOf<BulkImportResult?>(null) }

    val jsonFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Dosya okunamadı.")
            }.onSuccess { content ->
                jsonText = content
            }.onFailure {
                onShowError("JSON dosyası okunamadı: ${it.message}")
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extra.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Toplu Soru İçe Aktar (JSON)",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "JSON dizisi yapıştırın veya cihazınızdan .json dosyası seçin. Aynı metne sahip mükerrer sorular otomatik atlanır.",
                style = MaterialTheme.typography.bodySmall,
                color = extra.mutedText
            )

            // Sample JSON template box + Copy button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extra.subtleSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Örnek JSON Şablonu",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(
                                        ClipData.newPlainText("Ehliyetim JSON", JsonCodecs.sampleBulkImportJson)
                                    )
                                    onCopiedTemplate()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Şablonu Kopyala",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Kopyala",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = JsonCodecs.sampleBulkImportJson,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        ),
                        maxLines = 8
                    )
                }
            }

            AppleSecondaryButton(
                text = ".json Dosyası Yükle",
                icon = Icons.Rounded.UploadFile,
                onClick = { jsonFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jsonText,
                onValueChange = { jsonText = it },
                label = { Text("JSON İçeriğini Yapıştır") },
                minLines = 5,
                maxLines = 9,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .testTag("bulk_import_textarea")
            )

            ApplePrimaryButton(
                text = "Soruları İçe Aktar",
                onClick = {
                    onImport(jsonText) { res ->
                        lastResult = res
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "bulk_import_submit_btn"
            )

            lastResult?.let { res ->
                AppleCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = extra.subtleSurface
                ) {
                    Text(
                        text = "İçe Aktarım Raporu",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Eklenen: ${res.addedCount} soru",
                        color = AppleGreen,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    if (res.skippedDuplicates > 0) {
                        Text(
                            text = "• Atlanan (aynı metin): ${res.skippedDuplicates} soru",
                            color = AppleOrange,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (res.errors.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Hatalı Satırlar (${res.errors.size}):",
                            color = AppleRed,
                            style = MaterialTheme.typography.labelLarge
                        )
                        res.errors.forEach { err ->
                            Text(
                                text = "• $err",
                                color = AppleRed,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun decodeBase64ToBitmap(data: String): Bitmap? {
    return runCatching {
        val pure = data.substringAfter("base64,", data)
        val bytes = Base64.decode(pure, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
}

private fun encodeUriToBase64(context: Context, uri: Uri): String? {
    return runCatching {
        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null

        // Scale down nicely to keep Room & JSON backup lean
        val maxDim = 960
        val scale = minOf(1f, maxDim.toFloat() / maxOf(rawBitmap.width, rawBitmap.height).toFloat())
        val finalBitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                rawBitmap,
                (rawBitmap.width * scale).toInt().coerceAtLeast(1),
                (rawBitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            rawBitmap
        }
        val out = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
        "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }.getOrNull()
}
