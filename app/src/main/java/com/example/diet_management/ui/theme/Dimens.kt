package com.example.diet_management.ui.theme

import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * 간격 규칙(4dp 단위). 화면에서는 숫자 대신 이 값을 쓴다.
 *
 * - xs(4): 한 묶음 안의 줄 사이(제목과 부제, 아이콘과 글자)
 * - sm(8): 라벨과 그 아래 내용, 칩·버튼 사이
 * - md(12): 카드와 카드 사이, 썸네일 목록 행의 안쪽 여백
 * - lg(16): 화면 좌우 여백, 카드 안쪽 여백
 * - xl(24): 섹션과 섹션 사이
 */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
}

/** 모든 카드가 같은 바탕색(surfaceContainer)을 쓰도록 하는 기본값. */
object AppCardDefaults {
    @Composable
    fun colors(): CardColors =
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
}
