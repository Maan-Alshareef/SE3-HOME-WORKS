# SE3 HOME WORKS

وظائف هندسة البرمجيات 3 بلغة Java. لكل وظيفة مشروع مستقل ودليل يوضح خطوات التشغيل وكيفية التحقق من النتيجة.

| المشروع | السؤال الذي يعالجه | ابدأ من هنا |
| --- | --- | --- |
| [Homework1](Homework1/) | كيف نفصل حساب الفاتورة عن الطباعة والحفظ ونحافظ على السلوك؟ | [تشغيل النسختين](Homework1/README.md) · [تقرير المقارنة](Homework1/docs/verification.pdf) |
| [Homework2](Homework2/) | كيف ندير طرق الدفع وحالات الطلب باستخدام أنماط التصميم؟ | [دليل التشغيل وأمثلة الاختبار](Homework2/README.md) |
| [Homework3](Homework3/) | كيف نبني خدمة كتب بثلاث طبقات ونختبرها عبر Docker؟ | [تشغيل الخدمة واختبار الطلبات](Homework3/README.md) |

## اختيار طريقة التشغيل

- **الفواتير** — استورد مجلد `Homework1` في Eclipse وشغّل كل نسخة على حدة. قارن [التصميم السابق](Homework1/docs/uml-before.png) مع [التصميم الجديد](Homework1/docs/uml-after.png).
- **المتجر** — افتح مجلد `Homework2` مع JDK 21 أو أحدث. يعرض الدليل تسعة سيناريوهات تشمل الدفع والإلغاء والمدخلات الخاطئة.
- **الكتب** — شغّل Docker ثم نفّذ الأوامر التالية من جذر المستودع.

```sh
cd Homework3
docker compose up --build
```

افتح [قائمة الكتب](http://localhost:8080/api/books). تبدأ القائمة فارغة مع كل تشغيل جديد. لاختبار الخدمة، شغّل `./test-api.ps1` من نافذة PowerShell 7 ثانية داخل `Homework3`. ينفذ السكربت 12 طلبًا ويحذف الكتاب الذي أضافه للاختبار.

## التحقق التلقائي للوظيفة الثالثة

[![Book API build](https://github.com/Maan-Alshareef/SE3-HOME-WORKS/actions/workflows/build.yml/badge.svg)](https://github.com/Maan-Alshareef/SE3-HOME-WORKS/actions/workflows/build.yml)

عند كل دفع إلى GitHub ينفّذ [ملف البناء](.github/workflows/build.yml) أوامر Maven وDocker واختبارات الطلبات داخل `Homework3`. تخصّ نتيجة البناء خدمة الكتب وحدها.

[صورة تشغيل Docker](Homework3/screenshots/Docker.png) · [صورة خطوات GitHub Actions](Homework3/screenshots/GitHub-Actions.png)
