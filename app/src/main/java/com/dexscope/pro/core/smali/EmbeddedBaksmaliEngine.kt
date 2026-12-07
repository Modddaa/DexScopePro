package com.dexscope.pro.core.smali

import java.io.File

/**
 * Reflection adapter isolates the app from Baksmali's CLI API differences.
 * The dependency is packaged in the APK; no shell command is required.
 */
object EmbeddedBaksmaliEngine {
    fun disassemble(dexFile: File, outputDir: File): Boolean = runCatching {
        outputDir.mkdirs()
        val main = Class.forName("org.jf.baksmali.Main")
        val method = main.methods.firstOrNull { it.name == "main" && it.parameterTypes.size == 1 } ?: return false
        method.invoke(null, arrayOf("d", dexFile.absolutePath, "-o", outputDir.absolutePath))
        outputDir.walkTopDown().any { it.isFile && it.extension == "smali" }
    }.getOrDefault(false)
}
