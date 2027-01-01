# To Do List

برنامهٔ خط فرمان مدیریت کارهای روزانه با جاوا و ذخیره‌سازی درون‌حافظه‌ای.
پروژهٔ میان‌ترم عملی فردی درس اصول طراحی نرم‌افزار، دانشگاه صنعتی امیرکبیر.

**کیانا پهلوان** — شمارهٔ دانشجویی ۴۰۲۱۳۰۰۵ — [گزارش PDF](docs/report.pdf)

## اجرا

پیش‌نیاز: JDK 17 یا بالاتر. برنامه به کتابخانهٔ دیگری نیاز ندارد.

| | Windows | macOS / Linux |
|---|---|---|
| اجرای برنامه | `run.bat` | `sh run.sh` |
| اجرای آزمون‌ها | `test.bat` | `sh test.sh` |

یا دستی:

```sh
javac -encoding UTF-8 -d out -sourcepath src/main/java src/main/java/todo/App.java
java -cp out todo.App
```

در IntelliJ IDEA پوشه را باز کنید، `src/main/java` را Sources Root و `src/test/java` را Test Sources Root کنید و `todo.App` را اجرا کنید.

ورودی و خروجی UTF-8 است. اگر متن فارسی در Command Prompt درست نمایش داده یا خوانده نشد، از Windows Terminal یا کنسول IntelliJ استفاده کنید.

## استفاده

شمارهٔ هر گزینهٔ منو همان شمارهٔ داستان کاربری است: ۱ و ۲ برای مهمان، ۳ تا ۱۲ پس از ورود، `h` برای نمایش منو و `0` برای پایان.

```text
شمارهٔ عملیات: 7
شناسهٔ فهرست: 1
عنوان: گزارش
اولویت (1=کم، 2=متوسط، 3=زیاد): 3
مهلت YYYY-MM-DD (خالی = بدون مهلت): 2027-02-20
کار با شناسهٔ 1 اضافه شد.
```

داده‌ها فقط در حافظه‌اند و با پایان برنامه پاک می‌شوند. رمز عبور هنگام تایپ دیده می‌شود.

## ساختار پروژه

```text
src/main/java/todo
├── App.java               راه‌اندازی و وصل کردن اجزا
├── cli/                   منو، خواندن ورودی، نمایش
│   └── command/           یک فرمان برای هر داستان کاربری
├── service/               AuthService، ListService، TaskService
├── repository/            واسط‌های مخزن و قرارداد آن‌ها
│   └── memory/            پیاده‌سازی درون‌حافظه‌ای
├── security/              هش رمز عبور
└── domain/                موجودیت‌ها، اشیای مقداری و خطاها
src/test
├── java/todo              BehaviourTest، ServiceTest، ArchitectureTest
└── resources/behaviour    سناریوی هر داستان (.in) و خروجی مرجع نسخهٔ اولیه (.expected)
docs
├── report.pdf             گزارش
├── architecture.md        مسئولیت لایه‌ها و SOLID
├── domain-stories/        داستان‌های دامنه: stories.json و SVG
└── uml/                   نمودارها: PlantUML و SVG
```

## حفظ رفتار پس از بازطراحی

خروجی نسخهٔ اولیه (برچسب `v1.0`) در فایل‌های `.expected` ثبت شده و `BehaviourTest` همان سناریوها را روی نسخهٔ نهایی اجرا می‌کند. این دستور نشان می‌دهد سناریوها و خروجی مرجع پس از بازطراحی عوض نشده‌اند:

```sh
git diff --exit-code v1.0 -- src/test/resources
```

## ساختن دوبارهٔ نمودارها

```sh
java -jar plantuml.jar -charset UTF-8 -tsvg docs/uml/*.puml
python3 docs/domain-stories/render.py
```

متن نمودارها با قلم Vazirmatn بهتر نمایش داده می‌شود.
