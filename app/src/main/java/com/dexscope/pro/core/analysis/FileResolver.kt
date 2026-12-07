package com.dexscope.pro.core.analysis

import android.content.Context
import android.net.Uri
import java.io.File

object FileResolver {
    fun copyToCache(context: Context, uri: Uri): File {
        val displayName = uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { null } ?: "selected_package.apk"
        val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val target = File(context.cacheDir, "imports/$safeName").apply { parentFile?.mkdirs() }
        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "تعذر فتح الملف المختار" }
            target.outputStream().use { output -> input.copyTo(output) }
        }
        return target
    }
}
