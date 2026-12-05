package io.appfactory.spoolledger.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.PrintCostBreakdown
import io.appfactory.spoolledger.ui.theme.ChartDepreciation
import io.appfactory.spoolledger.ui.theme.ChartElectricity
import io.appfactory.spoolledger.ui.theme.ChartFailure
import io.appfactory.spoolledger.ui.theme.ChartLabor
import io.appfactory.spoolledger.ui.theme.ChartMaterial
import io.appfactory.spoolledger.ui.theme.ChartProfit
import io.appfactory.spoolledger.ui.theme.SpoolMonoMedium
import io.appfactory.spoolledger.ui.theme.SpoolMonoSmall
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature 2D Filament Spool Ring Gauge dynamically tinted to each spool's actual hex color.
 * Concentric filament winding thickness and sweep arc animate smoothly as print grams are deducted.
 */
@Composable
fun SpoolRingGaugeCanvas(
    remainingFraction: Float,
    remainingGrams: Double,
    spoolColorHex: Long,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    showCenterReadout: Boolean = true,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = remainingFraction.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "spool_fill_fraction",
    )
    val filamentColor = Color(spoolColorHex)
    val flangeColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val trackColor = MaterialTheme.colorScheme.surfaceContainerLow
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val hubColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val pct = (animatedFraction * 100f).toInt()
    val gaugeContentDesc = stringResource(R.string.cd_spool_gauge, remainingGrams.toInt(), pct)
    val gramsText = stringResource(R.string.spool_gauge_grams, remainingGrams.toInt())
    val pctText = stringResource(R.string.spool_gauge_percent, pct)

    Box(
        modifier =
        modifier
            .size(size)
            .clearAndSetSemantics {
                contentDescription = gaugeContentDesc
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            drawSpoolRings(
                animatedFraction = animatedFraction,
                colors =
                SpoolGaugeColors(
                    filamentColor = filamentColor,
                    flangeColor = flangeColor,
                    trackColor = trackColor,
                    outlineColor = outlineColor,
                    hubColor = hubColor,
                ),
            )
        }

        if (showCenterReadout) {
            val currentDensity = LocalDensity.current
            val cappedDensity =
                Density(
                    density = currentDensity.density,
                    fontScale = currentDensity.fontScale.coerceAtMost(1.1f),
                )
            CompositionLocalProvider(LocalDensity provides cappedDensity) {
                Column(
                    modifier = Modifier.widthIn(max = size * 0.42f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = gramsText,
                        style = if (size >= 100.dp) SpoolMonoMedium else SpoolMonoSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = pctText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private data class SpoolGaugeColors(
    val filamentColor: Color,
    val flangeColor: Color,
    val trackColor: Color,
    val outlineColor: Color,
    val hubColor: Color,
)

private fun DrawScope.drawSpoolRings(
    animatedFraction: Float,
    colors: SpoolGaugeColors,
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRadius = size.minDimension / 2f - 2.dp.toPx()
    val innerHubRadius = outerRadius * 0.44f
    val trackStrokeWidth = outerRadius - innerHubRadius - 3.dp.toPx()
    val midRadius = innerHubRadius + trackStrokeWidth / 2f

    drawCircle(color = colors.flangeColor, radius = outerRadius, center = center)
    drawCircle(
        color = colors.outlineColor,
        radius = outerRadius,
        center = center,
        style = Stroke(width = 1.5.dp.toPx()),
    )
    drawCircle(color = colors.trackColor, radius = outerRadius - 3.dp.toPx(), center = center)

    val filamentThickness = (trackStrokeWidth * (0.28f + 0.72f * animatedFraction)).coerceAtLeast(3.dp.toPx())
    val arcRadius = innerHubRadius + filamentThickness / 2f + 1.dp.toPx()

    drawArc(
        color = colors.filamentColor.copy(alpha = 0.22f),
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(center.x - midRadius, center.y - midRadius),
        size = Size(midRadius * 2f, midRadius * 2f),
        style = Stroke(width = trackStrokeWidth * 0.88f),
    )

    if (animatedFraction > 0.005f) {
        drawArc(
            color = colors.filamentColor,
            startAngle = -90f,
            sweepAngle = 360f * animatedFraction,
            useCenter = false,
            topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
            size = Size(arcRadius * 2f, arcRadius * 2f),
            style = Stroke(width = filamentThickness, cap = StrokeCap.Butt),
        )
    }

    drawCircle(color = colors.hubColor, radius = innerHubRadius, center = center)
    drawCircle(
        color = colors.outlineColor,
        radius = innerHubRadius,
        center = center,
        style = Stroke(width = 1.25.dp.toPx()),
    )
    for (i in 0 until 4) {
        val rad = (i * 90.0 + 45.0) * PI / 180.0
        val start =
            Offset(
                x = center.x + (innerHubRadius * 0.78f * cos(rad)).toFloat(),
                y = center.y + (innerHubRadius * 0.78f * sin(rad)).toFloat(),
            )
        val end =
            Offset(
                x = center.x + (innerHubRadius * 0.98f * cos(rad)).toFloat(),
                y = center.y + (innerHubRadius * 0.98f * sin(rad)).toFloat(),
            )
        drawLine(color = colors.outlineColor, start = start, end = end, strokeWidth = 1.5.dp.toPx())
    }
}

/**
 * Stacked horizontal Canvas bar visualizing print quote cost proportions in real time.
 */
@Composable
fun QuoteBreakdownBar(
    breakdown: PrintCostBreakdown,
    modifier: Modifier = Modifier,
) {
    val segments =
        listOf(
            breakdown.materialCost to ChartMaterial,
            breakdown.electricityCost to ChartElectricity,
            breakdown.failureAllowanceCost to ChartFailure,
            breakdown.depreciationCost to ChartDepreciation,
            (breakdown.laborCost + breakdown.extrasCost + breakdown.platformFeeCost) to ChartLabor,
            breakdown.netProfitPerUnit to ChartProfit,
        ).filter { it.first > 0.0 }
    val total = segments.sumOf { it.first }.coerceAtLeast(0.01)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val barContentDesc = stringResource(R.string.cd_quote_breakdown_bar)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Canvas(
        modifier =
        modifier
            .fillMaxWidth()
            .height(14.dp)
            .semantics { contentDescription = barContentDesc },
    ) {
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
        )
        var xCursor = 0f
        segments.forEach { (amount, color) ->
            val segWidth = ((amount / total) * size.width).toFloat()
            if (segWidth > 1f) {
                val leftX = if (isRtl) size.width - xCursor - segWidth else xCursor
                drawRoundRect(
                    color = color,
                    topLeft = Offset(leftX, 0f),
                    size = Size(segWidth, size.height),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                )
                xCursor += segWidth
            }
        }
    }
}
