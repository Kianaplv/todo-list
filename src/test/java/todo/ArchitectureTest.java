package todo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** جهت وابستگی لایه‌ها را از روی importهای کد بررسی می‌کند. */
public final class ArchitectureTest {
    private static final Path SOURCES = Path.of("src/main/java/todo");

    /** هر لایه فقط اجازهٔ import از این بسته‌های برنامه را دارد. */
    private static final Map<String, List<String>> ALLOWED = Map.of(
            "domain", List.of("todo.domain."),
            "repository", List.of("todo.domain.", "todo.repository."),
            "service", List.of("todo.domain.", "todo.repository.", "todo.service."),
            "security", List.of("todo.domain.", "todo.service.PasswordHasher"),
            "cli", List.of("todo.domain.", "todo.service.", "todo.cli."));

    private ArchitectureTest() {
    }

    public static void main(String[] args) throws IOException {
        List<String> violations = new ArrayList<>();
        int files = 0;
        for (String layer : ALLOWED.keySet()) {
            try (Stream<Path> paths = Files.walk(SOURCES.resolve(layer))) {
                for (Path file : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                    files++;
                    check(layer, file, violations);
                }
            }
        }
        violations.forEach(v -> System.out.println("FAIL " + v));
        System.out.println(files + " files, " + violations.size() + " layer violations");
        if (!violations.isEmpty() || files == 0) {
            System.exit(1);
        }
    }

    private static void check(String layer, Path file, List<String> violations) throws IOException {
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!line.startsWith("import todo.")) {
                continue;
            }
            String imported = line.substring("import ".length());
            boolean allowed = ALLOWED.get(layer).stream().anyMatch(imported::startsWith);
            boolean concreteStorage = layer.equals("service") && imported.startsWith("todo.repository.memory.");
            if (!allowed || concreteStorage) {
                violations.add(file + ": " + line);
            }
        }
    }
}
