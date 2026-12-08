package com.dexscope.pro.core.indicators

data class IndicatorLocation(val dexFile: String, val className: String, val methodName: String, val lineNumber: Int? = null, val lineText: String? = null)
data class IndicatorRecord(val value: String, val kind: IndicatorKind, val severity: Severity, val locations: List<IndicatorLocation> = emptyList())
enum class IndicatorKind(val label: String) { URL("رابط"), IP("عنوان IP"), PERMISSION("صلاحية"), API("استدعاء API"), SECRET("نص حساس"), KEYWORD("كلمة مفتاحية") }
enum class Severity(val label: String) { INFO("معلومة"), LOW("منخفض"), MEDIUM("متوسط"), HIGH("مرتفع") }
