package com.northfield.tonpave.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.tonpave.R
import com.northfield.tonpave.TonPaveApp
import com.northfield.tonpave.data.ai.ScaleTicketParseResult
import com.northfield.tonpave.data.billing.BillingPlanOffer
import com.northfield.tonpave.data.billing.BillingUiState
import com.northfield.tonpave.data.local.AppPreferencesState
import com.northfield.tonpave.data.sync.CloudAuthState
import com.northfield.tonpave.domain.DispatchFormatter
import com.northfield.tonpave.domain.DrivewaySegment
import com.northfield.tonpave.domain.PavementLayerSpec
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingEstimateResult
import com.northfield.tonpave.domain.PavingQuote
import com.northfield.tonpave.domain.PricingAndHaulSpec
import com.northfield.tonpave.domain.QuarryMixPreset
import com.northfield.tonpave.domain.SegmentShape
import com.northfield.tonpave.domain.ThemeModePreference
import com.northfield.tonpave.domain.TruckType
import com.northfield.tonpave.domain.UnitSystem
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

sealed interface TonPaveEffect {
    data class ShowMessage(val message: String) : TonPaveEffect
    data class ShareFile(val uri: Uri, val mimeType: String, val chooserTitle: String) : TonPaveEffect
    data class ShareText(val text: String, val chooserTitle: String) : TonPaveEffect
    data object OpenPaywall : TonPaveEffect
}

data class TonPaveUiState(
    val currentStep: Int = 0,
    val activeQuote: PavingQuote,
    val estimate: PavingEstimateResult,
    val savedQuotes: List<PavingQuote> = emptyList(),
    val quarryMixes: List<QuarryMixPreset> = emptyList(),
    val preferences: AppPreferencesState = AppPreferencesState(),
    val billingState: BillingUiState = BillingUiState(),
    val cloudAuthState: CloudAuthState = CloudAuthState(),
    val aiLoading: Boolean = false,
    val aiResult: ScaleTicketParseResult? = null,
    val aiError: String? = null,
)

class TonPaveViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val app = application as TonPaveApp
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _currentStep = MutableStateFlow(savedStateHandle[KEY_STEP] ?: 0)
    private val _activeQuote = MutableStateFlow(restoreOrCreateInitialQuote())
    private val _aiState = MutableStateFlow(restoreAiState())

    private val _effects = MutableSharedFlow<TonPaveEffect>()
    val effects: SharedFlow<TonPaveEffect> = _effects.asSharedFlow()

    val uiState: StateFlow<TonPaveUiState> = combine(
        _currentStep,
        _activeQuote,
        app.quoteRepository.observeQuotes(),
        app.quoteRepository.observeQuarryMixes(),
        app.preferences.preferencesFlow,
        app.billingManager.state,
        app.cloudSyncRepository.authState,
        _aiState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val step = values[0] as Int

        @Suppress("UNCHECKED_CAST")
        val quote = values[1] as PavingQuote

        @Suppress("UNCHECKED_CAST")
        val saved = values[2] as List<PavingQuote>

        @Suppress("UNCHECKED_CAST")
        val mixes = values[3] as List<QuarryMixPreset>

        @Suppress("UNCHECKED_CAST")
        val prefs = values[4] as AppPreferencesState

        @Suppress("UNCHECKED_CAST")
        val billing = values[5] as BillingUiState

        @Suppress("UNCHECKED_CAST")
        val cloud = values[6] as CloudAuthState

        @Suppress("UNCHECKED_CAST")
        val ai = values[7] as AiScanUiState

        val effectiveQuote = quote.copy(unitSystem = prefs.unitSystem)
        TonPaveUiState(
            currentStep = step,
            activeQuote = effectiveQuote,
            estimate = PavingCalculator.calculate(effectiveQuote),
            savedQuotes = saved,
            quarryMixes = mixes,
            preferences = prefs,
            billingState = billing,
            cloudAuthState = cloud,
            aiLoading = ai.loading,
            aiResult = ai.result,
            aiError = ai.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = run {
            val q = _activeQuote.value
            TonPaveUiState(
                currentStep = _currentStep.value,
                activeQuote = q,
                estimate = PavingCalculator.calculate(q),
            )
        },
    )

    fun setStep(step: Int) {
        val clamped = step.coerceIn(0, 3)
        _currentStep.value = clamped
        savedStateHandle[KEY_STEP] = clamped
    }

    fun handleShortcutAction(action: String?) {
        when (action) {
            ACTION_QUICK_TONNAGE -> setStep(1)
            ACTION_GRAVEL_BASE -> {
                updateLayerSpec { it.copy(subBaseEnabled = true) }
                setStep(1)
            }
            ACTION_NEW_BID -> startNewQuote()
        }
    }

    fun startNewQuote() {
        val fresh = createDefaultQuote()
        updateQuote(fresh)
        setStep(0)
    }

    fun updateProjectInfo(title: String, clientName: String, clientAddress: String) {
        updateQuote(
            _activeQuote.value.copy(
                title = title,
                clientName = clientName,
                clientAddress = clientAddress,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    fun updateLegalNotes(warranty: String, drainage: String) {
        updateQuote(
            _activeQuote.value.copy(
                warrantyNotes = warranty,
                drainageDisclaimer = drainage,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    fun addSegment(shape: SegmentShape) {
        val count = _activeQuote.value.segments.size + 1
        val newSeg = when (shape) {
            SegmentShape.RECTANGLE -> DrivewaySegment(
                id = "seg_${UUID.randomUUID().toString().take(8)}",
                label = "Straight Run #$count",
                shape = SegmentShape.RECTANGLE,
                lengthFt = 36.0,
                widthFt = 16.0,
            )
            SegmentShape.TRAPEZOID_APRON -> DrivewaySegment(
                id = "seg_${UUID.randomUUID().toString().take(8)}",
                label = "Flared Street Apron",
                shape = SegmentShape.TRAPEZOID_APRON,
                lengthFt = 12.0,
                widthFt = 16.0,
                flareWidthFt = 24.0,
                includeSawCutJoint = true,
            )
            SegmentShape.HAMMERHEAD_TURNAROUND -> DrivewaySegment(
                id = "seg_${UUID.randomUUID().toString().take(8)}",
                label = "Hammerhead Turnaround",
                shape = SegmentShape.HAMMERHEAD_TURNAROUND,
                lengthFt = 20.0,
                widthFt = 18.0,
                turnaroundRadiusFt = 14.0,
            )
        }
        updateQuote(
            _activeQuote.value.copy(
                segments = _activeQuote.value.segments + newSeg,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    fun updateSegment(segment: DrivewaySegment) {
        val updated = _activeQuote.value.segments.map {
            if (it.id == segment.id) segment else it
        }
        updateQuote(
            _activeQuote.value.copy(
                segments = updated,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    fun removeSegment(segmentId: String) {
        updateQuote(
            _activeQuote.value.copy(
                segments = _activeQuote.value.segments.filterNot { it.id == segmentId },
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    fun updateLayerSpec(transform: (PavementLayerSpec) -> PavementLayerSpec) {
        updateQuote(
            _activeQuote.value.copy(
                layerSpec = transform(_activeQuote.value.layerSpec),
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    fun updatePricingSpec(transform: (PricingAndHaulSpec) -> PricingAndHaulSpec) {
        updateQuote(
            _activeQuote.value.copy(
                pricingSpec = transform(_activeQuote.value.pricingSpec),
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    fun selectTruckType(type: TruckType) {
        updatePricingSpec { it.copy(selectedTruckType = type) }
    }

    fun applyQuarryMix(preset: QuarryMixPreset) {
        if (preset.materialType == "GRAVEL") {
            updateLayerSpec {
                it.copy(
                    subBaseEnabled = true,
                    gravelDensityLbPerCuFt = preset.densityLbPerCuFt,
                    gravelCompactionSwellPct = preset.swellPct,
                )
            }
            updatePricingSpec { it.copy(gravelRatePerTon = preset.ratePerTon) }
        } else {
            updateLayerSpec {
                it.copy(
                    hmaDensityLbPerCuFt = preset.densityLbPerCuFt,
                    asphaltWasteFactorPct = preset.swellPct,
                )
            }
            updatePricingSpec { it.copy(hmaRatePerTon = preset.ratePerTon) }
        }
        viewModelScope.launch {
            _effects.emit(TonPaveEffect.ShowMessage("Applied ${preset.name}"))
        }
    }

    fun saveCurrentAsCustomMix(name: String) {
        val state = uiState.value
        if (!state.preferences.isPro) {
            viewModelScope.launch { _effects.emit(TonPaveEffect.OpenPaywall) }
            return
        }
        val cleanName = name.trim().ifBlank { "Custom Plant Mix" }
        val mix = QuarryMixPreset(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            materialType = "HMA",
            densityLbPerCuFt = state.activeQuote.layerSpec.hmaDensityLbPerCuFt,
            swellPct = state.activeQuote.layerSpec.asphaltWasteFactorPct,
            ratePerTon = state.activeQuote.pricingSpec.hmaRatePerTon,
            isCustom = true,
        )
        viewModelScope.launch {
            app.quoteRepository.saveCustomMix(mix)
            _effects.emit(TonPaveEffect.ShowMessage("Saved custom mix: $cleanName"))
        }
    }

    fun saveCurrentQuote() {
        viewModelScope.launch {
            val quote = uiState.value.activeQuote.copy(updatedAtEpochMs = System.currentTimeMillis())
            app.quoteRepository.saveQuote(quote)
            _effects.emit(TonPaveEffect.ShowMessage(app.getString(R.string.msg_quote_saved)))
        }
    }

    fun loadQuote(quote: PavingQuote) {
        updateQuote(quote)
        setStep(0)
    }

    fun deleteQuote(quoteId: String) {
        viewModelScope.launch {
            app.quoteRepository.deleteQuote(quoteId)
        }
    }

    fun sharePlainTextDispatch() {
        val state = uiState.value
        val text = DispatchFormatter.buildPlainTextDispatch(
            quote = state.activeQuote,
            estimate = state.estimate,
            contractorCompany = state.preferences.companyName,
        )
        viewModelScope.launch {
            _effects.emit(
                TonPaveEffect.ShareText(
                    text = text,
                    chooserTitle = app.getString(R.string.btn_share_dispatch),
                ),
            )
        }
    }

    fun exportCsvBreakdown() {
        val state = uiState.value
        val csv = DispatchFormatter.buildCsvExport(state.activeQuote, state.estimate)
        viewModelScope.launch {
            val res = app.pdfGenerator.writeCsvToCache(state.activeQuote.id, csv)
            res.fold(
                onSuccess = { uri ->
                    _effects.emit(
                        TonPaveEffect.ShareFile(
                            uri = uri,
                            mimeType = "text/csv",
                            chooserTitle = app.getString(R.string.btn_export_csv),
                        ),
                    )
                },
                onFailure = {
                    _effects.emit(TonPaveEffect.ShowMessage(app.getString(R.string.msg_error_export)))
                },
            )
        }
    }

    fun exportBrandedPdf() {
        val state = uiState.value
        if (!state.preferences.isPro) {
            viewModelScope.launch { _effects.emit(TonPaveEffect.OpenPaywall) }
            return
        }
        viewModelScope.launch {
            val res = app.pdfGenerator.generateProposalPdf(
                quote = state.activeQuote,
                estimate = state.estimate,
                companyName = state.preferences.companyName,
                companyPhone = state.preferences.companyPhone,
                companyLicense = state.preferences.companyLicense,
            )
            res.fold(
                onSuccess = { uri ->
                    _effects.emit(
                        TonPaveEffect.ShareFile(
                            uri = uri,
                            mimeType = "application/pdf",
                            chooserTitle = app.getString(R.string.btn_export_pdf),
                        ),
                    )
                },
                onFailure = {
                    _effects.emit(TonPaveEffect.ShowMessage(app.getString(R.string.msg_error_export)))
                },
            )
        }
    }

    fun parseScaleTicketUri(uri: Uri) {
        viewModelScope.launch {
            updateAiState(AiScanUiState(loading = true))
            val result = app.aiParser.parseUri(uri)
            result.fold(
                onSuccess = { parsed ->
                    updateAiState(AiScanUiState(loading = false, result = parsed))
                },
                onFailure = { err ->
                    updateAiState(AiScanUiState(loading = false, error = err.localizedMessage ?: "Parse error"))
                },
            )
        }
    }

    fun runSampleAiParse() {
        viewModelScope.launch {
            updateAiState(AiScanUiState(loading = true))
            val sample = app.aiParser.parseSamplePreview()
            updateAiState(AiScanUiState(loading = false, result = sample))
        }
    }

    fun applyAiParseResult() {
        val state = uiState.value
        val parsed = _aiState.value.result ?: return
        if (!state.preferences.isPro) {
            viewModelScope.launch { _effects.emit(TonPaveEffect.OpenPaywall) }
            return
        }
        val newSegments = parsed.toDomainSegments()
        val updated = state.activeQuote.copy(
            segments = if (newSegments.isNotEmpty()) newSegments else state.activeQuote.segments,
            layerSpec = state.activeQuote.layerSpec.copy(
                hmaDensityLbPerCuFt = parsed.hmaDensityLbPerCuFt.coerceIn(120.0, 160.0),
                gravelDensityLbPerCuFt = parsed.gravelDensityLbPerCuFt.coerceIn(100.0, 150.0),
            ),
            pricingSpec = state.activeQuote.pricingSpec.copy(
                hmaRatePerTon = parsed.hmaRatePerTon.coerceAtLeast(10.0),
                gravelRatePerTon = parsed.gravelRatePerTon.coerceAtLeast(5.0),
            ),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        updateQuote(updated)
        viewModelScope.launch {
            _effects.emit(TonPaveEffect.ShowMessage("Applied ${parsed.mixName} & segments"))
        }
    }

    fun updateUnitSystem(unitSystem: UnitSystem) {
        viewModelScope.launch { app.preferences.updateUnitSystem(unitSystem) }
    }

    fun updateDynamicColor(enabled: Boolean) {
        viewModelScope.launch { app.preferences.updateDynamicColor(enabled) }
    }

    fun updateThemeMode(mode: ThemeModePreference) {
        viewModelScope.launch { app.preferences.updateThemeMode(mode) }
    }

    fun updateContractorProfile(name: String, phone: String, license: String) {
        viewModelScope.launch { app.preferences.updateContractorProfile(name, phone, license) }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch { app.preferences.setProPreviewEnabled(enabled) }
    }

    fun launchBillingPurchase(activity: Activity, offer: BillingPlanOffer) {
        app.billingManager.launchPurchase(activity, offer)
    }

    fun restorePurchases() {
        app.billingManager.queryActivePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val res = app.cloudSyncRepository.signInWithGoogle(activity)
            res.onFailure {
                _effects.emit(TonPaveEffect.ShowMessage(it.localizedMessage ?: "Sign-in unavailable"))
            }
        }
    }

    fun syncQuotesNow() {
        val state = uiState.value
        if (!state.preferences.isPro) {
            viewModelScope.launch { _effects.emit(TonPaveEffect.OpenPaywall) }
            return
        }
        viewModelScope.launch {
            val allToSync = (state.savedQuotes + state.activeQuote).distinctBy { it.id }
            val res = app.cloudSyncRepository.syncQuotes(allToSync)
            res.fold(
                onSuccess = { count ->
                    _effects.emit(TonPaveEffect.ShowMessage("Synced $count bid(s)"))
                },
                onFailure = { err ->
                    _effects.emit(TonPaveEffect.ShowMessage(err.localizedMessage ?: "Sync unavailable"))
                },
            )
        }
    }

    fun signOut() {
        app.cloudSyncRepository.signOut()
    }

    private fun updateAiState(newState: AiScanUiState) {
        _aiState.value = newState
        savedStateHandle[KEY_AI_RESULT] = newState.result?.let { json.encodeToString(it) }
        savedStateHandle[KEY_AI_ERROR] = newState.error
    }

    private fun restoreAiState(): AiScanUiState {
        val rawResult = savedStateHandle.get<String>(KEY_AI_RESULT)
        val parsed = rawResult?.let {
            runCatching { json.decodeFromString<ScaleTicketParseResult>(it) }.getOrNull()
        }
        val err = savedStateHandle.get<String>(KEY_AI_ERROR)
        return AiScanUiState(loading = false, result = parsed, error = err)
    }

    private fun updateQuote(quote: PavingQuote) {
        _activeQuote.value = quote
        savedStateHandle[KEY_ACTIVE_QUOTE] = json.encodeToString(quote)
    }

    private fun restoreOrCreateInitialQuote(): PavingQuote {
        val raw = savedStateHandle.get<String>(KEY_ACTIVE_QUOTE)
        if (!raw.isNullOrBlank()) {
            val decoded = runCatching { json.decodeFromString<PavingQuote>(raw) }.getOrNull()
            if (decoded != null) return decoded
        }
        return createDefaultQuote()
    }

    private fun createDefaultQuote(): PavingQuote = PavingQuote(
        id = "bid_${UUID.randomUUID().toString().take(8)}",
        title = app.getString(R.string.default_quote_title),
        clientName = "",
        clientAddress = "",
        updatedAtEpochMs = System.currentTimeMillis(),
        unitSystem = UnitSystem.IMPERIAL,
        segments = listOf(
            DrivewaySegment(
                id = "seg_main",
                label = "Main Driveway",
                shape = SegmentShape.RECTANGLE,
                lengthFt = 48.0,
                widthFt = 16.0,
                includeSawCutJoint = false,
            ),
            DrivewaySegment(
                id = "seg_apron",
                label = "Street Bellmouth Apron",
                shape = SegmentShape.TRAPEZOID_APRON,
                lengthFt = 12.0,
                widthFt = 16.0,
                flareWidthFt = 24.0,
                includeSawCutJoint = true,
            ),
        ),
        layerSpec = PavementLayerSpec(),
        pricingSpec = PricingAndHaulSpec(),
        warrantyNotes = app.getString(R.string.default_warranty_notes),
        drainageDisclaimer = app.getString(R.string.default_drainage_disclaimer),
    )

    private data class AiScanUiState(
        val loading: Boolean = false,
        val result: ScaleTicketParseResult? = null,
        val error: String? = null,
    )

    companion object {
        private const val KEY_STEP = "tonpave_step"
        private const val KEY_ACTIVE_QUOTE = "tonpave_active_quote"
        private const val KEY_AI_RESULT = "tonpave_ai_result"
        private const val KEY_AI_ERROR = "tonpave_ai_error"
        const val ACTION_QUICK_TONNAGE = "com.northfield.tonpave.SHORTCUT_QUICK_TONNAGE"
        const val ACTION_GRAVEL_BASE = "com.northfield.tonpave.SHORTCUT_GRAVEL_BASE"
        const val ACTION_NEW_BID = "com.northfield.tonpave.SHORTCUT_NEW_BID"
    }
}
