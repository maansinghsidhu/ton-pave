package com.northfield.tonpave.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.tonpave.R
import com.northfield.tonpave.data.local.AppPreferencesState
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingEstimateResult
import com.northfield.tonpave.domain.PavingQuote
import com.northfield.tonpave.domain.UnitSystem
import com.northfield.tonpave.ui.theme.TabularMonoLarge
import com.northfield.tonpave.ui.theme.TabularMonoMedium
import com.northfield.tonpave.ui.theme.TabularMonoSmall
import java.util.Locale

@Composable
fun Step4LivePdfScreen(
    quote: PavingQuote,
    estimate: PavingEstimateResult,
    preferences: AppPreferencesState,
    onUpdateLegalNotes: (warranty: String, drainage: String) -> Unit,
    onSaveQuote: () -> Unit,
    onExportPdf: () -> Unit,
    onShareDispatch: () -> Unit,
    onExportCsv: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.section_pdf_preview),
            style = MaterialTheme.typography.titleMedium,
        )

        LiveProposalPreviewCard(
            quote = quote,
            estimate = estimate,
            preferences = preferences,
        )

        LegalDisclaimersCard(
            quote = quote,
            onUpdateLegalNotes = onUpdateLegalNotes,
        )

        ExportActionDeck(
            onSaveQuote = onSaveQuote,
            onExportPdf = onExportPdf,
            onShareDispatch = onShareDispatch,
            onExportCsv = onExportCsv,
        )
    }
}

@Composable
private fun LiveProposalPreviewCard(
    quote: PavingQuote,
    estimate: PavingEstimateResult,
    preferences: AppPreferencesState,
) {
    val isMetric = quote.unitSystem == UnitSystem.METRIC
    val weightFactor = if (isMetric) PavingCalculator.SHORT_TON_TO_METRIC_TONNE else 1.0
    val weightUnitRes = if (isMetric) R.string.unit_tonnes_format else R.string.unit_tons_format

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFAFAFA))
            .border(1.dp, Color(0xFFCBD2D9), RoundedCornerShape(12.dp))
            .testTag("card_live_pdf_preview"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF161719))
                .padding(14.dp),
        ) {
            Text(
                text = preferences.companyName.ifBlank { stringResource(R.string.app_name) },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
            Text(
                text = "${preferences.companyPhone}  •  ${preferences.companyLicense}",
                style = TabularMonoSmall,
                color = Color(0xFFD8DEE9),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(Color(0xFFE59819)),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = quote.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF161719),
            )
            if (quote.clientName.isNotBlank() || quote.clientAddress.isNotBlank()) {
                Text(
                    text = listOf(quote.clientName, quote.clientAddress)
                        .filter { it.isNotBlank() }
                        .joinToString(" — "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF414852),
                )
            }

            HorizontalDivider(color = Color(0xFFD8DCE2))

            PdfPreviewLine(
                label = stringResource(R.string.metric_total_area),
                value = if (isMetric) {
                    stringResource(R.string.unit_sqm_format, estimate.totalAreaSqM)
                } else {
                    stringResource(R.string.unit_sqft_format, estimate.totalAreaSqFt)
                },
            )
            PdfPreviewLine(
                label = stringResource(R.string.label_saw_cut_total),
                value = if (isMetric) {
                    stringResource(
                        R.string.unit_m_format,
                        estimate.sawCutLinearFt * PavingCalculator.FEET_TO_METERS,
                    )
                } else {
                    stringResource(R.string.unit_ft_format, estimate.sawCutLinearFt)
                },
            )
            PdfPreviewLine(
                label = stringResource(R.string.metric_hma_tons),
                value = stringResource(weightUnitRes, estimate.totalHmaTons * weightFactor),
            )
            PdfPreviewLine(
                label = stringResource(R.string.metric_gravel_tons),
                value = stringResource(weightUnitRes, estimate.subBaseLooseTons * weightFactor),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF161719))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.metric_client_total),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format(Locale.US, "$%,.2f", estimate.clientTotal),
                        style = TabularMonoLarge,
                        color = Color(0xFFF5AC2F),
                    )
                }
            }

            if (quote.layerSpec.includeSealcoatOption) {
                PdfPreviewLine(
                    label = stringResource(R.string.cost_sealcoat_addon),
                    value = String.format(Locale.US, "$%,.2f", estimate.sealcoatAddonAmount),
                )
            }

            Text(
                text = quote.warrantyNotes,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF414852),
            )
            Text(
                text = quote.drainageDisclaimer,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF414852),
            )
        }
    }
}

@Composable
private fun LegalDisclaimersCard(
    quote: PavingQuote,
    onUpdateLegalNotes: (warranty: String, drainage: String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = quote.warrantyNotes,
                onValueChange = { onUpdateLegalNotes(it, quote.drainageDisclaimer) },
                label = { Text(stringResource(R.string.label_warranty_notes)) },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("field_warranty_notes"),
            )
            OutlinedTextField(
                value = quote.drainageDisclaimer,
                onValueChange = { onUpdateLegalNotes(quote.warrantyNotes, it) },
                label = { Text(stringResource(R.string.label_drainage_disclaimer)) },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("field_drainage_disclaimer"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExportActionDeck(
    onSaveQuote: () -> Unit,
    onExportPdf: () -> Unit,
    onShareDispatch: () -> Unit,
    onExportCsv: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onExportPdf,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_export_pdf"),
        ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_export_pdf))
        }
        FilledTonalButton(
            onClick = onSaveQuote,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_save_quote"),
        ) {
            Icon(Icons.Default.BookmarkAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_save_quote))
        }
        OutlinedButton(
            onClick = onShareDispatch,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_share_dispatch"),
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_share_dispatch))
        }
        OutlinedButton(
            onClick = onExportCsv,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_export_csv"),
        ) {
            Icon(Icons.Default.TableChart, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_export_csv))
        }
    }
}

@Composable
private fun PdfPreviewLine(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF414852),
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = TabularMonoMedium,
            color = Color(0xFF161719),
        )
    }
}
