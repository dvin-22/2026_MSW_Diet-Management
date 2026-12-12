package com.example.diet_management.ui.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.diet_management.R
import com.example.diet_management.domain.NutritionCalculator
import com.example.diet_management.model.Nutrition
import com.example.diet_management.ui.theme.AppCardDefaults
import com.example.diet_management.ui.theme.Spacing
import com.example.diet_management.ui.theme.macroColors
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("M월 d일 (E)", Locale.KOREAN)
private val timeFormatter = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

/**
 * 식사 목록 화면. 날짜별로 묶어 최신순으로 보여 준다.
 * 이 화면이 다시 보일 때마다(입력 화면에서 돌아올 때 포함) 목록을 새로 불러온다.
 *
 * @param selectedMealId 2단 화면에서 선택된 식사 id. 해당 카드를 강조한다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealListScreen(
    viewModel: MealListViewModel,
    selectedMealId: String?,
    onMealClick: (String) -> Unit,
    onAddClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    // 다른 화면에서 돌아오면 이 Composable이 다시 컴포지션에 들어오므로 그때마다 실행된다.
    LaunchedEffect(Unit) { viewModel.refresh() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("식사 기록") }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(painterResource(R.drawable.ic_add), contentDescription = "식사 추가")
            }
        },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding)
        when (val state = uiState) {
            MealListUiState.Loading -> CenterBox(modifier) { CircularProgressIndicator() }
            is MealListUiState.Error -> CenterBox(modifier) { Text(state.message) }
            is MealListUiState.Success ->
                if (state.groups.isEmpty()) {
                    CenterBox(modifier) { Text("아직 기록한 식사가 없어요") }
                } else {
                    MealList(
                        groups = state.groups,
                        selectedMealId = selectedMealId,
                        onMealClick = onMealClick,
                        modifier = modifier,
                    )
                }
        }
    }
}

@Composable
private fun CenterBox(modifier: Modifier, content: @Composable () -> Unit) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun MealList(
    groups: List<MealDayGroup>,
    selectedMealId: String?,
    onMealClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        // FAB에 마지막 카드가 가려지지 않도록 아래 여백을 둔다.
        contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        groups.forEach { group ->
            stickyHeader(key = group.date.toString()) {
                DayHeader(group)
            }
            items(group.meals, key = { it.meal.id }) { item ->
                MealCard(
                    item = item,
                    selected = item.meal.id == selectedMealId,
                    onClick = { onMealClick(item.meal.id) },
                    modifier = Modifier.padding(horizontal = Spacing.lg),
                )
            }
        }
    }
}

/**
 * "11월 14일 (금) · 1,850.0 kcal · 3끼" 형식의 날짜 헤더 및 탄·단·지 비율 막대.
 * 날짜는 진하게, 열량·끼니 수는 보조 글자색으로 나눠 한눈에 날짜를 찾게 한다.
 */
@Composable
private fun DayHeader(group: MealDayGroup) {
    val summary = " · ${NutritionCalculator.formatOneDecimal(group.totalKcal)} kcal · ${group.mealCount}끼"
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            // 앞 날짜의 마지막 카드와 간격(카드 사이 12dp + 위 여백 12dp = 24dp)을 벌려 날짜 묶음을 구분한다.
            modifier = Modifier.padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.md, bottom = Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(
                text = buildAnnotatedString {
                    append(formatDate(group.date))
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                        append(summary)
                    }
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            MacroRatioRow(nutrition = group.dailyNutrition)
        }
    }
}

@Composable
private fun MacroRatioRow(nutrition: Nutrition) {
    val ratio = NutritionCalculator.macroRatio(nutrition)
    val hasData = ratio.carb > 0 || ratio.protein > 0 || ratio.fat > 0

    val macroColors = MaterialTheme.macroColors
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant

    val carbPercentStr = NutritionCalculator.formatOneDecimal(ratio.carb * 100)
    val proteinPercentStr = NutritionCalculator.formatOneDecimal(ratio.protein * 100)
    val fatPercentStr = NutritionCalculator.formatOneDecimal(ratio.fat * 100)

    val contentDesc = if (hasData) {
        "탄수화물 ${carbPercentStr}%, 단백질 ${proteinPercentStr}%, 지방 ${fatPercentStr}%"
    } else {
        "기록 없음"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(CircleShape)
                .semantics { contentDescription = contentDesc },
        ) {
            val width = size.width
            val height = size.height
            if (!hasData) {
                drawRect(color = emptyColor, size = size)
            } else {
                var startX = 0f
                val carbWidth = width * ratio.carb.toFloat()
                val proteinWidth = width * ratio.protein.toFloat()
                val fatWidth = width * ratio.fat.toFloat()

                if (carbWidth > 0f) {
                    drawRect(color = macroColors.carb, topLeft = Offset(startX, 0f), size = Size(carbWidth, height))
                    startX += carbWidth
                }
                if (proteinWidth > 0f) {
                    drawRect(color = macroColors.protein, topLeft = Offset(startX, 0f), size = Size(proteinWidth, height))
                    startX += proteinWidth
                }
                if (fatWidth > 0f) {
                    drawRect(color = macroColors.fat, topLeft = Offset(startX, 0f), size = Size(fatWidth, height))
                }
            }
        }

        // 막대 색과 같은 점을 붙여 어느 색이 어떤 영양소인지 바로 알 수 있게 한다.
        if (hasData) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                MacroLegend(macroColors.carb, "탄 $carbPercentStr%")
                MacroLegend(macroColors.protein, "단 $proteinPercentStr%")
                MacroLegend(macroColors.fat, "지 $fatPercentStr%")
            }
        } else {
            Text(
                text = "기록 없음",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MacroLegend(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).background(color, CircleShape))
        Spacer(Modifier.width(Spacing.xs))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MealCard(
    item: MealWithKcal,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val meal = item.meal
    val mealTypeLabel = meal.mealType.label
    // 선택된 카드는 바탕색을 바꾸지 않고 primary 테두리로만 표시한다(주요 색 5가지 유지).
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = AppCardDefaults.colors(),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = File(meal.photoPath),
                contentDescription = "$mealTypeLabel 식사 사진",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(MaterialTheme.shapes.small),
            )
            Spacer(Modifier.width(Spacing.lg))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(mealTypeLabel, style = MaterialTheme.typography.titleMedium)
                Text(
                    meal.localDateTime().format(timeFormatter),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // 열량은 오른쪽 한 줄로 모아 카드들을 위아래로 훑으며 비교할 수 있게 한다.
            Text(
                "${NutritionCalculator.formatOneDecimal(item.kcal)} kcal",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun formatDate(date: LocalDate): String = date.format(dateFormatter)
