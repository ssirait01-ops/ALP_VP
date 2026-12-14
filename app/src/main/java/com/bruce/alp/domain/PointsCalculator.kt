package com.bruce.alp.domain

enum class PointLevel(val minPoints: Int) {
    PEMULA(0),
    KONSISTEN(200),
    ATLET(500),
    LEGENDA(1000),
}

data class PointsLevelInfo(
    val level: PointLevel,
    val totalPoints: Int,
    val levelMinPoints: Int,
    val nextLevelMinPoints: Int?,
    val progress: Float,
    val pointsToNext: Int?,
)

/** Level poin dihitung dari total poin, murni Kotlin dan mudah dites. */
object PointsCalculator {

    fun levelInfo(totalPoints: Int): PointsLevelInfo {
        val safeTotal = totalPoints.coerceAtLeast(0)
        val level = PointLevel.entries.last { safeTotal >= it.minPoints }
        val next = PointLevel.entries.getOrNull(level.ordinal + 1)

        val progress = if (next == null) {
            1f
        } else {
            val span = (next.minPoints - level.minPoints).coerceAtLeast(1)
            ((safeTotal - level.minPoints).toFloat() / span).coerceIn(0f, 1f)
        }

        return PointsLevelInfo(
            level = level,
            totalPoints = safeTotal,
            levelMinPoints = level.minPoints,
            nextLevelMinPoints = next?.minPoints,
            progress = progress,
            pointsToNext = next?.let { (it.minPoints - safeTotal).coerceAtLeast(0) },
        )
    }
}
