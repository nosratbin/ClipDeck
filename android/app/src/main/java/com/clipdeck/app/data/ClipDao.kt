package com.clipdeck.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClipDao {
    @Query("SELECT COUNT(*) FROM clips")
    suspend fun count(): Int

    @Query("SELECT * FROM clips ORDER BY createdAt DESC")
    fun observeClips(): Flow<List<Clip>>

    @Query("SELECT COUNT(*) FROM clips WHERE isPinned = 1")
    fun observePinnedCount(): Flow<Int>

    @Query("SELECT * FROM clips WHERE isPinned = 1 ORDER BY createdAt DESC")
    fun observePinned(): Flow<List<Clip>>

    @Query(
        """
        SELECT clips.* FROM clips
        JOIN clips_fts ON clips.id = clips_fts.rowid
        WHERE clips_fts MATCH :query
        ORDER BY clips.createdAt DESC
        """,
    )
    fun search(query: String): Flow<List<Clip>>

    @Query("SELECT * FROM clips WHERE hash = :hash ORDER BY id ASC LIMIT 1")
    suspend fun findByHash(hash: String): Clip?

    @Query("SELECT * FROM clips WHERE id = :id")
    suspend fun getById(id: Long): Clip?

    @Query("UPDATE clips SET createdAt = max(createdAt, :createdAt) WHERE hash = :hash")
    suspend fun bumpByHash(hash: String, createdAt: Long): Int

    // IGNORE avoids REPLACE changing row id when two ingests race on the same hash.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(clip: Clip): Long

    @Query("SELECT COALESCE(MAX(createdAt), 0) FROM clips")
    suspend fun newestCreatedAt(): Long

    @Query("SELECT EXISTS(SELECT 1 FROM clips WHERE text = :text)")
    suspend fun hasText(text: String): Boolean

    @Query("UPDATE clips SET createdAt = max(createdAt, :createdAt) WHERE text = :text")
    suspend fun bumpByText(text: String, createdAt: Long): Int

    @Query("UPDATE clips SET createdAt = :createdAt WHERE id = :id")
    suspend fun bumpCreatedAt(id: Long, createdAt: Long)

    @Query("UPDATE clips SET isPinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean)

    /** FTS stays in sync because `clips_fts_au` fires on any UPDATE. */
    @Query("UPDATE clips SET title = :title, preview = :preview, text = :text, charCount = :charCount WHERE id = :id")
    suspend fun updateContent(id: Long, title: String, preview: String, text: String, charCount: Int)

    @Query("DELETE FROM clips WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM clips WHERE isPinned = 0 AND createdAt < :before")
    suspend fun listUnpinnedOlderThan(before: Long): List<Clip>

    @Query("SELECT * FROM clips WHERE isPinned = 0 ORDER BY createdAt DESC")
    suspend fun listUnpinned(): List<Clip>
}
