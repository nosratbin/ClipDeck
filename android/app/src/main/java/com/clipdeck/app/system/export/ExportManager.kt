package com.clipdeck.app.system.export

import android.content.Context
import android.net.Uri
import com.clipdeck.app.data.Clip
import com.clipdeck.app.data.ClipRepository
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

// JSON + image zip, fully local. No network, no cloud. docs/PRD.md.
class ExportManager(
    private val context: Context,
    private val repository: ClipRepository,
) {

    fun export(clips: List<Clip>): File {
        val dir = File(context.getExternalFilesDir(null), "exports").apply { mkdirs() }
        val file = File(dir, "clipdeck-${System.currentTimeMillis()}.zip")
        ZipOutputStream(file.outputStream()).use { zip ->
            val array = JSONArray()
            clips.forEach { clip ->
                array.put(
                    JSONObject().apply {
                        put("kind", clip.kind)
                        put("title", clip.title)
                        put("preview", clip.preview)
                        put("text", clip.text)
                        put("createdAt", clip.createdAt)
                        put("hash", clip.hash)
                        put("html", clip.html)
                        put("uri", clip.uri)
                        put("mime", clip.mime)
                        put("label", clip.label)
                        put("sourcePackage", clip.sourcePackage)
                        put("sourceLabel", clip.sourceLabel)
                        put("isPinned", clip.isPinned)
                        put("isSensitive", clip.isSensitive)
                        put("imageName", clip.imagePath?.let { File(it).name })
                        put("thumbName", clip.thumbPath?.let { File(it).name })
                    },
                )
                listOfNotNull(clip.imagePath, clip.thumbPath).forEach { path ->
                    val source = File(path)
                    if (source.exists()) {
                        zip.putNextEntry(ZipEntry(source.name))
                        source.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                }
            }
            zip.putNextEntry(ZipEntry("clips.json"))
            zip.write(array.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        return file
    }

    suspend fun import(uri: Uri): Int {
        val assets = HashMap<String, ByteArray>()
        val json = StringBuilder()
        ZipInputStream(context.contentResolver.openInputStream(uri)).use { zip ->
            var entry: ZipEntry? = zip.nextEntry
            while (entry != null) {
                val bytes = zip.readBytes()
                if (entry.name == "clips.json") json.append(bytes.toString(Charsets.UTF_8))
                else assets[entry.name] = bytes
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        val array = JSONArray(json.toString())
        var imported = 0
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            repository.ingest(
                kind = o.getString("kind"),
                title = o.getString("title"),
                preview = o.getString("preview"),
                fullText = o.optString("text").ifEmpty { o.getString("preview") },
                sourcePackage = o.optString("sourcePackage").ifEmpty { null },
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                html = o.optString("html").ifEmpty { null },
                uri = o.optString("uri").ifEmpty { null },
                mime = o.optString("mime").ifEmpty { null },
                label = o.optString("label").ifEmpty { null },
                sourceLabel = o.optString("sourceLabel").ifEmpty { null },
                isSensitive = o.optBoolean("isSensitive", false),
                imageBytes = o.optString("imageName").ifEmpty { null }?.let { assets[it] },
            )
            imported++
        }
        if (imported > 0) repository.applyRetention(com.clipdeck.app.data.Retention.Forever)
        return imported
    }
}
