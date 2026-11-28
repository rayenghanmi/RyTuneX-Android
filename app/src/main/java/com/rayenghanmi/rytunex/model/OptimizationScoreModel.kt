package com.rayenghanmi.rytunex.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.rayenghanmi.rytunex.theme.SemanticAmber
import com.rayenghanmi.rytunex.theme.SemanticBlue
import com.rayenghanmi.rytunex.theme.SemanticGreen
import com.rayenghanmi.rytunex.theme.SemanticRed

enum class HealthGrade(
    val title: String,
    val color: Color,
    val summary: String
) {
    OPTIMAL(
        title = "Optimal",
        color = SemanticGreen,
        summary = "System is running at peak efficiency with minimal background drain."
    ),
    GREAT(
        title = "Great",
        color = SemanticBlue,
        summary = "System is well optimized with high fluidity and stable standby."
    ),
    MODERATE(
        title = "Moderate",
        color = SemanticAmber,
        summary = "Good baseline, but key deep optimizations remain unapplied."
    ),
    NEEDS_TUNING(
        title = "Needs Tuning",
        color = SemanticRed,
        summary = "High background load, bloatware detected or unoptimized standby."
    )
}

enum class RecommendationActionType {
    NAVIGATE_OPTIMIZATIONS,
    NAVIGATE_DEBLOAT,
    OPEN_WAKELOCKS,
    OPEN_BATTERY,
    RUN_RAM_TRIM,
    RUN_STORAGE_TRIM,
    REQUEST_SHIZUKU
}

data class ScoreRecommendation(
    val id: String,
    val title: String,
    val description: String,
    val pointsGain: Int,
    val actionLabel: String,
    val actionType: RecommendationActionType
)

data class PillarScore(
    val name: String,
    val score: Int,
    val maxScore: Int = 25,
    val icon: ImageVector,
    val color: Color,
    val summary: String,
    val highlights: List<String> = emptyList()
) {
    val progress: Float get() = if (maxScore > 0) (score.toFloat() / maxScore.toFloat()).coerceIn(0f, 1f) else 0f
    val percentFormatted: String get() = "$score / $maxScore pts"
}

data class OptimizationScoreReport(
    val totalScore: Int = 0,
    val grade: HealthGrade = HealthGrade.MODERATE,
    val tuningPillar: PillarScore,
    val debloatPillar: PillarScore,
    val batteryPillar: PillarScore,
    val memoryPillar: PillarScore,
    val recommendations: List<ScoreRecommendation> = emptyList()
)
