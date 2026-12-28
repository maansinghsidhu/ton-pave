package com.northfield.tonpave.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.tonpave.R
import com.northfield.tonpave.domain.DrivewaySegment
import com.northfield.tonpave.domain.PavementLayerSpec
import com.northfield.tonpave.domain.PavingCalculator
import com.northfield.tonpave.domain.SegmentShape
import com.northfield.tonpave.domain.UnitSystem
import com.northfield.tonpave.ui.theme.TabularMonoSmall
import java.util.Locale
import kotlin.math.max

@Composable
fun DrivewayBlueprintCanvas(
    segments: List<DrivewaySegment>,
    unitSystem: UnitSystem,
    totalAreaSqFt: Double,
    sawCutLinearFt: Double,
    modifier: Modifier = Modifier,
) {
    val gridColor = Color(0xFF2D323A)
    val tarmacFill = Color(0xFF2A2E35)
    val tarmacStroke = Color(0xFFF5AC2F)
    val sawCutColor = Color(0xFF56C9B6)
    val centerStripe = Color(0xFFE59819).copy(alpha = 0.5f)
    val isMetric = unitSystem == UnitSystem.METRIC

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF161719))
            .border(1.dp, Color(0xFF3B4252), RoundedCornerShape(16.dp))
            .padding(12.dp)
            .testTag("canvas_driveway_blueprint"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.section_geometry_canvas),
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFFF2F3F4),
            )
            Text(
                text = if (isMetric) {
                    String.format(
                        Locale.US,
                        "%.1f m²",
                        totalAreaSqFt * 0.09290304,
                    )
                } else {
                    String.format(Locale.US, "%.0f sq ft", totalAreaSqFt)
                },
                style = TabularMonoSmall,
                color = Color(0xFFF5AC2F),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 22.dp.toPx()
                var gx = 0f
                while (gx <= size.width) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += step
                }
                var gy = 0f
                while (gy <= size.height) {
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    gy += step
                }

                if (segments.isEmpty()) return@Canvas

                val totalLength = segments.sumOf {
                    max(it.lengthFt, 1.0) +
                        if (it.shape == SegmentShape.HAMMERHEAD_TURNAROUND) it.turnaroundRadiusFt else 0.0
                }.coerceAtLeast(10.0)
                val maxWidth = segments.maxOf {
                    max(
                        max(it.widthFt, it.flareWidthFt),
                        it.turnaroundRadiusFt * 2.0,
                    )
                }.coerceAtLeast(10.0)

                val padX = 24f
                val padY = 20f
                val usableW = (size.width - padX * 2f).coerceAtLeast(40f)
                val usableH = (size.height - padY * 2f).coerceAtLeast(40f)
                val scaleX = usableW / totalLength.toFloat()
                val scaleY = usableH / maxWidth.toFloat()
                val scale = minOf(scaleX, scaleY)

                val drawnLength = totalLength.toFloat() * scale
                var cursorX = (size.width - drawnLength) / 2f
                val centerY = size.height / 2f

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                segments.forEach { seg ->
                    val segLenPx = max(seg.lengthFt, 2.0).toFloat() * scale
                    val halfW = (max(seg.widthFt, 2.0).toFloat() * scale) / 2f
                    val halfFlare = (max(seg.flareWidthFt, seg.widthFt).toFloat() * scale) / 2f
                    val radPx = (seg.turnaroundRadiusFt.toFloat() * scale).coerceAtLeast(0f)

                    val path = Path()
                    when (seg.shape) {
                        SegmentShape.RECTANGLE -> {
                            path.moveTo(cursorX, centerY - halfW)
                            path.lineTo(cursorX + segLenPx, centerY - halfW)
                            path.lineTo(cursorX + segLenPx, centerY + halfW)
                            path.lineTo(cursorX, centerY + halfW)
                            path.close()
                        }
                        SegmentShape.TRAPEZOID_APRON -> {
                            path.moveTo(cursorX, centerY - halfFlare)
                            path.lineTo(cursorX + segLenPx, centerY - halfW)
                            path.lineTo(cursorX + segLenPx, centerY + halfW)
                            path.lineTo(cursorX, centerY + halfFlare)
                            path.close()
                        }
                        SegmentShape.HAMMERHEAD_TURNAROUND -> {
                            path.moveTo(cursorX, centerY - halfW)
                            path.lineTo(cursorX + segLenPx, centerY - halfW)
                            path.lineTo(cursorX + segLenPx, centerY + halfW)
                            path.lineTo(cursorX, centerY + halfW)
                            path.close()
                        }
                    }

                    drawPath(path = path, color = tarmacFill)
                    drawPath(path = path, color = tarmacStroke, style = Stroke(width = 2.5f))

                    if (seg.shape == SegmentShape.HAMMERHEAD_TURNAROUND && radPx > 2f) {
                        val arcTopLeft = Offset(cursorX + segLenPx - radPx, centerY - radPx)
                        drawArc(
                            color = tarmacFill,
                            startAngle = -90f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = arcTopLeft,
                            size = Size(radPx * 2f, radPx * 2f),
                        )
                        drawArc(
                            color = tarmacStroke,
                            startAngle = -90f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = Size(radPx * 2f, radPx * 2f),
                            style = Stroke(width = 2.5f),
                        )
                    }

                    drawLine(
                        color = centerStripe,
                        start = Offset(cursorX + 4f, centerY),
                        end = Offset(cursorX + segLenPx - 4f, centerY),
                        strokeWidth = 2f,
                        pathEffect = dashEffect,
                    )

                    if (seg.includeSawCutJoint) {
                        val jointHalf = if (seg.shape == SegmentShape.TRAPEZOID_APRON) {
                            max(halfW, halfFlare)
                        } else {
                            halfW
                        }
                        drawLine(
                            color = sawCutColor,
                            start = Offset(cursorX, centerY - jointHalf - 4f),
                            end = Offset(cursorX, centerY + jointHalf + 4f),
                            strokeWidth = 4f,
                            pathEffect = dashEffect,
                        )
                    }

                    cursorX += segLenPx + if (seg.shape == SegmentShape.HAMMERHEAD_TURNAROUND) radPx else 0f
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(tarmacStroke, RoundedCornerShape(2.dp)),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.canvas_legend_driveway),
                    style = TabularMonoSmall,
                    color = Color(0xFFB8C0CC),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(sawCutColor, RoundedCornerShape(2.dp)),
                )
                Spacer(modifier = Modifier.size(6.dp))
                val sawText = if (isMetric) {
                    String.format(Locale.US, "%.1f m", sawCutLinearFt * PavingCalculator.FEET_TO_METERS)
                } else {
                    String.format(Locale.US, "%.1f ft", sawCutLinearFt)
                }
                Text(
                    text = "${stringResource(R.string.canvas_legend_sawcut)}: $sawText",
                    style = TabularMonoSmall,
                    color = sawCutColor,
                )
            }
        }
    }
}

@Composable
fun PavementLayerStackCanvas(
    layerSpec: PavementLayerSpec,
    unitSystem: UnitSystem,
    modifier: Modifier = Modifier,
) {
    val isMetric = unitSystem == UnitSystem.METRIC
    val wearingAnim by animateFloatAsState(
        targetValue = layerSpec.wearingThicknessIn.toFloat().coerceIn(0.5f, 4f),
        animationSpec = tween(220),
        label = "wearingLayer",
    )
    val binderAnim by animateFloatAsState(
        targetValue = if (layerSpec.binderEnabled) layerSpec.binderThicknessIn.toFloat().coerceIn(0f, 5f) else 0f,
        animationSpec = tween(220),
        label = "binderLayer",
    )
    val subBaseAnim by animateFloatAsState(
        targetValue = if (layerSpec.subBaseEnabled) layerSpec.subBaseThicknessIn.toFloat().coerceIn(0f, 12f) else 0f,
        animationSpec = tween(220),
        label = "subBaseLayer",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF161719))
            .border(1.dp, Color(0xFF3B4252), RoundedCornerShape(16.dp))
            .padding(12.dp)
            .testTag("canvas_layer_stack"),
    ) {
        Text(
            text = stringResource(R.string.section_layer_stack_canvas),
            style = MaterialTheme.typography.titleSmall,
            color = Color(0xFFF2F3F4),
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(140.dp),
            ) {
                val totalDepth = (wearingAnim + binderAnim + subBaseAnim + 1.5f).coerceAtLeast(3f)
                val pxPerInch = size.height / totalDepth
                var y = 0f

                // Wearing Coat
                val wearingH = (wearingAnim * pxPerInch).coerceAtLeast(14f)
                drawRect(
                    color = Color(0xFF23262C),
                    topLeft = Offset(0f, y),
                    size = Size(size.width, wearingH),
                )
                drawRect(
                    color = Color(0xFFF5AC2F),
                    topLeft = Offset(0f, y),
                    size = Size(size.width, 3f),
                )
                y += wearingH

                // Tack Coat Emulsion bond line
                if (binderAnim > 0.1f) {
                    drawRect(
                        color = Color(0xFF56C9B6),
                        topLeft = Offset(0f, y),
                        size = Size(size.width, 4f),
                    )
                    y += 4f

                    val binderH = (binderAnim * pxPerInch).coerceAtLeast(14f)
                    drawRect(
                        color = Color(0xFF363B45),
                        topLeft = Offset(0f, y),
                        size = Size(size.width, binderH),
                    )
                    // Coarse aggregate dots
                    var dx = 12f
                    while (dx < size.width - 10f) {
                        drawCircle(
                            color = Color(0xFF5A6272),
                            radius = 2.5f,
                            center = Offset(dx, y + binderH * 0.5f),
                        )
                        dx += 18f
                    }
                    y += binderH
                }

                // Crushed Gravel Sub-Base
                if (subBaseAnim > 0.1f) {
                    val baseH = (subBaseAnim * pxPerInch).coerceAtLeast(18f)
                    drawRect(
                        color = Color(0xFF6B655B),
                        topLeft = Offset(0f, y),
                        size = Size(size.width, baseH),
                    )
                    var gx = 10f
                    while (gx < size.width - 12f) {
                        val tri = Path().apply {
                            moveTo(gx, y + baseH * 0.72f)
                            lineTo(gx + 6f, y + baseH * 0.30f)
                            lineTo(gx + 12f, y + baseH * 0.72f)
                            close()
                        }
                        drawPath(tri, color = Color(0xFF9C9385))
                        gx += 20f
                    }
                    y += baseH
                }

                // Native Subgrade
                val remH = (size.height - y).coerceAtLeast(12f)
                drawRect(
                    color = Color(0xFF3E3024),
                    topLeft = Offset(0f, y),
                    size = Size(size.width, remH),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LayerLegendRow(
                    dotColor = Color(0xFFF5AC2F),
                    label = stringResource(R.string.layer_wearing),
                    depthText = formatThickness(layerSpec.wearingThicknessIn, isMetric),
                )
                if (layerSpec.binderEnabled) {
                    LayerLegendRow(
                        dotColor = Color(0xFF56C9B6),
                        label = stringResource(R.string.layer_tack),
                        depthText = String.format(Locale.US, "%.2f gal/yd²", layerSpec.tackCoatRateGalPerSqYd),
                    )
                    LayerLegendRow(
                        dotColor = Color(0xFF7B8494),
                        label = stringResource(R.string.layer_binder),
                        depthText = formatThickness(layerSpec.binderThicknessIn, isMetric),
                    )
                }
                if (layerSpec.subBaseEnabled) {
                    LayerLegendRow(
                        dotColor = Color(0xFF9C9385),
                        label = stringResource(R.string.layer_subbase),
                        depthText = formatThickness(layerSpec.subBaseThicknessIn, isMetric),
                    )
                }
            }
        }
    }
}

@Composable
private fun LayerLegendRow(
    dotColor: Color,
    label: String,
    depthText: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(dotColor, RoundedCornerShape(2.dp)),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFD8DEE9),
            )
        }
        Text(
            text = depthText,
            style = TabularMonoSmall,
            color = Color(0xFFF5AC2F),
        )
    }
}

private fun formatThickness(inches: Double, isMetric: Boolean): String =
    if (isMetric) {
        String.format(Locale.US, "%.0f mm", inches * PavingCalculator.INCHES_TO_MM)
    } else {
        String.format(Locale.US, "%.2f in", inches)
    }
