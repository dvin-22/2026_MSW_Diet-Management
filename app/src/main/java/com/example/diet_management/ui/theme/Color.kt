package com.example.diet_management.ui.theme

import androidx.compose.ui.graphics.Color

// 자몽(grapefruit) 단색 팔레트. 컴포넌트에서는 이 값을 직접 쓰지 말고 MaterialTheme.colorScheme으로 참조한다.
// 모든 글자/배경 조합은 WCAG 대비 4.5:1 이상으로 맞췄다.
//
// 화면에서 쓰는 주요 색은 아래 5가지 역할로 제한한다.
//   1. primary          : 행동(FAB·저장)과 선택 표시, 핵심 수치 강조
//   2. background       : 화면 바탕
//   3. surfaceContainer : 카드 바탕(AppCardDefaults.colors())
//   4. onSurface        : 본문 글자
//   5. onSurfaceVariant : 보조 글자(시각, g, 설명)
// 차트의 탄·단·지 색(MacroColors)은 데이터 구분용이라 따로 둔다.

// ---- 라이트 ----
// 브랜드 자몽색 #F2735A는 흰 글자와 대비가 2.9:1이라, 글자·버튼에 쓰이는 primary는 한 단계 진하게 둔다.
val GrapefruitLightPrimary = Color(0xFFAD3F28)
val GrapefruitLightOnPrimary = Color(0xFFFFFFFF)
val GrapefruitLightPrimaryContainer = Color(0xFFFFDAD2)
val GrapefruitLightOnPrimaryContainer = Color(0xFF3D0A02)
val GrapefruitLightSecondary = Color(0xFF87574D)
val GrapefruitLightOnSecondary = Color(0xFFFFFFFF)
val GrapefruitLightSecondaryContainer = Color(0xFFFFDAD2)
val GrapefruitLightOnSecondaryContainer = Color(0xFF33150F)
val GrapefruitLightTertiary = Color(0xFF904A43)
val GrapefruitLightOnTertiary = Color(0xFFFFFFFF)
val GrapefruitLightTertiaryContainer = Color(0xFFFFDAD6)
val GrapefruitLightOnTertiaryContainer = Color(0xFF3B0907)
val GrapefruitLightBackground = Color(0xFFFFF8F6)
val GrapefruitLightOnBackground = Color(0xFF251916)
val GrapefruitLightSurfaceVariant = Color(0xFFF5DDD8)
val GrapefruitLightOnSurfaceVariant = Color(0xFF534340)
val GrapefruitLightOutline = Color(0xFF85736F)
val GrapefruitLightOutlineVariant = Color(0xFFD8C2BD)
val GrapefruitLightSurfaceContainerLowest = Color(0xFFFFFFFF)
val GrapefruitLightSurfaceContainerLow = Color(0xFFFFF0ED)
val GrapefruitLightSurfaceContainer = Color(0xFFFCEAE5)
val GrapefruitLightSurfaceContainerHigh = Color(0xFFF6E4E0)
val GrapefruitLightSurfaceContainerHighest = Color(0xFFF0DFDA)

// ---- 다크 ----
// 배경·surface까지 자몽 계열의 어두운 톤, primary는 밝은 자몽색(#F2735A).
val GrapefruitDarkPrimary = Color(0xFFF2735A)
val GrapefruitDarkOnPrimary = Color(0xFF3D0A02)
val GrapefruitDarkPrimaryContainer = Color(0xFF8C2E1A)
val GrapefruitDarkOnPrimaryContainer = Color(0xFFFFDAD2)
val GrapefruitDarkSecondary = Color(0xFFE7BDB3)
val GrapefruitDarkOnSecondary = Color(0xFF442A23)
val GrapefruitDarkSecondaryContainer = Color(0xFF5D3F38)
val GrapefruitDarkOnSecondaryContainer = Color(0xFFFFDAD2)
val GrapefruitDarkTertiary = Color(0xFFFFB3AA)
val GrapefruitDarkOnTertiary = Color(0xFF561E19)
val GrapefruitDarkTertiaryContainer = Color(0xFF73332D)
val GrapefruitDarkOnTertiaryContainer = Color(0xFFFFDAD6)
val GrapefruitDarkBackground = Color(0xFF1D1210)
val GrapefruitDarkOnBackground = Color(0xFFF1DFDA)
val GrapefruitDarkSurfaceVariant = Color(0xFF534340)
val GrapefruitDarkOnSurfaceVariant = Color(0xFFD8C2BD)
val GrapefruitDarkOutline = Color(0xFFA08C88)
val GrapefruitDarkOutlineVariant = Color(0xFF534340)
val GrapefruitDarkSurfaceContainerLowest = Color(0xFF170D0B)
val GrapefruitDarkSurfaceContainerLow = Color(0xFF261A17)
val GrapefruitDarkSurfaceContainer = Color(0xFF2A1E1B)
val GrapefruitDarkSurfaceContainerHigh = Color(0xFF352825)
val GrapefruitDarkSurfaceContainerHighest = Color(0xFF40332F)
