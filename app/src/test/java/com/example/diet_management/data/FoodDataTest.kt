package com.example.diet_management.data

import com.example.diet_management.model.Food
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FoodDataTest {

    private fun loadFoods(): List<Food> {
        val file = listOf(
            File("app/src/main/assets/foods.json"),
            File("src/main/assets/foods.json"),
        ).firstOrNull { it.exists() }
            ?: throw IllegalStateException("foods.json 파일을 찾을 수 없습니다.")

        val text = file.readText()
        return Json.decodeFromString<List<Food>>(text)
    }

    @Test
    fun foods_count_is100() {
        // Given & When
        val foods = loadFoods()

        // Then
        assertEquals("음식 개수는 100개여야 합니다.", 100, foods.size)
    }

    @Test
    fun foods_ids_areUnique() {
        // Given & When
        val foods = loadFoods()

        // Then
        val ids = foods.map { it.id }
        val duplicates = ids.groupBy { it }.filter { it.value.size > 1 }.keys
        assertTrue("중복된 id가 존재합니다: $duplicates", duplicates.isEmpty())
        assertEquals("음식 id는 모두 중복되지 않아야 합니다.", foods.size, ids.toSet().size)
    }

    @Test
    fun foods_names_areNotBlank() {
        // Given & When
        val foods = loadFoods()

        // Then
        foods.forEach { food ->
            assertTrue("음식 id:${food.id}의 이름이 비어 있습니다.", food.name.isNotBlank())
        }
    }

    @Test
    fun foods_nutritionValues_areNonNegative() {
        // Given & When
        val foods = loadFoods()

        // Then
        foods.forEach { food ->
            assertTrue(
                "음식 ${food.id}(${food.name})의 kcalPer100g(${food.kcalPer100g})이 0 이상이어야 합니다.",
                food.kcalPer100g >= 0,
            )
            assertTrue(
                "음식 ${food.id}(${food.name})의 carbPer100g(${food.carbPer100g})이 0 이상이어야 합니다.",
                food.carbPer100g >= 0,
            )
            assertTrue(
                "음식 ${food.id}(${food.name})의 proteinPer100g(${food.proteinPer100g})이 0 이상이어야 합니다.",
                food.proteinPer100g >= 0,
            )
            assertTrue(
                "음식 ${food.id}(${food.name})의 fatPer100g(${food.fatPer100g})이 0 이상이어야 합니다.",
                food.fatPer100g >= 0,
            )
        }
    }
}
