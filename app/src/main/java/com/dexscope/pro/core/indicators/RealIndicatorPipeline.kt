package com.dexscope.pro.core.indicators

import com.dexscope.pro.core.smali.DexModule
import com.dexscope.pro.core.smali.EmbeddedBaksmaliEngine
import com.dexscope.pro.core.smali.SmaliParser
import java.io.File

/** يربط مراحل: DEX -> Baksmali -> SmaliParser -> IndicatorScanner -> Manifest. */
object RealIndicatorPipeline {
    fun analyze(packageFile: File, dexFiles: List<File>, sessionDir: File, keywords: Collection<String> = emptyList()): List<IndicatorRecord> {
        val modules = dexFiles.mapNotNull { dex -> disassemble(dex, File(sessionDir, "smali/${dex.nameWithoutExtension}")) }
        val codeIndicators = IndicatorScanner.scan(modules) + IndicatorScanner.scanKeywords(modules, keywords)
        val manifestIndicators = ManifestPermissionReader.readFromPackage(packageFile).let(IndicatorScanner::scanManifestPermissions)
        return (codeIndicators + manifestIndicators).mergeLocations()
    }

    private fun disassemble(dexFile: File, outputDir: File): DexModule? = runCatching {
        outputDir.mkdirs()
        if (EmbeddedBaksmaliEngine.disassemble(dexFile, outputDir)) {
            return DexModule(dexFile.name, SmaliParser.parseDirectory(outputDir))
        }
        val process = ProcessBuilder("baksmali", "d", dexFile.absolutePath, "-o", outputDir.absolutePath)
            .redirectErrorStream(true).start()
        process.inputStream.bufferedReader().use { it.readText() }
        if (process.waitFor() != 0) return null
        DexModule(dexFile.name, SmaliParser.parseDirectory(outputDir))
    }.getOrNull()

    private fun List<IndicatorRecord>.mergeLocations(): List<IndicatorRecord> = groupBy { it.kind to it.value }.map { (_, records) ->
        val first = records.first()
        first.copy(locations = records.flatMap { it.locations }.distinct())
    }
}
