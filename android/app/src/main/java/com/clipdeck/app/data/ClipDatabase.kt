package com.clipdeck.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Clip::class, ClipFts::class],
    version = 3,
    exportSchema = false,
)
abstract class ClipDatabase : RoomDatabase() {
    abstract fun clipDao(): ClipDao

    companion object {
        private val FTS_TRIGGERS = listOf(
            """
            CREATE TRIGGER IF NOT EXISTS clips_fts_ai AFTER INSERT ON clips BEGIN
                INSERT INTO clips_fts(rowid, title, preview) VALUES (new.id, new.title, new.preview);
            END
            """.trimIndent(),
            """
            CREATE TRIGGER IF NOT EXISTS clips_fts_ad AFTER DELETE ON clips BEGIN
                DELETE FROM clips_fts WHERE rowid = old.id;
            END
            """.trimIndent(),
            """
            CREATE TRIGGER IF NOT EXISTS clips_fts_au AFTER UPDATE ON clips BEGIN
                DELETE FROM clips_fts WHERE rowid = old.id;
                INSERT INTO clips_fts(rowid, title, preview) VALUES (new.id, new.title, new.preview);
            END
            """.trimIndent(),
        )

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                listOf(
                    "ALTER TABLE clips ADD COLUMN html TEXT",
                    "ALTER TABLE clips ADD COLUMN uri TEXT",
                    "ALTER TABLE clips ADD COLUMN mime TEXT",
                    "ALTER TABLE clips ADD COLUMN imagePath TEXT",
                    "ALTER TABLE clips ADD COLUMN thumbPath TEXT",
                    "ALTER TABLE clips ADD COLUMN label TEXT",
                    "ALTER TABLE clips ADD COLUMN sourceLabel TEXT",
                    "ALTER TABLE clips ADD COLUMN sizeBytes INTEGER NOT NULL DEFAULT 0",
                    "ALTER TABLE clips ADD COLUMN charCount INTEGER NOT NULL DEFAULT 0",
                    "DROP INDEX IF EXISTS `index_clips_hash`",
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_clips_hash` ON clips (`hash`)",
                    "CREATE INDEX IF NOT EXISTS `index_clips_isPinned` ON clips (`isPinned`)",
                ).forEach { db.execSQL(it) }
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE clips ADD COLUMN text TEXT")
                db.execSQL("UPDATE clips SET text = preview WHERE text IS NULL")
            }
        }

        fun build(context: Context): ClipDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                ClipDatabase::class.java,
                "clipdeck.db",
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).addCallback(
                object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        FTS_TRIGGERS.forEach { db.execSQL(it) }
                        db.execSQL("INSERT INTO clips_fts(rowid, title, preview) SELECT id, title, preview FROM clips")
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        FTS_TRIGGERS.forEach { db.execSQL(it) }
                    }
                },
            ).build()
    }
}
