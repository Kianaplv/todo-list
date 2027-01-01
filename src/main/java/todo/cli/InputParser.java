package todo.cli;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import todo.domain.InvalidValueException;
import todo.domain.Priority;
import todo.domain.TaskStatus;

/** متن واردشدهٔ کاربر را به مقدارهای برنامه تبدیل می‌کند. */
public final class InputParser {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private InputParser() {
    }

    public static long parseId(String text) {
        try {
            return Long.parseLong(normalize(text));
        } catch (NumberFormatException e) {
            throw new InvalidValueException("شناسه باید عدد باشد.");
        }
    }

    public static Priority parsePriority(String text) {
        return switch (normalize(text)) {
            case "1", "کم" -> Priority.LOW;
            case "2", "متوسط" -> Priority.MEDIUM;
            case "3", "زیاد" -> Priority.HIGH;
            default -> throw new InvalidValueException("اولویت باید کم، متوسط یا زیاد باشد.");
        };
    }

    public static TaskStatus parseStatus(String text) {
        return switch (normalize(text)) {
            case "1", "انجام‌شده" -> TaskStatus.DONE;
            case "2", "انجام‌نشده" -> TaskStatus.PENDING;
            default -> throw new InvalidValueException("وضعیت باید انجام‌شده یا انجام‌نشده باشد.");
        };
    }

    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(normalize(text), DATE);
        } catch (DateTimeParseException e) {
            throw new InvalidValueException("مهلت باید تاریخ میلادی معتبر با قالب YYYY-MM-DD باشد.");
        }
    }

    public static boolean isYes(String text) {
        String answer = text.strip();
        return answer.equals("بله") || answer.equalsIgnoreCase("y");
    }

    /** فاصله‌های دو سر را حذف و رقم‌های فارسی را به لاتین تبدیل می‌کند. */
    public static String normalize(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.strip().toCharArray()) {
            result.append(Character.isDigit(c) ? (char) ('0' + Character.digit(c, 10)) : c);
        }
        return result.toString();
    }
}
