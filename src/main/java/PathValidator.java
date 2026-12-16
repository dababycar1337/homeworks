import java.nio.file.Path;

public class PathValidator {
    public static Path resolveSafe(Path baseDir, String relativeFile) {
        if (baseDir == null || relativeFile == null || relativeFile.isBlank()) {
            return null;
        }

        Path normalizedBase = baseDir.normalize();
        Path resolved = normalizedBase.resolve(relativeFile).normalize();

        if (!resolved.startsWith(normalizedBase)) {
            return null;
        }

        return resolved;
    }

    public static void main(String[] args) {
        Path base = Path.of("workspace", "reports").toAbsolutePath().normalize();
        System.out.println(resolveSafe(base, "2026/q1.txt"));
        System.out.println(resolveSafe(base, "../../etc/passwd"));
    }
}
