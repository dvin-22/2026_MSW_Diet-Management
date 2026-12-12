package com.example.diet_management.ui.detail

import com.example.diet_management.fake.FakeFoodRepository
import com.example.diet_management.fake.FakeMealRepository
import com.example.diet_management.fake.TestDispatcherRule
import com.example.diet_management.model.Food
import com.example.diet_management.model.Meal
import com.example.diet_management.model.MealItem
import com.example.diet_management.model.MealType
import com.example.diet_management.model.Nutrition
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MealDetailViewModelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private val delta = 1e-9

    private val foodA = Food("A", "음식A", "밥류", 200.0, 30.0, 10.0, 5.0)
    private val foodB = Food("B", "음식B", "반찬류", 100.0, 10.0, 5.0, 2.0)
    private val foods = listOf(foodA, foodB)

    private fun assertNutrition(expected: Nutrition, actual: Nutrition) {
        assertEquals(expected.kcal, actual.kcal, delta)
        assertEquals(expected.carb, actual.carb, delta)
        assertEquals(expected.protein, actual.protein, delta)
        assertEquals(expected.fat, actual.fat, delta)
    }

    @Test
    fun load_existingMealId_returnsSuccessWithNutrition() = runTest {
        // Given: 음식 A 150g, 음식 B 100g을 담은 식사를 저장해 둠
        val meal = Meal(
            id = "meal_123",
            dateTime = "2026-11-16T12:00",
            mealType = MealType.LUNCH,
            photoPath = "photo.jpg",
            items = listOf(
                MealItem("A", 150.0),
                MealItem("B", 100.0),
            ),
        )
        val mealRepository = FakeMealRepository(listOf(meal))
        val foodRepository = FakeFoodRepository(foods)

        // When
        val viewModel = MealDetailViewModel(mealRepository, foodRepository, "meal_123")

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is MealDetailUiState.Success)
        val success = state as MealDetailUiState.Success

        // 음식별 영양소 검증 (A 150g: 300kcal, 탄 45, 단 15, 지 7.5 / B 100g: 100kcal, 탄 10, 단 5, 지 2)
        assertEquals(2, success.items.size)
        assertEquals("음식A", success.items[0].name)
        assertEquals(150.0, success.items[0].grams, delta)
        assertNutrition(Nutrition(300.0, 45.0, 15.0, 7.5), success.items[0].nutrition)

        assertEquals("음식B", success.items[1].name)
        assertEquals(100.0, success.items[1].grams, delta)
        assertNutrition(Nutrition(100.0, 10.0, 5.0, 2.0), success.items[1].nutrition)

        // 합계 검증 (400kcal, 탄 55g, 단 20g, 지 9.5g)
        assertNutrition(Nutrition(400.0, 55.0, 20.0, 9.5), success.total)
    }

    @Test
    fun load_nonExistingMealId_returnsError() = runTest {
        // Given: 저장되지 않은 id로 조회
        val mealRepository = FakeMealRepository()
        val foodRepository = FakeFoodRepository(foods)

        // When
        val viewModel = MealDetailViewModel(mealRepository, foodRepository, "unknown_id")

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is MealDetailUiState.Error)
        val error = state as MealDetailUiState.Error
        assertEquals(MealDetailViewModel.NOT_FOUND, error.message)
    }
}
