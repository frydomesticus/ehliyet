package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.DefaultParts
import com.example.data.model.AracModeli
import com.example.data.model.AracTipi
import com.example.data.model.HingeConfig
import com.example.data.model.Parca
import com.example.ui.components.AppleCard
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillBadge
import com.example.ui.components.kategoriAccentColor
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.AppleRed
import com.example.ui.theme.LocalEhliyetimColors
import kotlin.math.roundToInt

@Composable
fun PartInfoBottomCard(
    meshName: String,
    part: Parca?,
    hingeConfig: HingeConfig?,
    isHingeOpen: Boolean,
    onToggleHinge: () -> Unit,
    onAssignPartClick: () -> Unit,
    onConfigureHingeClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalEhliyetimColors.current
    AppleCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = extra.frostedTabBg
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (part != null) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = part.ad,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PillBadge(
                                text = part.kategori.label,
                                color = kategoriAccentColor(part.kategori)
                            )
                            Text(
                                text = meshName,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = meshName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Henüz bir araç parçasıyla eşleştirilmedi",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Rounded.Close, contentDescription = "Seçimi Kapat")
            }
        }

        if (part != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = part.aciklama,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AppleBlue.copy(alpha = if (extra.isDark) 0.2f else 0.10f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = AppleBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sınavda Nasıl Sorulur?",
                            style = MaterialTheme.typography.labelLarge,
                            color = AppleBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = part.sinavNotu,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hingeConfig != null) {
                ApplePrimaryButton(
                    text = if (isHingeOpen) "Kapat" else "Aç",
                    icon = Icons.Rounded.DoorFront,
                    containerColor = AppleOrange,
                    onClick = onToggleHinge,
                    modifier = Modifier.weight(1f)
                )
            }
            AppleSecondaryButton(
                text = if (part == null) "Parça Ata" else "Eşleşmeyi Değiştir",
                icon = Icons.Rounded.Link,
                onClick = onAssignPartClick,
                modifier = Modifier.weight(1f)
            )
            if (hingeConfig == null) {
                AppleSecondaryButton(
                    text = "Menteşe",
                    icon = Icons.Rounded.DoorFront,
                    onClick = onConfigureHingeClick,
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddModelSheet(
    isImporting: Boolean,
    importProgress: Float,
    onDismiss: () -> Unit,
    onImportModel: (Uri, String, AracTipi) -> Unit
) {
    val context = LocalContext.current
    val extra = LocalEhliyetimColors.current
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedFileName by remember { mutableStateOf<String?>(null) }
    var pickedSizeBytes by remember { mutableStateOf(0L) }
    var modelName by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(AracTipi.SEDAN) }

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedUri = uri
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val nIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sIdx = c.getColumnIndex(OpenableColumns.SIZE)
                if (c.moveToFirst()) {
                    val fn = if (nIdx >= 0) c.getString(nIdx) else "arac.glb"
                    pickedFileName = fn
                    pickedSizeBytes = if (sIdx >= 0) c.getLong(sIdx) else 0L
                    if (modelName.isBlank()) {
                        modelName = fn.substringBeforeLast('.')
                    }
                }
            }
        }
    }

    val sizeMb = pickedSizeBytes / (1024.0 * 1024.0)
    val isLargeFile = sizeMb > 50.0

    ModalBottomSheet(
        onDismissRequest = { if (!isImporting) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = extra.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "3D Araç Modeli Ekle", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Sketchfab veya cihazınızdan indirdiğiniz .glb / .gltf dosyasını yükleyin. Model otomatik ortalanıp zemine oturtulur.",
                style = MaterialTheme.typography.bodySmall,
                color = extra.mutedText
            )

            AppleSecondaryButton(
                text = pickedFileName ?: ".glb veya .gltf Dosyası Seç",
                icon = Icons.Rounded.UploadFile,
                onClick = { fileLauncher.launch(arrayOf("*/*")) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "pick_glb_file_btn"
            )

            if (pickedUri != null && pickedSizeBytes > 0L) {
                Text(
                    text = "Seçilen dosya boyutu: %.2f MB".format(sizeMb),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isLargeFile) AppleOrange else extra.mutedText
                )
            }

            if (isLargeFile) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppleOrange.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = AppleOrange
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Uyarı: Bu dosya 50 MB üzerinde. Mobil cihazda yüklenme süresi uzayabilir veya kare hızı düşebilir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppleOrange
                        )
                    }
                }
            }

            OutlinedTextField(
                value = modelName,
                onValueChange = { modelName = it },
                label = { Text("Araç Adı") },
                placeholder = { Text("Örn: BMW E46 Sedan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = "Araç Tipi", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AracTipi.entries.forEach { t ->
                    FilterChip(
                        selected = selectedType == t,
                        onClick = { selectedType = t },
                        label = { Text(t.label, fontSize = 11.sp, maxLines = 1) }
                    )
                }
            }

            if (isImporting) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Model kaydediliyor... %${(importProgress * 100).roundToInt()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppleBlue
                    )
                    LinearProgressIndicator(
                        progress = { importProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }
            }

            ApplePrimaryButton(
                text = "Garaja Kaydet",
                enabled = pickedUri != null && !isImporting,
                onClick = {
                    val uri = pickedUri ?: return@ApplePrimaryButton
                    onImportModel(uri, modelName, selectedType)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_glb_model_btn"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeshPartMappingSheet(
    model: AracModeli,
    meshes: List<String>,
    preselectedMesh: String?,
    onDismiss: () -> Unit,
    onFocusMesh: (String) -> Unit,
    onAssignPart: (String, String?) -> Unit,
    onOpenHingeConfig: (String) -> Unit
) {
    val extra = LocalEhliyetimColors.current
    var search by remember { mutableStateOf("") }
    var pickingPartForMesh by remember { mutableStateOf(preselectedMesh) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = extra.cardSurface
    ) {
        if (pickingPartForMesh != null) {
            val targetMesh = pickingPartForMesh!!
            var partQuery by remember { mutableStateOf("") }
            val currentPartId = model.parcaEslesmeleri[targetMesh]
            val filteredParts = remember(partQuery) {
                DefaultParts.all.filter {
                    partQuery.isBlank() ||
                        it.ad.contains(partQuery, ignoreCase = true) ||
                        it.kategori.label.contains(partQuery, ignoreCase = true)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Parça Ata", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Mesh: $targetMesh",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                    }
                    TextButton(onClick = {
                        if (preselectedMesh != null) onDismiss() else pickingPartForMesh = null
                    }) {
                        Text("Geri")
                    }
                }

                OutlinedTextField(
                    value = partQuery,
                    onValueChange = { partQuery = it },
                    placeholder = { Text("48 parça içinde ara...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (currentPartId != null) {
                    TextButton(
                        onClick = {
                            onAssignPart(targetMesh, null)
                            if (preselectedMesh != null) onDismiss() else pickingPartForMesh = null
                        }
                    ) {
                        Text("Mevcut Eşleşmeyi Kaldır", color = AppleRed)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredParts, key = { it.id }) { part ->
                        val isAssigned = part.id == currentPartId
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isAssigned) AppleBlue.copy(alpha = 0.14f) else extra.subtleSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onAssignPart(targetMesh, part.id)
                                    if (preselectedMesh != null) onDismiss() else pickingPartForMesh = null
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = part.ad,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp)
                                    )
                                    Text(
                                        text = part.kategori.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = kategoriAccentColor(part.kategori)
                                    )
                                }
                                if (isAssigned) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Seçili",
                                        tint = AppleBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val filteredMeshes = remember(meshes, search, model.parcaEslesmeleri) {
                meshes.filter { m ->
                    val partName = model.parcaEslesmeleri[m]?.let { DefaultParts.byId[it]?.ad } ?: ""
                    search.isBlank() || m.contains(search, ignoreCase = true) || partName.contains(search, ignoreCase = true)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Model Mesh Listesi (${meshes.size})",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${model.parcaEslesmeleri.size} parça eşleştirildi • ${model.menteseAyarlari.size} menteşe tanımlı",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.mutedText
                )

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Mesh veya parça adı ara...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (filteredMeshes.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Search,
                        title = "Mesh bulunamadı",
                        subtitle = "Farklı bir arama terimi deneyin."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredMeshes, key = { it }) { meshName ->
                            val assignedPart = model.parcaEslesmeleri[meshName]?.let { DefaultParts.byId[it] }
                            val hasHinge = model.menteseAyarlari.containsKey(meshName)

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = extra.subtleSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onFocusMesh(meshName)
                                        onDismiss()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = assignedPart?.ad ?: meshName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (assignedPart != null) "Mesh: $meshName" else "Eşleştirilmemiş mesh",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (assignedPart != null) AppleGreen else extra.mutedText
                                        )
                                    }
                                    IconButton(onClick = { onOpenHingeConfig(meshName) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DoorFront,
                                            contentDescription = "Menteşe Ayarla",
                                            tint = if (hasHinge) AppleOrange else extra.mutedText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    TextButton(onClick = { pickingPartForMesh = meshName }) {
                                        Text(if (assignedPart == null) "Ata" else "Değiştir")
                                    }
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
fun HingeConfigDialog(
    meshName: String,
    existing: HingeConfig?,
    onDismiss: () -> Unit,
    onSave: (HingeConfig?) -> Unit
) {
    var axis by remember { mutableStateOf(existing?.axis ?: "x") }
    var angle by remember { mutableFloatStateOf(existing?.maxAngleDeg ?: 55f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kapı / Kaput Menteşesi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Mesh: $meshName",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalEhliyetimColors.current.mutedText
                )
                Text(text = "Menteşe Ekseni", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("x" to "X (Kaput/Bagaj)", "y" to "Y (Kapı)", "z" to "Z").forEach { (k, label) ->
                        FilterChip(
                            selected = axis == k,
                            onClick = { axis = k },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
                Text(
                    text = "Açılma Açısı: ${angle.roundToInt()}°",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = angle,
                    onValueChange = { angle = it },
                    valueRange = -90f..90f
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(HingeConfig(axis = axis, maxAngleDeg = angle, pivotHint = existing?.pivotHint ?: "auto"))
                onDismiss()
            }) {
                Text("Kaydet", color = AppleBlue, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                if (existing != null) {
                    TextButton(onClick = {
                        onSave(null)
                        onDismiss()
                    }) {
                        Text("Kaldır", color = AppleRed)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("İptal")
                }
            }
        }
    )
}
