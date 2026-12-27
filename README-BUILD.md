# منبر البيان — بناء APK

## الخمس سطور
1. **أمر البيلد:** `npm i && node build.mjs && npx cap add android && npx cap sync android && cd android && ./gradlew assembleRelease`
2. **Node:** 22 — `actions/setup-node@v4` بـ `node-version: 22`
3. **Java:** 21 Temurin — `actions/setup-java@v4` بـ `distribution: temurin`, `java-version: 21`
4. **فولدر الويب:** `dist/user` (هو `webDir` في `capacitor.config.json`)
5. **اسم الحزمة:** `com.a1h2m3ed.minbar` — appName «منبر البيان»

## secrets
| الاسم | القيمة |
|---|---|
| KEYSTORE_BASE64 | ناتج `base64 -w0 minbar-release.jks` |
| KEYSTORE_PASSWORD | من keystore-info.txt |
| KEY_ALIAS | minbar |
| KEY_PASSWORD | من keystore-info.txt |

على الـrunner قبل gradlew: `echo "$KEYSTORE_BASE64" | base64 -d > android/app/minbar-release.jks`
وفي `android/app/build.gradle`:
```gradle
signingConfigs { release {
  storeFile file("minbar-release.jks")
  storePassword System.getenv("KEYSTORE_PASSWORD")
  keyAlias System.getenv("KEY_ALIAS")
  keyPassword System.getenv("KEY_PASSWORD") } }
buildTypes { release { signingConfig signingConfigs.release; minifyEnabled false } }
```

## الأيقونات (android-icons/)
- `adaptive/ic_launcher_foreground.png` 432×432، `adaptive/ic_launcher_background.png` 432×432
- `mipmap-mdpi|hdpi|xhdpi|xxhdpi|xxxhdpi/ic_launcher.png` + `ic_launcher_round.png`
- `playstore/ic_launcher-512.png`
تتحط في `android/app/src/main/res/mipmap-*/`، والـadaptive في `mipmap-anydpi-v26/ic_launcher.xml` + `values/ic_launcher_background.xml`.

## ملاحظات
- المحتوى من `content.js` (مدمج) + `content.json` (تحديث عن بُعد عبر `window.MINBAR_REMOTE` في `src/index.html`، سايبه فاضي).
- `dist/user` نسخة المستخدمين (مفيش كود أدمن) و`dist/admin` نسخة الأدمن.

> ملاحظة: كود نسخة الأدمن (شاشة إضافة المحتوى) مش موجود في الريبو العام ده — بيتحفظ في ريبو private منفصل.
