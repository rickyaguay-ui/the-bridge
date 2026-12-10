package com.thebridge.app.domain.plan

/**
 * Deterministic, offline-only 30-morning Follower Mode reading structure.
 * No streak counters, no percentages, no "of 30" progress badges.
 */
data class FollowerPlanDay(
    val dayNumber: Int,
    val contentKey: String,
    val title: String,
    val scriptureRef: String,
    val promptLine: String,
)

object FollowerPlanCatalog {
    val entries: List<FollowerPlanDay> = (1..30).map { day ->
        val refs = listOf(
            "Psalm 23:1-3" to "The Shepherd who walks ahead",
            "Matthew 11:28-30" to "Come as you are and rest",
            "Psalm 46:10" to "Be still in a loud day",
            "John 1:1-5" to "Light in the dark",
            "Proverbs 3:5-6" to "Trust without forcing the path",
            "Psalm 139:1-4" to "Already known, already seen",
            "Isaiah 41:10" to "Not walking alone",
            "Romans 8:1-2" to "No condemnation here",
            "Psalm 121:1-2" to "Where help comes from",
            "Philippians 4:6-7" to "Bringing what is heavy",
        )
        val (ref, title) = refs[(day - 1) % refs.size]
        val suffix = if (day > 10) " (Morning $day)" else ""
        FollowerPlanDay(
            dayNumber = day,
            contentKey = "follower_morning_%02d".format(day),
            title = "$title$suffix",
            scriptureRef = ref,
            promptLine = "Read it once. Sit with whatever stands out.",
        )
    }

    fun byDay(dayNumber: Int): FollowerPlanDay? = entries.firstOrNull { it.dayNumber == dayNumber }
}
