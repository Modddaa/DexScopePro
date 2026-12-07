# DexScope Pro 1.0.0

تطبيق Android Native احترافي قابل للتوسع لتحليل حزم APK وDEX وSmali وملفات ZIP.

## المكونات

يضم المشروع Kotlin وJetpack Compose وMaterial 3، محرك Baksmali وDexlib2 مضمّنين، قارئ Android Binary XML، محرك مؤشرات مرتبط بالكلاسات والدوال، عرض مصدر Smali، حفظ جلسات، تقارير JSON وHTML، ومشاركة آمنة عبر Android Share Sheet.

## الاختبارات

توجد اختبارات JVM لمحرك المؤشرات، قارئ Binary XML للمدخلات غير الصالحة، ومحلل Smali مع التحقق من حفظ مصدر الدالة. شغّل:

```bash
./gradlew test
```

## Release

تم ضبط `versionName` على `1.0.0` وتفعيل R8 وshrinkResources في build type release. لإنشاء نسخة غير موقعة:

```bash
./gradlew assembleRelease
```

ستظهر في:

```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

لا يحتوي المشروع على keystore. يجب توقيع النسخة النهائية بمفتاح خاص خارج المستودع قبل التوزيع أو النشر.

## ملاحظة البيئة

لم يتم تنفيذ Build فعلي داخل بيئة العمل الحالية لعدم توفر Android SDK وGradle. المشروع جاهز للمزامنة والبناء في Android Studio، ويجب تنفيذ الاختبارات والتوقيع هناك.

## آخر بناء مستقر

آخر بناء ناجح عبر GitHub Actions هو workflow `47944520769`، ويشمل اختبارات JVM وبناء Release APK ورفع الناتج كـ Artifact. الناتج الحالي غير موقّع لعدم وجود Keystore في أسرار GitHub.
