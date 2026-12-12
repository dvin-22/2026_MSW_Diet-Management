package com.example.diet_management.ui.analysis

import com.example.diet_management.fake.FakeFoodRepository
import com.example.diet_management.fake.FakeMealRepository
import com.example.diet_management.fake.TestDispatcherRule
import com.example.diet_management.model.Food
import com.example.diet_management.model.MacroRatio
import com.example.diet_management.model.Meal
import com.example.diet_management.model.MealItem
import com.example.diet_management.model.MealType
import com.example.diet_management.model.Nutrition
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.time.LocalDate

class AnalysisViewModelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private val delta = 1e-9
    private val fixedToday = LocalDate.of(2026, 11, 15)

    private val foodA = Food("A", "음식A", "기타", 400.0, 30.0, 25.0, 20.0)

    private fun meal(id: String, dateTime: String, type: MealType, grams: Double) =
        Meal(id, dateTime, type, photoPath = "", items = listOf(MealItem("A", grams)))

    private fun assertNutrition(expected: Nutrition, actual: Nutrition) {
        assertEquals(expected.kcal, actual.kcal, delta)
        assertEquals(expected.carb, actual.carb, delta)
        assertEquals(expected.protein, actual.protein, delta)
        assertEquals(expected.fat, actual.fat, delta)
    }

    private fun assertMacroRatio(expected: MacroRatio, actual: MacroRatio) {
        assertEquals(expected.carb, actual.carb, delta)
        assertEquals(expected.protein, actual.protein, delta)
        assertEquals(expected.fat, actual.fat, delta)
    }

    @Test
    fun refresh_calculatesLast30DaysSummaryAndMacroRatio() = runTest {
        // Given: 오늘 조식 100g, 어제 중식 50g, 29일 전 석식 100g, 30일 전 중식 100g
        val meals = listOf(
            meal("1", "2026-11-15T08:00", MealType.BREAKFAST, 100.0),
            meal("2", "2026-11-14T12:00", MealType.LUNCH, 50.0),
            meal("3", "2026-10-17T18:00", MealType.DINNER, 100.0),
            meal("4", "2026-10-16T12:00", MealType.LUNCH, 100.0),
        )
        val viewModel = AnalysisViewModel(
            mealRepository = FakeMealRepository(meals),
            foodRepository = FakeFoodRepository(listOf(foodA)),
            today = { fixedToday },
        )

        // When
        viewModel.refresh()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is AnalysisUiState.Success)
        val success = state as AnalysisUiState.Success

        // 30일 총 열량 1000kcal, 끼니 수 3
        assertEquals(1000.0, success.totalKcal, delta)
        assertEquals(3, success.mealCount)

        val byType = success.byMealType.associateBy { it.mealType }

        // 조식: 400kcal (탄 30g, 단 25g, 지 20g), 비율 (0.3, 0.25, 0.45)
        val breakfast = byType.getValue(MealType.BREAKFAST)
        assertNutrition(Nutrition(400.0, 30.0, 25.0, 20.0), breakfast.nutrition)
        assertMacroRatio(MacroRatio(0.3, 0.25, 0.45), breakfast.ratio)

        // 중식: 200kcal (탄 15g, 단 12.5g, 지 10g), 비율 (0.3, 0.25, 0.45)
        val lunch = byType.getValue(MealType.LUNCH)
        assertNutrition(Nutrition(200.0, 15.0, 12.5, 10.0), lunch.nutrition)
        assertMacroRatio(MacroRatio(0.3, 0.25, 0.45), lunch.ratio)

        // 석식: 400kcal (탄 30g, 단 25g, 지 20g), 비율 (0.3, 0.25, 0.45)
        val dinner = byType.getValue(MealType.DINNER)
        assertNutrition(Nutrition(400.0, 30.0, 25.0, 20.0), dinner.nutrition)
        assertMacroRatio(MacroRatio(0.3, 0.25, 0.45), dinner.ratio)

        // 간식/음료: 0kcal (탄 0g, 단 0g, 지 0g), 비율 (0, 0, 0)
        val snack = byType.getValue(MealType.SNACK)
        assertNutrition(Nutrition(0.0, 0.0, 0.0, 0.0), snack.nutrition)
        assertMacroRatio(MacroRatio(0.0, 0.0, 0.0), snack.ratio)
    }

    @Test
    fun refresh_calculatesLast7DaysSummary() = runTest {
        // Given: 오늘 조식 100g, 어제 중식 50g, 29일 전 석식 100g, 30일 전 중식 100g
        val meals = listOf(
            meal("1", "2026-11-15T08:00", MealType.BREAKFAST, 100.0),
            meal("2", "2026-11-14T12:00", MealType.LUNCH, 50.0),
            meal("3", "2026-10-17T18:00", MealType.DINNER, 100.0),
            meal("4", "2026-10-16T12:00", MealType.LUNCH, 100.0),
        )
        val viewModel = AnalysisViewModel(
            mealRepository = FakeMealRepository(meals),
            foodRepository = FakeFoodRepository(listOf(foodA)),
            today = { fixedToday },
        )

        // When
        viewModel.refresh()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is AnalysisUiState.Success)
        val weekly = (state as AnalysisUiState.Success).weeklySummary

        assertEquals(600.0, weekly.totalKcal, delta)
        assertEquals(600.0 / 7.0, weekly.dailyAverageKcal, delta)
        assertEquals(2, weekly.mealCount)
        assertNutrition(Nutrition(600.0, 45.0, 37.5, 30.0), weekly.totalNutrition)
        assertMacroRatio(MacroRatio(0.3, 0.25, 0.45), weekly.ratio)
    }

    @Test
    fun refresh_repositoryError_returnsErrorState() = runTest {
        // Given: 예외를 던지는 FakeMealRepository
        val viewModel = AnalysisViewModel(
            mealRepository = FakeMealRepository(error = IOException("불러오기 실패")),
            foodRepository = FakeFoodRepository(listOf(foodA)),
            today = { fixedToday },
        )

        // When
        viewModel.refresh()

        // Then
        assertTrue(viewModel.uiState.value is AnalysisUiState.Error)
    }
}
