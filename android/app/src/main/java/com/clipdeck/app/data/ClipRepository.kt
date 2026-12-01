package com.clipdeck.app.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.security.MessageDigest

sealed interface Retention {
    data object Forever : Retention
    data class MaxAge(val days: Int) : Retention
    data class MaxCount(val count: Int) : Retention
}

class ClipRepository(
    private val dao: ClipDao,
    private val filesDir: File,
) {

    suspend fun ingest(
        kind: String,
        title: String,
        preview: String,
        fullText: String?,
        sourcePackage: String?,
        self: Boolean = false,
        sourceId: Long? = null,
        isSensitive: Boolean = false,
        createdAt: Long = System.currentTimeMillis(),
        html: String? = null,
        uri: String? = null,
        mime: String? = null,
        label: String? = null,
        sourceLabel: String? = null,
        imageBytes: ByteArray? = null,
    ): Long {
        // A self-write from a clip opened in the app bumps that exact row. No duplicate.
        if (sourceId != null) {
            dao.bumpCreatedAt(sourceId, createdAt)
            return sourceId
        }

        val pkg = if (self) SELF_PACKAGE else sourcePackage
        val text = fullText ?: preview
        val hash = sha256("$kind\n$text\n${uri.orEmpty()}\n${pkg.orEmpty()}")

        // Two statements, each atomic. max() keeps the newest timestamp when ingests race.
        if (dao.bumpByHash(hash, createdAt) > 0) {
            return dao.findByHash(hash)?.id ?: 0L
        }

        var imagePath: String? = null
        var thumbPath: String? = null
        if (imageBytes != null && imageBytes.isNotEmpty()) {
            val clipsDir = File(filesDir, "clips").apply { mkdirs() }
            val thumbsDir = File(filesDir, "thumbs").apply { mkdirs() }
            val ext = mime?.substringAfter('/')?.takeIf { it.length in 3..5 } ?: "bin"
            val imageFile = File(clipsDir, "$hash.$ext")
            imageFile.writeBytes(imageBytes)
            imagePath = imageFile.absolutePath
            val thumbFile = File(thumbsDir, "$hash.jpg")
            runCatching {
                val source = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size) ?: error("decode failed")
                val scale = minOf(1f, THUMB_PX.toFloat() / maxOf(source.width, source.height))
                val thumb = Bitmap.createScaledBitmap(
                    source,
                    maxOf(1, (source.width * scale).toInt()),
                    maxOf(1, (source.height * scale).toInt()),
                    true,
                )
                thumbFile.outputStream().use { thumb.compress(Bitmap.CompressFormat.JPEG, 80, it) }
                thumb.recycle()
                if (source !== thumb) source.recycle()
            }.onFailure { thumbFile.delete() }
            if (thumbFile.exists()) thumbPath = thumbFile.absolutePath
        }

        val id = dao.insert(
            Clip(
                kind = kind,
                title = title,
                preview = preview,
                text = text,
                createdAt = createdAt,
                hash = hash,
                html = html,
                uri = uri,
                mime = mime,
                imagePath = imagePath,
                thumbPath = thumbPath,
                label = label,
                sourcePackage = pkg,
                sourceLabel = sourceLabel,
                isSensitive = isSensitive,
                sizeBytes = imageBytes?.size?.toLong() ?: 0,
                charCount = text.length,
            ),
        )
        if (id >= 0) return id
        return dao.findByHash(hash)?.id ?: 0L
    }

    suspend fun applyRetention(policy: Retention, now: Long = System.currentTimeMillis()) {
        when (policy) {
            is Retention.MaxAge -> dao.listUnpinnedOlderThan(now - policy.days * 86_400_000L)
            is Retention.MaxCount -> dao.listUnpinned().drop(policy.count.coerceAtLeast(0))
            Retention.Forever -> emptyList()
        }.forEach { delete(it.id) }
    }

    suspend fun setPinned(id: Long, pinned: Boolean) = dao.setPinned(id, pinned)

    suspend fun delete(id: Long) {
        val clip = dao.getById(id) ?: return
        deleteFiles(clip)
        dao.delete(id)
    }

    suspend fun count(): Int = dao.count()

    suspend fun newestCreatedAt(): Long = dao.newestCreatedAt()

    /** True if any clip, from any source, already holds this text (or image URI). */
    suspend fun hasText(text: String): Boolean = dao.hasText(text)

    /** Moves every clip with this text to the top. Returns false if none exists. */
    suspend fun bumpText(text: String, at: Long = System.currentTimeMillis()): Boolean = dao.bumpByText(text, at) > 0

    /**
     * Rewrite a clip's text in place. The hash is deliberately left alone: it is
     * the ingest dedupe identity, not a content fingerprint, and rehashing could
     * collide with another row and kill the write.
     */
    suspend fun updateText(id: Long, newText: String): Boolean {
        val clip = dao.getById(id) ?: return false
        val text = newText.trim()
        if (text.isEmpty() || text == (clip.text ?: clip.title)) return false
        val title = text.lineSequence().firstOrNull { it.isNotBlank() }?.trim()?.take(MAX_TITLE) ?: clip.title
        val preview = text.removePrefix(title).trim().take(MAX_PREVIEW)
        dao.updateContent(id, title, preview, text, text.length)
        return true
    }

    fun search(query: String) = dao.search("\"" + query.replace("\"", "\"\"") + "\"")

    private fun deleteFiles(clip: Clip) {
        listOfNotNull(clip.imagePath, clip.thumbPath).forEach { path ->
            runCatching { File(path).delete() }
        }
    }

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    companion object {
        const val SELF_PACKAGE = "com.clipdeck.app"
        private const val THUMB_PX = 512
        private const val MAX_TITLE = 200
        private const val MAX_PREVIEW = 240
    }
}
