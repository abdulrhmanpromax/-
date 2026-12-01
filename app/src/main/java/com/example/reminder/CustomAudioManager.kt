package com.example.reminder

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ImportedAudioFile(
    val localPath: String,
    val displayName: String
)

object CustomAudioManager {
    private const val AUDIO_DIR_NAME = "custom_audio"

    suspend fun importAudioFromUri(context: Context, uri: Uri): ImportedAudioFile? =
        withContext(Dispatchers.IO) {
            runCatching {
                val appContext = context.applicationContext
                val displayName = resolveDisplayName(appContext, uri)
                val ext = displayName.substringAfterLast('.', "mp3")
                    .lowercase()
                    .filter { it.isLetterOrDigit() }
                    .ifBlank { "mp3" }

                val dir = File(appContext.filesDir, AUDIO_DIR_NAME).apply {
                    if (!exists()) mkdirs()
                }
                val targetFile = File(dir, "dhikr_${System.currentTimeMillis()}.$ext")

                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null

                if (!targetFile.exists() || targetFile.length() == 0L) {
                    targetFile.delete()
                    return@withContext null
                }

                ImportedAudioFile(
                    localPath = targetFile.absolutePath,
                    displayName = displayName
                )
            }.getOrNull()
        }

    fun deleteLocalFileQuietly(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists() && file.parentFile?.name == AUDIO_DIR_NAME) {
                file.delete()
            }
        }
    }

    fun exists(path: String?): Boolean {
        if (path.isNullOrBlank()) return false
        return runCatching { File(path).let { it.exists() && it.length() > 0L } }.getOrDefault(false)
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        val queried = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull()

        return queried?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "ملف صوتي خاص.mp3"
    }
}
