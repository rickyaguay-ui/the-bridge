package com.thebridge.app.data.local

enum class UserMode {
    FOLLOWER,
    CAREGIVER,
    ABIDE,
}

enum class EventSource {
    WORD,
    CONVERSATION,
    SYSTEM,
}

enum class ConversationActor {
    USER,
    ASSISTANT,
}

enum class WalkStatus {
    STRONGHOLD_VICTORY,
    IN_PROGRESS,
    CARRIED_PRAYER,
}

enum class StickyTopic(val label: String, val colorHex: Long) {
    GRIEF("Grief & Comfort", 0xFF5B6C8F),
    HEALING("Healing & Strength", 0xFF2E7D6B),
    PEACE("Peace & Stillness", 0xFF7A6A9B),
    PROVISION("Housing, Work & Provision", 0xFFC48A2C),
}
