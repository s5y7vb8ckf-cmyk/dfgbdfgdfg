# مواقيت المسجد – Android TV
ارفع محتويات هذا المجلد إلى مستودع GitHub جديد، بما فيها .github/workflows/apk.yml. افتح Actions ثم Build APK ثم Run workflow (أو انتظر بناء عملية الرفع). بعد نجاح البناء نزّل MasjidTV-APK من Artifacts وفك الضغط وثبّت app-debug.apk على Android TV بعد السماح بالتثبيت من مصادر غير معروفة.

يضبط التطبيق وقت الشاشة حسب نظام الجهاز؛ اضبط المنطقة الزمنية لتوافق مدينة المسجد. المواقيت محسوبة عبر AlAdhan بطريقة أم القرى (method 4)، وليست جدولاً رسمياً معتمداً من المسجد؛ تحقق منها قبل الاستخدام. يحتاج الإنترنت أول مرة ويخزن الشهر الحالي والتالي. الإعدادات من الزر أو زر الرجوع/القائمة. نسخة أولية: لا تشمل تشغيل صوت الأذان أو حماية الإعدادات بكلمة مرور أو الوضع العمودي أو بدء التشغيل التلقائي. لم يتم بناء APK أو اختباره على جهاز فعلي في بيئة الإنشاء.

Update: 12-hour display, compact settings icon, D-pad navigation. Real TV remote behavior requires device testing.

تنبيه الإقامة: التسجيل المرفق «حان وقت الصلاة» بدل الجرس.


Build fix: explicit Java 17 compileOptions; no lambda in location bridge. Keep only one workflow (.github/workflows/main.yml). APK build not locally verified.
