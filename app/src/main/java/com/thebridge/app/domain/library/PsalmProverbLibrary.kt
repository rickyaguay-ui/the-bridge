package com.thebridge.app.domain.library

/**
 * Locked 12-category Psalms & Proverbs structure (offline-first).
 */
data class PsalmProverbCategory(
    val id: String,
    val title: String,
    val sampleReference: String,
    val sampleLine: String,
)

object PsalmProverbCatalog {
    val categories: List<PsalmProverbCategory> = listOf(
        PsalmProverbCategory("stillness", "Stillness", "Psalm 46:10", "Be still, and know that I am God."),
        PsalmProverbCategory("wisdom", "Wisdom", "Proverbs 3:5-6", "Trust in the Lord with all your heart."),
        PsalmProverbCategory("courage", "Courage", "Psalm 27:1", "The Lord is my light and my salvation."),
        PsalmProverbCategory("peace", "Peace", "Psalm 29:11", "The Lord blesses his people with peace."),
        PsalmProverbCategory("gratitude", "Gratitude", "Psalm 107:1", "Give thanks to the Lord, for he is good."),
        PsalmProverbCategory("mercy", "Mercy", "Psalm 103:8", "The Lord is compassionate and gracious."),
        PsalmProverbCategory("guidance", "Guidance", "Proverbs 16:9", "In their hearts humans plan their course, but the Lord establishes their steps."),
        PsalmProverbCategory("refuge", "Refuge", "Psalm 91:1-2", "Whoever dwells in the shelter of the Most High will rest in the shadow of the Almighty."),
        PsalmProverbCategory("honesty", "Honesty", "Psalm 51:10", "Create in me a pure heart, O God."),
        PsalmProverbCategory("patience", "Patience", "Psalm 37:7", "Be still before the Lord and wait patiently for him."),
        PsalmProverbCategory("strength", "Strength", "Psalm 28:7", "The Lord is my strength and my shield."),
        PsalmProverbCategory("hope", "Hope", "Psalm 130:5", "I wait for the Lord, my whole being waits, and in his word I put my hope."),
    )
}
