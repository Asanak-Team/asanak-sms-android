# Asanak SMS API — Kotlin Android App

اپلیکیشن موبایل اندروید (Kotlin + Jetpack Compose + Material 3) با پشتیبانی کامل از تمام ۷ متد مستندات رسمی **Asanak SMS API v2rest**:

1. `POST /sendsms` — ارسال پیامک تکی و گروهی
2. `POST /template` — ارسال پیامک بر اساس الگو (پترن / OTP)
3. `POST /p2psendsms` — ارسال پیامک نظیر به نظیر (P2P)
4. `POST /msgstatus` — استعلام وضعیت تحویل پیامک‌ها با `msgid`
5. `POST /templatelist` — دریافت لیست الگوهای فعال
6. `POST /getcredit` — دریافت اعتبار تعدادی پیامک
7. `POST /getrialcredit` — دریافت اعتبار ریالی

