package com.dexscope.pro.core.session

import android.content.Context
import com.dexscope.pro.core.analysis.PackageSummary
import com.dexscope.pro.core.indicators.IndicatorRecord
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SessionRepository {
    fun save(context: Context, summary: PackageSummary, indicators: List<IndicatorRecord>): SessionExport {
        val id = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val dir = File(context.filesDir, "sessions/$id").apply { mkdirs() }
        val json = JSONObject().apply {
            put("schemaVersion", 1)
            put("sessionId", id)
            put("createdAt", Date().toString())
            put("package", JSONObject().apply {
                put("sourceName", summary.sourceName)
                put("sizeBytes", summary.sizeBytes)
                put("dexCount", summary.dexFiles.size)
                put("classCount", summary.classes)
                put("methodCount", summary.methods)
            })
            put("dexFiles", JSONArray().apply { summary.dexFiles.forEach { dex -> put(JSONObject().put("name", dex.name).put("sizeBytes", dex.sizeBytes).put("classCount", dex.classCount)) } })
            put("indicators", JSONArray().apply { indicators.forEach { item ->
                put(JSONObject().apply {
                    put("value", item.value); put("kind", item.kind.name); put("severity", item.severity.name)
                    put("locations", JSONArray().apply { item.locations.forEach { location -> put(JSONObject().apply {
                        put("dexFile", location.dexFile); put("className", location.className); put("methodName", location.methodName)
                        location.lineNumber?.let { put("lineNumber", it) }; location.lineText?.let { put("lineText", it) }
                    }) } })
                })
            } })
        }
        val jsonFile = File(dir, "report.json").apply { writeText(json.toString(2)) }
        val htmlFile = File(dir, "report.html").apply { writeText(renderHtml(id, summary, indicators)) }
        return SessionExport(id, jsonFile.absolutePath, htmlFile.absolutePath)
    }

    fun list(context: Context): List<File> = File(context.filesDir, "sessions").listFiles()?.filter { it.isDirectory }?.sortedDescending() ?: emptyList()

    fun reportFile(session: File, extension: String): File? {
        val normalized = extension.trim().removePrefix(".")
        if (normalized !in setOf("json", "html")) return null
        return File(session, "report.$normalized").takeIf { it.isFile }
    }

    private fun renderHtml(id: String, summary: PackageSummary, indicators: List<IndicatorRecord>): String {
        val rows = indicators.joinToString("\n") { item ->
            val locations = item.locations.joinToString("<br>") { escape("${it.dexFile} › ${it.className}.${it.methodName}()") }
            "<tr><td>${escape(item.value)}</td><td>${escape(item.kind.label)}</td><td>${escape(item.severity.label)}</td><td>$locations</td></tr>"
        }
        return """<!doctype html><html lang="ar" dir="rtl"><meta charset="utf-8"><title>DexScope Pro Report $id</title><style>body{font-family:Arial;background:#0b1020;color:#f3f5ff;padding:32px}section{background:#151d32;padding:20px;border-radius:16px;margin:16px 0}table{width:100%;border-collapse:collapse}td,th{padding:10px;border-bottom:1px solid #34415f;text-align:right}th{color:#32d5e7}.muted{color:#9ba9c8}</style><h1>DexScope Pro — تقرير التحليل</h1><p class="muted">جلسة: $id</p><section><h2>ملخص الحزمة</h2><p>الملف: ${escape(summary.sourceName)}</p><p>عدد ملفات DEX: ${summary.dexFiles.size} · الكلاسات: ${summary.classes} · الدوال: ${summary.methods}</p></section><section><h2>المؤشرات والارتباطات</h2><table><thead><tr><th>القيمة</th><th>النوع</th><th>الخطورة</th><th>الموقع</th></tr></thead><tbody>$rows</tbody></table></section></html>"""
    }

    private fun escape(value: String): String = value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
}
