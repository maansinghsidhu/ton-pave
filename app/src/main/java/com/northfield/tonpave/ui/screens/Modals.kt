package com.northfield.tonpave.ui.screens

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.tonpave.R
import com.northfield.tonpave.data.ai.ScaleTicketParseResult
import com.northfield.tonpave.data.billing.BillingPlanOffer
import com.northfield.tonpave.data.billing.BillingUiState
import com.northfield.tonpave.data.billing.ProPlanType
import com.northfield.tonpave.data.local.AppPreferencesState
import com.northfield.tonpave.data.sync.CloudAuthState
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingQuote
import com.northfield.tonpave.domain.QuarryMixPreset
import com.northfield.tonpave.domain.ThemeModePreference
import com.northfield.tonpave.domain.UnitSystem
import com.northfield.tonpave.ui.components.KeyValueRow
import com.northfield.tonpave.ui.theme.TabularMonoMedium
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedBidsSheet(
    savedQuotes: List<PavingQuote>,
    onLoadQuote: (PavingQuote) -> Unit,
    onDeleteQuote: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pendingDelete by remember { mutableStateOf<PavingQuote?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("sheet_saved_bids"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.title_saved_bids),
                style = MaterialTheme.typography.titleLarge,
            )

            if (savedQuotes.isNotEmpty()) {
                val totalPortfolioHma = savedQuotes.sumOf { PavingCalculator.calculate(it).totalHmaTons }
                val totalPortfolioRevenue = savedQuotes.sumOf { PavingCalculator.calculate(it).clientTotal }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.title_analytics_summary),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        KeyValueRow(
                            label = stringResource(R.string.metric_hma_tons),
                            value = stringResource(R.string.unit_tons_format, totalPortfolioHma),
                        )
                        KeyValueRow(
                            label = stringResource(R.string.metric_client_total),
                            value = stringResource(R.string.unit_currency_format, totalPortfolioRevenue),
                            emphasized = true,
                        )
                    }
                }
            }

            if (savedQuotes.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_saved_bids),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                savedQuotes.forEach { quote ->
                    val est = remember(quote) { PavingCalculator.calculate(quote) }
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quote.title,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "%.0f sq ft • %.2f t HMA • $%,.0f",
                                        est.totalAreaSqFt,
                                        est.totalHmaTons,
                                        est.clientTotal,
                                    ),
                                    style = TabularMonoMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilledTonalButton(
                                    onClick = {
                                        onLoadQuote(quote)
                                        onDismiss()
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(stringResource(R.string.btn_load_bid))
                                }
                                TextButton(
                                    onClick = { pendingDelete = quote },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.btn_delete_bid),
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_close))
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = {
                Text(
                    text = stringResource(R.string.confirm_delete_title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            text = {
                Text(stringResource(R.string.confirm_delete_body, target.title))
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteQuote(target.id)
                        pendingDelete = null
                    },
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.btn_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDelete = null },
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuarryMixSheet(
    mixes: List<QuarryMixPreset>,
    onApplyMix: (QuarryMixPreset) -> Unit,
    onSaveCustomMix: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var customMixName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("sheet_mix_library"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.title_mix_library),
                style = MaterialTheme.typography.titleLarge,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = customMixName,
                    onValueChange = { customMixName = it },
                    label = { Text(stringResource(R.string.btn_add_custom_mix)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(
                    onClick = {
                        onSaveCustomMix(customMixName)
                        customMixName = ""
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_custom_mix"),
                ) {
                    Text(stringResource(R.string.btn_save_quote))
                }
            }

            mixes.forEach { mix ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mix.name,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%s • %.0f lb/ft³ • $%.2f/t",
                                    mix.materialType,
                                    mix.densityLbPerCuFt,
                                    mix.ratePerTon,
                                ),
                                style = TabularMonoMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onApplyMix(mix)
                                onDismiss()
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_apply_mix_${mix.id}"),
                        ) {
                            Text(stringResource(R.string.btn_apply_mix))
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_close))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiScannerSheet(
    loading: Boolean,
    result: ScaleTicketParseResult?,
    error: String?,
    onPickPhotoUri: (Uri) -> Unit,
    onRunSampleParse: () -> Unit,
    onApplyResult: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickPhotoUri(uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("sheet_ai_scanner"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.title_ai_scanner),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.desc_ai_scanner),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_pick_photo"),
                ) {
                    Text(stringResource(R.string.btn_pick_photo))
                }
                FilledTonalButton(
                    onClick = onRunSampleParse,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_run_sample_scan"),
                ) {
                    Text(stringResource(R.string.btn_run_sample_scan))
                }
            }

            if (loading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = stringResource(R.string.ai_status_analyzing),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            if (!error.isNullOrBlank()) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (result != null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = result.mixName,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (result.isPreviewFallback) {
                            Text(
                                text = stringResource(R.string.ai_status_preview_mode),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        KeyValueRow(
                            label = stringResource(R.string.label_hma_density),
                            value = String.format(Locale.US, "%.1f lb/ft³", result.hmaDensityLbPerCuFt),
                        )
                        KeyValueRow(
                            label = stringResource(R.string.label_hma_rate),
                            value = String.format(Locale.US, "$%.2f/t", result.hmaRatePerTon),
                        )
                        KeyValueRow(
                            label = stringResource(R.string.section_segments),
                            value = result.segments.size.toString(),
                        )
                        if (result.notes.isNotBlank()) {
                            Text(
                                text = result.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onApplyResult()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_apply_ai_result"),
                ) {
                    Text(stringResource(R.string.btn_apply_ai_result))
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_close))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    preferences: AppPreferencesState,
    cloudAuthState: CloudAuthState,
    onUpdateUnitSystem: (UnitSystem) -> Unit,
    onUpdateDynamicColor: (Boolean) -> Unit,
    onUpdateThemeMode: (ThemeModePreference) -> Unit,
    onUpdateContractorProfile: (String, String, String) -> Unit,
    onSetProPreview: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val activity = context as? Activity

    var companyName by remember(preferences.companyName) { mutableStateOf(preferences.companyName) }
    var companyPhone by remember(preferences.companyPhone) { mutableStateOf(preferences.companyPhone) }
    var companyLicense by remember(preferences.companyLicense) { mutableStateOf(preferences.companyLicense) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("sheet_settings"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.title_settings),
                style = MaterialTheme.typography.titleLarge,
            )

            // Pro Upgrade & Offline QA Switch
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.section_pro_upgrade),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenPaywall()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_paywall"),
                    ) {
                        Text(
                            text = stringResource(
                                if (preferences.isPro) R.string.paywall_pro_active else R.string.btn_open_paywall,
                            ),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.toggle_qa_pro_preview),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = preferences.proPreviewEnabled,
                            onCheckedChange = onSetProPreview,
                            modifier = Modifier.testTag("switch_qa_pro_preview"),
                        )
                    }
                }
            }

            // Units & Appearance
            Text(
                text = stringResource(R.string.section_appearance),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val isImp = preferences.unitSystem == UnitSystem.IMPERIAL
                if (isImp) {
                    Button(
                        onClick = { onUpdateUnitSystem(UnitSystem.IMPERIAL) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_unit_imperial"),
                    ) {
                        Text(stringResource(R.string.unit_imperial))
                    }
                    OutlinedButton(
                        onClick = { onUpdateUnitSystem(UnitSystem.METRIC) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_unit_metric"),
                    ) {
                        Text(stringResource(R.string.unit_metric))
                    }
                } else {
                    OutlinedButton(
                        onClick = { onUpdateUnitSystem(UnitSystem.IMPERIAL) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_unit_imperial"),
                    ) {
                        Text(stringResource(R.string.unit_imperial))
                    }
                    Button(
                        onClick = { onUpdateUnitSystem(UnitSystem.METRIC) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_unit_metric"),
                    ) {
                        Text(stringResource(R.string.unit_metric))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    ThemeModePreference.SYSTEM to R.string.theme_system,
                    ThemeModePreference.LIGHT to R.string.theme_light,
                    ThemeModePreference.DARK to R.string.theme_dark,
                ).forEach { (mode, labelRes) ->
                    val selected = preferences.themeMode == mode
                    if (selected) {
                        Button(
                            onClick = { onUpdateThemeMode(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(labelRes))
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onUpdateThemeMode(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(labelRes))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.toggle_dynamic_color),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = preferences.useDynamicColor,
                    onCheckedChange = onUpdateDynamicColor,
                )
            }

            // Proposal Branding
            Text(
                text = stringResource(R.string.section_contractor_profile),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedTextField(
                value = companyName,
                onValueChange = {
                    companyName = it
                    onUpdateContractorProfile(it, companyPhone, companyLicense)
                },
                label = { Text(stringResource(R.string.label_company_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = companyPhone,
                    onValueChange = {
                        companyPhone = it
                        onUpdateContractorProfile(companyName, it, companyLicense)
                    },
                    label = { Text(stringResource(R.string.label_company_phone)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = companyLicense,
                    onValueChange = {
                        companyLicense = it
                        onUpdateContractorProfile(companyName, companyPhone, it)
                    },
                    label = { Text(stringResource(R.string.label_company_license)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            // Optional Cloud Sync
            Text(
                text = stringResource(R.string.section_cloud_sync),
                style = MaterialTheme.typography.titleMedium,
            )
            if (cloudAuthState.uid == null) {
                Text(
                    text = stringResource(R.string.cloud_sync_signed_out),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = { if (activity != null) onGoogleSignIn(activity) },
                    enabled = cloudAuthState.isAvailable && activity != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_google_signin"),
                ) {
                    Text(stringResource(R.string.btn_google_signin))
                }
            } else {
                Text(
                    text = stringResource(
                        R.string.cloud_sync_signed_in,
                        cloudAuthState.email ?: cloudAuthState.uid,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onSyncNow,
                        enabled = !cloudAuthState.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_sync_now"),
                    ) {
                        Text(stringResource(R.string.btn_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.btn_sign_out))
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_close))
            }
        }
    }
}

@Composable
fun ProPaywallDialog(
    billingState: BillingUiState,
    isPro: Boolean,
    onPurchaseOffer: (Activity, BillingPlanOffer) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
) {
    val activity = LocalContext.current as? Activity
    var selectedOffer by remember(billingState.offers) {
        mutableStateOf(
            billingState.offers.firstOrNull { it.planType == ProPlanType.YEARLY }
                ?: billingState.offers.first(),
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("dialog_paywall"),
            ) {
                Text(
                    text = stringResource(R.string.paywall_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.paywall_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (isPro) {
                    Text(
                        text = stringResource(R.string.paywall_pro_active),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                if (billingState.hasPendingPurchase) {
                    Text(
                        text = stringResource(R.string.paywall_pending),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                listOf(
                    R.string.paywall_feat_pdf,
                    R.string.paywall_feat_ai,
                    R.string.paywall_feat_sync,
                    R.string.paywall_feat_analytics,
                ).forEach { featRes ->
                    Text(
                        text = "• ${stringResource(featRes)}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                billingState.offers.forEach { offer ->
                    val isSelected = offer.productId == selectedOffer.productId
                    val titleRes = when (offer.planType) {
                        ProPlanType.YEARLY -> R.string.plan_yearly_title
                        ProPlanType.MONTHLY -> R.string.plan_monthly_title
                        ProPlanType.LIFETIME -> R.string.plan_lifetime_title
                    }
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedOffer = offer }
                            .testTag("plan_${offer.productId}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                if (offer.planType == ProPlanType.YEARLY) {
                                    Text(
                                        text = stringResource(R.string.plan_yearly_badge),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Text(
                                    text = stringResource(titleRes),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                            Text(
                                text = offer.formattedPrice,
                                style = TabularMonoMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }

                if (!billingState.statusMessage.isNullOrBlank()) {
                    Text(
                        text = billingState.statusMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (activity != null) {
                        onPurchaseOffer(activity, selectedOffer)
                    }
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .heightIn(min = 48.dp)
                    .testTag("btn_subscribe_pro"),
            ) {
                Text(stringResource(R.string.btn_subscribe_format, selectedOffer.formattedPrice))
            }
        },
        dismissButton = {
            Row(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.btn_restore_purchases))
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_close_paywall"),
                ) {
                    Text(stringResource(R.string.btn_close))
                }
            }
        },
    )
}
