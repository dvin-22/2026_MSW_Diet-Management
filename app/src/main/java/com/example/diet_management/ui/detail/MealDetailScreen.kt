package com.example.diet_management.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.diet_management.R
import com.example.diet_management.domain.NutritionCalculator.formatOneDecimal
import com.example.diet_management.model.Nutrition
import com.example.diet_management.ui.theme.AppCardDefaults
import com.example.diet_management.ui.theme.Spacing
import java.io.File
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy년 M월 d일 (E) a h:mm", Locale.KOREAN)

/**
 * 식사 상세 화면.
 * @param showBack 한 화면(1단)일 때만 true로 넘겨 뒤로가기 아이콘을 보인다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealDetailScreen(
    viewModel: MealDetailViewModel,
    showBack: Boolean,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("식사 상세") },
                navigationIcon = {
                    if (showBack) {
                        IconButton(onClick = onBack) {
                            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "뒤로가기")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding)
        when (val state = uiState) {
            MealDetailUiState.Loading ->
                Box(modifier, contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is MealDetailUiState.Error ->
                Box(modifier, contentAlignment = Alignment.Center) { Text(state.message) }
            is MealDetailUiState.Success -> MealDetailContent(state, modifier)
        }
    }
}

/**
 * 상세 본문. 사진 → 끼니·시각 → 합계(열량 크게) → 먹은 음식 순서로,
 * 가장 궁금한 합계 열량을 음식 목록보다 먼저 보여 준다.
 */
@Composable
private fun MealDetailContent(state: MealDetailUiState.Success, modifier: Modifier) {
    val meal = state.meal
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            AsyncImage(
                model = File(meal.photoPath),
                contentDescription = "${meal.mealType.label} 식사 사진",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.medium),
            )
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(meal.mealType.label, style = MaterialTheme.typography.titleLarge)
                Text(
                    meal.localDateTime().format(dateTimeFormatter),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        TotalCard(state.total)

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text("먹은 음식", style = MaterialTheme.typography.titleMedium)
            state.items.forEachIndexed { index, item ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(item.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${formatOneDecimal(item.nutrition.kcal)} kcal",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(
                        "${formatOneDecimal(item.grams)} g · " +
                            "탄 ${formatOneDecimal(item.nutrition.carb)}g · " +
                            "단 ${formatOneDecimal(item.nutrition.protein)}g · " +
                            "지 ${formatOneDecimal(item.nutrition.fat)}g",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** 합계 카드: 열량을 크게, 탄수화물·단백질·지방은 아래 한 줄에 3칸으로 보여 준다. */
@Composable
private fun TotalCard(total: Nutrition) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = AppCardDefaults.colors(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Column {
                Text(
                    "합계 열량",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "${formatOneDecimal(total.kcal)} kcal",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                MacroCell("탄수화물", total.carb, Modifier.weight(1f))
                MacroCell("단백질", total.protein, Modifier.weight(1f))
                MacroCell("지방", total.fat, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MacroCell(label: String, grams: Double, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("${formatOneDecimal(grams)} g", style = MaterialTheme.typography.titleMedium)
    }
}
