package todo.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Optional;
import todo.domain.InvalidValueException;

/** خواندن از ورودی و نوشتن در خروجی؛ تنها جایی که با جریان‌های ورودی و خروجی کار می‌کند. */
public final class Console {
    private final BufferedReader in;
    private final PrintStream out;

    public Console(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void println(String text) {
        out.println(text);
    }

    public void printError(String message) {
        out.println("خطا: " + message);
    }

    /** یک سطر می‌پرسد؛ {@code Optional.empty()} یعنی ورودی پایان یافته است. */
    public Optional<String> prompt(String label) {
        out.print(label + ": ");
        out.flush();
        try {
            return Optional.ofNullable(in.readLine());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String ask(String label) {
        return prompt(label).orElseThrow(() -> new InvalidValueException("ورودی پایان یافت."));
    }

    public long askId(String label) {
        return InputParser.parseId(ask(label));
    }
}
