package com.example.diet_management.ui.analysis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.window.core.layout.WindowSizeClass
import com.example.diet_management.domain.NutritionCalculator.formatOneDecimal
import com.example.diet_management.ui.theme.AppCardDefaults
import com.example.diet_management.ui.theme.Spacing

/** UI 테스트에서 찾을 testTag 모음. */
object AnalysisTestTags {
    const val SOURCE_TEXT = "source_text"
}

/**
 * 최근 7일·30일 분석 화면. 화면이 보일 때마다 다시 계산한다.
 * 다른 화면과 같은 앱바를 두어, 내용이 상태 표시줄 밑으로 스크롤되어 겹치지 않게 한다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(viewModel: AnalysisViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.refresh() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("식사 분석") }) },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding)
        when (val state = uiState) {
            AnalysisUiState.Loading ->
                Box(modifier, contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is AnalysisUiState.Error ->
                Box(modifier, contentAlignment = Alignment.Center) { Text(state.message) }
            is AnalysisUiState.Success -> AnalysisContent(state, modifier)
        }
    }
}

@Composable
private fun AnalysisContent(state: AnalysisUiState.Success, modifier: Modifier) {
    val isExpanded = currentWindowAdaptiveInfo().windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    val columns = if (isExpanded) 2 else 1

    // 기간별로 섹션을 나눈다: "최근 7일"(총 열량 + 도넛 1개) → "최근 30일"(총 열량 + 끼니별) → 출처.
    // 두 섹션 모두 "총 섭취 열량 카드 → 도넛 차트" 순서로 같은 형식을 쓴다.
    // 섹션 제목·카드·출처는 모든 열을 차지하고, 30일 끼니별 카드만 1열 또는 2열로 놓인다.
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, bottom = Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionTitle("최근 7일", first = true)
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            TotalKcalCard(
                totalKcal = state.weeklySummary.totalKcal,
                mealCount = state.weeklySummary.mealCount,
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            WeeklyMacroCard(summary = state.weeklySummary)
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionTitle("최근 30일")
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            TotalKcalCard(totalKcal = state.totalKcal, mealCount = state.mealCount)
        }
        items(state.byMealType, key = { it.mealType.name }) { analysis ->
            MealTypeCard(analysis)
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                "영양 데이터 출처: 식품의약품안전처 식품영양성분 데이터베이스",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = Spacing.md)
                    .testTag(AnalysisTestTags.SOURCE_TEXT),
            )
        }
    }
}

/** 섹션 제목. 앞 섹션의 카드와 24dp(카드 간격 12dp + 위 여백 12dp) 떨어지게 한다. */
@Composable
private fun SectionTitle(text: String, first: Boolean = false) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = if (first) Spacing.xs else Spacing.md),
    )
}

/** 기간(최근 7일·30일)의 총 섭취 열량과 끼니 수를 크게 보여 주는 카드. */
@Composable
private fun TotalKcalCard(totalKcal: Double, mealCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = AppCardDefaults.colors(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text("총 섭취 열량", style = MaterialTheme.typography.titleMedium)
            Text(
                "${formatOneDecimal(totalKcal)} kcal",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "총 ${mealCount}끼 기록",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 최근 7일 전체 식사의 탄·단·지 비율 도넛 차트 하나. 30일 끼니별 카드와 같은 모양이다. */
@Composable
private fun WeeklyMacroCard(summary: WeeklySummary) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weeklySummary"),
        colors = AppCardDefaults.colors(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text("영양소 비율", style = MaterialTheme.typography.titleMedium)
            MacroDonutChart(
                ratio = summary.ratio,
                kcal = summary.totalKcal,
                nutrition = summary.totalNutrition,
            )
        }
    }
}

/** 끼니 종류 하나의 열량과 탄·단·지 비율 도넛 차트. */
@Composable
private fun MealTypeCard(analysis: MealTypeAnalysis) {
    Card(modifier = Modifier.fillMaxWidth(), colors = AppCardDefaults.colors()) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(analysis.mealType.label, style = MaterialTheme.typography.titleMedium)
            MacroDonutChart(
                ratio = analysis.ratio,
                kcal = analysis.nutrition.kcal,
                nutrition = analysis.nutrition,
            )
        }
    }
}
