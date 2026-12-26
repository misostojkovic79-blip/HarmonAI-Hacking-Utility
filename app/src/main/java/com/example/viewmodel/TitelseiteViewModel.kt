package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeneratedFrontPageCopy
import com.example.data.ai.HeadlineAiService
import com.example.data.local.AppDatabase
import com.example.data.model.FrontPageDocument
import com.example.data.model.HeadlineFontStyle
import com.example.data.model.HeroLayoutStyle
import com.example.data.model.ImageAspectOption
import com.example.data.model.PaperTemplate
import com.example.data.model.PresetFactory
import com.example.data.model.SecondaryBadge
import com.example.data.model.SecondaryStory
import com.example.data.repository.FrontPageRepository
import com.example.util.ImageStorageHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "TitelseiteViewModel"

enum class EditTarget {
    MASTHEAD,
    TICKER,
    HERO_STORY,
    HERO_STYLE,
    SECONDARY_0,
    SECONDARY_1,
    SECONDARY_2
}

sealed interface UiMessage {
    data class Toast(val text: String) : UiMessage
}

sealed interface AiHeadlineUiState {
    data object Idle : AiHeadlineUiState
    data object Loading : AiHeadlineUiState
    data class Success(val copy: GeneratedFrontPageCopy) : AiHeadlineUiState
    data class Error(val message: String) : AiHeadlineUiState
}

class TitelseiteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FrontPageRepository =
        FrontPageRepository(AppDatabase.getInstance(application).frontPageDao())

    private val aiService = HeadlineAiService()

    private val _document = MutableStateFlow(PresetFactory.blickDefault())
    val document: StateFlow<FrontPageDocument> = _document.asStateFlow()

    val savedDrafts: StateFlow<List<FrontPageDocument>> = repository.savedFrontPages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _activeEditTarget = MutableStateFlow<EditTarget?>(null)
    val activeEditTarget: StateFlow<EditTarget?> = _activeEditTarget.asStateFlow()

    private val _showArticleReader = MutableStateFlow(false)
    val showArticleReader: StateFlow<Boolean> = _showArticleReader.asStateFlow()

    private val _showAiSheet = MutableStateFlow(false)
    val showAiSheet: StateFlow<Boolean> = _showAiSheet.asStateFlow()

    private val _aiState = MutableStateFlow<AiHeadlineUiState>(AiHeadlineUiState.Idle)
    val aiState: StateFlow<AiHeadlineUiState> = _aiState.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _messages = MutableSharedFlow<UiMessage>()
    val messages = _messages.asSharedFlow()

    fun openEditTarget(target: EditTarget) {
        _activeEditTarget.value = target
    }

    fun dismissEditTarget() {
        _activeEditTarget.value = null
    }

    fun openArticleReader() {
        _showArticleReader.value = true
    }

    fun dismissArticleReader() {
        _showArticleReader.value = false
    }

    fun openAiSheet() {
        _showAiSheet.value = true
    }

    fun dismissAiSheet() {
        _showAiSheet.value = false
    }

    fun generateAiHeadline(topic: String, style: PaperTemplate, extraSensational: Boolean) {
        viewModelScope.launch {
            _aiState.value = AiHeadlineUiState.Loading
            try {
                val result = aiService.generateHeadline(
                    topic = topic,
                    style = style,
                    extraSensational = extraSensational,
                    mastheadTitle = _document.value.mastheadTitle
                )
                _aiState.value = AiHeadlineUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI headline generation timed out", e)
                _aiState.value = AiHeadlineUiState.Error(
                    "Zeitüberschreitung bei der KI-Anfrage. Bitte versuche es erneut."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI headline generation failed", e)
                _aiState.value = AiHeadlineUiState.Error(
                    e.localizedMessage ?: "KI-Schlagzeile konnte nicht erstellt werden."
                )
            }
        }
    }

    fun applyGeneratedHeadline(copy: GeneratedFrontPageCopy, targetStyle: PaperTemplate) {
        _document.update { current ->
            val styled = if (current.template != targetStyle) {
                PresetFactory.switchTemplate(current, targetStyle)
            } else {
                current
            }
            styled.copy(
                heroKicker = copy.kicker,
                heroKickerAlert = targetStyle == PaperTemplate.BLICK,
                heroHeadline = copy.headline,
                heroLead = copy.lead,
                heroBody = copy.body.ifBlank { styled.heroBody },
                heroBadge = copy.badge,
                heroTimestamp = "gerade eben",
                tickerEnabled = if (copy.tickerText.isNotBlank()) true else styled.tickerEnabled,
                tickerText = copy.tickerText.ifBlank { styled.tickerText }
            )
        }
        _showAiSheet.value = false
        emitToast("KI-Schlagzeile auf Titelseite übernommen")
    }

    fun switchTemplate(template: PaperTemplate) {
        _document.update { current -> PresetFactory.switchTemplate(current, template) }
    }

    fun loadNewPreset(template: PaperTemplate) {
        _document.value = when (template) {
            PaperTemplate.BLICK -> PresetFactory.blickDefault()
            PaperTemplate.TWENTY_MIN -> PresetFactory.twentyMinDefault()
        }
        emitToast("Neue Vorlage geladen: ${template.label}")
    }

    fun loadDraft(draft: FrontPageDocument) {
        _document.value = draft
        emitToast("Entwurf geladen")
    }

    fun updateMasthead(
        mastheadTitle: String = _document.value.mastheadTitle,
        badgeText: String = _document.value.badgeText,
        editionSubtitle: String = _document.value.editionSubtitle,
        dateLine: String = _document.value.dateLine,
        weatherText: String = _document.value.weatherText,
        navTabsCsv: String = _document.value.navTabsCsv,
        accentHex: String = _document.value.accentHex,
        darkEdition: Boolean = _document.value.darkEdition,
        showSatireBadge: Boolean = _document.value.showSatireBadge,
        satireBadgeText: String = _document.value.satireBadgeText
    ) {
        _document.update {
            it.copy(
                mastheadTitle = mastheadTitle,
                badgeText = badgeText,
                editionSubtitle = editionSubtitle,
                dateLine = dateLine,
                weatherText = weatherText,
                navTabsCsv = navTabsCsv,
                accentHex = accentHex,
                darkEdition = darkEdition,
                showSatireBadge = showSatireBadge,
                satireBadgeText = satireBadgeText
            )
        }
    }

    fun updateTicker(enabled: Boolean, label: String, text: String) {
        _document.update {
            it.copy(
                tickerEnabled = enabled,
                tickerLabel = label,
                tickerText = text
            )
        }
    }

    fun updateHeroStory(
        kicker: String = _document.value.heroKicker,
        kickerAlert: Boolean = _document.value.heroKickerAlert,
        badge: SecondaryBadge = _document.value.heroBadge,
        headline: String = _document.value.heroHeadline,
        lead: String = _document.value.heroLead,
        body: String = _document.value.heroBody,
        author: String = _document.value.heroAuthor,
        timestamp: String = _document.value.heroTimestamp,
        comments: Int = _document.value.heroComments,
        imageCredit: String = _document.value.heroImageCredit,
        imageSource: String = _document.value.heroImageSource
    ) {
        _document.update {
            it.copy(
                heroKicker = kicker,
                heroKickerAlert = kickerAlert,
                heroBadge = badge,
                heroHeadline = headline,
                heroLead = lead,
                heroBody = body,
                heroAuthor = author,
                heroTimestamp = timestamp,
                heroComments = comments.coerceAtLeast(0),
                heroImageCredit = imageCredit,
                heroImageSource = imageSource
            )
        }
    }

    fun updateDesign(
        fontStyle: HeadlineFontStyle = _document.value.headlineFont,
        headlineScale: Float = _document.value.headlineScale,
        uppercase: Boolean = _document.value.headlineUppercase,
        heroLayoutStyle: HeroLayoutStyle = _document.value.heroLayoutStyle,
        imageAspect: ImageAspectOption = _document.value.imageAspect,
        roundedCorners: Boolean = _document.value.roundedCorners
    ) {
        _document.update {
            it.copy(
                headlineFont = fontStyle,
                headlineScale = headlineScale.coerceIn(0.8f, 1.35f),
                headlineUppercase = uppercase,
                heroLayoutStyle = heroLayoutStyle,
                imageAspect = imageAspect,
                roundedCorners = roundedCorners
            )
        }
    }

    fun updateSecondaryStory(index: Int, transform: (SecondaryStory) -> SecondaryStory) {
        _document.update { doc ->
            val updatedList = doc.secondaryStories.mapIndexed { i, story ->
                if (i == index) transform(story) else story
            }
            doc.copy(secondaryStories = updatedList)
        }
    }

    fun updateMostRead(index: Int, title: String) {
        _document.update { doc ->
            val updated = doc.mostReadTitles.toMutableList()
            if (index in updated.indices) {
                updated[index] = title
            }
            doc.copy(mostReadTitles = updated)
        }
    }

    fun pickImageForHero(uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val stored = ImageStorageHelper.persistPickedImage(getApplication(), uri)
            _isBusy.value = false
            if (stored != null) {
                _document.update { it.copy(heroImageSource = stored) }
                emitToast("Titelbild aktualisiert")
            } else {
                emitToast("Bild konnte nicht geladen werden")
            }
        }
    }

    fun pickImageForSecondary(index: Int, uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val stored = ImageStorageHelper.persistPickedImage(getApplication(), uri)
            _isBusy.value = false
            if (stored != null) {
                updateSecondaryStory(index) { it.copy(imageSource = stored) }
                emitToast("Foto übernommen")
            } else {
                emitToast("Bild konnte nicht geladen werden")
            }
        }
    }

    fun saveCurrentDraft() {
        viewModelScope.launch {
            val savedId = repository.save(_document.value)
            _document.update { it.copy(id = savedId, updatedAt = System.currentTimeMillis()) }
            emitToast("Entwurf lokal gespeichert")
        }
    }

    fun duplicateDraft(draft: FrontPageDocument) {
        viewModelScope.launch {
            repository.duplicate(draft)
            emitToast("Entwurf dupliziert")
        }
    }

    fun deleteDraft(draft: FrontPageDocument) {
        viewModelScope.launch {
            repository.deleteById(draft.id)
            if (_document.value.id == draft.id) {
                _document.update { it.copy(id = 0L) }
            }
            emitToast("Entwurf gelöscht")
        }
    }

    fun emitToast(text: String) {
        viewModelScope.launch {
            _messages.emit(UiMessage.Toast(text))
        }
    }
}
