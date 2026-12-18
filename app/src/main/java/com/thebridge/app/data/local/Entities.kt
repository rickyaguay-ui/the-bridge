package com.thebridge.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Long = 1,
    val selectedMode: UserMode? = null,
    val covenantAcceptedAtEpochMillis: Long,
    val covenantCopyVersion: Int,
    val dataControlAcknowledged: Boolean,
)

@Entity(tableName = "word_content")
data class WordContentEntity(
    @PrimaryKey val contentKey: String,
    val title: String,
    val body: String,
    val contentType: String,
    val progressionIndex: Int,
    val approvedAtEpochMillis: Long,
)

@Entity(
    tableName = "word_progress",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = WordContentEntity::class,
            parentColumns = ["contentKey"],
            childColumns = ["contentKey"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["profileId", "contentKey"], unique = true),
        Index(value = ["profileId"]),
        Index(value = ["contentKey"]),
    ],
)
data class WordProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long = 1,
    val contentKey: String,
    val lastViewedAtEpochMillis: Long,
    val completedAtEpochMillis: Long? = null,
)

@Entity(tableName = "conversation_entry", indices = [Index(value = ["sessionId", "createdAtEpochMillis"])])
data class ConversationEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val actor: ConversationActor,
    val message: String,
    val disclaimerAcceptedAtEpochMillis: Long,
    val createdAtEpochMillis: Long,
    val humanApproved: Boolean = false,
)

@Entity(
    tableName = "wordforge_decision",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationEntryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["conversationEntryId"])],
)
data class WordForgeDecisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationEntryId: Long,
    val eventWindowStartEpochMillis: Long,
    val eventWindowEndEpochMillis: Long,
    val allowed: Boolean,
    val ruleVersion: Int,
    val rationale: String,
)

@Entity(tableName = "user_event_log", indices = [Index(value = ["source", "createdAtEpochMillis"])])
data class UserEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: EventSource,
    val eventType: String,
    val payload: String,
    val createdAtEpochMillis: Long,
)

@Entity(tableName = "stones_of_remembrance", indices = [Index(value = ["createdAtEpochMillis"])])
data class StoneOfRemembranceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val whatIAsked: String,
    val whatGodDid: String,
    val rememberedOnLabel: String,
    val createdAtEpochMillis: Long,
)

@Entity(tableName = "sticky_notes", indices = [Index(value = ["archived", "updatedAtEpochMillis"])])
data class StickyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteText: String,
    val categoryTag: String,
    val archived: Boolean = false,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

@Entity(tableName = "walk_milestones", indices = [Index(value = ["mosaicPackId", "unlockedAtEpochMillis"])])
data class WalkMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mosaicPackId: String,
    val stoneId: String,
    val status: WalkStatus,
    val reflectionNote: String,
    val unlockedAtEpochMillis: Long,
)

@Entity(tableName = "caregiver_sanctuary_config")
data class CaregiverSanctuaryEntity(
    @PrimaryKey val id: Long = 1,
    val localChurchName: String = "C4 Ministries",
    val youtubeChannelUrl: String = "",
    val customSanctuaryImageUri: String? = null,
    val customScreenImageUri: String? = null,
    val highContrastEnabled: Boolean = false,
    val updatedAtEpochMillis: Long = 0L,
)
