package com.example.diet_management.ui.analysis

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.diet_management.domain.NutritionCalculator.formatOneDecimal
import com.example.diet_management.model.MacroRatio
import com.example.diet_management.model.Nutrition
import com.example.diet_management.ui.theme.DietmanagementTheme
import com.example.diet_management.ui.theme.Spacing
import com.example.diet_management.ui.theme.macroColors

/**
 * 탄수화물·단백질·지방 비율을 도넛 차트로 보여 준다.
 * @param ratio 탄·단·지 비율 (0.0~1.0)
 * @param kcal 끼니 총 열량
 * @param nutrition 영양소 (g 표시용)
 */
@Composable
fun MacroDonutChart(
    ratio: MacroRatio,
    kcal: Double,
    modifier: Modifier = Modifier,
    nutrition: Nutrition? = null,
) {
    val hasData = ratio.carb > 0 || ratio.protein > 0 || ratio.fat > 0

    val macroColors = MaterialTheme.macroColors
    val carbColor = macroColors.carb
    val proteinColor = macroColors.protein
    val fatColor = macroColors.fat
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant

    var isAnimated by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isAnimated = true }

    val animationProgress by animateFloatAsState(
        targetValue = if (isAnimated) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "donut_chart_animation",
    )

    val carbPercentStr = formatOneDecimal(ratio.carb * 100)
    val proteinPercentStr = formatOneDecimal(ratio.protein * 100)
    val fatPercentStr = formatOneDecimal(ratio.fat * 100)

    val contentDesc = if (hasData) {
        "탄수화물 ${carbPercentStr}%, 단백질 ${proteinPercentStr}%, 지방 ${fatPercentStr}%"
    } else {
        "기록 없음"
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 도넛 차트 캔버스 영역
        val chartSize = 100.dp
        val strokeWidth = 12.dp
        val strokeWidthPx = with(LocalDensity.current) { strokeWidth.toPx() }

        Box(
            modifier = Modifier
                .size(chartSize)
                .semantics { contentDescription = contentDesc },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(chartSize)) {
                val stroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Butt)
                if (!hasData) {
                    drawArc(
                        color = emptyColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                } else {
                    var startAngle = -90f
                    val carbRaw = (360f * ratio.carb.toFloat()) * animationProgress
                    val proteinRaw = (360f * ratio.protein.toFloat()) * animationProgress
                    val fatRaw = (360f * ratio.fat.toFloat()) * animationProgress

                    val validCount = listOf(carbRaw, proteinRaw, fatRaw).count { it > 0f }
                    val gapAngle = if (validCount > 1) 2.5f else 0f

                    if (carbRaw > 0f) {
                        val sweep = (carbRaw - gapAngle).coerceAtLeast(0.1f)
                        drawArc(
                            color = carbColor,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = stroke,
                        )
                        startAngle += carbRaw
                    }
                    if (proteinRaw > 0f) {
                        val sweep = (proteinRaw - gapAngle).coerceAtLeast(0.1f)
                        drawArc(
                            color = proteinColor,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = stroke,
                        )
                        startAngle += proteinRaw
                    }
                    if (fatRaw > 0f) {
                        val sweep = (fatRaw - gapAngle).coerceAtLeast(0.1f)
                        drawArc(
                            color = fatColor,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = stroke,
                        )
                    }
                }
            }

            // 도넛 차트 중앙 텍스트
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (hasData) {
                    Text(
                        text = formatOneDecimal(kcal),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "kcal",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text = "기록 없음",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(Spacing.lg))

        // 오른쪽 범례 목록 (탄수화물, 단백질, 지방)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            LegendRow(
                color = carbColor,
                label = "탄수화물",
                grams = nutrition?.carb,
                ratioPercent = ratio.carb * 100,
                hasData = hasData,
            )
            LegendRow(
                color = proteinColor,
                label = "단백질",
                grams = nutrition?.protein,
                ratioPercent = ratio.protein * 100,
                hasData = hasData,
            )
            LegendRow(
                color = fatColor,
                label = "지방",
                grams = nutrition?.fat,
                ratioPercent = ratio.fat * 100,
                hasData = hasData,
            )
        }
    }
}

@Composable
private fun LegendRow(
    color: Color,
    label: String,
    grams: Double?,
    ratioPercent: Double,
    hasData: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        color = if (hasData) color else MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape,
                    ),
            )
            Spacer(modifier = Modifier.width(Spacing.sm))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (grams != null) {
                Text(
                    text = "${formatOneDecimal(grams)}g",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(Spacing.sm))
            }
            Text(
                text = if (hasData) "${formatOneDecimal(ratioPercent)}%" else "0.0%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Composable
private fun MacroDonutChartPreviewLight() {
    DietmanagementTheme(darkTheme = false) {
        Surface {
            MacroDonutChart(
                ratio = MacroRatio(carb = 0.3, protein = 0.25, fat = 0.45),
                kcal = 400.0,
                nutrition = Nutrition(kcal = 400.0, carb = 30.0, protein = 25.0, fat = 20.0),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MacroDonutChartPreviewDark() {
    DietmanagementTheme(darkTheme = true) {
        Surface {
            MacroDonutChart(
                ratio = MacroRatio(carb = 0.0, protein = 0.0, fat = 0.0),
                kcal = 0.0,
                nutrition = Nutrition(kcal = 0.0, carb = 0.0, protein = 0.0, fat = 0.0),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
