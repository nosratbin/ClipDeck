package com.clipdeck.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipRepositoryTest {

    private class FakeClipDao : ClipDao {
        val rows = mutableListOf<Clip>()
        var nextId = 1L

        override fun observeClips(): Flow<List<Clip>> = emptyFlow()
        override fun observePinnedCount(): Flow<Int> = emptyFlow()
        override fun observePinned(): Flow<List<Clip>> = emptyFlow()
        override fun search(query: String): Flow<List<Clip>> = emptyFlow()

        override suspend fun findByHash(hash: String): Clip? = rows.firstOrNull { it.hash == hash }
        override suspend fun getById(id: Long): Clip? = rows.firstOrNull { it.id == id }

        override suspend fun bumpByHash(hash: String, createdAt: Long): Int {
            var n = 0
            rows.replaceAll { row ->
                if (row.hash == hash) {
                    n++
                    row.copy(createdAt = maxOf(row.createdAt, createdAt))
                } else row
            }
            return n
        }

        override suspend fun insert(clip: Clip): Long {
            if (rows.any { it.hash == clip.hash }) return -1L
            val id = nextId++
            rows.add(clip.copy(id = id))
            return id
        }

        override suspend fun bumpCreatedAt(id: Long, createdAt: Long) {
            val i = rows.indexOfFirst { it.id == id }
            if (i >= 0) rows[i] = rows[i].copy(createdAt = createdAt)
        }

        override suspend fun setPinned(id: Long, pinned: Boolean) {
            val i = rows.indexOfFirst { it.id == id }
            if (i >= 0) rows[i] = rows[i].copy(isPinned = pinned)
        }

        override suspend fun updateContent(id: Long, title: String, preview: String, text: String, charCount: Int) {
            val i = rows.indexOfFirst { it.id == id }
            if (i >= 0) rows[i] = rows[i].copy(title = title, preview = preview, text = text, charCount = charCount)
        }

        override suspend fun delete(id: Long) {
            rows.removeIf { it.id == id }
        }

        override suspend fun count(): Int = rows.size

        override suspend fun listUnpinnedOlderThan(before: Long): List<Clip> =
            rows.filter { !it.isPinned && it.createdAt < before }

        override suspend fun listUnpinned(): List<Clip> = rows.filter { !it.isPinned }

        override suspend fun newestCreatedAt(): Long = rows.maxOfOrNull { it.createdAt } ?: 0L

        override suspend fun hasText(text: String): Boolean = rows.any { it.text == text }

        override suspend fun bumpByText(text: String, createdAt: Long): Int {
            var n = 0
            rows.replaceAll { row ->
                if (row.text == text) {
                    n++
                    row.copy(createdAt = maxOf(row.createdAt, createdAt))
                } else row
            }
            return n
        }
    }

    private fun repo(dao: FakeClipDao) = ClipRepository(dao, java.io.File(System.getProperty("java.io.tmpdir") ?: "."))

    @Test
    fun ingestDedupesAndBumpsCreatedAt() = runBlocking {
        val dao = FakeClipDao()
        val repo = repo(dao)
        val first = repo.ingest("text", "hello", "hello", "hello", "com.a", createdAt = 1)
        val second = repo.ingest("text", "hello", "hello", "hello", "com.a", createdAt = 99)
        assertEquals(first, second)
        assertEquals(1, dao.rows.size)
        assertEquals(99L, dao.rows.single().createdAt)
    }

    @Test
    fun selfWriteWithSourceIdBumpsThatRow() = runBlocking {
        val dao = FakeClipDao()
        val repo = repo(dao)
        val original = repo.ingest("text", "x", "x", "x", "com.other", createdAt = 1)
        val again = repo.ingest("text", "x", "x", "x", null, self = true, sourceId = original, createdAt = 2)
        assertEquals(original, again)
        assertEquals(1, dao.rows.size)
        assertEquals(2L, dao.rows.single().createdAt)
    }

    @Test
    fun updateTextRewritesTitlePreviewAndCount() = runBlocking {
        val dao = FakeClipDao()
        val repo = repo(dao)
        val id = repo.ingest("text", "old", "old", "old", "com.a", createdAt = 1)
        val changed = repo.updateText(id, "first line\nsecond line")
        assertTrue(changed)
        val row = dao.rows.single()
        assertEquals("first line", row.title)
        assertEquals("second line", row.preview)
        assertEquals("first line\nsecond line", row.text)
        assertEquals(22, row.charCount)
    }

    @Test
    fun updateTextIgnoresBlankAndUnchanged() = runBlocking {
        val dao = FakeClipDao()
        val repo = repo(dao)
        val id = repo.ingest("text", "same", "same", "same", "com.a", createdAt = 1)
        assertTrue(!repo.updateText(id, "   "))
        assertTrue(!repo.updateText(id, "same"))
        assertEquals("same", dao.rows.single().title)
    }

    @Test
    fun textLookupIgnoresSourceSoLocalCaptureNeverDuplicatesTheHook() = runBlocking {
        val dao = FakeClipDao()
        val repo = repo(dao)
        repo.ingest("text", "hi", "hi", "hi", "com.hooked", createdAt = 5)
        assertTrue(repo.hasText("hi"))
        assertTrue(!repo.hasText("other"))
        assertEquals(5L, repo.newestCreatedAt())
        assertTrue(repo.bumpText("hi", at = 50))
        assertTrue(!repo.bumpText("other", at = 60))
        assertEquals(1, dao.rows.size)
        assertEquals(50L, dao.rows.single().createdAt)
    }

    @Test
    fun retentionKeepsPinnedAndDeletesFilesNotCalledHere() = runBlocking {
        val dao = FakeClipDao()
        val repo = repo(dao)
        val pinned = repo.ingest("text", "p", "p", "p", "com.a", createdAt = 1)
        val old = repo.ingest("text", "o", "o", "o", "com.a", createdAt = 2)
        repo.setPinned(pinned, true)
        repo.applyRetention(Retention.MaxAge(1), now = 86_400_000L + 10)
        assertTrue(dao.rows.any { it.id == pinned })
        assertTrue(dao.rows.none { it.id == old })
    }
}
