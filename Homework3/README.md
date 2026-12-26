# إدارة الكتب | Book API

وظيفة عملية لتطبيق الطبقات والتكامل المستمر وDocker. يستخدم المشروع Java 21 وSpring Boot 4.2.1 وMaven. تُخزّن الكتب في الذاكرة وتُمسح عند إعادة تشغيل التطبيق.

## أعضاء الفريق 51

- معن حمد الشريف
- وليد خالد شروف
- مازن محمد عماد الدين الحمصي
- يوسف عمران الحمادة
- بتول ياسر عيسى

## التشغيل المحلي على Windows

افتح مجلد `Homework3` الذي يحتوي على `pom.xml` في VS Code وافتح PowerShell من داخله. تحتاج إلى JDK 21 أو 25 واتصال بالإنترنت عند البناء الأول. يتولّى Maven Wrapper تنزيل Maven.

```powershell
.\mvnw.cmd -B package
java -jar .\target\bookapi.jar
```

اترك النافذة مفتوحة. افتح [قائمة الكتب](http://localhost:8080/api/books) وستظهر قائمة فارغة `[]` في البداية. لإيقاف الخادم اضغط Ctrl+C. في Linux وmacOS استخدم `sh mvnw -B package` ثم `java -jar target/bookapi.jar`.

## تجربة الطلبات

نفّذ الأمر التالي في نافذة PowerShell 7 ثانية داخل مجلد المشروع أثناء تشغيل الخادم محليًا أو عبر Docker.

```powershell
.\test-api.ps1
```

يتحقق السكربت من الاستجابات ويضيف كتابًا تجريبيًا ويحذفه باستخدام الرقم الذي أعاده الخادم. إذا منع Windows تشغيل السكربت يمكنك تجربة هذه الأوامر يدويًا.

```powershell
$url = 'http://localhost:8080/api/books'
$body = '{"title":"رجال في الشمس","author":"غسان كنفاني","isbn":"9789963610853","publishedYear":1963}'
$book = Invoke-RestMethod -Uri $url -Method Post -ContentType 'application/json; charset=utf-8' -Body $body
Invoke-RestMethod -Uri $url
Invoke-RestMethod -Uri "$url/$($book.id)" -Method Delete
```

| الطلب | النتيجة |
|---|---|
| GET /api/books | 200 مع قائمة JSON |
| POST /api/books | 201 مع الكتاب ورقم جديد يولده التطبيق |
| POST بعنوان أو مؤلف مفقود أو فارغ أو مسافات فقط | 400 مع السبب في message |
| DELETE /api/books/{id} | 204 عند النجاح دون محتوى |
| DELETE لرقم غير موجود | 404 مع رسالة توضيحية |

## التشغيل عبر Docker

أوقف الخادم المحلي أولاً لتحرير المنفذ 8080. افتح Docker Desktop وشغّل الأمر التالي من مجلد المشروع.

```powershell
docker compose up --build
```

يبني Docker التطبيق باستخدام Maven ثم يشغّل ملف JAR في صورة Java 21. للتحقق من أن الحاوية تستجيب نفّذ في نافذة ثانية ما يلي لعرض حالة الحاوية واستجابة التطبيق.

```powershell
docker compose ps
curl.exe -i http://localhost:8080/api/books
```

للإيقاف نفّذ `docker compose down`.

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

تعرض اللقطة [تفاصيل التشغيل رقم 5](https://github.com/Maan-Alshareef/SE3-HOME-WORKS/actions/runs/52010377059/job/160811095891). نجح بناء المشروع وتشغيل الحاوية والتحقق من استجابتها وتنفيذ طلبات الاختبار الـ12. انتهت المهمة خلال 41 ثانية.

![نجاح مهمة البناء في GitHub Actions](screenshots/GitHub-Actions.png)

### تشغيل التطبيق عبر Docker

تظهر الحاوية `bookapi-1` على المنفذ `8080`، ويعرض المتصفح بيانات كتاب **رجال في الشمس** لغسان كنفاني بصيغة JSON عند طلب `GET /api/books`.

![حاوية Docker واستجابة تطبيق الكتب في المتصفح](screenshots/Docker.png)
