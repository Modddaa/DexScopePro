# DexScope Pro 1.0.0 Release

## GitHub Actions

يوجد Workflow في `.github/workflows/android-release.yml` يشغّل اختبارات JVM ثم يبني Release APK ويرفعه كـ Artifact باسم `DexScopePro-release-*`. يعمل Workflow حتى بدون أسرار توقيع، وفي هذه الحالة يرفع APK غير موقّع للتجربة. عند إضافة أسرار التوقيع سيبني APK موقّعًا ويتحقق منه عبر `apksigner`.

## GitHub Secrets المطلوبة للتوقيع

أضف الأسرار التالية إلى إعدادات المستودع:

- `ANDROID_KEYSTORE_BASE64`: محتوى ملف JKS بعد تحويله إلى Base64.
- `ANDROID_STORE_PASSWORD`: كلمة مرور Keystore.
- `ANDROID_KEY_ALIAS`: alias المفتاح.
- `ANDROID_KEY_PASSWORD`: كلمة مرور المفتاح.

لتحويل keystore إلى Base64:

```bash
base64 -w 0 dexscope-release.jks > dexscope-release.jks.b64
```

لا ترفع ملف JKS أو ملف Base64 إلى المستودع.

## البناء المحلي

```bash
./gradlew test
./gradlew assembleRelease
```

الناتج المتوقع:

```text
app/build/outputs/apk/release/app-release.apk
```

أو `app-release-unsigned.apk` عند عدم إعداد signingConfig.

## Signing

لا يحتوي المستودع على مفتاح توقيع. استخدم keystore خاصًا خارج المستودع، وأضف signingConfig محليًا أو عبر أسرار GitHub Actions. لا تضع كلمات مرور التوقيع داخل Git.

## نتيجة بناء GitHub Actions — 2026-12-08

تم بنجاح تشغيل workflow رقم `47944520769` على الفرع `main`:

- اختبارات JVM: ناجحة.
- بناء Release APK: ناجح.
- Artifact: `DexScopePro-release-9`.
- الناتج: `DexScopePro-71f8b41-unsigned.apk`.
- الحالة: APK Release غير موقّع، لأن أسرار Keystore غير مضافة إلى مستودع GitHub.

لتوقيع الإصدار النهائي، أضف أسرار `ANDROID_KEYSTORE_BASE64` و`ANDROID_STORE_PASSWORD` و`ANDROID_KEY_ALIAS` و`ANDROID_KEY_PASSWORD` إلى إعدادات المستودع، ثم أعد تشغيل workflow.
