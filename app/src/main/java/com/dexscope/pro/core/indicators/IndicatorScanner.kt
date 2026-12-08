package com.dexscope.pro.core.indicators

import com.dexscope.pro.core.smali.DexModule
import java.util.Locale

object IndicatorScanner {
    private val urlRegex = Regex("https?://[^\\s\\\"']+")
    private val ipRegex = Regex("\\b(?:\\d{1,3}\\.){3}\\d{1,3}(?::\\d{2,5})?\\b")
    private val permissionRegex = Regex("android\\.permission\\.[A-Z_]+")
    private val apiRegex = Regex("(?:Landroid|Lokhttp3|Ljavax|Lretrofit2|Lcom/google)/[^; ]+")
    private val secretRegex = Regex("(?i)(api[_-]?key|secret|token|password|authorization)")

    fun scan(modules: List<DexModule>): List<IndicatorRecord> {
        val found = linkedMapOf<String, MutableIndicator>()
        modules.forEach { module -> module.classes.forEach { klass ->
            klass.methods.forEach { method ->
                val haystack = "${klass.descriptor} ${method.signature} ${method.source}"
                addMatches(found, urlRegex, haystack, IndicatorKind.URL, Severity.MEDIUM, module.name, klass.simpleName, method.name)
                addMatches(found, ipRegex, haystack, IndicatorKind.IP, Severity.MEDIUM, module.name, klass.simpleName, method.name)
                addMatches(found, permissionRegex, haystack, IndicatorKind.PERMISSION, Severity.HIGH, module.name, klass.simpleName, method.name)
                addMatches(found, apiRegex, haystack, IndicatorKind.API, Severity.LOW, module.name, klass.simpleName, method.name)
                addMatches(found, secretRegex, haystack, IndicatorKind.SECRET, Severity.HIGH, module.name, klass.simpleName, method.name)
            }
        } }
        return found.values.map { it.toRecord() }
    }

    fun scanKeywords(modules: List<DexModule>, keywords: Collection<String>): List<IndicatorRecord> {
        val normalized = keywords.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val found = linkedMapOf<String, MutableIndicator>()
        modules.forEach { module -> module.classes.forEach { klass -> klass.methods.forEach { method ->
            method.source.lines().forEachIndexed { index, line ->
                normalized.filter { keyword -> line.contains(keyword, ignoreCase = false) }.forEach { keyword ->
                    val key = "${IndicatorKind.KEYWORD.name}:$keyword"
                    val item = found.getOrPut(key) { MutableIndicator(keyword, IndicatorKind.KEYWORD, Severity.MEDIUM) }
                    item.locations += IndicatorLocation(module.name, klass.simpleName, method.name, index + 1, line.trim())
                }
            }
        } } }
        return found.values.map { it.toRecord() }
    }

    fun scanManifestPermissions(permissions: List<String>): List<IndicatorRecord> = permissions.distinct().map {
        IndicatorRecord(it, IndicatorKind.PERMISSION, Severity.HIGH)
    }

    private fun addMatches(target: MutableMap<String, MutableIndicator>, regex: Regex, text: String, kind: IndicatorKind, severity: Severity, dex: String, klass: String, method: String) {
        regex.findAll(text).forEach { match ->
            val value = match.value.trimEnd('.', ',', ')')
            val key = "${kind.name}:$value"
            val item = target.getOrPut(key) { MutableIndicator(value, kind, severity) }
            item.locations += IndicatorLocation(dex, klass, method)
        }
    }

    private data class MutableIndicator(val value: String, val kind: IndicatorKind, val severity: Severity, val locations: MutableList<IndicatorLocation> = mutableListOf()) {
        fun toRecord() = IndicatorRecord(value, kind, severity, locations.distinct())
    }
}
