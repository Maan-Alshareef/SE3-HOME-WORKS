# إدارة الكتب | Book API

وظيفة عملية لتطبيق الطبقات والتكامل المستمر وDocker. يستخدم المشروع Java 21 وSpring Boot 4.2.1 وMaven. تُخزّن الكتب في الذاكرة وتُمسح عند إعادة تشغيل التطبيق.

## أعضاء الفريق 51

- معن حمد الشريف
- وليد خالد شروف
- مازن محمد عماد الدين الحمصي
- يوسف عمران الحمادة
- بتول ياسر عيسى

## تشغيل التطبيق

**تبدأ قائمة الكتب فارغة `[]` مع كل تشغيل جديد للتطبيق.** يضيف المستخدم الكتب بنفسه. تُحفظ البيانات في الذاكرة فقط، لذلك تبقى عند تحديث المتصفح وتُمسح عند إعادة تشغيل التطبيق.

### باستخدام Docker Compose

افتح Docker Desktop، ثم افتح PowerShell داخل مجلد `Homework3` الذي يحتوي على `docker-compose.yml` ونفّذ الأمر التالي.

```powershell
docker compose up --build
```

انتظر ظهور `Started BookapiApplication` واترك النافذة مفتوحة. افتح [قائمة الكتب](http://localhost:8080/api/books) أو استخدم خطوات الاختبار أدناه.

### تشغيل محلي اختياري باستخدام Java

اختر طريقة تشغيل واحدة فقط لأن الطريقتين تستخدمان المنفذ `8080`. يتطلب التشغيل المحلي JDK 21 أو 25 واتصالاً بالإنترنت عند البناء الأول. من مجلد `Homework3` على Windows نفّذ الأمرين التاليين.

```powershell
.\mvnw.cmd -B package
java -jar .\target\bookapi.jar
```

على Linux وmacOS استخدم `sh mvnw -B package` ثم `java -jar target/bookapi.jar`.

## الاختبار اليدوي خطوة بخطوة

افتح نافذة **PowerShell 7** ثانية داخل مجلد `Homework3`. نفّذ الخطوات بالترتيب في النافذة نفسها للاحتفاظ بعنوان الخدمة ورقم الكتاب.

### 1. عرض القائمة قبل الإضافة

```powershell
$url = 'http://localhost:8080/api/books'
curl.exe -i $url
```

النتيجة المتوقعة هي `200 OK` مع `[]` عند التشغيل الجديد. إذا سبق أن أضفت كتباً في الجلسة نفسها فستظهر هنا.

### 2. إضافة كتاب رياضي

يستخدم المثال [السيرة الذاتية للاعب التنس أندريه أغاسي](https://www.penguinrandomhouse.com/books/1051/open-by-andre-agassi/) في طبعتها الورقية لعام 2010. يمكنك اختيار كتاب آخر بتغيير الحقول. نفّذ هذه الخطوة مرة واحدة، فكل طلب إضافة ناجح ينشئ سجلاً جديداً.

```powershell
$body = @{
    title = 'Open: An Autobiography'
    author = 'Andre Agassi'
    isbn = '9780307388407'
    publishedYear = 2010
} | ConvertTo-Json

$book = Invoke-RestMethod -Uri $url -Method Post -ContentType 'application/json; charset=utf-8' -Body $body -StatusCodeVariable status
$status
$book
```

تظهر الحالة `201` وبيانات الكتاب مع رقم `id` يولّده التطبيق. احتفظ بقيمة `$book` لاستخدامها عند الحذف.

### 3. التحقق من ظهور الكتاب

```powershell
curl.exe -i $url
```

تظهر الحالة `200` والقائمة التي تتضمن الكتاب. يمكنك أيضاً تحديث [صفحة الكتب](http://localhost:8080/api/books). **توقّف هنا إذا أردت إبقاء الكتاب في القائمة.**

### 4. التحقق من رفض عنوان فارغ

```powershell
$reply = Invoke-WebRequest -Uri $url -Method Post -ContentType 'application/json' -Body '{"title":"","author":"Andre Agassi"}' -SkipHttpErrorCheck
$reply.StatusCode
$reply.Content
```

المتوقع `400` مع رسالة `Title is required.`

### 5. التحقق من رفض مؤلف فارغ

```powershell
$reply = Invoke-WebRequest -Uri $url -Method Post -ContentType 'application/json' -Body '{"title":"Open: An Autobiography","author":""}' -SkipHttpErrorCheck
$reply.StatusCode
$reply.Content
```

المتوقع `400` مع رسالة `Author is required.` لا يضيف التطبيق أي كتاب في الخطوتين 4 و5.

### 6. حذف الكتاب عند الرغبة

ينطبق الحذف على الرقم الذي أعاده الخادم في الخطوة 2 فقط. نفّذ الأمر التالي عندما تنتهي من معاينة الكتاب.

```powershell
curl.exe -i -X DELETE "$url/$($book.id)"
```

المتوقع `204 No Content`. حدّث صفحة الكتب للتحقق من اختفاء ذلك السجل وبقاء أي كتب أخرى.

### 7. تجربة حذف الرقم نفسه مجدداً

```powershell
curl.exe -i -X DELETE "$url/$($book.id)"
```

المتوقع `404` مع رسالة تفيد بأن الكتاب غير موجود.

## الاختبار التلقائي

يمكن تشغيل هذا الاختبار بشكل مستقل أثناء عمل الخادم. من نافذة PowerShell 7 داخل مجلد `Homework3` نفّذ الأمر التالي.

```powershell
.\test-api.ps1
```

ينفذ السكربت 12 طلباً. يفحص القائمة، ويجرّب ست حالات لعنوان أو مؤلف فارغ أو مكوّن من مسافات أو بقيمة `null`، ثم يضيف نسخة مؤقتة من الكتاب ويتحقق من ظهورها ويحذفها ويختبر تكرار الحذف ويفحص القائمة مجدداً. يستخدم رقم النسخة التي أضافها، فتظل الكتب التي أضفتها يدوياً محفوظة حتى لو كان لها العنوان نفسه.

عند النجاح يظهر `All 12 checks passed.`

## إيقاف التطبيق

من مجلد المشروع نفّذ `docker compose down` عند استخدام Docker، أو اضغط `Ctrl+C` في نافذة تشغيل Java عند التشغيل المحلي.


## كيف تتعاون الطبقات؟

1. يستقبل BookController طلب HTTP ويستدعي BookService ويحدد رمز الاستجابة. يحوّل الاستثناءات إلى رسائل JSON.
2. يتحقق DefaultBookService من العنوان والمؤلف قبل الإضافة. عند الحذف يحوّل نتيجة false إلى خطأ يفيد بأن الكتاب غير موجود.
3. يخزّن InMemoryBookRepository الكتب في ArrayList. يحمي synchronized عمليات القائمة والعدّاد عند تزامن الطلبات. تعيد findAll نسخة لا يمكن تعديلها.
4. يمثل Book البيانات فقط. يولّد Java تلقائيًا الباني ودوال قراءة الحقول في record مثل title() وauthor().

يحقن Spring تطبيق كل واجهة عبر الباني. يعتمد المتحكم على BookService فقط وتعتمد الخدمة على BookRepository. لذلك يمكن تغيير طريقة التخزين دون تعديل المتحكم.

## GitHub Actions

ملف [build.yml](../.github/workflows/build.yml) موجود في جذر المستودع ضمن مجلد مسارات العمل. عند كل دفع إلى GitHub ينفّذ الأمر `mvn -B package` داخل `Homework3` باستخدام Java 21. يمكن متابعة النتيجة من [صفحة البناء](https://github.com/Maan-Alshareef/SE3-HOME-WORKS/actions/workflows/build.yml).
بعد البناء يشغّل GitHub Actions التطبيق عبر Docker Compose، ويعرض حالة الحاوية واستجابة GET في ملخص التشغيل، ثم ينفّذ طلبات الاختبار الـ12 ويوقف الحاوية.

## نتائج التشغيل

### نجاح البناء والاختبارات على GitHub Actions

تُظهر [خلاصة التشغيل رقم 9](https://github.com/Maan-Alshareef/SE3-HOME-WORKS/actions/runs/52016455857) حالة **Success** في المحاولة الثالثة. استغرقت مهمة `build` 46 ثانية، وبلغت مدة التشغيل الكلية دقيقة وثانيتين. استجاب التطبيق داخل Docker للطلب `GET /api/books` برمز `HTTP 200` وقائمة فارغة `[]` قبل إضافة أي كتاب.

[![نجاح البناء واستجابة خدمة الكتب في GitHub Actions](screenshots/GitHub-Actions.png)](screenshots/GitHub-Actions.png)

[عرض لقطة النجاح بالحجم الكامل](screenshots/GitHub-Actions.png)

### تشغيل التطبيق عبر Docker

تظهر الحاوية `bookapi-1` على المنفذ `8080`. بعد إضافة **Open: An Autobiography** للمؤلف Andre Agassi يدويًا، أعاد طلب `GET /api/books` بيانات الكتاب بصيغة JSON. الرقم `7` في الصورة ولّده الخادم في هذه الجلسة وقد يختلف عند تكرار التجربة.

![حاوية Docker واستجابة تطبيق الكتب في المتصفح](screenshots/Docker.png)
