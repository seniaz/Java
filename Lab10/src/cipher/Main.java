package cipher;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Завдання 10.2 і 10.3 на основі завдання 5.3 (шифрування символьного потоку).
 * 10.2 - логування ходу виконання (файл) і помилок (консоль).
 * 10.3 - пункт меню «Вибір мови», тексти з ResourceBundle.
 */
public class Main {
    private static final Logger LOG = Logger.getLogger(Main.class.getName());
    private static final Locale[] LANGUAGES = {
            Locale.of("uk"), Locale.ENGLISH, Locale.GERMAN
    };

    private final Scanner in = new Scanner(System.in);
    private final FileCipher cipher = new FileCipher();
    private final Messages msg = new Messages(LANGUAGES[0]);

    public static void main(String[] args) {
        LoggerConfig.setup();
        LOG.info("Application started");
        new Main().run();
        LOG.info("Application finished");
    }

    private void run() {
        while (true) {
            printMenu();
            String choice = in.nextLine().trim();
            LOG.fine(() -> "Menu option entered: '" + choice + "'");
            try {
                switch (choice) {
                    case "1" -> encryptText();
                    case "2" -> encryptFile();
                    case "3" -> decryptFile();
                    case "4" -> chooseLanguage();
                    case "0" -> {
                        System.out.println(msg.get("bye"));
                        return;
                    }
                    default -> {
                        LOG.warning(() -> "Invalid menu option: '" + choice + "'");
                        System.out.println(msg.get("error.menu"));
                    }
                }
            } catch (NoSuchFileException e) {
                System.out.println(msg.format("error.notFound", e.getFile()));
            } catch (InvalidPathException e) {
                LOG.log(Level.SEVERE, "Invalid path: {0}", e.getInput());
                System.out.println(msg.get("error.path"));
            } catch (IOException e) {
                LOG.log(Level.SEVERE, "I/O error", e);
                System.out.println(msg.format("error.io", e.getMessage()));
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println(msg.get("menu.title"));
        System.out.println(msg.format("menu.language", msg.get("language.name")));
        System.out.println("1. " + msg.get("menu.encryptText"));
        System.out.println("2. " + msg.get("menu.encryptFile"));
        System.out.println("3. " + msg.get("menu.decryptFile"));
        System.out.println("4. " + msg.get("menu.chooseLanguage"));
        System.out.println("0. " + msg.get("menu.exit"));
        System.out.print(msg.get("menu.prompt"));
    }

    private void encryptText() throws IOException {
        System.out.print(msg.get("prompt.text"));
        String text = in.nextLine();
        char key = readKey();
        String encrypted = cipher.encrypt(text, key);
        String decrypted = cipher.decrypt(encrypted, key);
        System.out.println(msg.format("result.encrypted", encrypted));
        System.out.println(msg.format("result.decrypted", decrypted));
        System.out.println(msg.format("result.match", decrypted.equals(text)));
        LOG.info(() -> "Text encrypted, length " + text.length());
    }

    private void encryptFile() throws IOException {
        Path source = readPath("prompt.source");
        Path target = readPath("prompt.target");
        char key = readKey();
        long count = cipher.encryptFile(source, target, key);
        System.out.println(msg.format("result.fileEncrypted", count, target.toAbsolutePath()));
    }

    private void decryptFile() throws IOException {
        Path source = readPath("prompt.source");
        Path target = readPath("prompt.target");
        char key = readKey();
        String text = cipher.decryptFile(source, target, key);
        System.out.println(msg.format("result.fileDecrypted", target.toAbsolutePath()));
        System.out.println(text);
    }

    private void chooseLanguage() {
        System.out.println(msg.get("language.title"));
        for (int i = 0; i < LANGUAGES.length; i++) {
            Messages m = new Messages(LANGUAGES[i]);
            System.out.println((i + 1) + ". " + m.get("language.name"));
        }
        System.out.print(msg.get("menu.prompt"));
        String choice = in.nextLine().trim();
        try {
            int index = Integer.parseInt(choice) - 1;
            Locale old = msg.getLocale();
            msg.setLocale(LANGUAGES[index]);
            LOG.info(() -> "Language changed: " + old + " -> " + msg.getLocale());
            System.out.println(msg.format("language.changed", msg.get("language.name")));
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            LOG.warning(() -> "Invalid language option: '" + choice + "'");
            System.out.println(msg.get("error.menu"));
        }
    }

    /** Ключ - рівно один символ; при помилці введення повторюється. */
    private char readKey() {
        while (true) {
            System.out.print(msg.get("prompt.key"));
            String line = in.nextLine();
            if (line.length() == 1) {
                LOG.fine(() -> "Key accepted, code " + (int) line.charAt(0));
                return line.charAt(0);
            }
            LOG.warning(() -> "Invalid key length: " + line.length());
            System.out.println(msg.get("error.key"));
        }
    }

    private Path readPath(String promptKey) {
        System.out.print(msg.get(promptKey));
        return Path.of(in.nextLine().trim());
    }
}
