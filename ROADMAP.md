# DexScope Pro Roadmap

## المراحل 1–9

تم تنفيذ الهوية والواجهة، استخراج DEX، Baksmali، قراءة Smali، محرك المؤشرات، قراءة Binary Manifest، عرض المصدر والتفاصيل، حفظ الجلسات، تقارير JSON وHTML، وإدارة المشاركة عبر Android Share Sheet.

## المرحلة 10 — الاختبارات ونسخة Release

- [x] وحدة تحكم موحدة لمسار التحليل والجلسة
- [x] اختبارات IndicatorScanner
- [x] اختبارات BinaryAndroidManifestReader للمدخلات غير الصالحة
- [x] اختبارات SmaliParser ومصدر الدوال
- [x] إعداد JUnit وGradle test options
- [x] رفع versionName إلى 1.0.0
- [x] تفعيل R8 وshrinkResources في release
- [x] إضافة RELEASE.md وخطوات التوقيع
- [ ] تشغيل Gradle/Android SDK فعليًا وإنشاء APK
- [ ] اختبار APK على أجهزة وإصدارات Android متعددة
- [ ] إضافة اختبارات Instrumentation وShare Sheet

## ما بعد 1.0.0

- [ ] فتح جلسة محفوظة داخل التطبيق
- [ ] ربط المؤشر برقم السطر داخل المصدر
- [ ] تحسين الأداء للملفات الكبيرة
- [ ] دعم تقارير أكثر تفصيلًا
- [ ] إصدار متجر موقّع بمفتاح المستخدم

## إنجاز البناء

- [x] تشغيل اختبارات JVM عبر GitHub Actions.
- [x] بناء APK Release على Runner x64.
- [x] رفع APK وملف R8 mapping كـ Artifacts.
- [ ] إضافة Keystore وأسرار التوقيع لإصدار APK موقّع للنشر.
