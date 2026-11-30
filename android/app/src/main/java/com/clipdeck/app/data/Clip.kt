package com.clipdeck.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "clips",
    indices = [Index(value = ["hash"], unique = true), Index("createdAt"), Index("isPinned")],
)
data class Clip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String, // text, link, image, code, intent, html, file
    val title: String,
    val preview: String,
    val text: String? = null,
    val createdAt: Long,
    val hash: String = "",
    val html: String? = null,
    val uri: String? = null,
    val mime: String? = null,
    val imagePath: String? = null,
    val thumbPath: String? = null,
    val label: String? = null,
    val sourcePackage: String? = null,
    val sourceLabel: String? = null,
    val isPinned: Boolean = false,
    val isSensitive: Boolean = false,
    val sizeBytes: Long = 0,
    val charCount: Int = 0,
) {
    /** Length to show when ingest recorded no character count. */
    val displayChars: Int get() = if (charCount > 0) charCount else (text ?: title).length

    /** Byte size, falling back to the shown length when ingest recorded none. */
    val approxBytes: Long get() = if (sizeBytes > 0) sizeBytes else displayChars.toLong()
}
