package com.dexscope.pro.core.indicators

import java.io.File
import java.util.zip.ZipFile

object ManifestPermissionReader {
    private val permissionRegex = Regex("android:name=\\\"(android\\.permission\\.[A-Z0-9_]+)\\\"")
    private val aaptPermissionRegex = Regex("uses-permission: name='([^']+)'")

    fun readFromPackage(packageFile: File): List<String> {
        val binaryPermissions = runCatching {
            ZipFile(packageFile).use { zip ->
                val entry = zip.getEntry("AndroidManifest.xml") ?: return@use emptyList()
                BinaryAndroidManifestReader.readPermissions(zip.getInputStream(entry).use { it.readBytes() })
            }
        }.getOrDefault(emptyList())
        if (binaryPermissions.isNotEmpty()) return binaryPermissions
        readWithAapt(packageFile)?.let { if (it.isNotEmpty()) return it }
        return runCatching {
            ZipFile(packageFile).use { zip ->
                val entry = zip.getEntry("AndroidManifest.xml") ?: return@use emptyList()
                val text = zip.getInputStream(entry).bufferedReader().use { it.readText() }
                permissionRegex.findAll(text).map { it.groupValues[1] }.distinct().toList()
            }
        }.getOrDefault(emptyList())
    }

    private fun readWithAapt(packageFile: File): List<String>? = runCatching {
        val process = ProcessBuilder("aapt", "dump", "permissions", packageFile.absolutePath)
            .redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        if (process.waitFor() != 0) return@runCatching null
        aaptPermissionRegex.findAll(output).map { it.groupValues[1] }.distinct().toList()
    }.getOrNull()
}
