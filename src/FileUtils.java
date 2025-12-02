// Java
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileUtils {

    public static ArrayList<String> loadFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        return new ArrayList<>(lines);
    }

    public static void saveFile(Path path, List<String> lines) throws IOException {
        Files.createDirectories(path.toAbsolutePath().getParent() == null ? path.toAbsolutePath() : path.toAbsolutePath().getParent());
        Files.write(path, lines, StandardCharsets.UTF_8);
    }
}