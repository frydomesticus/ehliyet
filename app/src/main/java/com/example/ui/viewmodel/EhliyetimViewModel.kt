package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.DefaultParts
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsRepository
import com.example.data.model.AppSettings
import com.example.data.model.AracModeli
import com.example.data.model.AracTipi
import com.example.data.model.BulkImportResult
import com.example.data.model.Cevap
import com.example.data.model.Ders
import com.example.data.model.HingeConfig
import com.example.data.model.Parca
import com.example.data.model.ParcaKategori
import com.example.data.model.SinavSonucu
import com.example.data.model.Soru
import com.example.data.model.ThemeMode
import com.example.data.repository.EhliyetimRepository
import com.example.ui.components.AppTab
import com.example.utils.DateAndScoringUtils
import com.example.utils.FeedbackHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PracticeMode(val label: String, val subtitle: String) {
    SUBJECT_PRACTICE("Ders Pratiği", "Seçili dersteki tüm soruları sırayla çöz"),
    WRONG_ANSWERS("Yanlışlarım", "En az bir kez yanlış yaptığın sorular"),
    FAVORITES("Favorilerim", "Yıldızlayarak kaydettiğin sorular"),
    UNSOLVED("Hiç Çözülmeyenler", "Henüz hiç yanıtlamadığın yeni sorular"),
    RANDOM_10("Rastgele 10", "Hızlı tekrar için karışık 10 soru")
}

data class PracticeSessionState(
    val title: String,
    val questions: List<Soru>,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val isFinished: Boolean = false
)

data class ActiveExamState(
    val questions: List<Soru>,
    val currentIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(),
    val flaggedIds: Set<String> = emptySet(),
    val totalDurationSec: Int,
    val remainingSec: Int,
    val shortfallNotice: String? = null
)

data class PartQuizState(
    val targetPartIds: List<String>,
    val currentIndex: Int = 0,
    val score: Int = 0,
    val answeredCount: Int = 0,
    val lastFeedback: String? = null,
    val lastCorrect: Boolean? = null,
    val isFinished: Boolean = false
) {
    val currentTargetPart: Parca?
        get() = targetPartIds.getOrNull(currentIndex)?.let { DefaultParts.byId[it] }
}

data class GarageUiState(
    val selectedModelId: String = EhliyetimRepository.DEFAULT_PROCEDURAL_MODEL_ID,
    val availableMeshes: List<String> = emptyList(),
    val selectedMeshName: String? = null,
    val selectedCategoryFilter: ParcaKategori? = null,
    val explodePercent: Float = 0f,
    val isExploded: Boolean = false,
    val isXrayMode: Boolean = false,
    val openHingeMeshes: Set<String> = emptySet(),
    val activeCameraPreset: String = "front_iso",
    val cameraTriggerCounter: Int = 0,
    val isImportingModel: Boolean = false,
    val importProgress: Float = 0f,
    val partQuiz: PartQuizState? = null,
    val sceneFlashEvent: SceneFlashEvent? = null
)

data class SceneFlashEvent(
    val id: Long,
    val meshName: String,
    val colorHex: String,
    val durationMs: Int
)

data class ToastMessage(
    val text: String,
    val isError: Boolean = false
)

data class SubjectProgress(
    val ders: Ders,
    val totalQuestions: Int,
    val correctUnique: Int,
    val attemptedUnique: Int
) {
    val progressFraction: Float
        get() = if (totalQuestions == 0) 0f else (correctUnique.toFloat() / totalQuestions.toFloat()).coerceIn(0f, 1f)
}

data class HomeStats(
    val overallAccuracyPercent: Int = 0,
    val totalAttempts: Int = 0,
    val subjectProgress: List<SubjectProgress> = emptyList(),
    val streakInfo: DateAndScoringUtils.StreakInfo = DateAndScoringUtils.StreakInfo(0, List(7) { false }),
    val recentExams: List<SinavSonucu> = emptyList()
)

class EhliyetimViewModel(application: Application) : AndroidViewModel(application) {

    val repository = EhliyetimRepository(application, AppDatabase.getInstance(application))
    private val settingsRepository = SettingsRepository(application)
    private val feedbackHelper = FeedbackHelper(application)

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    val sorular: StateFlow<List<Soru>> = repository.sorularFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val cevaplar: StateFlow<List<Cevap>> = repository.cevaplarFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val sinavlar: StateFlow<List<SinavSonucu>> = repository.sinavSonuclariFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val modeller: StateFlow<List<AracModeli>> = repository.aracModelleriFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings()
    )

    val homeStats: StateFlow<HomeStats> = combine(sorular, cevaplar, sinavlar) { qs, ans, exams ->
        val totalAttempts = ans.size
        val correctAttempts = ans.count { it.dogruMu }
        val overallAccuracy = if (totalAttempts == 0) 0 else ((correctAttempts * 100f) / totalAttempts).toInt()

        val answersByQ = ans.groupBy { it.soruId }
        val progress = Ders.entries.map { ders ->
            val dQuestions = qs.filter { it.ders == ders }
            val attempted = dQuestions.count { answersByQ.containsKey(it.id) }
            val correctUnique = dQuestions.count { q -> answersByQ[q.id]?.any { it.dogruMu } == true }
            SubjectProgress(
                ders = ders,
                totalQuestions = dQuestions.size,
                correctUnique = correctUnique,
                attemptedUnique = attempted
            )
        }

        HomeStats(
            overallAccuracyPercent = overallAccuracy,
            totalAttempts = totalAttempts,
            subjectProgress = progress,
            streakInfo = DateAndScoringUtils.computeStreak(ans, exams),
            recentExams = exams.take(5)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeStats())

    private val _practiceSession = MutableStateFlow<PracticeSessionState?>(null)
    val practiceSession: StateFlow<PracticeSessionState?> = _practiceSession.asStateFlow()

    private val _activeExam = MutableStateFlow<ActiveExamState?>(null)
    val activeExam: StateFlow<ActiveExamState?> = _activeExam.asStateFlow()

    private val _latestExamResult = MutableStateFlow<SinavSonucu?>(null)
    val latestExamResult: StateFlow<SinavSonucu?> = _latestExamResult.asStateFlow()

    private val _garageState = MutableStateFlow(GarageUiState())
    val garageState: StateFlow<GarageUiState> = _garageState.asStateFlow()

    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()

    private var timerJob: Job? = null
    private var toastJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun showToast(message: String, isError: Boolean = false) {
        toastJob?.cancel()
        _toast.value = ToastMessage(message, isError)
        toastJob = viewModelScope.launch {
            delay(3200L)
            _toast.value = null
        }
    }

    // --- PRACTICE ---
    fun startQuickStart() {
        val pool = sorular.value.shuffled().take(10)
        if (pool.isEmpty()) {
            showToast("Soru bankasında henüz soru yok.", isError = true)
            return
        }
        _practiceSession.value = PracticeSessionState(title = "Hızlı Başla (10 Soru)", questions = pool)
        _selectedTab.value = AppTab.QUESTIONS
    }

    fun startSubjectQuickPractice(ders: Ders) {
        val pool = sorular.value.filter { it.ders == ders }.shuffled()
        if (pool.isEmpty()) {
            showToast("${ders.label} dersinde henüz soru yok.", isError = true)
            return
        }
        _practiceSession.value = PracticeSessionState(title = ders.label, questions = pool)
        _selectedTab.value = AppTab.QUESTIONS
    }

    fun startPractice(mode: PracticeMode, subjectFilter: Ders?) {
        val all = sorular.value
        val filtered = if (subjectFilter == null) all else all.filter { it.ders == subjectFilter }
        val ans = cevaplar.value

        val wrongIds = ans.filter { !it.dogruMu }.map { it.soruId }.toSet()
        val answeredIds = ans.map { it.soruId }.toSet()

        val list = when (mode) {
            PracticeMode.SUBJECT_PRACTICE -> filtered
            PracticeMode.WRONG_ANSWERS -> filtered.filter { it.id in wrongIds }
            PracticeMode.FAVORITES -> filtered.filter { it.favori }
            PracticeMode.UNSOLVED -> filtered.filter { it.id !in answeredIds }
            PracticeMode.RANDOM_10 -> filtered.shuffled().take(10)
        }

        if (list.isEmpty()) {
            val emptyReason = when (mode) {
                PracticeMode.WRONG_ANSWERS -> "Yanlış yapılan soru bulunmuyor."
                PracticeMode.FAVORITES -> "Favorilere eklenmiş soru bulunmuyor."
                PracticeMode.UNSOLVED -> "Bu filtrede çözülmemiş soru kalmadı."
                else -> "Bu filtrede gösterilecek soru bulunamadı."
            }
            showToast(emptyReason)
            return
        }

        val prefix = subjectFilter?.shortLabel?.let { "$it • " } ?: ""
        _practiceSession.value = PracticeSessionState(
            title = "$prefix${mode.label}",
            questions = list
        )
    }

    fun answerPracticeQuestion(optionIndex: Int) {
        val current = _practiceSession.value ?: return
        if (current.selectedOption != null || current.isFinished) return
        val q = current.questions.getOrNull(current.currentIndex) ?: return
        val isCorrect = optionIndex == q.dogru

        val curSettings = settings.value
        feedbackHelper.triggerAnswerFeedback(
            isCorrect = isCorrect,
            vibrate = curSettings.vibrationEnabled,
            playSound = curSettings.soundEnabled
        )

        viewModelScope.launch {
            repository.recordCevap(q.id, optionIndex, isCorrect)
        }

        _practiceSession.value = current.copy(
            selectedOption = optionIndex,
            correctCount = current.correctCount + if (isCorrect) 1 else 0,
            wrongCount = current.wrongCount + if (!isCorrect) 1 else 0
        )
    }

    fun nextPracticeQuestion() {
        val current = _practiceSession.value ?: return
        if (current.currentIndex + 1 >= current.questions.size) {
            _practiceSession.value = current.copy(isFinished = true)
        } else {
            _practiceSession.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOption = null
            )
        }
    }

    fun closePracticeSession() {
        _practiceSession.value = null
    }

    fun toggleFavorite(soru: Soru) {
        val next = !soru.favori
        viewModelScope.launch {
            repository.toggleFavori(soru.id, next)
        }
        // Keep active practice session synchronized
        _practiceSession.update { session ->
            session?.copy(
                questions = session.questions.map { if (it.id == soru.id) it.copy(favori = next) else it }
            )
        }
    }

    fun saveQuestion(soru: Soru, isNew: Boolean) {
        viewModelScope.launch {
            repository.upsertSoru(soru)
            showToast(if (isNew) "Yeni soru eklendi." else "Soru güncellendi.")
        }
    }

    fun deleteQuestion(soruId: String) {
        viewModelScope.launch {
            repository.deleteSoru(soruId)
            showToast("Soru silindi.")
        }
    }

    fun importQuestionsBulk(rawJson: String, onDone: (BulkImportResult) -> Unit) {
        viewModelScope.launch {
            val res = repository.bulkImportQuestions(rawJson)
            onDone(res)
            if (res.addedCount > 0) {
                showToast("${res.addedCount} soru eklendi${if (res.skippedDuplicates > 0) ", ${res.skippedDuplicates} tekrar atlandı" else ""}.")
            } else if (res.errors.isNotEmpty()) {
                showToast("İçe aktarmada ${res.errors.size} hata bulundu.", isError = true)
            } else if (res.skippedDuplicates > 0) {
                showToast("Tüm sorular zaten mevcut (${res.skippedDuplicates} tekrar atlandı).")
            }
        }
    }

    // --- EXAM SIMULATION ---
    fun startExam() {
        val cfg = settings.value
        val generated = DateAndScoringUtils.generateExam(sorular.value, cfg.examQuestionCount)
        if (generated.questions.isEmpty()) {
            showToast("Sınav başlatmak için en az 1 soru ekleyin.", isError = true)
            return
        }
        val durationSec = cfg.examDurationMin * 60
        _latestExamResult.value = null
        _activeExam.value = ActiveExamState(
            questions = generated.questions,
            currentIndex = 0,
            answers = emptyMap(),
            flaggedIds = emptySet(),
            totalDurationSec = durationSec,
            remainingSec = durationSec,
            shortfallNotice = generated.shortfallNotice
        )
        generated.shortfallNotice?.let { showToast(it) }
        startExamTimer()
    }

    private fun startExamTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val exam = _activeExam.value ?: break
                val nextRem = exam.remainingSec - 1
                if (nextRem <= 0) {
                    _activeExam.value = exam.copy(remainingSec = 0)
                    finishExam(autoSubmitted = true)
                    break
                } else {
                    _activeExam.value = exam.copy(remainingSec = nextRem)
                }
            }
        }
    }

    fun selectExamAnswer(questionId: String, optionIndex: Int) {
        _activeExam.update { exam ->
            exam?.copy(answers = exam.answers + (questionId to optionIndex))
        }
    }

    fun toggleExamFlag(questionId: String) {
        _activeExam.update { exam ->
            if (exam == null) null
            else {
                val next = if (questionId in exam.flaggedIds) exam.flaggedIds - questionId else exam.flaggedIds + questionId
                exam.copy(flaggedIds = next)
            }
        }
    }

    fun jumpToExamQuestion(index: Int) {
        _activeExam.update { exam ->
            if (exam == null) null
            else exam.copy(currentIndex = index.coerceIn(0, exam.questions.lastIndex.coerceAtLeast(0)))
        }
    }

    fun finishExam(autoSubmitted: Boolean = false) {
        timerJob?.cancel()
        val exam = _activeExam.value ?: return
        val elapsed = (exam.totalDurationSec - exam.remainingSec).coerceAtLeast(1)
        val result = DateAndScoringUtils.evaluateExam(exam.questions, exam.answers, elapsed)

        viewModelScope.launch {
            repository.saveSinavSonucu(result)
            // Also record individual answers for stats & wrong-answers tracking
            exam.questions.forEach { q ->
                val sel = exam.answers[q.id]
                if (sel != null) {
                    repository.recordCevap(q.id, sel, sel == q.dogru)
                }
            }
        }
        _activeExam.value = null
        _latestExamResult.value = result
        if (autoSubmitted) {
            showToast("Süre doldu! Sınav otomatik olarak tamamlandı.")
        }
    }

    fun dismissExamResult() {
        _latestExamResult.value = null
    }

    fun inspectSavedExamResult(result: SinavSonucu) {
        _latestExamResult.value = result
        _selectedTab.value = AppTab.EXAM
    }

    // --- 3D GARAGE ---
    fun selectGarageModel(modelId: String) {
        _garageState.update {
            it.copy(
                selectedModelId = modelId,
                selectedMeshName = null,
                availableMeshes = emptyList(),
                openHingeMeshes = emptySet(),
                explodePercent = 0f,
                isExploded = false,
                partQuiz = null
            )
        }
    }

    fun onSceneMeshesLoaded(meshes: List<String>) {
        _garageState.update { it.copy(availableMeshes = meshes) }
    }

    fun onSceneMeshTapped(meshName: String?) {
        val state = _garageState.value
        val activeModel = modeller.value.firstOrNull { it.id == state.selectedModelId } ?: modeller.value.firstOrNull()

        // If Part Quiz is running, evaluate hit!
        val quiz = state.partQuiz
        if (quiz != null && !quiz.isFinished && meshName != null && activeModel != null) {
            val targetPart = quiz.currentTargetPart ?: return
            val tappedPartId = activeModel.parcaEslesmeleri[meshName]
            val isCorrect = tappedPartId == targetPart.id

            val curSettings = settings.value
            feedbackHelper.triggerAnswerFeedback(isCorrect, curSettings.vibrationEnabled, curSettings.soundEnabled)

            if (isCorrect) {
                _garageState.update {
                    it.copy(
                        sceneFlashEvent = SceneFlashEvent(System.currentTimeMillis(), meshName, "#34C759", 900),
                        partQuiz = quiz.copy(
                            score = quiz.score + 1,
                            answeredCount = quiz.answeredCount + 1,
                            lastFeedback = "Doğru! ${targetPart.ad} bulundu.",
                            lastCorrect = true
                        )
                    )
                }
                advancePartQuizAfterDelay(1000L)
            } else {
                // Find the correct mesh to reveal in green for 2 seconds
                val correctMesh = activeModel.parcaEslesmeleri.entries
                    .firstOrNull { it.value == targetPart.id }?.key
                _garageState.update {
                    it.copy(
                        sceneFlashEvent = SceneFlashEvent(System.currentTimeMillis(), meshName, "#FF3B30", 800),
                        partQuiz = quiz.copy(
                            answeredCount = quiz.answeredCount + 1,
                            lastFeedback = "Yanlış parça! Doğru parça (${targetPart.ad}) yeşille gösteriliyor.",
                            lastCorrect = false
                        )
                    )
                }
                if (correctMesh != null) {
                    viewModelScope.launch {
                        delay(350L)
                        _garageState.update {
                            it.copy(
                                sceneFlashEvent = SceneFlashEvent(System.currentTimeMillis(), correctMesh, "#34C759", 2000)
                            )
                        }
                    }
                }
                advancePartQuizAfterDelay(2300L)
            }
            return
        }

        // Normal inspect mode
        if (meshName == null) {
            _garageState.update { it.copy(selectedMeshName = null) }
            return
        }

        // If tapped mesh is configured as a hinge, also toggle its hinge smoothly if user isn't purely inspecting
        _garageState.update { it.copy(selectedMeshName = meshName) }
    }

    private fun advancePartQuizAfterDelay(delayMs: Long) {
        viewModelScope.launch {
            delay(delayMs)
            _garageState.update { state ->
                val quiz = state.partQuiz ?: return@update state
                val nextIndex = quiz.currentIndex + 1
                if (nextIndex >= quiz.targetPartIds.size) {
                    state.copy(partQuiz = quiz.copy(isFinished = true, lastFeedback = null))
                } else {
                    state.copy(
                        partQuiz = quiz.copy(
                            currentIndex = nextIndex,
                            lastFeedback = null,
                            lastCorrect = null
                        )
                    )
                }
            }
        }
    }

    fun setGarageCameraPreset(preset: String) {
        _garageState.update {
            it.copy(
                activeCameraPreset = preset,
                cameraTriggerCounter = it.cameraTriggerCounter + 1
            )
        }
    }

    fun setGarageCategoryFilter(category: ParcaKategori?) {
        _garageState.update {
            it.copy(selectedCategoryFilter = if (it.selectedCategoryFilter == category) null else category)
        }
    }

    fun setGarageExplode(percent: Float) {
        val clamped = percent.coerceIn(0f, 100f)
        _garageState.update {
            it.copy(explodePercent = clamped, isExploded = clamped > 1f)
        }
    }

    fun toggleGarageExplode() {
        _garageState.update {
            val nextExploded = !it.isExploded
            it.copy(
                isExploded = nextExploded,
                explodePercent = if (nextExploded) 65f else 0f
            )
        }
    }

    fun toggleGarageXray() {
        _garageState.update { it.copy(isXrayMode = !it.isXrayMode) }
    }

    fun toggleHingeOpen(meshName: String) {
        _garageState.update { state ->
            val next = if (meshName in state.openHingeMeshes) {
                state.openHingeMeshes - meshName
            } else {
                state.openHingeMeshes + meshName
            }
            state.copy(openHingeMeshes = next)
        }
    }

    fun toggleAllHinges(model: AracModeli) {
        val allHingeMeshes = model.menteseAyarlari.keys
        if (allHingeMeshes.isEmpty()) {
            showToast("Bu modelde henüz kapı/kaput menteşesi tanımlı değil.")
            return
        }
        _garageState.update { state ->
            val anyOpen = allHingeMeshes.any { it in state.openHingeMeshes }
            state.copy(openHingeMeshes = if (anyOpen) emptySet() else allHingeMeshes)
        }
    }

    fun assignPartToMesh(model: AracModeli, meshName: String, partId: String?) {
        viewModelScope.launch {
            repository.updateModelPartMapping(model, meshName, partId)
            val label = partId?.let { DefaultParts.byId[it]?.ad }
            showToast(if (label != null) "$meshName → $label eşleştirildi." else "$meshName eşleşmesi kaldırıldı.")
        }
    }

    fun saveMeshHinge(model: AracModeli, meshName: String, config: HingeConfig?) {
        viewModelScope.launch {
            repository.updateModelHinge(model, meshName, config)
            showToast(if (config != null) "$meshName için menteşe kaydedildi." else "$meshName menteşesi kaldırıldı.")
        }
    }

    fun startPartQuiz(model: AracModeli) {
        val distinctAssignedParts = model.parcaEslesmeleri.values
            .distinct()
            .filter { DefaultParts.byId.containsKey(it) }
            .shuffled()
            .take(10)

        if (distinctAssignedParts.isEmpty()) {
            showToast("Parça Quiz için bu modelde en az 1 parça eşleştirilmiş olmalıdır.", isError = true)
            return
        }
        _garageState.update {
            it.copy(
                selectedMeshName = null,
                selectedCategoryFilter = null,
                partQuiz = PartQuizState(targetPartIds = distinctAssignedParts)
            )
        }
    }

    fun stopPartQuiz() {
        _garageState.update { it.copy(partQuiz = null) }
    }

    fun importVehicleModel(uri: Uri, name: String, tip: AracTipi, onComplete: () -> Unit) {
        viewModelScope.launch {
            _garageState.update { it.copy(isImportingModel = true, importProgress = 0.05f) }
            val result = repository.importGlbModel(uri, name, tip) { progress ->
                _garageState.update { it.copy(importProgress = progress) }
            }
            _garageState.update { it.copy(isImportingModel = false, importProgress = 0f) }
            result.onSuccess { model ->
                selectGarageModel(model.id)
                val sizeMb = model.dosyaBoyutu / (1024.0 * 1024.0)
                if (sizeMb > 50.0) {
                    showToast("Uyarı: Model %.1f MB (50 MB üzeri). Performans düşebilir.".format(sizeMb))
                } else {
                    showToast("${model.ad} garaja eklendi.")
                }
                onComplete()
            }.onFailure { err ->
                showToast("Model yüklenemedi: ${err.message ?: "Bilinmeyen hata"}", isError = true)
            }
        }
    }

    fun deleteVehicleModel(model: AracModeli) {
        if (model.isProceduralDefault) {
            showToast("Dahili araç modeli silinemez.")
            return
        }
        viewModelScope.launch {
            repository.deleteModel(model)
            selectGarageModel(EhliyetimRepository.DEFAULT_PROCEDURAL_MODEL_ID)
            showToast("${model.ad} silindi.")
        }
    }

    // --- SETTINGS & BACKUP ---
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setVibrationEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    }

    fun setExamDurationMin(minutes: Int) {
        viewModelScope.launch { settingsRepository.setExamDurationMin(minutes) }
    }

    fun setExamQuestionCount(count: Int) {
        viewModelScope.launch { settingsRepository.setExamQuestionCount(count) }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val json = repository.exportBackupJson()
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("Hedef dosyaya yazılamadı.")
            }.onSuccess {
                showToast("Yedekleme dosyası kaydedildi (3D model dosyaları hariç).")
            }.onFailure {
                showToast("Yedekleme başarısız: ${it.message}", isError = true)
            }
        }
    }

    fun restoreBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val raw = runCatching {
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Dosya okunamadı.")
            }
            raw.onFailure {
                showToast("Dosya okunamadı: ${it.message}", isError = true)
                return@launch
            }
            val result = repository.restoreBackupJson(raw.getOrThrow())
            result.onSuccess { msg ->
                showToast(msg)
            }.onFailure { err ->
                showToast("Geri yükleme hatası: ${err.message}", isError = true)
            }
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
            _latestExamResult.value = null
            showToast("Tüm çalışma ve sınav ilerlemesi sıfırlandı.")
        }
    }
}
