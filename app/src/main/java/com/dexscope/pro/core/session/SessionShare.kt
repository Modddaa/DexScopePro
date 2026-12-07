package com.dexscope.pro.core.session

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

object SessionShare {
    fun share(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (file.extension.equals("html", true)) "text/html" else "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة تقرير DexScope Pro"))
    }

    fun reportFile(sessionDir: File, extension: String): File? = File(sessionDir, "report.$extension").takeIf { it.exists() }
}
