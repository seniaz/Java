import java.io.IOException;
import java.io.Reader;
import java.io.Writer;

/** Завдання 3: шифрування і дешифрування символьного потоку зсувом на код ключового символу. */
public class CryptoService {
    private final FileManager files;

    public CryptoService(FileManager files) {
        this.files = files;
    }

    /** Шифрування: звичайне читання, запис через EncryptWriter. */
    public void encrypt(String source, String target, char key) throws IOException {
        try (Reader in = files.openReader(source);
             Writer out = new EncryptWriter(files.openWriter(target), key)) {
            in.transferTo(out);
        }
    }

    /** Дешифрування: читання через DecryptReader, звичайний запис. */
    public void decrypt(String source, String target, char key) throws IOException {
        try (Reader in = new DecryptReader(files.openReader(source), key);
             Writer out = files.openWriter(target)) {
            in.transferTo(out);
        }
    }
}
