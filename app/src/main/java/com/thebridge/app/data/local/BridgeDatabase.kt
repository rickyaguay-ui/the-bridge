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
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(BridgeTypeConverters::class)
abstract class BridgeDatabase : RoomDatabase() {
    abstract fun onboardingDao(): OnboardingDao
    abstract fun wordDao(): WordDao
    abstract fun conversationDao(): ConversationDao
    abstract fun eventLogDao(): EventLogDao
    abstract fun stoneOfRemembranceDao(): StoneOfRemembranceDao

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
                .addMigrations(MIGRATION_1_2)
                .build()
        }
    }
}
