package com.thecourt.game.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thecourt.game.core.SoundController
import com.thecourt.game.core.SoundEffect
import com.thecourt.game.data.local.CaseEntity
import com.thecourt.game.data.repository.CourtRepository
import com.thecourt.game.data.repository.GameSettings
import com.thecourt.game.data.repository.SettingsRepository
import com.thecourt.game.data.repository.VerdictResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MainViewModel @Inject constructor(
    private val courtRepository: CourtRepository,
    private val settingsRepository: SettingsRepository,
    private val soundController: SoundController
) : ViewModel() {
    val settings: StateFlow<GameSettings> = settingsRepository.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        GameSettings()
    )

    val cases = courtRepository.observeCases().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val playerState = courtRepository.observePlayerState().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val achievements = courtRepository.observeAchievements().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val saveSlots = courtRepository.observeSaveSlots().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val selectedCaseId = MutableStateFlow(1)
    val selectedCase: StateFlow<CaseEntity?> = selectedCaseId.flatMapLatest { courtRepository.observeCase(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val verdictResult = MutableStateFlow<VerdictResult?>(null)

    init {
        viewModelScope.launch(Dispatchers.IO) { courtRepository.ensureSeeded() }
        viewModelScope.launch { settings.collect { soundController.setMusic(it.musicEnabled) } }
    }

    fun evidence(caseId: Int) = courtRepository.observeEvidence(caseId)
    fun suspects(caseId: Int) = courtRepository.observeSuspects(caseId)
    fun witnesses(caseId: Int) = courtRepository.observeWitnesses(caseId)
    fun dialogues(caseId: Int) = courtRepository.observeDialogues(caseId)
    fun connections(caseId: Int) = courtRepository.observeConnections(caseId)
    fun latestVerdict(caseId: Int) = courtRepository.observeLatestVerdict(caseId)

    fun selectCase(caseId: Int) {
        selectedCaseId.value = caseId
    }

    fun openCase(caseId: Int) {
        viewModelScope.launch(Dispatchers.IO) { courtRepository.openCase(caseId) }
        play(SoundEffect.Door)
    }

    fun collectEvidence(id: String) {
        viewModelScope.launch(Dispatchers.IO) { courtRepository.collectEvidence(id) }
        play(SoundEffect.Evidence)
    }

    fun analyzeEvidence(id: String) {
        viewModelScope.launch(Dispatchers.IO) { courtRepository.analyzeEvidence(id) }
        play(SoundEffect.Radio)
    }

    fun addConnection(caseId: Int, from: String, to: String, reasoning: String) {
        viewModelScope.launch(Dispatchers.IO) { courtRepository.addConnection(caseId, from, to, reasoning) }
        play(SoundEffect.Typing)
    }

    fun submitVerdict(caseId: Int, verdictType: String, suspectId: String, motive: String, weapon: String, timeline: String) {
        viewModelScope.launch(Dispatchers.IO) {
            verdictResult.value = courtRepository.submitVerdict(caseId, verdictType, suspectId, motive, weapon, timeline)
        }
        play(SoundEffect.Radio)
    }

    fun save(slot: Int) {
        viewModelScope.launch(Dispatchers.IO) { courtRepository.manualSave(slot) }
        play(SoundEffect.Typing)
    }

    fun setMusic(value: Boolean) = viewModelScope.launch { settingsRepository.setMusic(value) }
    fun setSound(value: Boolean) = viewModelScope.launch { settingsRepository.setSound(value) }
    fun setBrightness(value: Float) = viewModelScope.launch { settingsRepository.setBrightness(value) }
    fun setGraphics(value: String) = viewModelScope.launch { settingsRepository.setGraphics(value) }
    fun setAccessibility(value: Boolean) = viewModelScope.launch { settingsRepository.setAccessibility(value) }
    fun setNotifications(value: Boolean) = viewModelScope.launch { settingsRepository.setNotifications(value) }
    fun setDarkMode(value: Boolean) = viewModelScope.launch { settingsRepository.setDarkMode(value) }
    fun setMaterialYou(value: Boolean) = viewModelScope.launch { settingsRepository.setMaterialYou(value) }

    fun play(effect: SoundEffect) = soundController.play(effect, settings.value.soundEnabled)

    fun releaseAudio() = soundController.release()
}
