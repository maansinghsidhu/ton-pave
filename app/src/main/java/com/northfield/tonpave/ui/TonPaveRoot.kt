package com.northfield.tonpave.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.tonpave.R
import com.northfield.tonpave.ui.components.TelemetryHeaderAndStepRail
import com.northfield.tonpave.ui.screens.AiScannerSheet
import com.northfield.tonpave.ui.screens.ProPaywallDialog
import com.northfield.tonpave.ui.screens.QuarryMixSheet
import com.northfield.tonpave.ui.screens.SavedBidsSheet
import com.northfield.tonpave.ui.screens.SettingsSheet
import com.northfield.tonpave.ui.screens.Step1GeometryScreen
import com.northfield.tonpave.ui.screens.Step2LayersScreen
import com.northfield.tonpave.ui.screens.Step3HaulCostScreen
import com.northfield.tonpave.ui.screens.Step4LivePdfScreen
import com.northfield.tonpave.ui.theme.TonPaveTheme

private enum class ActiveSheet {
    NONE,
    SAVED_BIDS,
    MIX_LIBRARY,
    AI_SCANNER,
    SETTINGS,
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TonPaveRoot(
    viewModel: TonPaveViewModel,
    onShareText: (text: String, title: String) -> Unit,
    onShareFile: (uri: android.net.Uri, mimeType: String, title: String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var activeSheet by rememberSaveable { mutableStateOf(ActiveSheet.NONE) }
    var showPaywall by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TonPaveEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                is TonPaveEffect.ShareText -> onShareText(effect.text, effect.chooserTitle)
                is TonPaveEffect.ShareFile -> onShareFile(effect.uri, effect.mimeType, effect.chooserTitle)
                TonPaveEffect.OpenPaywall -> showPaywall = true
            }
        }
    }

    TonPaveTheme(
        themeMode = state.preferences.themeMode,
        useDynamicColor = state.preferences.useDynamicColor,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TelemetryHeaderAndStepRail(
                    quoteTitle = state.activeQuote.title,
                    isPro = state.preferences.isPro,
                    currentStep = state.currentStep,
                    unitSystem = state.preferences.unitSystem,
                    estimate = state.estimate,
                    onSelectStep = viewModel::setStep,
                    onNewBid = viewModel::startNewQuote,
                    onOpenSavedBids = { activeSheet = ActiveSheet.SAVED_BIDS },
                    onOpenMixLibrary = { activeSheet = ActiveSheet.MIX_LIBRARY },
                    onOpenAiScan = { activeSheet = ActiveSheet.AI_SCANNER },
                    onOpenSettings = { activeSheet = ActiveSheet.SETTINGS },
                )
            },
            bottomBar = {
                TonPaveBottomBar(
                    currentStep = state.currentStep,
                    onSelectStep = viewModel::setStep,
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                TonPaveStepBody(
                    state = state,
                    viewModel = viewModel,
                    onOpenMixLibrary = { activeSheet = ActiveSheet.MIX_LIBRARY },
                    onOpenAiScan = { activeSheet = ActiveSheet.AI_SCANNER },
                )
            }
        }

        TonPaveSheetHost(
            activeSheet = activeSheet,
            showPaywall = showPaywall,
            state = state,
            viewModel = viewModel,
            onDismissSheet = { activeSheet = ActiveSheet.NONE },
            onOpenPaywall = { showPaywall = true },
            onDismissPaywall = { showPaywall = false },
        )
    }
}

@Composable
private fun TonPaveBottomBar(
    currentStep: Int,
    onSelectStep: (Int) -> Unit,
) {
    Surface(tonalElevation = 3.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (currentStep > 0) {
                OutlinedButton(
                    onClick = { onSelectStep(currentStep - 1) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_prev_step"),
                ) {
                    Text(stringResource(R.string.btn_prev_step))
                }
            }
            if (currentStep < 3) {
                Button(
                    onClick = { onSelectStep(currentStep + 1) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_next_step"),
                ) {
                    Text(stringResource(R.string.btn_next_step))
                }
            }
        }
    }
}

@Composable
private fun TonPaveStepBody(
    state: TonPaveUiState,
    viewModel: TonPaveViewModel,
    onOpenMixLibrary: () -> Unit,
    onOpenAiScan: () -> Unit,
) {
    when (state.currentStep) {
        0 -> Step1GeometryScreen(
            quote = state.activeQuote,
            estimate = state.estimate,
            onUpdateProjectInfo = viewModel::updateProjectInfo,
            onAddSegment = viewModel::addSegment,
            onUpdateSegment = viewModel::updateSegment,
            onRemoveSegment = viewModel::removeSegment,
        )
        1 -> Step2LayersScreen(
            layerSpec = state.activeQuote.layerSpec,
            unitSystem = state.preferences.unitSystem,
            estimate = state.estimate,
            onUpdateLayerSpec = viewModel::updateLayerSpec,
            onOpenMixLibrary = onOpenMixLibrary,
            onOpenAiScan = onOpenAiScan,
        )
        2 -> Step3HaulCostScreen(
            pricingSpec = state.activeQuote.pricingSpec,
            layerSpec = state.activeQuote.layerSpec,
            estimate = state.estimate,
            onSelectTruckType = viewModel::selectTruckType,
            onUpdatePricing = viewModel::updatePricingSpec,
            onUpdateLayerSpec = viewModel::updateLayerSpec,
        )
        else -> Step4LivePdfScreen(
            quote = state.activeQuote,
            estimate = state.estimate,
            preferences = state.preferences,
            onUpdateLegalNotes = viewModel::updateLegalNotes,
            onSaveQuote = viewModel::saveCurrentQuote,
            onExportPdf = viewModel::exportBrandedPdf,
            onShareDispatch = viewModel::sharePlainTextDispatch,
            onExportCsv = viewModel::exportCsvBreakdown,
        )
    }
}

@Composable
private fun TonPaveSheetHost(
    activeSheet: ActiveSheet,
    showPaywall: Boolean,
    state: TonPaveUiState,
    viewModel: TonPaveViewModel,
    onDismissSheet: () -> Unit,
    onOpenPaywall: () -> Unit,
    onDismissPaywall: () -> Unit,
) {
    when (activeSheet) {
        ActiveSheet.SAVED_BIDS -> SavedBidsSheet(
            savedQuotes = state.savedQuotes,
            onLoadQuote = viewModel::loadQuote,
            onDeleteQuote = viewModel::deleteQuote,
            onDismiss = onDismissSheet,
        )
        ActiveSheet.MIX_LIBRARY -> QuarryMixSheet(
            mixes = state.quarryMixes,
            onApplyMix = viewModel::applyQuarryMix,
            onSaveCustomMix = viewModel::saveCurrentAsCustomMix,
            onDismiss = onDismissSheet,
        )
        ActiveSheet.AI_SCANNER -> AiScannerSheet(
            loading = state.aiLoading,
            result = state.aiResult,
            error = state.aiError,
            onPickPhotoUri = viewModel::parseScaleTicketUri,
            onRunSampleParse = viewModel::runSampleAiParse,
            onApplyResult = viewModel::applyAiParseResult,
            onDismiss = onDismissSheet,
        )
        ActiveSheet.SETTINGS -> SettingsSheet(
            preferences = state.preferences,
            cloudAuthState = state.cloudAuthState,
            onUpdateUnitSystem = viewModel::updateUnitSystem,
            onUpdateDynamicColor = viewModel::updateDynamicColor,
            onUpdateThemeMode = viewModel::updateThemeMode,
            onUpdateContractorProfile = viewModel::updateContractorProfile,
            onSetProPreview = viewModel::setProPreviewEnabled,
            onOpenPaywall = onOpenPaywall,
            onGoogleSignIn = viewModel::signInWithGoogle,
            onSyncNow = viewModel::syncQuotesNow,
            onSignOut = viewModel::signOut,
            onDismiss = onDismissSheet,
        )
        ActiveSheet.NONE -> Unit
    }

    if (showPaywall) {
        ProPaywallDialog(
            billingState = state.billingState,
            isPro = state.preferences.isPro,
            onPurchaseOffer = viewModel::launchBillingPurchase,
            onRestorePurchases = viewModel::restorePurchases,
            onDismiss = onDismissPaywall,
        )
    }
}
