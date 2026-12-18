package com.thebridge.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [
        UserProfileEntity::class,
        WordContentEntity::class,
        WordProgressEntity::class,
        ConversationEntryEntity::class,
        WordForgeDecisionEntity::class,
        UserEventEntity::class,
        StoneOfRemembranceEntity::class,
        StickyNoteEntity::class,
        WalkMilestoneEntity::class,
        CaregiverSanctuaryEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
@TypeConverters(BridgeTypeConverters::class)
abstract class BridgeDatabase : RoomDatabase() {
    abstract fun onboardingDao(): OnboardingDao
    abstract fun wordDao(): WordDao
    abstract fun conversationDao(): ConversationDao
    abstract fun eventLogDao(): EventLogDao
    abstract fun stoneOfRemembranceDao(): StoneOfRemembranceDao
    abstract fun stickyNoteDao(): StickyNoteDao
    abstract fun walkMilestoneDao(): WalkMilestoneDao
    abstract fun caregiverSanctuaryDao(): CaregiverSanctuaryDao

    companion object {
        private const val DATABASE_NAME = "the-bridge.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `stones_of_remembrance` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `whatIAsked` TEXT NOT NULL,
                        `whatGodDid` TEXT NOT NULL,
                        `rememberedOnLabel` TEXT NOT NULL,
                        `createdAtEpochMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_stones_of_remembrance_createdAtEpochMillis` ON `stones_of_remembrance` (`createdAtEpochMillis`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sticky_notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `noteText` TEXT NOT NULL,
                        `categoryTag` TEXT NOT NULL,
                        `archived` INTEGER NOT NULL DEFAULT 0,
                        `createdAtEpochMillis` INTEGER NOT NULL,
                        `updatedAtEpochMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_sticky_notes_archived_updatedAtEpochMillis` ON `sticky_notes` (`archived`, `updatedAtEpochMillis`)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `walk_milestones` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `mosaicPackId` TEXT NOT NULL,
                        `stoneId` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `reflectionNote` TEXT NOT NULL,
                        `unlockedAtEpochMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_walk_milestones_mosaicPackId_unlockedAtEpochMillis` ON `walk_milestones` (`mosaicPackId`, `unlockedAtEpochMillis`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `caregiver_sanctuary_config` (
                        `id` INTEGER NOT NULL PRIMARY KEY,
                        `localChurchName` TEXT NOT NULL,
                        `youtubeChannelUrl` TEXT NOT NULL,
                        `customSanctuaryImageUri` TEXT,
                        `customScreenImageUri` TEXT,
                        `highContrastEnabled` INTEGER NOT NULL DEFAULT 0,
                        `updatedAtEpochMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: BridgeDatabase? = null

        fun getInstance(context: Context): BridgeDatabase =
            instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }

        private fun buildDatabase(context: Context): BridgeDatabase {
            val supportFactory = SupportFactory(
                DatabasePassphraseProvider(context).getOrCreatePassphrase(),
            )

            return Room.databaseBuilder(context, BridgeDatabase::class.java, DATABASE_NAME)
                .openHelperFactory(supportFactory)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
        }
    }
}
