# تقدم البناء النيتف — منبر البيان

آخر تحديث: ٢٧ ديسمبر ٢٠٢٦، ٩:٢٦ م (EET)
الحالة العامة: **البناء أخضر، لكن الـrelease بيكراش على جهاز أحمد — نسخة تشخيصية متسلّمة**

## القرارات
- المشروع في `native/` جوه نفس الريبو (مش branch) — أسهل للمراجعة والـCI.
- الحزمة `com.a1h2m3ed.minbar.native` (تشتغل جنب نسخة الويب، ومش بتلمسها). **ملاحظة**: `native` كلمة محجوزة في Java فمينفعش تبقى `namespace`؛ الـnamespace بقى `com.a1h2m3ed.minbar.app` والـapplicationId فضل `com.a1h2m3ed.minbar.native` زي ما اتطلب.
- Compose + `navigation-compose`، مفيش WebView خالص.
- نفس الـkeystore (`native/keystore/minbar-release.jks` = نسخة من `android-keystore/minbar-release.jks`).
- الخطوط: Amiri Quran موجود في الحزمة كـ`woff2` بس؛ أندرويد محتاج `ttf/otf`، فالعيّنة بتستخدم Noto Naskh للآيات لحد ما البيلدر يبعت `amiri-quran.ttf`.
- `rects.json` وصل في الحزمة المحدّثة → الشاشتين متقاسين عليه بالحرف (`native/spec/screens/rects.json`).

## الشاشات (١٣)
| # | الشاشة | الحالة |
|---|--------|--------|
| ٠١ | السبلاش | مش مبني |
| ٠٢ | الرئيسية | مبني — التشغيل على جهاز لسه مش متأكد |
| ٠٣ | القائمة ⋮ | مش مبني |
| ٠٤ | سيرة المشايخ | مش مبني |
| ٠٥ | صفحة الشيخ | مبني — التشغيل على جهاز لسه مش متأكد |
| ٠٦ | مصادر الشيخ (مقفول) | مش مبني |
| ٠٧ | مصادر الشيخ (مفتوح) | مش مبني |
| ٠٨ | صفحة المصادر | مش مبني |
| ٠٩ | خطب الشيخ | مش مبني |
| ١٠ | قائمة الخطب | مش مبني |
| ١١ | المحفوظات (فاضي) | مش مبني |
| ١٢ | عن التطبيق | مش مبني |
| ١٣ | البحث (فاضي) | مش مبني |

الحالات: مش مبني / مبني / متقاس / متسلّم

## سجل
- **٢٧ ديسمبر ٩:٢٦ م** — كراش فوري على جهاز أحمد في الـrelease (R8 متوقف وبرضه بيقفل). عملت نسخة تشخيصية: `boot.txt` + `crash.txt` + شاشة سودة بتعرض الـstack trace، و`isDebuggable = true` مؤقتًا. (الحجم ١٠٫٣٥ ميجا، md5 72b53fb1d05953d8a3ce6005ef711219). اتأكدت من الـmanifest جوه الـAPK إن الـlauncher activity صح (`com.a1h2m3ed.minbar.app.MainActivity`) فمش ClassNotFound. المحاكي على ubuntu فشل (KVM)، جرّبته على macos-13 — في الطابور. Paparazzi فشل: `IllegalArgumentException: The percent should be in the range of [0, 100]` من layoutlib. مشروع `minbar-test/` (تجربة أحمد) اتبنى ونُشر على release `minbar-test`.
- **٢٧ ديسمبر ٨:٤٠ م** — البناء نجح: debug ١٠٫٣٩ ميجا (md5 2fbfc873b49a24faff17b79fd4404dba)، release ٢٫٢٢ ميجا (md5 64fd3a5380c014b2fc91f63e40fb963b)، منشورين على release tag `native-sample`. أخطاء عدّت: keystore مستثنى بالـgitignore، Gradle wrapper 8.2.1→8.7، `native` كلمة محجوزة في Java (الـnamespace بقى `...minbar.app`)، `pressedTransform` لازم extension، shadowing في graphicsLayer. جاري: job المحاكي للفيديو + gfxinfo بينشر على release `native-frames`.
- **٢٧ ديسمبر ٨:١٨ م** — خط `amiri-quran.ttf` اتحط في `res/font` والآية بقت بيه. الرئيسية: هيدر ٨٤dp، كارت الآية ١٦×٩٢ بحجم ٣٨٠×٢٢٦، الصفوف ٣٨٠×١٣٢ بمسافة ١٤. صفحة الشيخ: بلوك البطل من ٣٦ بارتفاع ٢٩٦، صورة ١٨٦، الهيدر ثابت.
- **٢٧ ديسمبر ٨:١٦ م** — `native/` اتعمل: Gradle + Compose + الحزمة + الـkeystore + نسخة من حزمة المواصفات (`native/spec/`: tokens.json، content.json، MOTION-SPEC، الخطوط، الصور، سكرين شوتس الشاشتين). لسه: كود الشاشتين، الـworkflow، الـAPK.
