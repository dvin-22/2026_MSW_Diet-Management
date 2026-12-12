package com.example.diet_management.ui.input

import com.example.diet_management.fake.FakeFoodRepository
import com.example.diet_management.fake.FakeMealRepository
import com.example.diet_management.fake.FakePhotoStorage
import com.example.diet_management.fake.TestDispatcherRule
import com.example.diet_management.model.Food
import com.example.diet_management.model.MealType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.time.LocalDateTime

class MealInputViewModelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private val delta = 1e-9
    private val rice = Food("A", "쌀밥", "밥류", 100.0, 20.0, 5.0, 2.0)
    private val soup = Food("B", "미역국", "국 및 탕류", 200.0, 10.0, 10.0, 10.0)
    private val fixedNow = LocalDateTime.of(2026, 11, 16, 12, 30)

    private fun createViewModel(mealRepository: FakeMealRepository = FakeMealRepository()) =
        MealInputViewModel(
            mealRepository = mealRepository,
            foodRepository = FakeFoodRepository(listOf(rice, soup)),
            photoStorage = FakePhotoStorage(),
            now = { fixedNow },
        )

    @Test
    fun addFood_calculatesPreviewNutrition() = runTest {
        // Given
        val viewModel = createViewModel()

        // When: 쌀밥 200g + 미역국 50g
        viewModel.addFood(rice, "200")
        viewModel.addFood(soup, "50")

        // Then
        val preview = viewModel.uiState.value.preview
        assertEquals(300.0, preview.kcal, delta)
        assertEquals(45.0, preview.carb, delta)
        assertEquals(15.0, preview.protein, delta)
        assertEquals(9.0, preview.fat, delta)
    }

    @Test
    fun save_withoutPhoto_doesNotSaveAndShowsError() = runTest {
        // Given: 끼니와 음식은 있지만 사진이 없음
        val mealRepository = FakeMealRepository()
        val viewModel = createViewModel(mealRepository)
        viewModel.onMealTypeChange(MealType.LUNCH)
        viewModel.addFood(rice, "200")

        // When
        viewModel.save()

        // Then
        val state = viewModel.uiState.value
        assertTrue(mealRepository.meals.isEmpty())
        assertNull(state.savedMealId)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun addFood_duplicateFood_sumsGrams() = runTest {
        // Given
        val viewModel = createViewModel()

        // When: 같은 음식을 100g, 50g 두 번 담음
        viewModel.addFood(rice, "100")
        viewModel.addFood(rice, "50")

        // Then
        val items = viewModel.uiState.value.items
        assertEquals(1, items.size)
        assertEquals("A", items[0].food.id)
        assertEquals(150.0, items[0].grams, delta)
    }

    @Test
    fun addFood_zeroOrNegativeGrams_showsError() = runTest {
        // Given
        val viewModel = createViewModel()

        // When: 0g과 -10g 입력
        viewModel.addFood(rice, "0")

        // Then
        assertTrue(viewModel.uiState.value.items.isEmpty())
        assertEquals("섭취량은 0보다 큰 숫자로 입력해 주세요.", viewModel.uiState.value.errorMessage)

        // When: -10g 입력
        viewModel.addFood(rice, "-10")

        // Then
        assertTrue(viewModel.uiState.value.items.isEmpty())
        assertEquals("섭취량은 0보다 큰 숫자로 입력해 주세요.", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun removeFood_updatesItemsAndPreview() = runTest {
        // Given: 음식 2개(쌀밥 100g, 미역국 100g)를 담음
        val viewModel = createViewModel()
        viewModel.addFood(rice, "100")
        viewModel.addFood(soup, "100")

        // When: 쌀밥을 뺌
        viewModel.removeFood(rice.id)

        // Then: 남은 음식은 미역국 100g (200kcal, 탄 10, 단 10, 지 10)
        val state = viewModel.uiState.value
        assertEquals(1, state.items.size)
        assertEquals("B", state.items[0].food.id)
        val preview = state.preview
        assertEquals(200.0, preview.kcal, delta)
        assertEquals(10.0, preview.carb, delta)
        assertEquals(10.0, preview.protein, delta)
        assertEquals(10.0, preview.fat, delta)
    }

    @Test
    fun save_futureDateTime_showsError() = runTest {
        // Given: 사진, 끼니, 음식 1개가 있고 날짜를 내일로 설정
        val mealRepository = FakeMealRepository()
        val viewModel = createViewModel(mealRepository)
        viewModel.selectPhoto("fake_photo_uri")
        viewModel.onMealTypeChange(MealType.LUNCH)
        viewModel.addFood(rice, "100")
        viewModel.onDateChange(fixedNow.toLocalDate().plusDays(1))

        // When
        viewModel.save()

        // Then
        val state = viewModel.uiState.value
        assertTrue(mealRepository.meals.isEmpty())
        assertNull(state.savedMealId)
        assertEquals("미래 날짜·시각은 저장할 수 없어요.", state.errorMessage)
    }

    @Test
    fun save_validData_savesMealSuccessfully() = runTest {
        // Given: 사진, 끼니, 음식 1개, 과거/현재 시각 완벽히 설정
        val mealRepository = FakeMealRepository()
        val viewModel = createViewModel(mealRepository)
        viewModel.selectPhoto("fake_photo_uri")
        viewModel.onMealTypeChange(MealType.LUNCH)
        viewModel.addFood(rice, "100")

        // When
        viewModel.save()

        // Then
        val state = viewModel.uiState.value
        assertEquals(1, mealRepository.meals.size)
        assertNotNull(state.savedMealId)
        assertEquals(state.savedMealId, mealRepository.meals[0].id)
        assertNull(state.errorMessage)
    }

    @Test
    fun save_noMealType_showsError() = runTest {
        // Given: 사진과 음식 1개는 설정했으나 끼니 종류를 선택하지 않음
        val mealRepository = FakeMealRepository()
        val viewModel = createViewModel(mealRepository)
        viewModel.selectPhoto("fake_photo_uri")
        viewModel.addFood(rice, "100")

        // When
        viewModel.save()

        // Then
        val state = viewModel.uiState.value
        assertTrue(mealRepository.meals.isEmpty())
        assertNull(state.savedMealId)
        assertEquals("끼니 종류를 선택해 주세요.", state.errorMessage)
    }

    @Test
    fun save_noFood_showsError() = runTest {
        // Given: 사진과 끼니 종류는 설정했으나 음식을 담지 않음
        val mealRepository = FakeMealRepository()
        val viewModel = createViewModel(mealRepository)
        viewModel.selectPhoto("fake_photo_uri")
        viewModel.onMealTypeChange(MealType.LUNCH)

        // When
        viewModel.save()

        // Then
        val state = viewModel.uiState.value
        assertTrue(mealRepository.meals.isEmpty())
        assertNull(state.savedMealId)
        assertEquals("음식을 1개 이상 담아 주세요.", state.errorMessage)
    }

    @Test
    fun selectPhoto_success_setsPhotoPath() = runTest {
        // Given
        val viewModel = createViewModel()

        // When
        viewModel.selectPhoto("test_photo_uri")

        // Then
        val state = viewModel.uiState.value
        assertEquals("fake/photos/test_photo_uri", state.photoPath)
        assertNull(state.errorMessage)
    }

    @Test
    fun selectPhoto_storageFails_showsError() = runTest {
        // Given: PhotoStorage가 예외를 던지도록 설정
        val photoStorage = FakePhotoStorage(error = IOException("파일 저장 실패"))
        val viewModel = MealInputViewModel(
            mealRepository = FakeMealRepository(),
            foodRepository = FakeFoodRepository(listOf(rice, soup)),
            photoStorage = photoStorage,
            now = { fixedNow },
        )

        // When
        viewModel.selectPhoto("test_photo_uri")

        // Then
        val state = viewModel.uiState.value
        assertNull(state.photoPath)
        assertEquals("사진을 저장하지 못했어요.", state.errorMessage)
    }
}
