import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class NoteLogger {
    public static void appendLine(Path file, String line) throws IOException {
        if (file == null || line == null) {
            return;
        }

        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.writeString(
                file,
                line + System.lineSeparator(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    public static List<String> readAll(Path file) throws IOException {
        if (file == null) {
            return List.of();
        }

        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException exception) {
            return List.of();
        }
    }

    public static void main(String[] args) throws IOException {
        Path log = Path.of("hw_notes", "diary.txt");
        Files.deleteIfExists(log);
        appendLine(log, "Первая запись");
        appendLine(log, "Вторая запись");
        System.out.println(readAll(log));
    }
}
