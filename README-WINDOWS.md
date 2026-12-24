# يُسر الفجر – نسخة Windows

## البناء عبر GitHub Actions
1. ارفع مجلد `desktop-app` وملف `.github/workflows/build-windows.yml` إلى جذر مستودع Yusr-AlFajr.
2. افتح تبويب Actions.
3. اختر `Build Yusr Al-Fajr for Windows` ثم `Run workflow`.
4. بعد ظهور علامة النجاح، افتح التشغيل ونزّل Artifact باسم `YusrAlfajr-Windows-EXE`.
5. فك ضغط الملف وشغّل ملف EXE المناسب.

## ملاحظات
- هذه نسخة سطح مكتب تعرض واجهة التطبيق داخل نافذة Windows.
- إشعارات المتصفح قد تعمل بعد منح الإذن، لكن جدولة الأذان والتنبيهات أثناء إغلاق التطبيق، والاهتزاز، وإيقاف الصوت بقلب الساعة، وظائف Android/Watch ولا تنتقل تلقائياً إلى Windows.
- يجب اختبار النسخة على جهاز Windows بعد البناء.
