# دریافت مشخصات خودرو با شماره شاسی (VIN)

اپلیکیشن اندروید ساده که با گرفتن شماره شاسی (VIN)، اطلاعاتی مانند نام شرکت سازنده، مدل،
سال ساخت، کشور ساخت، نوع بدنه، نوع سوخت و غیره را از پایگاه داده رسمی NHTSA (آمریکا) نمایش می‌دهد.

## نحوه باز کردن و ساخت پروژه

1. [Android Studio](https://developer.android.com/studio) را نصب کنید (نسخه Giraffe یا جدیدتر).
2. در Android Studio گزینه **Open** را بزنید و پوشه `VinDecoder` را انتخاب کنید.
3. صبر کنید تا Gradle به‌طور خودکار Sync شود (اینترنت لازم است تا وابستگی‌ها دانلود شوند).
4. برای اجرای مستقیم روی گوشی یا شبیه‌ساز: دکمه ▶ Run را بزنید.
5. برای گرفتن فایل APK نصب‌شدنی:
   - از منو: **Build > Build Bundle(s) / APK(s) > Build APK(s)**
   - فایل خروجی در مسیر زیر ساخته می‌شود:
     `app/build/outputs/apk/debug/app-debug.apk`

## نکات مهم

- این اپ برای کار کردن به اتصال اینترنت نیاز دارد.
- پایگاه داده NHTSA رایگان و بدون نیاز به کلید API است، اما عمدتاً خودروهای بازار
  آمریکا و برندهای بین‌المللی بزرگ را پوشش می‌دهد. برای برخی خودروهای مونتاژی
  منطقه‌ای ممکن است اطلاعات کامل نباشد.
- برای استفاده از یک سرویس دیگر (مثلاً یک API پولی با پوشش بهتر برای منطقه خودتان)،
  کافی است آدرس URL را در فایل `MainActivity.kt` در تابع `fetchVinData` تغییر دهید.

## ساختار پروژه

```
VinDecoder/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/vindecoder/MainActivity.kt
│       └── res/
│           ├── layout/activity_main.xml
│           └── values/strings.xml
├── build.gradle
├── settings.gradle
└── gradle.properties
```
