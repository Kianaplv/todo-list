package todo;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import todo.cli.TodoCli;
import todo.service.TodoService;

/** نقطهٔ راه‌اندازی برنامه. */
public final class App {
    private App() {
    }

    public static void main(String[] args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        run(in, out, Clock.systemDefaultZone());
    }

    /** سرهم‌کردن اجزا؛ آزمون‌ها ورودی، خروجی و ساعت را از بیرون می‌دهند. */
    public static void run(BufferedReader in, PrintStream out, Clock clock) {
        new TodoCli(new TodoService(clock), in, out).run();
    }
}
