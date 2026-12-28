# سياسة الخصوصية — TonPave

**تاريخ النقر:** 28 ديسمبر 2026  
**المطور:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**اتصال:** maanindersinghsidhu@gmail.com

## 1. التخزين المحلي للبيانات
يخزن TonPave تقديرات الممرات وإعدادات المقاول محليًا على جهازك باستخدام Android Room و DataStore.

## 2. المزامنة السحابية الاختيارية وتسجيل الدخول بـ Google
إذا اخترت تسجيل الدخول باستخدام Google في الإعدادات، يتيح لك TonPave مزامنة عروض الأسعار المحفوظة عبر أجهزتك باستخدام Firebase Authentication و Cloud Firestore (`ton-pave`).

## 3. ماسح إيصالات الذكاء الاصطناعي الاختياري
عند اختيار صورة عبر منتقي الصور في أندرويد لتحليل تذكرة وزن أو رسم ممر، يتم إرسال الصورة المختارة إلى Firebase AI Logic (`gemini-2.5-flash`) حصرياً لاستخراج الكثافة والأبعاد.

## 4. الاشتراكات والفوترة
تتم معالجة عمليات الشراء داخل التطبيق والاشتراكات (`tonpave_pro_monthly`, `tonpave_pro_yearly`, `tonpave_pro_lifetime`) بأمان عبر Google Play Billing. نحن لا نجمع أو نختزن تفاصيل بطاقات الدفع.

## 5. حذف البيانات
يمكنك حذف عروض الأسعار المحفوظة داخل التطبيق في أي وقت أو مراسلة `maanindersinghsidhu@gmail.com` لطلب حذف سجلات السحاب.
