package com.northfield.tonpave.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.tonpave.R
import com.northfield.tonpave.domain.DrivewaySegment
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.PavingEstimateResult
import com.northfield.tonpave.domain.PavingQuote
import com.northfield.tonpave.domain.SegmentShape
import com.northfield.tonpave.domain.UnitSystem
import com.northfield.tonpave.ui.components.DecimalField
import com.northfield.tonpave.ui.components.DrivewayBlueprintCanvas
import com.northfield.tonpave.ui.theme.TabularMonoMedium

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Step1GeometryScreen(
    quote: PavingQuote,
    estimate: PavingEstimateResult,
    onUpdateProjectInfo: (title: String, clientName: String, clientAddress: String) -> Unit,
    onAddSegment: (SegmentShape) -> Unit,
    onUpdateSegment: (DrivewaySegment) -> Unit,
    onRemoveSegment: (String) -> Unit,
) {
    val isMetric = quote.unitSystem == UnitSystem.METRIC
    val lenFactor = if (isMetric) PavingCalculator.FEET_TO_METERS else 1.0

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DrivewayBlueprintCanvas(
            segments = quote.segments,
            unitSystem = quote.unitSystem,
            totalAreaSqFt = estimate.totalAreaSqFt,
            sawCutLinearFt = estimate.sawCutLinearFt,
        )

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
                    text = stringResource(R.string.section_segments),
                    style = MaterialTheme.typography.titleMedium,
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = { onAddSegment(SegmentShape.RECTANGLE) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_straight"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.padding(2.dp))
                        Text(stringResource(R.string.btn_add_straight))
                    }
                    FilledTonalButton(
                        onClick = { onAddSegment(SegmentShape.TRAPEZOID_APRON) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_apron"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.padding(2.dp))
                        Text(stringResource(R.string.btn_add_apron))
                    }
                    OutlinedButton(
                        onClick = { onAddSegment(SegmentShape.HAMMERHEAD_TURNAROUND) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_turnaround"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.padding(2.dp))
                        Text(stringResource(R.string.btn_add_turnaround))
                    }
                }
            }
        }

        if (quote.segments.isEmpty()) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.empty_segments_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.empty_segments_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = { onAddSegment(SegmentShape.RECTANGLE) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.btn_add_straight))
                    }
                }
            }
        } else {
            quote.segments.forEachIndexed { index, seg ->
                val segArea = estimate.segmentResults.getOrNull(index)?.areaSqFt ?: 0.0
                SegmentEditorCard(
                    index = index,
                    segment = seg,
                    areaSqFt = segArea,
                    isMetric = isMetric,
                    lenFactor = lenFactor,
                    onUpdate = onUpdateSegment,
                    onRemove = { onRemoveSegment(seg.id) },
                )
            }
        }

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
                    text = stringResource(R.string.section_project_info),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = quote.title,
                    onValueChange = { onUpdateProjectInfo(it, quote.clientName, quote.clientAddress) },
                    label = { Text(stringResource(R.string.label_quote_title)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_quote_title"),
                )
                OutlinedTextField(
                    value = quote.clientName,
                    onValueChange = { onUpdateProjectInfo(quote.title, it, quote.clientAddress) },
                    label = { Text(stringResource(R.string.label_client_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_client_name"),
                )
                OutlinedTextField(
                    value = quote.clientAddress,
                    onValueChange = { onUpdateProjectInfo(quote.title, quote.clientName, it) },
                    label = { Text(stringResource(R.string.label_client_address)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_client_address"),
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun SegmentEditorCard(
    index: Int,
    segment: DrivewaySegment,
    areaSqFt: Double,
    isMetric: Boolean,
    lenFactor: Double,
    onUpdate: (DrivewaySegment) -> Unit,
    onRemove: () -> Unit,
) {
    val shapeName = when (segment.shape) {
        SegmentShape.RECTANGLE -> stringResource(R.string.shape_rectangle)
        SegmentShape.TRAPEZOID_APRON -> stringResource(R.string.shape_trapezoid_apron)
        SegmentShape.HAMMERHEAD_TURNAROUND -> stringResource(R.string.shape_hammerhead)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("segment_card_$index"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shapeName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (isMetric) {
                            stringResource(R.string.unit_sqm_format, areaSqFt * 0.09290304)
                        } else {
                            stringResource(R.string.unit_sqft_format, areaSqFt)
                        },
                        style = TabularMonoMedium,
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("btn_remove_segment_$index"),
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.btn_remove_segment),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            OutlinedTextField(
                value = segment.label,
                onValueChange = { onUpdate(segment.copy(label = it)) },
                label = { Text(stringResource(R.string.label_segment_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DecimalField(
                    label = stringResource(
                        if (isMetric) R.string.label_length_m else R.string.label_length_ft,
                    ),
                    value = segment.lengthFt * lenFactor,
                    onValueChange = { onUpdate(segment.copy(lengthFt = it / lenFactor)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("field_seg_length_$index"),
                )
                DecimalField(
                    label = stringResource(
                        if (isMetric) R.string.label_width_m else R.string.label_width_ft,
                    ),
                    value = segment.widthFt * lenFactor,
                    onValueChange = { onUpdate(segment.copy(widthFt = it / lenFactor)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("field_seg_width_$index"),
                )
            }

            if (segment.shape == SegmentShape.TRAPEZOID_APRON) {
                DecimalField(
                    label = stringResource(
                        if (isMetric) R.string.label_flare_width_m else R.string.label_flare_width_ft,
                    ),
                    value = segment.flareWidthFt * lenFactor,
                    onValueChange = { onUpdate(segment.copy(flareWidthFt = it / lenFactor)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_seg_flare_$index"),
                )
            }

            if (segment.shape == SegmentShape.HAMMERHEAD_TURNAROUND) {
                DecimalField(
                    label = stringResource(
                        if (isMetric) R.string.label_turnaround_radius_m else R.string.label_turnaround_radius_ft,
                    ),
                    value = segment.turnaroundRadiusFt * lenFactor,
                    onValueChange = { onUpdate(segment.copy(turnaroundRadiusFt = it / lenFactor)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_seg_radius_$index"),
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
                    text = stringResource(R.string.toggle_saw_cut),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = segment.includeSawCutJoint,
                    onCheckedChange = { onUpdate(segment.copy(includeSawCutJoint = it)) },
                    modifier = Modifier.testTag("switch_saw_cut_$index"),
                )
            }
        }
    }
}
