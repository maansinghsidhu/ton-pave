package com.northfield.tonpave.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.tonpave.R
import com.northfield.tonpave.domain.PavementLayerSpec
import com.northfield.tonpave.domain.PavingEstimateResult
import com.northfield.tonpave.domain.PricingAndHaulSpec
import com.northfield.tonpave.domain.TruckType
import com.northfield.tonpave.ui.components.DecimalField
import com.northfield.tonpave.ui.components.KeyValueRow
import com.northfield.tonpave.ui.theme.TabularMonoLarge
import com.northfield.tonpave.ui.theme.TabularMonoSmall

@Composable
fun Step3HaulCostScreen(
    pricingSpec: PricingAndHaulSpec,
    layerSpec: PavementLayerSpec,
    estimate: PavingEstimateResult,
    onSelectTruckType: (TruckType) -> Unit,
    onUpdatePricing: ((PricingAndHaulSpec) -> PricingAndHaulSpec) -> Unit,
    onUpdateLayerSpec: ((PavementLayerSpec) -> PavementLayerSpec) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TruckMatrixSection(
            pricingSpec = pricingSpec,
            estimate = estimate,
            onSelectTruckType = onSelectTruckType,
        )
        UnitRatesCard(
            pricingSpec = pricingSpec,
            layerSpec = layerSpec,
            onUpdatePricing = onUpdatePricing,
            onUpdateLayerSpec = onUpdateLayerSpec,
        )
        BidTelemetryBreakdownCard(
            layerSpec = layerSpec,
            estimate = estimate,
        )
    }
}

@Composable
private fun TruckMatrixSection(
    pricingSpec: PricingAndHaulSpec,
    estimate: PavingEstimateResult,
    onSelectTruckType: (TruckType) -> Unit,
) {
    Text(
        text = stringResource(R.string.section_truck_matrix),
        style = MaterialTheme.typography.titleMedium,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TruckOptionCard(
            title = stringResource(R.string.truck_single_axle),
            loads = estimate.totalSingleAxleLoads,
            hmaLoads = estimate.singleAxleHmaLoads,
            gravelLoads = estimate.singleAxleGravelLoads,
            haulCost = estimate.singleAxleHaulCost,
            selected = pricingSpec.selectedTruckType == TruckType.SINGLE_AXLE,
            recommended = estimate.recommendedTruckType == TruckType.SINGLE_AXLE,
            onClick = { onSelectTruckType(TruckType.SINGLE_AXLE) },
            modifier = Modifier
                .weight(1f)
                .testTag("card_truck_single"),
        )
        TruckOptionCard(
            title = stringResource(R.string.truck_tri_axle),
            loads = estimate.totalTriAxleLoads,
            hmaLoads = estimate.triAxleHmaLoads,
            gravelLoads = estimate.triAxleGravelLoads,
            haulCost = estimate.triAxleHaulCost,
            selected = pricingSpec.selectedTruckType == TruckType.TRI_AXLE,
            recommended = estimate.recommendedTruckType == TruckType.TRI_AXLE,
            onClick = { onSelectTruckType(TruckType.TRI_AXLE) },
            modifier = Modifier
                .weight(1f)
                .testTag("card_truck_tri"),
        )
    }
}

@Composable
private fun UnitRatesCard(
    pricingSpec: PricingAndHaulSpec,
    layerSpec: PavementLayerSpec,
    onUpdatePricing: ((PricingAndHaulSpec) -> PricingAndHaulSpec) -> Unit,
    onUpdateLayerSpec: ((PavementLayerSpec) -> PavementLayerSpec) -> Unit,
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
            Text(
                text = stringResource(R.string.section_unit_rates),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DecimalField(
                    label = stringResource(R.string.label_hma_rate),
                    value = pricingSpec.hmaRatePerTon,
                    onValueChange = { v -> onUpdatePricing { it.copy(hmaRatePerTon = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("field_hma_rate"),
                )
                DecimalField(
                    label = stringResource(R.string.label_gravel_rate),
                    value = pricingSpec.gravelRatePerTon,
                    onValueChange = { v -> onUpdatePricing { it.copy(gravelRatePerTon = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("field_gravel_rate"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DecimalField(
                    label = stringResource(R.string.label_labor_rate),
                    value = pricingSpec.laborAndEquipmentRatePerSqFt,
                    onValueChange = { v -> onUpdatePricing { it.copy(laborAndEquipmentRatePerSqFt = v) } },
                    decimals = 2,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("field_labor_rate"),
                )
                DecimalField(
                    label = stringResource(R.string.label_mobilization_fee),
                    value = pricingSpec.mobilizationFee,
                    onValueChange = { v -> onUpdatePricing { it.copy(mobilizationFee = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("field_mobilization_fee"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DecimalField(
                    label = stringResource(R.string.label_single_haul_fee),
                    value = pricingSpec.singleAxleHaulFeePerLoad,
                    onValueChange = { v -> onUpdatePricing { it.copy(singleAxleHaulFeePerLoad = v) } },
                    modifier = Modifier.weight(1f),
                )
                DecimalField(
                    label = stringResource(R.string.label_tri_haul_fee),
                    value = pricingSpec.triAxleHaulFeePerLoad,
                    onValueChange = { v -> onUpdatePricing { it.copy(triAxleHaulFeePerLoad = v) } },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DecimalField(
                    label = stringResource(R.string.label_target_margin),
                    value = pricingSpec.targetMarginPct,
                    onValueChange = { v -> onUpdatePricing { it.copy(targetMarginPct = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("field_target_margin"),
                )
                DecimalField(
                    label = stringResource(R.string.label_tax_rate),
                    value = pricingSpec.taxRatePct,
                    onValueChange = { v -> onUpdatePricing { it.copy(taxRatePct = v) } },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("field_tax_rate"),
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
                    text = stringResource(R.string.toggle_sealcoat_option),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = layerSpec.includeSealcoatOption,
                    onCheckedChange = { checked ->
                        onUpdateLayerSpec { it.copy(includeSealcoatOption = checked) }
                    },
                    modifier = Modifier.testTag("switch_sealcoat_option"),
                )
            }
        }
    }
}

@Composable
private fun BidTelemetryBreakdownCard(
    layerSpec: PavementLayerSpec,
    estimate: PavingEstimateResult,
) {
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
                text = stringResource(R.string.section_cost_breakdown),
                style = MaterialTheme.typography.titleMedium,
            )
            KeyValueRow(
                label = stringResource(R.string.cost_materials),
                value = stringResource(R.string.unit_currency_format, estimate.totalMaterialCost),
            )
            KeyValueRow(
                label = stringResource(R.string.cost_haul),
                value = stringResource(R.string.unit_currency_format, estimate.activeHaulCost),
            )
            KeyValueRow(
                label = stringResource(R.string.cost_labor_mob),
                value = stringResource(R.string.unit_currency_format, estimate.laborAndMobCost),
            )
            KeyValueRow(
                label = stringResource(R.string.cost_margin),
                value = stringResource(R.string.unit_currency_format, estimate.marginAmount),
            )
            KeyValueRow(
                label = stringResource(R.string.cost_tax),
                value = stringResource(R.string.unit_currency_format, estimate.taxAmount),
            )
            if (layerSpec.includeSealcoatOption) {
                KeyValueRow(
                    label = stringResource(R.string.cost_sealcoat_addon),
                    value = stringResource(R.string.unit_currency_format, estimate.sealcoatAddonAmount),
                )
            }
            KeyValueRow(
                label = stringResource(R.string.cost_per_sqft),
                value = stringResource(R.string.unit_currency_format, estimate.pricePerSqFt),
                emphasized = true,
            )
        }
    }
}

@Composable
private fun TruckOptionCard(
    title: String,
    loads: Int,
    hmaLoads: Int,
    gravelLoads: Int,
    haulCost: Double,
    selected: Boolean,
    recommended: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            },
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (recommended) {
                Box(modifier = Modifier.padding(bottom = 2.dp)) {
                    Text(
                        text = stringResource(R.string.label_recommended_haul),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(R.string.label_loads_count, loads),
                style = TabularMonoLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "HMA $hmaLoads + Base $gravelLoads",
                style = TabularMonoSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.unit_currency_format, haulCost),
                style = TabularMonoSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
