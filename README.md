# يُسر الفجر لساعة Galaxy Watch 4

## البناء والتثبيت
1. على الساعة: الإعدادات ← حول الساعة ← معلومات البرنامج ← اضغط «إصدار البرنامج» 7 مرات.
2. خيارات المطور ← فعّل «تصحيح ADB» ثم «تصحيح عبر Wi-Fi». سيظهر عنوان IP ومنفذ.
3. على الحاسوب (Android Studio مثبّت، والساعة والحاسوب على نفس الشبكة):
   adb pair IP:PAIRPORT   (ثم أدخل رمز الاقتران من الساعة)
   adb connect IP:PORT
4. افتح هذا المجلد في Android Studio، انتظر المزامنة، اختر الساعة ثم اضغط Run.
   أو من الطرفية: ./gradlew installDebug
5. على الساعة: الإعدادات ← التطبيقات ← يُسر الفجر ← البطارية ← «غير مقيّد»،
   وفعّل الإشعارات عند أول فتح.

## ملاحظات
- المنبهات (الأذان والإقامة والتذكير الساعي) تعمل من النظام نفسه ولو كانت الشاشة مطفأة.
- اضغط على وجه الساعة لفتح الإعدادات (مدة الإقامة، الرسالة، الثيم).
- الملفات الصوتية في app/src/main/res/raw، والواجهة في app/src/main/assets/index.html.


## Adaptive device layouts and random reminders
- The app detects Wear OS watches versus Android phones through the native Android bridge.
- The HTML interface also adapts to phone, tablet, and desktop browser widths.
- When reminders are enabled, three daily reminders are scheduled at randomized times between 09:00 and 22:00. The selected times remain stable for that day.
- Reminder text uses the saved message (default: أحمد بحبك ❤️❤️), with notification, vibration, and the configured alert sound.
- The watch hardware feature is optional so compatible Android phones can install the same app.
