# IB HTTP Modifier X

نسخة أولية Android Native بلغة Java، بواجهة داكنة مستوحاة من Liquid Glass.

## الموجود حاليًا
- إنشاء طلبات HTTPS يدويًا: GET / POST / PUT / PATCH / DELETE.
- تعديل Headers وBody قبل الإرسال.
- عرض رمز HTTP والمدة ومحتوى الاستجابة.
- تصدير آخر سجل إلى مجلد التطبيق.

## الأمان والنطاق
الأداة ترسل الطلبات التي ينشئها المستخدم داخلها فقط. لا تعترض اتصالات التطبيقات الأخرى، ولا تتجاوز TLS أو certificate pinning. استخدمها فقط مع واجهات تملكها أو لديك تصريح لاختبارها.

## بناء APK
يتطلب Android Studio حديثًا وAndroid SDK 35 وJDK 17:
1. افتح المجلد في Android Studio.
2. انتظر Gradle Sync.
3. اختر Build > Build APK(s).
4. ستجد الملف عادةً في `app/build/outputs/apk/debug/app-debug.apk`.

ملاحظة: لم يتم تضمين APK جاهز في هذه الحزمة لأن بيئة الإنشاء الحالية لا تحتوي على Android SDK أو Gradle.
