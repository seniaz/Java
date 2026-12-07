package cipher;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Робота з файлами та рядками: шифрування і дешифрування
 * через потоки EncryptingWriter / DecryptingReader.
 */
public class FileCipher {
    private static final Logger LOG = Logger.getLogger(FileCipher.class.getName());

    public String encrypt(String text, char key) throws IOException {
        StringWriter result = new StringWriter();
        try (Writer w = new EncryptingWriter(result, key)) {
            w.write(text);
        }
        return result.toString();
    }

    public String decrypt(String text, char key) throws IOException {
        return readAll(new DecryptingReader(new StringReader(text), key));
    }

    /** @return кількість зашифрованих символів */
    public long encryptFile(Path source, Path target, char key) throws IOException {
        LOG.fine(() -> "encryptFile: " + source + " -> " + target + ", key code " + (int) key);
        String text = readSource(source);
        createParent(target);
        try (Writer w = new EncryptingWriter(
                Files.newBufferedWriter(target, StandardCharsets.UTF_8), key)) {
            w.write(text);
        }
        LOG.info(() -> "File encrypted: " + source + " -> " + target + " (" + text.length() + " chars)");
        return text.length();
    }

    /** @return розшифрований текст (також записується у target) */
    public String decryptFile(Path source, Path target, char key) throws IOException {
        LOG.fine(() -> "decryptFile: " + source + " -> " + target + ", key code " + (int) key);
        checkExists(source);
        String text;
        try (Reader r = new DecryptingReader(
                Files.newBufferedReader(source, StandardCharsets.UTF_8), key)) {
            text = readAll(r);
        }
        createParent(target);
        Files.writeString(target, text, StandardCharsets.UTF_8);
        LOG.info(() -> "File decrypted: " + source + " -> " + target + " (" + text.length() + " chars)");
        return text;
    }

    private String readSource(Path source) throws IOException {
        checkExists(source);
        return Files.readString(source, StandardCharsets.UTF_8);
    }

    private void checkExists(Path source) throws NoSuchFileException {
        if (!Files.isRegularFile(source)) {
            LOG.log(Level.SEVERE, "File not found: {0}", source.toAbsolutePath());
            throw new NoSuchFileException(source.toString());
        }
    }

    private void createParent(Path target) throws IOException {
        Path parent = target.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private String readAll(Reader r) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(r)) {
            char[] buf = new char[1024];
            int n;
            while ((n = br.read(buf, 0, buf.length)) != -1) {
                sb.append(buf, 0, n);
            }
        }
        return sb.toString();
    }
}
