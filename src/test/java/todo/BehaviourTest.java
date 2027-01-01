package todo;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * سناریوی هر داستان کاربری را از راه خط فرمان اجرا می‌کند و دو چیز را می‌سنجد:
 * ۱) انتظارهای نوشته‌شده در سناریو (شرایط پذیرش)؛
 * ۲) برابری کامل خروجی با خروجی ثبت‌شدهٔ نسخهٔ اولیه.
 *
 * <p>دستورهای سناریو: {@code @today تاریخ}، {@code @expect متن}، {@code @absent متن}، {@code # توضیح}.
 * {@code @expect} و {@code @absent} خروجی آخرین عملیات منو را بررسی می‌کنند.
 * هر سطر دیگر ورودی کاربر است؛ {@code <empty>} سطر خالی، {@code <sp>} فاصله و {@code <41*a>} یعنی ۴۱ بار a.
 *
 * <p>اجرا با {@code --record} خروجی مرجع را بازنویسی می‌کند.
 */
public final class BehaviourTest {
    private static final Path DIR = Path.of("src/test/resources/behaviour");

    private BehaviourTest() {
    }

    public static void main(String[] args) throws IOException {
        boolean record = args.length > 0 && args[0].equals("--record");
        int failures = 0;
        List<Path> scenarios;
        try (Stream<Path> files = Files.list(DIR)) {
            scenarios = files.filter(f -> f.toString().endsWith(".in")).sorted().toList();
        }
        for (Path scenario : scenarios) {
            List<String> problems = check(scenario, record);
            System.out.println((problems.isEmpty() ? "PASS " : "FAIL ") + scenario.getFileName());
            problems.forEach(p -> System.out.println("     " + p));
            failures += problems.size();
        }
        System.out.println(scenarios.size() + " scenarios, " + failures + " failures");
        if (failures > 0 || scenarios.isEmpty()) {
            System.exit(1);
        }
    }

    private static List<String> check(Path scenario, boolean record) throws IOException {
        Script script = new Script(Files.readAllLines(scenario, StandardCharsets.UTF_8));
        App.run(script, script.out, script.clock);
        script.finish();
        String actual = script.transcript();
        Path expectedFile = DIR.resolve(scenario.getFileName().toString().replace(".in", ".expected"));
        if (record) {
            Files.writeString(expectedFile, actual);
        } else if (!actual.equals(Files.readString(expectedFile).replace("\r\n", "\n"))) {
            script.problems.add("output differs from " + expectedFile);
        }
        if (script.expectations == 0) {
            script.problems.add("scenario has no expectation");
        }
        return script.problems;
    }

    /** ورودی برنامه را از سناریو می‌خواند و بین سطرها انتظارها را بررسی می‌کند. */
    private static final class Script extends BufferedReader {
        private static final Pattern REPEAT = Pattern.compile("<(\\d+)\\*(.)>");
        private static final String MENU_PROMPT = "شمارهٔ عملیات: ";

        private final List<String> lines;
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        private final PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        private final List<String> problems = new ArrayList<>();
        private final MovableClock clock = new MovableClock();
        private int next;
        private int checkFrom;
        private int expectations;

        Script(List<String> lines) {
            super(Reader.nullReader());
            this.lines = lines;
        }

        @Override
        public String readLine() {
            boolean atMenu = transcript().endsWith(MENU_PROMPT);
            while (next < lines.size()) {
                String line = lines.get(next++);
                if (line.isBlank()) {
                    continue;
                }
                if (line.startsWith("#")) {
                    out.println("\n" + line);
                } else if (line.startsWith("@today ")) {
                    clock.today = LocalDate.parse(line.substring(7));
                    out.println("\n(امروز: " + clock.today + ")");
                } else if (line.startsWith("@expect ") || line.startsWith("@absent ")) {
                    boolean found = transcript().substring(checkFrom).contains(line.substring(8).replace("\\n", "\n"));
                    if (found != line.startsWith("@expect ")) {
                        problems.add("line " + next + ": " + line);
                    }
                    expectations++;
                } else {
                    if (atMenu) {
                        checkFrom = transcript().length();
                    }
                    String input = decode(line);
                    out.println(input);
                    return input;
                }
            }
            return null;
        }

        void finish() {
            if (next < lines.size()) {
                problems.add("program ended before line " + (next + 1));
            }
        }

        String transcript() {
            return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        }

        private static String decode(String line) {
            String text = line.replace("<empty>", "").replace("<sp>", " ");
            Matcher matcher = REPEAT.matcher(text);
            return matcher.replaceAll(m -> m.group(2).repeat(Integer.parseInt(m.group(1))));
        }
    }

    private static final class MovableClock extends Clock {
        private LocalDate today = LocalDate.of(2027, 1, 10);

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return today.atTime(12, 0).toInstant(ZoneOffset.UTC);
        }
    }
}
