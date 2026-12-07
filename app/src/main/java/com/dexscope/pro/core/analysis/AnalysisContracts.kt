package com.dexscope.pro.core.analysis

import java.io.File

/** نماذج مستقلة عن واجهة المستخدم حتى يمكن تبديل محرك التحليل لاحقًا. */
data class PackageSummary(
    val sourceName: String,
    val sizeBytes: Long,
    val dexFiles: List<DexFileInfo> = emptyList(),
    val classes: Int = 0,
    val methods: Int = 0,
    val indicators: List<Indicator> = emptyList()
)

data class DexFileInfo(val name: String, val sizeBytes: Long, val classCount: Int = 0)

data class CodeLocation(val dexName: String, val className: String, val methodName: String, val line: Int? = null)

data class Indicator(
    val value: String,
    val kind: IndicatorKind,
    val severity: Severity,
    val locations: List<CodeLocation> = emptyList()
)

enum class IndicatorKind { URL, IP_ADDRESS, PERMISSION, API_CALL, SECRET_LIKE, NATIVE_LIBRARY, STRING }
enum class Severity { INFO, LOW, MEDIUM, HIGH, CRITICAL }

data class SmaliClass(val descriptor: String, val methods: List<SmaliMethod> = emptyList())
data class SmaliMethod(val name: String, val descriptor: String, val source: String)

interface PackageExtractor {
    suspend fun inspect(file: File): Result<PackageSummary>
    suspend fun extractDex(file: File, outputDir: File): Result<List<File>>
}

interface DexToSmaliEngine {
    suspend fun disassemble(dexFile: File, outputDir: File): Result<List<SmaliClass>>
}

interface IndicatorEngine {
    suspend fun scan(smali: List<SmaliClass>): Result<List<Indicator>>
}
