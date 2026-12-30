# Asanak SMS API — Kotlin Android App

اپلیکیشن موبایل اندروید (Kotlin + Jetpack Compose + Material 3) با پشتیبانی کامل از تمام ۷ متد مستندات رسمی **Asanak SMS API v2rest**:

1. `POST /sendsms` — ارسال پیامک تکی و گروهی
2. `POST /template` — ارسال پیامک بر اساس الگو (پترن / OTP)
3. `POST /p2psendsms` — ارسال پیامک نظیر به نظیر (P2P)
4. `POST /msgstatus` — استعلام وضعیت تحویل پیامک‌ها با `msgid`
5. `POST /templatelist` — دریافت لیست الگوهای فعال
6. `POST /getcredit` — دریافت اعتبار تعدادی پیامک
7. `POST /getrialcredit` — دریافت اعتبار ریالی

## رنگ‌بندی
تم اپ بر اساس گرادیانت زرد درخواستی طراحی شده است:
`linear-gradient(to right, rgb(250, 150, 0), rgb(250, 220, 0))` (`#FA9600` → `#FADC00`).

## بیلد خودکار روی ویندوز با `build.bat` و امضای `SalimJKS`

1. پیش‌نیازها روی ویندوز:
   - نصب **JDK 17** یا بالاتر (یا Android Studio)
   - نصب **Android SDK** (معمولاً در `%LOCALAPPDATA%\Android\Sdk`)
2. فایل کلید خود را با نام **`SalimJKS`** (یا `SalimJKS.jks` / `SalimJKS.keystore`) در روت همین پوشه (کنار `build.bat`) قرار دهید.
3. برای بیلد غیرتعاملی (اختیاری)، فایل `keystore.properties.example` را با نام `keystore.properties` کپی کرده و مقادیر آن را پر کنید. در غیر این صورت `build.bat` رمز را به صورت مخفی در CMD از شما می‌پرسد.
4. روی `build.bat` دوبار کلیک کنید.
   - JDK و Android SDK به‌صورت خودکار شناسایی می‌شوند و `local.properties` ساخته می‌شود.
   - در صورت نبودن Gradle Wrapper، نسخه قابل‌حمل Gradle 8.9 یک‌بار دانلود می‌شود.
   - فایل نهایی امضاشده در مسیر `output\AsanakSMS-release.apk` ذخیره می‌شود.

> نکته امنیتی: هیچ رمز عبوری در سورس‌کد ذخیره نمی‌شود و فایل‌های `SalimJKS` و `keystore.properties` در `.gitignore` قرار دارند.
