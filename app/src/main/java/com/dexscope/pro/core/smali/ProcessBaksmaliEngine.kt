package com.dexscope.pro.core.smali

import com.dexscope.pro.core.analysis.DexToSmaliEngine
import com.dexscope.pro.core.analysis.SmaliClass
import java.io.File

/**
 * Adapter محلي لمحرك baksmali. يترك اختيار مصدر التنفيذ مفتوحًا:
 * يمكن توفير baksmali من PATH أو تمرير مسار مخصص عبر BuildConfig لاحقًا.
 */
class ProcessBaksmaliEngine(private val executable: String = "baksmali") : DexToSmaliEngine {
    override suspend fun disassemble(dexFile: File, outputDir: File): Result<List<SmaliClass>> = runCatching {
        outputDir.mkdirs()
        val process = ProcessBuilder(executable, "d", dexFile.absolutePath, "-o", outputDir.absolutePath)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        check(process.waitFor() == 0) { "baksmali failed: $output" }
        SmaliParser.parseDirectory(outputDir).map { node ->
            SmaliClass(node.descriptor, node.methods.map { method ->
                com.dexscope.pro.core.analysis.SmaliMethod(method.name, method.signature, "")
            })
        }
    }
}
