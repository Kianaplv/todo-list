# معماری لایه‌ای

جهت وابستگی‌ها: `cli ← service ← repository`؛ یعنی cli سرویس را صدا می‌زند و سرویس واسط مخزن را.

| بسته | مسئولیت | اجازهٔ وابستگی |
|---|---|---|
| `todo.cli` | گرفتن ورودی، نمایش نتیجه و خطا | `service`، `domain` |
| `todo.service` | اجرای داستان‌ها، مالکیت، یکتایی | `repository` (فقط واسط‌ها)، `domain` |
| `todo.repository` | قرارداد دسترسی به داده | `domain` |
| `todo.repository.memory` | پیاده‌سازی درون‌حافظه‌ای | `repository`، `domain` |
| `todo.security` | هش کردن رمز | `service.PasswordHasher`، `domain` |
| `todo.domain` | موجودیت‌ها، اشیای مقداری و خطاها | هیچ |
| `todo.App` | ساختن و وصل کردن اجزا | همه |

`ArchitectureTest` این جهت‌ها را از روی importهای کد بررسی می‌کند.

## مسئولیت لایه‌ها در هر داستان

| داستان | cli | سرویس | مخزن |
|---|---|---|---|
| ۱. ثبت‌نام | `RegisterCommand`: گرفتن نام کاربری و رمز، نمایش نتیجه | `AuthService.register`: اعتبارسنجی، یکتایی نام، هش کردن رمز | `UserRepository`: جست‌وجو با نام کاربری، ذخیرهٔ کاربر |
| ۲. ورود | `LoginCommand`: گرفتن مشخصات، خوشامد؛ `TodoCli` منوی کاربر را نشان می‌دهد | `AuthService.login`: تطبیق رمز با هش، باز کردن نشست | `UserRepository`: جست‌وجو با نام کاربری |
| ۳. خروج | `LogoutCommand`: درخواست خروج و نمایش پیام | `AuthService.logout`: بستن نشست؛ از آن پس `CurrentUser` همهٔ سرویس‌ها را رد می‌کند | بدون دسترسی به داده |
| ۴. ایجاد فهرست | `CreateListCommand`: گرفتن نام، نمایش شناسه | `ListService.createList`: طول نام، یکتایی نام برای همان کاربر | `TodoListRepository`: جست‌وجو با مالک و نام، ذخیره |
| ۵. مشاهدهٔ فهرست‌ها | `ShowListsCommand`: نمایش سطرها یا پیام نبود فهرست | `ListService.summaries`: شمردن کارهای انجام‌نشده | `TodoListRepository`: فهرست‌های مالک؛ `TaskRepository`: کارهای هر فهرست |
| ۶. حذف فهرست | `DeleteListCommand`: گرفتن شناسه، نمایش دلیل رد | `ListService.deleteList`: مالکیت و خالی بودن | `TodoListRepository`: جست‌وجو و حذف؛ `TaskRepository`: کارهای فهرست |
| ۷. افزودن کار | `AddTaskCommand`: گرفتن مقدارها، تبدیل متن به اولویت و تاریخ | `TaskService.addTask`: مالکیت فهرست، طول عنوان، مهلت از امروز به بعد | `TodoListRepository`: جست‌وجوی فهرست؛ `TaskRepository`: شناسهٔ تازه و ذخیره |
| ۸. مشاهدهٔ کارها | `ShowTasksCommand`: نمایش سطرها، «بدون مهلت» یا پیام فهرست خالی | `TaskService.tasksOf`: مالکیت فهرست | `TaskRepository`: کارهای فهرست به ترتیب شناسه |
| ۹. ویرایش کار | `EditTaskCommand`: گرفتن مقدارهای جدید، جدا کردن «بدون تغییر» از «حذف مهلت» | `TaskService.editTask`: بررسی همهٔ مقدارها پیش از یک ذخیره | `TaskRepository`: جست‌وجو و جایگزینی یکجای کار |
| ۱۰. تغییر وضعیت | `ChangeStatusCommand`: گرفتن وضعیت جدید | `TaskService.changeStatus`: مالکیت؛ `Task.changeStatus` وضعیت تکراری را رد می‌کند | `TaskRepository`: جست‌وجو و ذخیره |
| ۱۱. حذف کار | `DeleteTaskCommand`: نمایش کار و گرفتن تأیید | `TaskService.deleteTask`: مالکیت | `TaskRepository`: جست‌وجو و حذف |
| ۱۲. کارهای عقب‌افتاده | `ShowOverdueTasksCommand`: نمایش کار با نام فهرست | `TaskService.overdueTasks`: پالایش و مرتب‌سازی بر پایهٔ مهلت و شناسه | `TodoListRepository`: فهرست‌های مالک؛ `TaskRepository`: کارهای هر فهرست |

## قرارداد مخزن‌ها

قرارداد کامل هر متد در Javadoc واسط‌ها نوشته شده است:
[`UserRepository`](../src/main/java/todo/repository/UserRepository.java)،
[`TodoListRepository`](../src/main/java/todo/repository/TodoListRepository.java)،
[`TaskRepository`](../src/main/java/todo/repository/TaskRepository.java).

- پیدا نشدن: `Optional.empty()` یا فهرست خالی.
- شکست در دسترسی به داده‌ها: `DataAccessException`؛ هرگز به شکل نتیجهٔ خالی برگردانده نمی‌شود.

## اصول SOLID

| اصل | نسخهٔ اولیه | پس از بازطراحی |
|---|---|---|
| تک‌مسئولیتی (SRP) | `TodoService` هم قواعد، هم نگه‌داری داده، هم نشست و هم هش را بر عهده داشت. | سه سرویس جدا، سه مخزن، `Session` و `Pbkdf2PasswordHasher`؛ در خط فرمان نیز خواندن ورودی، تبدیل متن، قالب نمایش و هر فرمان جداست. |
| باز و بسته (OCP) | هر گزینهٔ تازه به تغییر `switch` و متد چاپ منو نیاز داشت. | گزینهٔ تازه یک پیاده‌سازی `Command` است که در `App` ثبت می‌شود؛ `Menu` و `TodoCli` تغییر نمی‌کنند. |
| جانشینی لیسکوف (LSP) | واسطی وجود نداشت. | هر پیاده‌سازی مخزن باید همان قرارداد مکتوب را نگه دارد. `ServiceTest` سرویس‌ها را با مخزن درون‌حافظه‌ای و مخزن خراب اجرا می‌کند و سرویس در هر دو حالت درست رفتار می‌کند. |
| تفکیک واسط (ISP) | هر استفاده‌کننده همهٔ متدهای `TodoService` را می‌دید. | برای هر نوع داده یک واسط مخزن هست. سرویس‌های فهرست و کار فقط `CurrentUser` با یک متد را می‌بینند و نمی‌توانند نشست را باز یا بسته کنند. |
| وارونگی وابستگی (DIP) | سرویس مستقیماً به `LinkedHashMap` و الگوریتم هش وابسته بود. | سرویس‌ها واسط مخزن، `PasswordHasher` و `Clock` را از سازنده می‌گیرند؛ پیاده‌سازی‌ها فقط در `App` انتخاب می‌شوند. |
