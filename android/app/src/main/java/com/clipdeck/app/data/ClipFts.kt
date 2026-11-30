package com.clipdeck.app.data

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.PrimaryKey

// FTS4 mirror of searchable title/preview. Kept in sync by triggers in ClipDatabase.
// Schema stays at 2 columns so existing v1 databases migrate without data loss.
@Entity(tableName = "clips_fts")
@Fts4
data class ClipFts(
    @PrimaryKey val rowid: Long = 0,
    val title: String = "",
    val preview: String = "",
)
