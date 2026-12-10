package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.DefaultParts
import com.example.data.model.AracModeli
import com.example.data.model.AracTipi
import com.example.data.model.HingeConfig
import com.example.data.model.ParcaKategori
import com.example.ui.components.AppleCard
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.PillBadge
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.AppleRed
import com.example.ui.theme.LocalEhliyetimColors
import com.example.ui.viewmodel.GarageUiState
import com.example.ui.viewmodel.PartQuizState
import java.io.File
import kotlin.math.roundToInt

@Composable
fun GarageScreen(
    modeller: List<AracModeli>,
    modelsDir: File,
    garageState: GarageUiState,
    onSelectModel: (String) -> Unit,
    onMeshesLoaded: (List<String>) -> Unit,
    onMeshTapped: (String?) -> Unit,
    onCameraPreset: (String) -> Unit,
    onCategoryFilter: (ParcaKategori?) -> Unit,
    onExplodeChange: (Float) -> Unit,
    onToggleExplode: () -> Unit,
    onToggleXray: () -> Unit,
    onToggleAllHinges: (AracModeli) -> Unit,
    onToggleSingleHinge: (String) -> Unit,
    onAssignPart: (AracModeli, String, String?) -> Unit,
    onSaveHinge: (AracModeli, String, HingeConfig?) -> Unit,
    onStartPartQuiz: (AracModeli) -> Unit,
    onStopPartQuiz: () -> Unit,
    onImportModel: (Uri, String, AracTipi, () -> Unit) -> Unit,
    onDeleteModel: (AracModeli) -> Unit,
    onModelError: (String) -> Unit
) {
    val activeModel = remember(modeller, garageState.selectedModelId) {
        modeller.firstOrNull { it.id == garageState.selectedModelId } ?: modeller.firstOrNull()
    }

    var showAddModelSheet by remember { mutableStateOf(false) }
    var showMeshMappingSheet by remember { mutableStateOf(false) }
    var mappingPreselectedMesh by remember { mutableStateOf<String?>(null) }
    var hingeDialogMesh by remember { mutableStateOf<String?>(null) }
    var showDeleteModelConfirm by remember { mutableStateOf(false) }

    val selectedMesh = garageState.selectedMeshName
    val selectedPart = remember(selectedMesh, activeModel?.parcaEslesmeleri) {
        if (selectedMesh == null || activeModel == null) null
        else activeModel.parcaEslesmeleri[selectedMesh]?.let { DefaultParts.byId[it] }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Fullscreen 3D WebGL Studio Viewport (extends behind floating tab bar)
        Garage3DWebView(
            activeModel = activeModel,
            modelsDir = modelsDir,
            garageState = garageState,
            onMeshesLoaded = onMeshesLoaded,
            onMeshTapped = onMeshTapped,
            onModelError = onModelError,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Top Floating Studio Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (garageState.partQuiz != null) {
                PartQuizTopHud(
                    quiz = garageState.partQuiz,
                    onStop = onStopPartQuiz,
                    onReplay = { activeModel?.let(onStartPartQuiz) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                // Model Selector Capsules + Add Model Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    modeller.forEach { m ->
                        val isSelected = m.id == activeModel?.id
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) AppleBlue else Color(0xBB161A24),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onSelectModel(m.id) }
                                .testTag("garage_model_pill_${m.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = m.ad,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    color = Color.White
                                )
                                if (isSelected && !m.isProceduralDefault) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Modeli Sil",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { showDeleteModelConfirm = true }
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC1C2434),
                        border = BorderStroke(1.dp, AppleBlue.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showAddModelSheet = true }
                            .testTag("garage_add_model_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Model Ekle",
                                tint = AppleBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Model Ekle",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = Color.White
                            )
                        }
                    }
                }

                // Camera Presets Row (Ön, Arka, Yan, Üst, Motor)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf(
                        "front" to "Ön",
                        "back" to "Arka",
                        "side" to "Yan",
                        "top" to "Üst",
                        "engine" to "Motor"
                    )
                    presets.forEach { (key, label) ->
                        val active = garageState.activeCameraPreset == key
                        Surface(
                            shape = CircleShape,
                            color = if (active) Color.White else Color(0x99121620),
                            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onCameraPreset(key) }
                                .testTag("camera_preset_$key")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (active) Color.Black else Color.White,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Category Filter Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val categories: List<ParcaKategori?> = listOf(null) + ParcaKategori.entries
                    categories.forEach { cat ->
                        val selected = garageState.selectedCategoryFilter == cat
                        Surface(
                            shape = CircleShape,
                            color = if (selected) AppleBlue.copy(alpha = 0.9f) else Color(0x88121620),
                            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onCategoryFilter(cat) }
                        ) {
                            Text(
                                text = cat?.label ?: "Tümü",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Bottom Floating Action Dock + Explode Slider + Part Info Sheet (above floating pill tab bar)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp)
                .padding(bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Explode Slider (visible when Explode mode active)
            AnimatedVisibility(
                visible = garageState.isExploded && garageState.partQuiz == null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xCC141822),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Patlat %${garageState.explodePercent.roundToInt()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.width(78.dp)
                        )
                        Slider(
                            value = garageState.explodePercent,
                            onValueChange = onExplodeChange,
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = AppleBlue,
                                activeTrackColor = AppleBlue
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Selected Part Info Bottom Card
            AnimatedVisibility(
                visible = selectedMesh != null && garageState.partQuiz == null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                if (selectedMesh != null && activeModel != null) {
                    PartInfoBottomCard(
                        meshName = selectedMesh,
                        part = selectedPart,
                        hingeConfig = activeModel.menteseAyarlari[selectedMesh],
                        isHingeOpen = selectedMesh in garageState.openHingeMeshes,
                        onToggleHinge = { onToggleSingleHinge(selectedMesh) },
                        onAssignPartClick = {
                            mappingPreselectedMesh = selectedMesh
                            showMeshMappingSheet = true
                        },
                        onConfigureHingeClick = { hingeDialogMesh = selectedMesh },
                        onClose = { onMeshTapped(null) }
                    )
                }
            }

            // Main Interactive Tool Bar (hidden during active part info sheet to keep viewport spacious)
            if (selectedMesh == null && garageState.partQuiz == null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xCC141822),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        GarageToolChip(
                            icon = Icons.Rounded.ListAlt,
                            label = "Parçalar",
                            active = false,
                            onClick = {
                                mappingPreselectedMesh = null
                                showMeshMappingSheet = true
                            },
                            testTag = "garage_parts_btn"
                        )
                        GarageToolChip(
                            icon = Icons.Rounded.OpenWith,
                            label = "Patlat",
                            active = garageState.isExploded,
                            onClick = onToggleExplode,
                            testTag = "garage_explode_btn"
                        )
                        GarageToolChip(
                            icon = Icons.Rounded.Visibility,
                            label = "Röntgen",
                            active = garageState.isXrayMode,
                            onClick = onToggleXray,
                            testTag = "garage_xray_btn"
                        )
                        GarageToolChip(
                            icon = Icons.Rounded.DoorFront,
                            label = "Kapılar",
                            active = garageState.openHingeMeshes.isNotEmpty(),
                            onClick = { activeModel?.let(onToggleAllHinges) },
                            testTag = "garage_hinges_btn"
                        )
                        GarageToolChip(
                            icon = Icons.Rounded.Quiz,
                            label = "Quiz",
                            active = false,
                            accent = AppleGreen,
                            onClick = { activeModel?.let(onStartPartQuiz) },
                            testTag = "garage_quiz_btn"
                        )
                    }
                }
            } else if (garageState.partQuiz != null && !garageState.partQuiz.isFinished) {
                // Compact visual helpers during Part Quiz so user can reveal hidden engine/interior parts
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xCC141822),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        GarageToolChip(
                            icon = Icons.Rounded.Visibility,
                            label = "Röntgen",
                            active = garageState.isXrayMode,
                            onClick = onToggleXray,
                            testTag = "quiz_xray_btn"
                        )
                        GarageToolChip(
                            icon = Icons.Rounded.DoorFront,
                            label = "Kapılar",
                            active = garageState.openHingeMeshes.isNotEmpty(),
                            onClick = { activeModel?.let(onToggleAllHinges) },
                            testTag = "quiz_hinges_btn"
                        )
                        GarageToolChip(
                            icon = Icons.Rounded.OpenWith,
                            label = "Patlat",
                            active = garageState.isExploded,
                            onClick = onToggleExplode,
                            testTag = "quiz_explode_btn"
                        )
                    }
                }
            }
        }
    }

    if (showAddModelSheet) {
        AddModelSheet(
            isImporting = garageState.isImportingModel,
            importProgress = garageState.importProgress,
            onDismiss = { showAddModelSheet = false },
            onImportModel = { uri, name, tip ->
                onImportModel(uri, name, tip) { showAddModelSheet = false }
            }
        )
    }

    if (showMeshMappingSheet && activeModel != null) {
        MeshPartMappingSheet(
            model = activeModel,
            meshes = garageState.availableMeshes,
            preselectedMesh = mappingPreselectedMesh,
            onDismiss = {
                showMeshMappingSheet = false
                mappingPreselectedMesh = null
            },
            onFocusMesh = { onMeshTapped(it) },
            onAssignPart = { mesh, partId -> onAssignPart(activeModel, mesh, partId) },
            onOpenHingeConfig = { mesh -> hingeDialogMesh = mesh }
        )
    }

    if (hingeDialogMesh != null && activeModel != null) {
        val target = hingeDialogMesh!!
        HingeConfigDialog(
            meshName = target,
            existing = activeModel.menteseAyarlari[target],
            onDismiss = { hingeDialogMesh = null },
            onSave = { cfg -> onSaveHinge(activeModel, target, cfg) }
        )
    }

    if (showDeleteModelConfirm && activeModel != null) {
        AlertDialog(
            onDismissRequest = { showDeleteModelConfirm = false },
            title = { Text("Modeli Sil") },
            text = { Text("${activeModel.ad} modeli ve parça eşleşmeleri cihazdan silinsin mi?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteModel(activeModel)
                    showDeleteModelConfirm = false
                }) {
                    Text("Sil", color = AppleRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteModelConfirm = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}

@Composable
private fun GarageToolChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    accent: Color = AppleBlue,
    testTag: String
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) accent.copy(alpha = 0.28f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) accent else Color.White,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = if (active) accent else Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun PartQuizTopHud(
    quiz: PartQuizState,
    onStop: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalEhliyetimColors.current
    if (quiz.isFinished) {
        AppleCard(
            modifier = modifier.fillMaxWidth(),
            containerColor = extra.frostedTabBg
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = AppleGreen,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Parça Quiz Tamamlandı!", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Skorun: ${quiz.score} / ${quiz.targetPartIds.size}",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = AppleBlue
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppleSecondaryButton(
                        text = "Kapat",
                        onClick = onStop,
                        modifier = Modifier.weight(1f)
                    )
                    ApplePrimaryButton(
                        text = "Tekrar Oyna",
                        onClick = onReplay,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        return
    }

    val target = quiz.currentTargetPart
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xE0141822),
        border = BorderStroke(1.dp, AppleBlue.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PillBadge(
                    text = "Soru ${quiz.currentIndex + 1} / ${quiz.targetPartIds.size}",
                    color = AppleBlue
                )
                PillBadge(
                    text = "Skor: ${quiz.score}",
                    color = AppleGreen
                )
                IconButton(onClick = onStop, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Quiz'i Bitir",
                        tint = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (target != null) "\"${target.ad}\" parçasını araç üzerinde bul ve dokun!" else "",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                textAlign = TextAlign.Start
            )
            if (target != null) {
                Text(
                    text = "İpucu: ${target.kategori.label} kategorisinde • İç parçalar için Röntgen veya Kaput açabilirsin",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
            quiz.lastFeedback?.let { fb ->
                Spacer(modifier = Modifier.height(8.dp))
                val fbColor = if (quiz.lastCorrect == true) AppleGreen else AppleRed
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = fbColor.copy(alpha = 0.22f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = fb,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = fbColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
