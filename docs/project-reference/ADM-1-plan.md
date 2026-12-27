# ADM-1 — خطة المصادقة والأدوار وسجل التدقيق (تقرير فقط)

**Repository:** `mosalah00x-source/classic-store-New`  
**Branch:** `docs/project-reference`  
**تاريخ الخطة:** 22 نوفمبر 2026  
**الحالة:** PROPOSAL — لا كود، لا migrations، لا تغيير OpenAPI حتى موافقة PO.

---

## 1. المطلوب من PO قبل التنفيذ

القرارات التالية معتمدة من PO لتوجيه الخطة:

1. الإبقاء على `ADMIN` كاسم الدور التقني في Backend، وإضافة `EDITOR` فقط. تعرض الواجهة `ADMIN` باسم "مدير / manager" و`EDITOR` باسم "محرر / editor".
2. أول PR تنفيذي يقتصر على توسيع مسار migrations وإضافة `EDITOR` في V8 فقط. تظل V1–V7 دون أي تغيير في المحتوى أو hashes.
3. لا تُستخدم قيمة `EDITOR` في أي statement قبل اكتمال transaction التي أضافتها ونجاح commit.
4. تُنفذ permission mapping وAudit Log في PR منفصل بعد V8.
5. أرشفة التصنيف لا تحذف المنتجات ولا تفصلها عن التصنيف؛ تظل المنتجات ظاهرة في الكتالوج الكامل. لا يمكن أرشفة تصنيف أب وله أبناء نشطون؛ يجب أرشفة الأبناء أولًا.
6. تتوقف إدارة الطلبات في ADM-7 على اكتمال أساس السلة والشحن والـ Checkout وإنشاء الطلب.
7. **قرار PO مفتوح قبل ADM-4:** سلوك ظهور التصنيف المؤرشف في المنيو وشبكة الرئيسية وفلاتر الكتالوج؛ لا يُفترض سلوك قبل صدور القرار.
8. PR V9 الأول يقتصر على قاعدة البيانات: جداول permissions وrole_permissions وaudit_events، وseed لصلاحيات ADMIN وEDITOR، وقيود append-only. يتأجل فرض الصلاحيات وربط أحداث التطبيق بـ Audit Log إلى ADM-2 مع أول Admin endpoints فعلية.
9. ADMIN يملك جميع الصلاحيات العشر المعرفة في مصفوفة V9. EDITOR يملك PRODUCT_READ وPRODUCT_WRITE وPRODUCT_PUBLISH وCATEGORY_WRITE وPRICE_WRITE وINVENTORY_WRITE فقط. لا يملك PRODUCT_ARCHIVE أو USER_MANAGE أو AUDIT_READ أو SETTINGS_WRITE.
10. OPERATIONS وWAREHOUSE وSUPPORT لا يحصلون على صلاحيات إدارية في V9. نموذج الصلاحيات يعتمد role mapping فقط، دون صلاحيات فردية للمستخدم.
11. التحقق من الدور وحالة الحساب الحالية من قاعدة البيانات يتم على مسارات /admin/** فقط، وليس على كل طلبات التطبيق؛ التنفيذ مؤجل إلى ADM-2.
12. سياسة الأحداث المستهدفة في ADM-2 تشمل العمليات الإدارية الناجحة، والدخول الناجح والفاشل، ورفض الوصول للمسارات الإدارية. يسجل IP لأحداث الدخول فقط، دون User-Agent. لا يوجد حذف تلقائي للأحداث.
13. CATEGORY_ARCHIVE وصلاحيات الصور بندان مفتوحان، ولا يضاف لهما permission seed في V9.
14. أي تغيير في صلاحيات EDITOR بعد دمج V9 يتطلب migration جديدة مثل V10؛ لا تعدّل V9 بعد الدمج.
15. حماية audit_events تمنع UPDATE وDELETE وTRUNCATE بواسطة triggers. هذا ليس حماية مطلقة ضد مالك الجدول أو superuser، وهو حد معروف ومقبول للبيئة المحلية الحالية.
16. actor_user_id وactor_ip في audit_events عمودان nullable. actor_user_id بلا FK أو بـ ON DELETE NO ACTION فقط؛ ممنوع CASCADE وSET NULL. تعطيل المستخدم هو المسار المعتمد بدل حذفه.
17. يجب أن يشغّل Flyway كل migration في transaction مستقلة؛ group=false صراحةً. V9 تستخدم EDITOR في seed بعد commit V8.
18. فحص هوية مستخدم التطبيق يكون قراءة فقط من ملفات الإعداد الموجودة في الريبو، مع تسجيل اسم المستخدم فقط. لا تطبع أو تسجل أي كلمة مرور أو سر.

هذه القرارات تشمل موافقة PO التنفيذية المحددة في القسم 12 أدناه لـ PR V9 فقط. لا تشمل Ready أو Merge أو ADM-2 أو أي نطاق آخر.

## 2. نطاق ADM-1

### داخل النطاق
1. إضافة EDITOR إلى نموذج الأدوار عبر V8 — مكتمل في PR #38.
2. PR V9 مستقل لإنشاء جداول permissions وrole_permissions وaudit_events، وseed المعتمد لـ ADMIN وEDITOR، وقيود append-only ضد UPDATE وDELETE وTRUNCATE.
3. توثيق مصفوفة الصلاحيات وحدود ADMIN وEDITOR والأدوار التشغيلية.
4. فحص قراءة فقط لهوية مستخدم قاعدة البيانات الفعلية من ملفات إعداد التطبيق في الريبو، وتسجيل اسم المستخدم فقط دون أي أسرار.
5. تثبيت Flyway group=false صراحةً لضمان transaction مستقلة لكل migration.

### مؤجل إلى ADM-2
- تحميل role-permission mapping في Authentication.
- فرض الصلاحيات على Service Methods وAdmin endpoints.
- التحقق من الدور وحالة الحساب من DB على /admin/** فقط.
- تسجيل أحداث التطبيق وربطها بـ Audit Log.
- تسجيل الدخول الناجح والفاشل ورفض الوصول الإداري في Audit Log عبر التطبيق؛ والأحداث المرفوضة/الفاشلة التي تُسجل تستخدم transaction مستقلة.

### خارج نطاق PR V9
- Admin endpoints أو Controllers.
- Spring Method Security أو Permission evaluator أو تعديل Authentication.
- BFF أو UI أو Frontend.
- CATEGORY_ARCHIVE وصلاحيات الصور؛ تظلان مفتوحتين دون seed في V9.
- صلاحيات فردية للمستخدم أو منح إداري للأدوار التشغيلية.


## 3. Migration plan — النسخة التالية V8

### 3.1 الحالة الحالية [GH]

- migrations الحالية من `V1` إلى `V7`.
- آخر migration: `V7__integrity_and_reservation_hardening.sql`.
- `store.user_role` enum الحالي يحتوي `CUSTOMER`, `ADMIN`, `OPERATIONS`, `WAREHOUSE`, `SUPPORT`.
- المشروع يحتوي `backend/scripts/generate-migrations.py` و`backend/db-source.lock` للتحقق من مصدر قاعدة البيانات وتوليد/تثبيت migrations.
- CI يتحقق من generated migrations والـ lock، ثم يطبق migrations على PostgreSQL 16 باستخدام Flyway 10.20.1، ويتحقق من idempotency وبعض invariants.

### 3.2 قيد مهم في آلية توليد migrations الحالية

الـ generator الحالي مثبت على source commit غير متغير (`0c6e9f1...`) وملف SQL إصدار V1–V7، كما أن قائمة الملفات وعدد transaction blocks وعدد migrations كلها ثابتة عند 7. لذلك لا يمكن إضافة V8 إلى مجلد migrations فقط: سيُرفض ذلك بواسطة `generate-migrations.py --check` لأنه يتوقع بالضبط سبعة ملفات. كذلك لا يجوز تعديل V1–V7 أو تغيير hashes القائمة.

قبل V8 يجب إضافة مصدر جديد مستقل لـ V8 دون تعديل أي مصدر قائم، ثم تحديث `backend/scripts/generate-migrations.py` ليقرأ مصدر V1–V7 الحالي ومصدر V8 الجديد كلًا على حدة، ويحافظ على محتوى وhashes ملفات V1–V7 كما هي تمامًا، ويولد V8 وحدها. يتم تحديث `backend/db-source.lock` ليُثبت المصدرين وhashes migrations، وتحديث عدّ migrations وفحوص المصدر في CI. إذا اتضح أثناء التنفيذ أن الآلية تتطلب تعديل محتوى مصدر V1–V7 أو تغيير hashes الخاصة به، يتوقف العمل ولا يُرفع التغيير. هذه خطوة tooling داخل ADM-1 وتحتاج مراجعة مستقلة للـ diff.

### 3.3 Migration V8 المقترحة

`V8__add_editor_role.sql` لإضافة قيمة enum فقط:

```sql
ALTER TYPE store.user_role ADD VALUE IF NOT EXISTS 'EDITOR';
```

نطاق أول PR:
- إضافة مصدر جديد مستقل لـ V8 دون تعديل أي مصدر قائم، وتحديث الـ generator والـ lock وعدّ migrations وفحوص المصدر في CI.
- الحفاظ على محتوى وhashes ملفات V1–V7 دون أي تغيير، وإضافة V8 وحدها.
- اختبار clean database من V1 إلى V8، واختبار upgrade لقاعدة مطبّق عليها V1–V7 ثم V8.
- الاختبار على PostgreSQL 16 وFlyway 10.20.1 المستخدمين في Backend CI.
- لا يتضمن هذا PR permission mapping أو Audit Log أو bootstrap أو method security أو Controllers أو BFF أو UI.

قواعد الأمان وعدم التراجع:
- لا تعِد كتابة V1–V7 ولا تغيّر محتوى أي مصدر قائم أو hashes الخاصة بملفات V1–V7.
- لا تستخدم `EDITOR` في أي statement أو seed أو FK أو mapping قبل اكتمال transaction التي أضافتها ونجاح commit. يجب أن يقتصر V8 على إضافة قيمة enum فقط.
- PostgreSQL يسمح بإضافة enum value داخل transaction على الإصدار المستهدف، لكن لا يسمح باستخدام القيمة الجديدة قبل commit الخاص بإضافتها.
- إضافة قيمة enum غير قابلة للتراجع بعملية `DROP VALUE` عادية في PostgreSQL؛ لذلك V8 migration غير قابلة للتراجع ولا يُنشأ لها down-migration. إذا ظهر احتياج لاحق للتراجع عن استعمال الدور، يكون ذلك بتغيير forward متوافق أو باستعادة نسخة احتياطية وفق خطة منفصلة، وليس بحذف قيمة enum.
- هذا القيد مقبول كقرار معروف ومقصود للبيئة المحلية في هذه المرحلة، ويجب تسجيله قبل التنفيذ.
- يجب تشغيل generator لتحديث migrations وlock وفق آلية المشروع؛ لا تضف migration يدويًا وتتجاوز `generate-migrations.py`.
- راجع diff الناتج وhash lock، وشغّل `--check` قبل commit.
- اختبر وجود `EDITOR` بعد V8، وتأكد أن التسجيل العام ما زال يعيّن `CUSTOMER`.

### 3.4 جداول الصلاحيات وseed المعتمدة لـ V9

- `store.permissions`: `permission_code` مفتاح أساسي، و`description`.
- `store.role_permissions`: `role` من `store.user_role` و`permission_code` FK إلى permissions، ومفتاح مركب/قيد unique على (`role`, `permission_code`).
- قيد يسمح بالـ role mapping الإداري لـ ADMIN وEDITOR فقط في V9؛ لا mapping إداري لـ OPERATIONS أو WAREHOUSE أو SUPPORT.
- لا توجد صلاحيات فردية للمستخدم في V9.

Seed:
| Permission | ADMIN | EDITOR |
|---|---:|---:|
| PRODUCT_READ | نعم | نعم |
| PRODUCT_WRITE | نعم | نعم |
| PRODUCT_PUBLISH | نعم | نعم |
| PRODUCT_ARCHIVE | نعم | لا |
| CATEGORY_WRITE | نعم | نعم |
| PRICE_WRITE | نعم | نعم |
| INVENTORY_WRITE | نعم | نعم |
| USER_MANAGE | نعم | لا |
| AUDIT_READ | نعم | لا |
| SETTINGS_WRITE | نعم | لا |

ADMIN يحصل على الصلاحيات العشر. EDITOR يحصل على الست المحددة بنعم فقط. هذه المصفوفة قرار PO ثابت بعد دمج V9؛ أي تغيير لاحق يحتاج migration جديدة مثل V10.

بنود مفتوحة بلا seed:
- CATEGORY_ARCHIVE.
- صلاحيات الصور ضمن ADM-6.


### 3.5 Audit table — schema في V9

- `id` UUID أو bigint identity.
- `actor_user_id` nullable. إما بلا FK أو FK إلى `store.users(id)` مع `ON DELETE NO ACTION` (وهو السلوك الافتراضي). ممنوع `ON DELETE CASCADE` و`ON DELETE SET NULL` لأنهما قد يولدان DELETE/UPDATE على audit_events ويتعارضان مع append-only triggers.
- الحسابات تُعطّل عبر `store.users.is_active` ولا تُحذف؛ هذا يحافظ على مرجع actor.
- `actor_role` nullable عند غياب مستخدم معروف، ويستخدم `store.user_role` إن وجد.
- `actor_ip` من نوع `inet` وnullable؛ يستخدم لأحداث الدخول فقط في ADM-2.
- `action`، `entity_type`، `entity_id`، `occurred_at`، `correlation_id`، `before_data`، `after_data`، `metadata`.
- لا أعمدة مخصصة لكلمات مرور أو tokens أو أسرار. بيانات الاختبار لا تحتوي أسرارًا.
- فهارس على actor/entity/time حسب الاستعلامات المتوقعة.

#### Append-only guards
- Trigger row-level يمنع UPDATE.
- Trigger row-level يمنع DELETE.
- Statement-level `BEFORE TRUNCATE` trigger يمنع TRUNCATE.
- اختبارات SQL صريحة تثبت رفض العمليات الثلاث.
- grants/revokes لا تُعتبر فصلًا أمنيًا إلا بعد إثبات اختلاف مستخدم التطبيق عن مستخدم Flyway.
- الحماية ليست مطلقة ضد مالك الجدول أو superuser؛ هذا حد معروف ومقبول للبيئة المحلية الحالية.
- لا حذف تلقائي للأحداث؛ retention/legal hold يحتاج قرارًا منفصلًا.


### 3.6 فصل V9 عن ADM-2

PR V9 الأول يقتصر على schema وseed والقيود:
- إنشاء permissions وrole_permissions.
- seed لمصفوفة ADMIN/EDITOR المعتمدة.
- إنشاء audit_events بأعمدة actor nullable وIP nullable.
- حماية UPDATE وDELETE وTRUNCATE.
- اختبارات migration وقيود Audit Log.

لا يتضمن PR V9 فرض الصلاحيات أو ربط أحداث التطبيق أو Admin endpoints. تُنفذ هذه الوظائف في ADM-2 مع أول Admin endpoints فعلية.

في ADM-2، العمليات الناجحة تُسجل ضمن transaction العملية الناجحة. الأحداث المرفوضة أو الفاشلة التي تقرر السياسة تسجيلها تستخدم transaction مستقلة حتى لا تختفي بسبب rollback للطلب الأصلي.

أي migration لاحقة تحافظ على hashes V1–V9 وتضيف migration جديدة فقط. لا يُعدّل V9 بعد الدمج. يجب تشغيل Flyway مع `group=false` حتى تعمل V9 في transaction مستقلة بعد V8؛ يُثبت هذا الإعداد صراحةً في إعداد التطبيق والاختبارات.


## 4. Permission model وmethod security

### 4.1 ربط الصلاحيات بالأدوار

| Permission | ADMIN | EDITOR |
|---|---:|---:|
| PRODUCT_READ | نعم | نعم |
| PRODUCT_WRITE | نعم | نعم |
| PRODUCT_PUBLISH | نعم | نعم |
| PRODUCT_ARCHIVE | نعم | لا |
| CATEGORY_WRITE | نعم | نعم |
| PRICE_WRITE | نعم | نعم |
| INVENTORY_WRITE | نعم | نعم |
| USER_MANAGE | نعم | لا |
| AUDIT_READ | كامل | لا |
| SETTINGS_WRITE | نعم | لا |

الـ UI ليس حدًا أمنيًا. كل endpoint/service method يفرض الصلاحية من Backend.

### 4.2 Method security

- تفعيل method security في Spring Security.
- تعريف Permission evaluator أو authorities ثابتة مثل `PERM_PRODUCT_WRITE`.
- تحويل role-permission mapping إلى GrantedAuthority عند بناء Authentication.
- استخدام `@PreAuthorize` على service methods الحساسة (أو طبقة application service)، وليس الاعتماد على Controller فقط.
- فصل صلاحية القراءة عن الكتابة والنشر والأرشفة.
- تحقق إضافي من ownership/scope على الموارد.
- أي endpoint غير مصنف يظل محميًا deny-by-default.

### 4.3 سياسة مسارات الإدارة

| المسار/العملية | المطلوب |
|---|---|
| `GET /admin/**` | ADMIN أو EDITOR + صلاحية القراءة المقابلة |
| إنشاء/تعديل منتج | PRODUCT_WRITE |
| نشر/إلغاء نشر منتج | PRODUCT_PUBLISH |
| أرشفة/استعادة منتج | PRODUCT_ARCHIVE (ADMIN فقط) |
| إنشاء/تعديل تصنيف | CATEGORY_WRITE |
| تغيير السعر | PRICE_WRITE |
| تغيير المخزون | INVENTORY_WRITE |
| إدارة المستخدمين/الأدوار | USER_MANAGE (ADMIN فقط) |
| قراءة Audit Log | ADMIN فقط؛ EDITOR لا يملك صلاحية القراءة |
| إعدادات الموقع | SETTINGS_WRITE (ADMIN فقط) |

التحقق من الدور وحالة الحساب الحالية من قاعدة البيانات يكون على مسارات `/admin/**` فقط، وليس على كل طلبات المتجر العامة. تفاصيل cache/invalidation تُحسم في ADM-2. V9 لا تنفذ هذا التحقق.

مهم: المسارات المذكورة في OpenAPI لا تثبت وجود Controllers. في التنفيذ يجب عمل inventory فعلي لكل `/admin/**`، ومطابقة OpenAPI مع Controller + service + security test. أي route غير مدرج يجب أن يُمنع افتراضيًا حتى تصنيفه.

## 5. BFF sessions وrefresh وrevocation

### 5.1 التدفق المقترح

واجهة الإدارة `/admin` جزء من تطبيق Next.js الحالي، وليست تطبيقًا منفصلًا. تستخدم الواجهة Next.js route handlers على نفس origin لتنفيذ BFF session.

1. المتصفح يرسل بيانات الدخول إلى Next.js route handler على نفس origin.
2. Next.js server يتصل بـ Backend عبر server-to-server channel.
3. Backend يتحقق من بيانات الدخول ويصدر access/refresh tokens إلى BFF فقط.
4. BFF ينشئ session id عشوائي opaque، ويحفظ session وtokens في مخزن server-side.
5. المتصفح يستلم Cookie للجلسة فقط: HttpOnly، Secure حسب البيئة، SameSite=Lax، Path=/، host-only.
6. كل طلب للمتصفح إلى Next.js يرسل Cookie تلقائيًا؛ BFF يتحقق من session ثم يستدعي Backend.
7. لا يعاد أي token للمتصفح أو client-side JavaScript.

### 5.2 Refresh rotation

- Access token قصير العمر؛ الإعداد الحالي في Backend access TTL = 15 دقيقة وrefresh TTL = 7 أيام، ويعاد تقييمهما أثناء التنفيذ.
- BFF يراقب expiry ويستخدم refresh token server-side فقط.
- تدوير refresh token عند الاستخدام، وتحديثه ذريًا في مخزن الجلسات.
- اكتشاف reuse للـ refresh token القديم يؤدي إلى إبطال عائلة الجلسة/الجلسات المرتبطة حسب سياسة Backend.
- لا refresh من المتصفح مباشرة إلى Backend.

### 5.3 الإلغاء الفوري

- Logout يبطل session id في BFF ويستدعي Backend revoke/logout لإبطال refresh token.
- تعطيل مستخدم أو تغيير كلمة المرور/الدور يبطل الجلسات ذات الصلة.
- دعم session version أو token family/revocation record؛ لا تعتمد على انتهاء access token وحده.
- تحقق من revocation في كل طلب حساس، أو بمدة cache قصيرة مع invalidation واضحة.
- اختبر أن جلسة مستخدم تم تعطيله أو سحب دوره لا تستمر في الوصول.

## 6. CSRF وCORS وCookies

### 6.1 CSRF

لأن Cookie ترسل تلقائيًا:
- استخدم CSRF token مرتبطًا بالجلسة (Synchronizer token أو signed double-submit) للطلبات mutating.
- افحص `Origin` و`Referer` عند وجودهما مقابل allowlist.
- لا تعتمد على SameSite وحده.
- GET/HEAD/OPTIONS لا تغير حالة.
- اختبر POST/PUT/PATCH/DELETE من origin غير موثوق وبدون CSRF token؛ يجب أن ترفض.
- لا تضع CSRF token في HttpOnly cookie وحدها إذا كان العميل يحتاج قراءته؛ يمكن توفيره عبر endpoint أو meta/response آمن.

### 6.2 CORS

- المتصفح يتحدث مع Next.js على نفس origin؛ لذلك لا يحتاج إلى CORS بين المتصفح والـ Backend.
- اتصال BFF بالـ Backend server-to-server لا يخضع لـ browser CORS.
- لا تفعّل `allowCredentials=true` على Backend لمجرد استخدام cookies في BFF.
- إذا ظهر احتياج cross-origin حقيقي، استخدم allowlist دقيقة، لا wildcard، وراجع preflight/credentials.
- CORS لا يغني عن CSRF ولا المصادقة.

### 6.3 Cookies حسب البيئة

| الخاصية | Local HTTP | Cloud HTTPS |
|---|---|---|
| HttpOnly | true | true |
| Secure | false | true |
| SameSite | Lax | Lax افتراضيًا |
| Domain | host-only | host-only مفضّل |
| Path | / | / |
| Max-Age | يساوي سياسة session | يساوي سياسة session |

لا تستخدم `SameSite=None` إلا إذا كان هناك تدفق cross-site موثق، ومع Secure=true. لا تشارك cookie على subdomains دون حاجة.

## 7. أول ADMIN والتسجيل العام

- التسجيل العام يحدد role على الخادم `CUSTOMER` بغض النظر عن أي role يرسله العميل.
- DTO العام لا يقبل role؛ أو يرفض unknown field حسب إعداد Jackson الحالي.
- Bootstrap لأول ADMIN يتم بأمر one-time محمي أو أداة تشغيل محلية تقرأ secret من stdin/secret env.
- لا seed لكلمة مرور ثابتة.
- تخزين hash فقط، وتسجيل event إداري دون كلمة المرور.
- `must_change_password=true` أو آلية مكافئة تفرض تغيير كلمة المرور عند أول login.
- اجعل أمر bootstrap يرفض التنفيذ إذا كان ADMIN موجودًا، ويسجل audit event.
- لا تطبع الأسرار في console/CI logs.

## 8. Audit events المطلوبة مبدئيًا

في ADM-2، تشمل السياسة:
- العمليات الإدارية الناجحة.
- تسجيل الدخول الناجح والفاشل.
- رفض الوصول إلى مسارات الإدارة /admin/**.
- IP لأحداث الدخول فقط، دون User-Agent.
- لا كلمات مرور أو Tokens أو بيانات دفع حساسة.
- allowlist لحقول before/after والـ metadata.

العمليات الناجحة تُسجل ضمن transaction العملية نفسها. الأحداث المرفوضة أو الفاشلة التي تقرر السياسة تسجيلها تُسجل في transaction مستقلة حتى تبقى بعد rollback. PR V9 ينشئ schema فقط ولا يربط التطبيق بها.


## 9. الاختبارات المطلوبة

### 9.1 Authentication / Session

- unauthenticated request إلى كل admin route يرجع 401.
- invalid/expired token يرجع 401.
- disabled user يرجع 401/403 وفق contract ثابت.
- refresh rotation ينجح مرة واحدة، وإعادة استخدام refresh القديم تُرفض وتبطل العائلة.
- logout يبطل الجلسة.
- تغيير كلمة المرور/تعطيل المستخدم يبطل الجلسات.
- Cookie لا تحتوي JWT ولا يمكن قراءتها عبر JavaScript؛ HttpOnly صحيح.
- Secure=false محلي HTTP وtrue في HTTPS config.

### 9.2 Authorization — اختبارات سلبية إلزامية

- CUSTOMER لا يستطيع فتح أي `/admin/**`.
- EDITOR لا يستطيع أرشفة/استعادة منتج.
- EDITOR لا يستطيع إدارة مستخدم أو تغيير دور.
- EDITOR لا يستطيع تعديل إعدادات الموقع.
- EDITOR لا يستطيع قراءة Audit Log إطلاقًا؛ `AUDIT_READ` للـ ADMIN فقط.
- OPERATIONS/WAREHOUSE/SUPPORT لا يحصلون تلقائيًا على صلاحيات ADMIN/EDITOR.
- مستخدم authenticated بلا permission لا ينجح في endpoint محمي.
- محاولة إرسال role=ADMIN في public registration لا تنشئ ADMIN.
- route إداري جديد غير مصنف يُمنع افتراضيًا.
- لا يمكن تجاوز الحماية باستدعاء service method مباشرةً من مسار آخر.

### 9.3 Audit — نطاق V9 وADM-2

في PR V9:
- INSERT صالح ينجح.
- UPDATE مرفوض باختبار SQL صريح.
- DELETE مرفوض باختبار SQL صريح.
- TRUNCATE مرفوض باختبار SQL صريح.
- actor_user_id nullable وبلا cascade/SET NULL.
- actor_ip nullable.
- الجدول لا يحتوي أعمدة مخصصة لأسرار؛ وبيانات الاختبار بلا أسرار.

في ADM-2:
- تسجيل العمليات الإدارية الناجحة.
- تسجيل الدخول الناجح والفاشل ورفض الوصول الإداري.
- IP لأحداث الدخول فقط، دون User-Agent.
- الأحداث الفاشلة/المرفوضة تستخدم transaction مستقلة.
- event يحتوي actor/action/entity/time/correlation id.


## 10. ما الذي يعمل في Backend CI فعلًا؟ [GH]

الملف الحالي: `.github/workflows/backend-ci.yml`.

### Triggers

- push إلى `BackendApp` عند تغييرات `backend/**` أو `docs/api/**` (باستثناء Markdown تحت docs/api) أو `redocly.yaml` أو ملف workflow نفسه.
- pull_request إلى `BackendApp` بنفس path filters.
- لا يوجد trigger عام على كل فروع التوثيق.

### Jobs

1. `verify-migrations`
   - PostgreSQL 16 service.
   - يتحقق من مصدر migrations والـ lock عبر `python backend/scripts/generate-migrations.py --check`.
   - self-test لكشف العبث بالـ hash.
   - يطبق كل migrations على PostgreSQL نظيف باستخدام Flyway 10.20.1.
   - يتحقق من idempotency.
   - يتحقق من عدد migrations والجداول والأعمدة وcitext invariants (القيم الحالية المتوقعة في workflow هي 9 migrations وعدد الجداول والأعمدة بعد احتساب V9 (تُثبت القيم الفعلية من PostgreSQL في CI)).
2. `api-lint`
   - Node 22.
   - Redocly CLI 2.77.0 lint على `docs/api/openapi.yaml`.
3. `backend`
   - Java 21 Temurin + Maven cache.
   - ينتظر نجاح verify-migrations.
   - يشغل `./mvnw -B verify` داخل backend.
   - يستخدم Docker/Testcontainers حسب الاختبارات.

**مهم:** هذه هي خطوات CI المعرفة في workflow، وليست إثباتًا أن ADM-1 قد نُفذ. عند إضافة V9 يجب تحديث أعداد migrations والجداول والأعمدة والتحقق من قيود audit_events.

**فجوة تشغيلية:** workflow الحالي يستهدف `BackendApp` فقط. PR التوثيق الذي يستهدف BackendApp لا يشغّل backend-ci من أجل Markdown فقط؛ لأن path filters تستثني `docs/api/*.md` ولا تشمل `docs/project-reference/**`. إذا غيّر PR ملف OpenAPI أو `redocly.yaml` قد يعمل api-lint. لا تتوقع تشغيل backend job لمجرد إضافة docs Markdown. لا تتوقع تشغيل backend job لمجرد إضافة docs markdown.

## 10.1 إحالة إلى الدَين التقني

سجل CI-01 وتاريخه التشغيلي موجود في [`tech-debt.md`](./tech-debt.md). لا يغيّر هذا سجل خطة ADM-1 أو يجيز بدء تنفيذها.

---
 
## 11. تشغيل Backend وقاعدة البيانات محليًا

### 11.1 المتطلبات

- Java 21.
- Docker Desktop يعمل.
- Maven Wrapper موجود في `backend/mvnw`.
- PostgreSQL 16 (باستخدام Docker محليًا).
- PowerShell على Windows أو Bash على Linux/macOS.

لا يوجد في جرد الملفات الحالي `docker-compose.yml` أو `compose.yaml` موثق؛ لذلك الأوامر التالية تستخدم `docker run` مباشرة.

### 11.2 تشغيل PostgreSQL 16

PowerShell:

```powershell
docker run --name classic-store-postgres -e POSTGRES_DB=classic_store -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:16
```

إذا كان الحاوي موجودًا ومتوقفًا:

```powershell
docker start classic-store-postgres
```

التحقق:

```powershell
docker exec classic-store-postgres pg_isready -U postgres -d classic_store
```

> كلمة المرور أعلاه للاستخدام المحلي فقط كما في إعداد التطوير الحالي؛ لا تستخدمها في بيئة مشتركة أو سحابية.

### 11.3 إعداد أسرار التطوير

في PowerShell (نافذة الجلسة الحالية فقط)، ولتوليد مفاتيح عشوائية تشفيرياً:

```powershell
$env:JDBC_URL = "jdbc:postgresql://localhost:5432/classic_store"
$env:JDBC_USER = "postgres"
$env:JDBC_PASSWORD = "postgres"

$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 48
$rng.GetBytes($bytes)
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
$rng.GetBytes($bytes)
$env:PASSWORD_RESET_FINGERPRINT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
$rng.Dispose()

$env:CORS_ALLOWED_ORIGINS = "http://localhost:3000"
```

هذه مفاتيح تطوير محلية مؤقتة؛ لا تحفظها في Git ولا تشاركها. استخدم Secret Manager أو آلية secrets الخاصة ببيئة التشغيل للإنتاج.

### 11.4 تشغيل migrations واختبارات Backend

من جذر المستودع في Windows PowerShell، استخدم Git Bash إذا كان متاحًا:

```powershell
cd backend
bash ./mvnw -B verify
```

أو من داخل Git Bash/WSL:

```bash
cd backend
./mvnw -B verify
```

اللقطة الحالية تحتوي `backend/mvnw` ولا يظهر فيها `mvnw.cmd`؛ لذلك لا تستخدم `./mvnw.cmd` ما لم تتم إضافته لاحقًا. backend CI يستخدم `./mvnw -B verify`.

### 11.5 تشغيل التطبيق

بعد ضبط متغيرات البيئة، من PowerShell مع Git Bash:

```powershell
bash ./mvnw spring-boot:run
```

أو من Git Bash/WSL:

```bash
./mvnw spring-boot:run
```

Flyway مفعّل في `application.yml`، لذلك يطبق migrations عند بدء التشغيل. افحص health endpoint:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

### 11.6 ملاحظات تشغيل مهمة

- `backend/README.md` يذكر عدم وجود persistence/Flyway/DB driver، لكن `backend/pom.xml` يحتوي فعليًا `spring-boot-starter-jdbc` و`flyway-core` و`flyway-database-postgresql` وPostgreSQL runtime driver، مع عدم وجود JPA dependency. لذلك وصف README الحالي غير متوافق مع pom والمigrations ويحتاج تحديثًا توثيقيًا منفصلًا.
- لا تنفذ هذه الأوامر على قاعدة بيانات حقيقية دون backup.
- إذا فشل Docker/Testcontainers، تحقق من Docker Desktop وموارد daemon.
- لا توجد أوامر مؤكدة حاليًا لتشغيل Next BFF مع Backend؛ توثق لاحقًا بعد بناء BFF في ADM-3.

## 12. التسلسل وبوابات الموافقة

1. إنهاء DOC-01 وفتح PR توثيق Draft.
2. مراجعة PO للتوثيق والتأكد من القرارات.
3. موافقة PO الصريحة على GitHub ثم دمج DOC-01 بواسطة PO/بعد الإذن.
4. تقديم خطة ADM-1 النهائية بعد الدمج، مع أي تعديلات لازمة.
5. لا يبدأ ADM-1 implementation إلا بموافقة مكتوبة صريحة على الخطة.
6. لا merge لأي مرحلة لاحقة دون مراجعة PO الموثقة.


## 13. موافقة PO التنفيذية — PR الأول V8 / EDITOR (نص حرفي)

النص التالي هو موافقة PO كما وردت، محفوظ حرفيًا. وهي تُجيز تنفيذ PR واحد فقط وفق القيود الواردة أدناه؛ ولا تجيز تحويله إلى Ready أو دمجه أو تنفيذ PR لاحق.

```text
موافقة تنفيذية من PO: ADM-1 — PR الأول (V8 / EDITOR)

1. النطاق المسموح
أوافق على تنفيذ PR واحد فقط يضيف قيمة EDITOR إلى store.user_role عبر V8، بالقرارات المعتمدة في ADM-1-plan.md (commit 9849ef34dc1056e16202a2ec401b1a62230f6ebe).

2. الفرع والـ PR
- الفرع من BackendApp، باسم backend/adm-1-v8-editor-role.
- PR إلى BackendApp، يُفتح Draft.
- لا تعديل مباشر على BackendApp، ولا rebase ولا force-push.

3. الملفات المسموحة فقط
- مصدر جديد مستقل لـ V8 (المسار يحدده التنفيذ ويذكره في الـ PR).
- backend/scripts/generate-migrations.py (توسيعه ليستوعب المصدر الإضافي).
- backend/db-source.lock (إضافة V8 فقط).
- ملف V8__add_editor_role.sql الناتج عن الـ generator.
- .github/workflows/backend-ci.yml (عدّ migrations والتحقق منه فقط).
- ملفات الاختبار الخاصة بالـ migration.

4. الممنوع
- أي تعديل في مصدر V1–V7 أو ملفاتها أو hashes الخاصة بها.
- أي seed أو mapping أو استخدام لـ EDITOR في أي statement.
- Permission mapping، Audit Log، Controllers، SecurityConfig، BFF، UI، رفع صور، أو أي تغيير في Frontend.
- أي تغيير في default التسجيل (CUSTOMER).

5. شروط القبول
- clean database: V1 حتى V8 تنجح على postgres:16 مع redgate/flyway:10.20.1.
- upgrade: قاعدة عليها V1–V7 ثم V8 تنجح.
- rerun Flyway لا يكرر ولا يفسد.
- diff الـ lock يُظهر أن hashes V1–V7 لم تتغير.
- generate-migrations.py --check ينجح.
- backend-ci بكل بواباته ناجح على Head SHA الجديد (Run ID + تطابق الـ SHA).
- لا down-migration لـ V8 (قرار مسجل).

6. شروط التوقف
- إن اتضح أن التنفيذ يتطلب تغيير مصدر V1–V7 أو hashes الخاصة بها: توقف ولا تكمل، وأبلغني.
- إن احتجت ملفًا خارج القائمة المسموحة: توقف واسأل.

7. ما لا تشمله الموافقة
لا تحويل إلى Ready، ولا دمج، ولا موافقة على أي PR تالٍ. كل واحد منهم يحتاج إذنًا منفصلًا مني.

8. التسليم
بعد فتح الـ PR (Draft): أرسل لي Head SHA، قائمة الملفات، Run ID للـ CI، ونتيجة اختبارَي clean وupgrade. سجّل الجلسة حسب R-01.
```

## 14. بند اختياري مفتوح — استقلال تثبيت مصدر V8

- الوضع الحالي في PR #38 مقصود ومتوافق مع نمط تثبيت مصدر V1–V7: يقرأ generator مصدر V8 من commit محدد باستخدام `git show`.
- لذلك يشترط دمج PR #38 باستخدام **Merge commit فقط**، ويُمنع Squash. يجب إبقاء فرع PR حتى نجاح Merge-SHA push CI على الـ Merge SHA نفسه، مع نجاح `generate-migrations.py --check` على ذلك الـ SHA.
- **تحسين اختياري لاحق:** جعل تثبيت مصدر V8 مستقلًا عن تاريخ فرع PR (مثل نقل/تثبيت المصدر داخل تاريخ `BackendApp` بعد الدمج أو آلية مكافئة). هذا بند مفتوح غير منفذ، ولا يدخل في موافقة PR #38 الحالية؛ يتطلب تصميمًا ومراجعة وإذن PO منفصلًا وPR مستقلًا.


## 12. نص الإذن التنفيذي الحرفي من PO — PR V9

> قرارات PO النهائية على V9، والإذن التنفيذي:
>
> أوافق على التوصيات: الأدوار التشغيلية (OPERATIONS/WAREHOUSE/SUPPORT) بلا صلاحيات إدارية في V9؛ صلاحيات أدوار فقط؛ Audit policy في ADM-2 تشمل العمليات الإدارية الناجحة والدخول الناجح/الفاشل ورفض الوصول الإداري؛ IP لأحداث الدخول فقط بدون User-Agent؛ احتفاظ كامل بلا حذف تلقائي.
>
> السؤال 3: التحقق من الدور والحالة من DB على /admin/** فقط، ويُنفذ في ADM-2 وليس في PR V9.
>
> السؤال 7: الخيار ج، مصفوفة EDITOR كما في الخطة: PRODUCT_READ وPRODUCT_WRITE وPRODUCT_PUBLISH وCATEGORY_WRITE وPRICE_WRITE وINVENTORY_WRITE؛ ممنوع عليه PRODUCT_ARCHIVE وUSER_MANAGE وAUDIT_READ وSETTINGS_WRITE. ADMIN يملك الجميع.
>
> CATEGORY_ARCHIVE وصلاحيات الصور بندان مفتوحان بدون seed.
>
> أوافق على تنفيذ PR V9 فقط بالنطاق والشروط والممنوعات أدناه، بعد دمج التصحيحات الأربعة:
> 1. `audit_events.actor_user_id` nullable، بلا FK أو FK بـ `ON DELETE NO ACTION` فقط؛ ممنوع CASCADE وSET NULL. `actor_ip` nullable لأحداث الدخول فقط.
> 2. تأكيد Flyway `group=false` صراحةً وتسجيل أن كل migration تعمل في transaction مستقلة، لأن seed V9 يستخدم EDITOR بعد commit V8.
> 3. فحص هوية مستخدم قاعدة البيانات من ملفات إعداد التطبيق في الريبو قراءةً فقط، وتسجيل اسم المستخدم فقط؛ ممنوع طباعة أي كلمة مرور أو سر في PR أو logs.
> 4. لا أعمدة مخصصة لأسرار في audit_events، وبيانات الاختبار بلا أسرار.
>
> **الفرع:** `backend/adm-1-v9-permissions-audit-schema` من `BackendApp`. افتح PR واحدًا إلى `BackendApp` بحالة Draft.
>
> **الملفات المسموحة فقط:**
> - مصدر قاعدة بيانات V9 مستقل جديد.
> - `backend/scripts/generate-migrations.py` لدعم V9 فقط.
> - `backend/db-source.lock` لإضافة مصدر V9 وhashes الجديدة فقط.
> - `backend/src/main/resources/db/migration/V9__permissions_and_audit_schema.sql` الناتج من generator.
> - `.github/workflows/backend-ci.yml` لتحديث عدد migrations والجداول والأعمدة وإضافة فحوص V9 فقط.
> - `backend/src/main/resources/application.yml` لإثبات `spring.flyway.group: false` صراحةً.
> - ملفات اختبارات migration وAudit database constraints فقط.
>
> **الممنوع:** تعديل مصادر أو ملفات أو hashes V1–V8؛ تعديل V8؛ تغيير مصفوفة ADMIN/EDITOR؛ إضافة CATEGORY_ARCHIVE أو صلاحيات الصور إلى seed؛ صلاحيات فردية؛ منح إداري للأدوار التشغيلية؛ SecurityConfig أو Method Security أو Permission evaluator أو Authentication أو Services أو Controllers؛ Admin endpoints؛ BFF أو UI أو Frontend؛ تسجيل أحداث التطبيق؛ تغيير التسجيل العام أو default CUSTOMER؛ down migration؛ وأي ملف خارج القائمة المسموحة.
>
> **شروط القبول:**
> - clean PostgreSQL 16: تطبيق V1..V9 باستخدام Flyway 10.20.1.
> - upgrade PostgreSQL 16: تطبيق V1..V8 ثم V9.
> - Flyway rerun idempotent.
> - hashes ومحتوى V1–V8 ثابتة تمامًا.
> - `generate-migrations.py --check` وhash-tamper self-test ناجحان.
> - seed مطابق للمصفوفة المعتمدة: ADMIN الصلاحيات العشر، EDITOR الصلاحيات الست فقط.
> - UPDATE وDELETE وTRUNCATE على audit_events مرفوضة باختبارات PostgreSQL صريحة.
> - actor_user_id nullable وبلا cascade/SET NULL؛ actor_ip nullable.
> - Flyway group=false صراحةً، وكل migration في transaction مستقلة؛ توثيق الإعداد.
> - فحص قراءة فقط لمستخدم التطبيق من ملفات الإعداد، ومقارنته بمستخدم Flyway؛ تسجيل اسم المستخدم فقط دون أي سر أو كلمة مرور.
> - لا أعمدة مخصصة لأسرار في audit_events، وبيانات الاختبار بلا أسرار.
> - backend-ci بكل الوظائف ناجح على Head SHA المطابق.
> - بعد الدمج، push CI ناجح على Merge SHA نفسه، مع generator --check.
>
> **شروط التوقف:** توقف دون توسيع النطاق إذا تطلب الأمر تغيير V1–V8 أو hashes، أو ملفًا خارج القائمة، أو تعذر رفض TRUNCATE باختبار فعلي، أو تعذر فحص هوية مستخدم التطبيق من الإعدادات دون كشف سر، أو ظهرت حاجة لتغيير المصفوفة، أو فشل clean/upgrade/generator/CI.
>
> **استراتيجية الدمج:** Create a merge commit فقط؛ Squash ممنوع. لا Ready ولا Merge دون إذن PO منفصل. لا حذف للفرع قبل نجاح push CI على Merge SHA والتحقق من generator --check عليه.
>
> **حدود الإذن:** هذا الإذن لـ PR V9 واحد فقط. لا يشمل ADM-2 أو فرض الصلاحيات أو ربط أحداث التطبيق أو أي PR آخر. بعد التنفيذ افتح PR Draft فقط، وقدّم Head SHA وقائمة الملفات ونتائج الاختبارات وRun ID وسجل R-01. لا تحول PR إلى Ready ولا تدمجه.


## 3.7 بند مفتوح قبل أي نشر — فصل مستخدم التطبيق عن superuser

- فحص إعدادات الريبو في PR #39 وجد أن datasource الافتراضي للتطبيق هو `postgres`، وأن Flyway CI يستخدم `postgres` أيضًا. هذا المستخدم superuser في إعداد PostgreSQL المحلي الحالي.
- لذلك فإن append-only triggers تمنع UPDATE وDELETE وTRUNCATE في المسار الاعتيادي وتُختبر صراحةً، لكنها **لا تثبت حماية ضد التلاعب** من مستخدم superuser أو مالك الجدول القادر على تجاوزها.
- هذا مقبول للبيئة المحلية فقط، وليس ضمانًا أمنيًا لبيئة مستضافة.
- **شرط قبل أي نشر/استضافة:** إنشاء مستخدم قاعدة بيانات مستقل للتطبيق بأقل صلاحيات، منفصل عن مستخدم Flyway/مالك schema، ومنحه صلاحيات التطبيق الضرورية فقط، مع منع UPDATE وDELETE وTRUNCATE على `store.audit_events`. يحتفظ مستخدم الترحيلات بصلاحيات DDL اللازمة، ولا تستخدم بيانات اعتماده في runtime.
- يجب أن يتضمن ADM-2 أو مهمة تجهيز النشر اختبارًا يثبت أن مستخدم التطبيق الفعلي لا يستطيع UPDATE أو DELETE أو TRUNCATE على `audit_events`، مع نجاح INSERT المصرح به، وتسجيل اسم المستخدم فقط دون أسرار.
- يظل هذا بندًا مفتوحًا؛ PR #39 لم ينفذ فصل المستخدمين أو grants runtime، ولا يُدّعى أن الـ triggers توفر tamper-proof audit في الإعداد الحالي.


## 3.8 بنود مفتوحة لـ V10

1. أي صلاحية جديدة تُضاف إلى كتالوج `store.permissions` يجب منحها إلى ADMIN صراحةً في migration جديدة؛ إدراجها في جدول permissions وحده لا يضيف mapping تلقائيًا إلى ADMIN.
2. أي قرار لاحق بتفعيل صلاحيات للأدوار التشغيلية (OPERATIONS / WAREHOUSE / SUPPORT) يتطلب migration جديدة تُسقط القيد `ck_role_permissions_admin_roles` وتحدد mappings المعتمدة صراحةً.
