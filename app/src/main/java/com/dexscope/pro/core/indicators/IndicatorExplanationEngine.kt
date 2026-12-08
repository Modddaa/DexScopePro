package com.dexscope.pro.core.indicators

/** نتيجة تفسير قابلة للعرض للمستخدم بعد استخراج المؤشر. */
data class IndicatorExplanation(
    val title: String,
    val meaning: String,
    val recommendation: String,
    val riskScore: Int
)

/** يحوّل المؤشر الخام إلى معنى عملي وتوصية أولية دون ادعاء أنه حكم نهائي على التطبيق. */
object IndicatorExplanationEngine {
    fun explain(record: IndicatorRecord): IndicatorExplanation {
        val base = when (record.kind) {
            IndicatorKind.URL -> IndicatorExplanation(
                "رابط شبكي",
                "التطبيق يحتوي على عنوان URL قد يُستخدم للاتصال بخادم أو تحميل بيانات.",
                "افحص النطاق، مسار الطلب، وهل الاتصال يستخدم HTTPS ومتى يتم استدعاؤه.",
                35
            )
            IndicatorKind.IP -> IndicatorExplanation(
                "عنوان IP مباشر",
                "يوجد اتصال محتمل بعنوان IP ثابت بدل الاعتماد على اسم نطاق.",
                "تحقق من ملكية العنوان والـ port وسياق الدالة؛ العنوان وحده لا يثبت نشاطًا ضارًا.",
                45
            )
            IndicatorKind.PERMISSION -> IndicatorExplanation(
                "صلاحية Android",
                "التطبيق يطلب صلاحية قد توسّع قدرته على الوصول إلى النظام أو بيانات المستخدم.",
                "قارن الصلاحية بوظيفة التطبيق وابحث عن الدوال التي تستخدمها فعليًا.",
                40
            )
            IndicatorKind.API -> IndicatorExplanation(
                "استدعاء API أو مكتبة",
                "ظهر مسار كلاس مرتبط بمكتبة أو واجهة Android؛ وقد يوضح وظيفة تنفذها الحزمة.",
                "افتح الدالة المرتبطة واقرأ مصدر Smali والبيانات التي تدخل إلى الاستدعاء.",
                25
            )
            IndicatorKind.SECRET -> IndicatorExplanation(
                "نمط قد يكون حساسًا",
                "وجدت كلمة أو اسمًا يوحي بمفتاح أو token أو كلمة مرور داخل الكود.",
                "تحقق هل هي قيمة حقيقية أم اسم متغير، وابحث عن استخدامها في الشبكة أو التخزين.",
                70
            )
            IndicatorKind.KEYWORD -> IndicatorExplanation(
                "كلمة مفتاحية مطابقة",
                "تم العثور على هذه الكلمة حرفيًا داخل مصدر Smali المفكوك من ملف APK.",
                "افتح الكلاس والدالة واقرأ السطر المحيط بها لتحديد هل هي حالة شراء أو صلاحية أو منطق فتح ميزة.",
                50
            )
        }
        val locationBoost = when {
            record.locations.size >= 5 -> 15
            record.locations.size >= 2 -> 8
            else -> 0
        }
        return base.copy(riskScore = (base.riskScore + locationBoost).coerceAtMost(100))
    }
}
