import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Уся робота з файлами зібрана в одному класі:
 * читання текстових файлів, відкриття символьних потоків
 * і збереження / читання об'єктів через об'єктні потоки (серіалізація за замовчуванням).
 */
public class FileManager {

    /** Читає всі рядки текстового файлу в UTF-8. */
    public List<String> readLines(String fileName) throws IOException {
        Path path = checkExisting(fileName);
        return Files.readAllLines(path, StandardCharsets.UTF_8);
    }

    public Reader openReader(String fileName) throws IOException {
        Path path = checkExisting(fileName);
        return new BufferedReader(new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8));
    }

    public Writer openWriter(String fileName) throws IOException {
        Path path = prepareTarget(fileName);
        return new BufferedWriter(new OutputStreamWriter(Files.newOutputStream(path), StandardCharsets.UTF_8));
    }

    /** Зберігає об'єкт у файл через ObjectOutputStream. */
    public void saveObject(Object object, String fileName) throws IOException {
        Path path = prepareTarget(fileName);
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(path)))) {
            out.writeObject(object);
        }
    }

    /** Читає об'єкт з файлу через ObjectInputStream і перевіряє його тип. */
    public <T> T loadObject(String fileName, Class<T> type) throws IOException, ClassNotFoundException {
        Path path = checkExisting(fileName);
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(path)))) {
            Object obj = in.readObject();
            if (!type.isInstance(obj)) {
                throw new InvalidObjectException("File does not contain " + type.getSimpleName());
            }
            return type.cast(obj);
        }
    }

    private Path checkExisting(String fileName) throws FileNotFoundException {
        Path path = Path.of(fileName);
        if (!Files.isRegularFile(path)) {
            throw new FileNotFoundException("File not found: " + path.toAbsolutePath());
        }
        return path;
    }

    private Path prepareTarget(String fileName) throws IOException {
        Path path = Path.of(fileName).toAbsolutePath();
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        return path;
    }
}
