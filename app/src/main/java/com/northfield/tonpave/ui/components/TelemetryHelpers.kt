package com.northfield.tonpave.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.tonpave.R
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingEstimateResult
import com.northfield.tonpave.domain.UnitSystem
import com.northfield.tonpave.ui.theme.TabularMonoMedium
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelemetryHeaderAndStepRail(
    quoteTitle: String,
    isPro: Boolean,
    currentStep: Int,
    unitSystem: UnitSystem,
    estimate: PavingEstimateResult,
    onSelectStep: (Int) -> Unit,
    onNewBid: () -> Unit,
    onOpenSavedBids: () -> Unit,
    onOpenMixLibrary: () -> Unit,
    onOpenAiScan: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val isMetric = unitSystem == UnitSystem.METRIC
    val weightFactor = if (isMetric) PavingCalculator.SHORT_TON_TO_METRIC_TONNE else 1.0
    val stepTitles = listOf(
        stringResource(R.string.step_geometry),
        stringResource(R.string.step_layers),
        stringResource(R.string.step_haul),
        stringResource(R.string.step_pdf),
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isPro) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("badge_tier"),
                        ) {
                            Text(
                                text = stringResource(if (isPro) R.string.badge_pro else R.string.badge_free),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPro) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                            )
                        }
                    }
                    Text(
                        text = quoteTitle.ifBlank { stringResource(R.string.default_quote_title) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNewBid,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_new_bid"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.btn_new_bid),
                        )
                    }
                    IconButton(
                        onClick = onOpenSavedBids,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_saved_bids"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = stringResource(R.string.btn_saved_bids),
                        )
                    }
                    IconButton(
                        onClick = onOpenMixLibrary,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_mix_library"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = stringResource(R.string.btn_mix_library),
                        )
                    }
                    IconButton(
                        onClick = onOpenAiScan,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_ai_scan"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = stringResource(R.string.btn_ai_scan),
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.btn_settings),
                        )
                    }
                }
            }

            // 4-Step Guided Rail
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                stepTitles.forEachIndexed { index, title ->
                    val selected = index == currentStep
                    val bg = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                    val fg = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .clickable { onSelectStep(index) }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("step_tab_$index"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${index + 1}. $title",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = fg,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Live 4-KPI Telemetry Strip
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                maxItemsInEachRow = 4,
            ) {
                KpiChip(
                    label = stringResource(R.string.metric_total_area),
                    value = if (isMetric) {
                        stringResource(R.string.unit_sqm_format, estimate.totalAreaSqM)
                    } else {
                        stringResource(R.string.unit_sqft_format, estimate.totalAreaSqFt)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_area"),
                )
                KpiChip(
                    label = stringResource(R.string.metric_hma_tons),
                    value = stringResource(
                        if (isMetric) R.string.unit_tonnes_format else R.string.unit_tons_format,
                        estimate.totalHmaTons * weightFactor,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_hma_tons"),
                )
                KpiChip(
                    label = stringResource(R.string.metric_gravel_tons),
                    value = stringResource(
                        if (isMetric) R.string.unit_tonnes_format else R.string.unit_tons_format,
                        estimate.subBaseLooseTons * weightFactor,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_gravel_tons"),
                )
                KpiChip(
                    label = stringResource(R.string.metric_client_total),
                    value = stringResource(R.string.unit_currency_format, estimate.clientTotal),
                    highlight = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_client_total"),
                )
            }
        }
    }
}

@Composable
private fun KpiChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (highlight) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                shape = RoundedCornerShape(10.dp),
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlight) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = TabularMonoMedium,
            color = if (highlight) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DecimalField(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    decimals: Int = 1,
) {
    var text by remember(value) {
        mutableStateOf(
            if (decimals == 0) {
                String.format(Locale.US, "%.0f", value)
            } else {
                String.format(Locale.US, "%.${decimals}f", value)
                    .trimEnd('0')
                    .trimEnd('.')
            },
        )
    }

    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            text = filtered
            val parsed = filtered.toDoubleOrNull()
            if (parsed != null && parsed.isFinite()) {
                onValueChange(parsed)
            } else if (filtered.isEmpty()) {
                onValueChange(0.0)
            }
        },
        label = {
            Text(
                text = label,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        singleLine = true,
        textStyle = TabularMonoMedium,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (emphasized) {
                MaterialTheme.typography.titleSmall
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = if (emphasized) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = TabularMonoMedium.copy(
                fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (emphasized) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}
