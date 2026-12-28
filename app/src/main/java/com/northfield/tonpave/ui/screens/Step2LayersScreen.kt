package com.northfield.tonpave.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.tonpave.R
import com.northfield.tonpave.domain.PavementLayerSpec
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingEstimateResult
import com.northfield.tonpave.domain.UnitSystem
import com.northfield.tonpave.ui.components.DecimalField
import com.northfield.tonpave.ui.components.KeyValueRow
import com.northfield.tonpave.ui.components.PavementLayerStackCanvas
import com.northfield.tonpave.ui.theme.TabularMonoMedium
import kotlin.math.roundToInt

@Composable
fun Step2LayersScreen(
    layerSpec: PavementLayerSpec,
    unitSystem: UnitSystem,
    estimate: PavingEstimateResult,
    onUpdateLayerSpec: ((PavementLayerSpec) -> PavementLayerSpec) -> Unit,
    onOpenMixLibrary: () -> Unit,
    onOpenAiScan: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val isMetric = unitSystem == UnitSystem.METRIC
    val weightFactor = if (isMetric) PavingCalculator.SHORT_TON_TO_METRIC_TONNE else 1.0
    val weightUnitRes = if (isMetric) R.string.unit_tonnes_format else R.string.unit_tons_format
    val volFactor = if (isMetric) PavingCalculator.GALLONS_TO_LITERS else 1.0
    val volUnitRes = if (isMetric) R.string.unit_liters_format else R.string.unit_gallons_format

    var lastHapticTick by remember { mutableIntStateOf(-1) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PavementLayerStackCanvas(
            layerSpec = layerSpec,
            unitSystem = unitSystem,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(
                onClick = onOpenMixLibrary,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_step2_mix_library"),
            ) {
                Icon(Icons.Default.Layers, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_mix_library))
            }
            OutlinedButton(
                onClick = onOpenAiScan,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_step2_ai_scan"),
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_ai_scan))
            }
        }

        // Lift Thickness Controls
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
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ThicknessSliderRow(
                    label = stringResource(R.string.label_wearing_thickness),
                    inches = layerSpec.wearingThicknessIn,
                    isMetric = isMetric,
                    minIn = 1.0f,
                    maxIn = 4.0f,
                    sliderTag = "slider_wearing_thickness",
                    onValueChange = { newVal ->
                        val tick = (newVal * 4).roundToInt()
                        if (tick != lastHapticTick) {
                            lastHapticTick = tick
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onUpdateLayerSpec { it.copy(wearingThicknessIn = (newVal * 4).roundToInt() / 4.0) }
                    },
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.toggle_include_binder),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = layerSpec.binderEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateLayerSpec { it.copy(binderEnabled = enabled) }
                        },
                        modifier = Modifier.testTag("switch_include_binder"),
                    )
                }

                if (layerSpec.binderEnabled) {
                    ThicknessSliderRow(
                        label = stringResource(R.string.label_binder_thickness),
                        inches = layerSpec.binderThicknessIn,
                        isMetric = isMetric,
                        minIn = 1.0f,
                        maxIn = 5.0f,
                        sliderTag = "slider_binder_thickness",
                        onValueChange = { newVal ->
                            val tick = (newVal * 4).roundToInt()
                            if (tick != lastHapticTick) {
                                lastHapticTick = tick
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onUpdateLayerSpec { it.copy(binderThicknessIn = (newVal * 4).roundToInt() / 4.0) }
                        },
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
                        text = stringResource(R.string.toggle_include_subbase),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = layerSpec.subBaseEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateLayerSpec { it.copy(subBaseEnabled = enabled) }
                        },
                        modifier = Modifier.testTag("switch_include_subbase"),
                    )
                }

                if (layerSpec.subBaseEnabled) {
                    ThicknessSliderRow(
                        label = stringResource(R.string.label_subbase_thickness),
                        inches = layerSpec.subBaseThicknessIn,
                        isMetric = isMetric,
                        minIn = 2.0f,
                        maxIn = 12.0f,
                        sliderTag = "slider_subbase_thickness",
                        onValueChange = { newVal ->
                            val tick = (newVal * 2).roundToInt()
                            if (tick != lastHapticTick) {
                                lastHapticTick = tick
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onUpdateLayerSpec { it.copy(subBaseThicknessIn = (newVal * 2).roundToInt() / 2.0) }
                        },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.label_compaction_swell),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${layerSpec.gravelCompactionSwellPct.roundToInt()}%",
                            style = TabularMonoMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = layerSpec.gravelCompactionSwellPct.toFloat().coerceIn(10f, 30f),
                        onValueChange = { pct ->
                            onUpdateLayerSpec { it.copy(gravelCompactionSwellPct = pct.roundToInt().toDouble()) }
                        },
                        valueRange = 10f..30f,
                        modifier = Modifier.testTag("slider_compaction_swell"),
                    )
                }
            }
        }

        // Plant Mix Density & Yield Factors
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DecimalField(
                        label = stringResource(R.string.label_hma_density),
                        value = layerSpec.hmaDensityLbPerCuFt,
                        onValueChange = { v ->
                            onUpdateLayerSpec { it.copy(hmaDensityLbPerCuFt = v) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("field_hma_density"),
                    )
                    DecimalField(
                        label = stringResource(R.string.label_gravel_density),
                        value = layerSpec.gravelDensityLbPerCuFt,
                        onValueChange = { v ->
                            onUpdateLayerSpec { it.copy(gravelDensityLbPerCuFt = v) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("field_gravel_density"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DecimalField(
                        label = stringResource(R.string.label_waste_factor),
                        value = layerSpec.asphaltWasteFactorPct,
                        onValueChange = { v ->
                            onUpdateLayerSpec { it.copy(asphaltWasteFactorPct = v) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("field_waste_factor"),
                    )
                    DecimalField(
                        label = stringResource(R.string.label_tack_rate),
                        value = layerSpec.tackCoatRateGalPerSqYd,
                        onValueChange = { v ->
                            onUpdateLayerSpec { it.copy(tackCoatRateGalPerSqYd = v) }
                        },
                        decimals = 2,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("field_tack_rate"),
                    )
                }
            }
        }

        // Compacted vs Loose & Lift Breakdown
        Card(
            shape = RoundedCornerShape(14.dp),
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
                    text = stringResource(R.string.summary_compacted_vs_loose),
                    style = MaterialTheme.typography.titleMedium,
                )
                KeyValueRow(
                    label = stringResource(R.string.label_wearing_tons),
                    value = stringResource(weightUnitRes, estimate.wearingHmaTons * weightFactor),
                )
                KeyValueRow(
                    label = stringResource(R.string.label_binder_tons),
                    value = stringResource(weightUnitRes, estimate.binderHmaTons * weightFactor),
                )
                KeyValueRow(
                    label = stringResource(R.string.label_compacted_tons),
                    value = stringResource(weightUnitRes, estimate.subBaseCompactedTons * weightFactor),
                )
                KeyValueRow(
                    label = stringResource(R.string.label_loose_tons),
                    value = stringResource(weightUnitRes, estimate.subBaseLooseTons * weightFactor),
                    emphasized = true,
                )
                KeyValueRow(
                    label = stringResource(R.string.label_tack_gallons),
                    value = stringResource(volUnitRes, estimate.tackCoatGallons * volFactor),
                )
            }
        }
    }
}

@Composable
private fun ThicknessSliderRow(
    label: String,
    inches: Double,
    isMetric: Boolean,
    minIn: Float,
    maxIn: Float,
    sliderTag: String,
    onValueChange: (Double) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (isMetric) {
                    stringResource(R.string.unit_mm_format, inches * PavingCalculator.INCHES_TO_MM)
                } else {
                    stringResource(R.string.unit_inches_format, inches)
                },
                style = TabularMonoMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = inches.toFloat().coerceIn(minIn, maxIn),
            onValueChange = { onValueChange(it.toDouble()) },
            valueRange = minIn..maxIn,
            modifier = Modifier.testTag(sliderTag),
        )
    }
}
