package cipher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Налаштування java.util.logging для пакета cipher.
 * Рівні підібрано так, щоб не всі повідомлення доходили до кожного призначення:
 *   логер "cipher"         - FINE    (FINER і FINEST відкидаються одразу);
 *   ConsoleHandler (консоль) - WARNING (лише попередження та помилки);
 *   FileHandler (файл)       - FINE    (хід виконання + попередження + помилки).
 */
public final class LoggerConfig {
    public static final Path LOG_FILE = Path.of("logs", "lab10.log");
    private static final Logger APP_LOGGER = Logger.getLogger("cipher"); // сильне посилання

    private LoggerConfig() {
    }

    public static void setup() {
        System.setProperty("java.util.logging.SimpleFormatter.format",
                "[%1$tF %1$tT] %4$-7s %3$s - %5$s%6$s%n");
        SimpleFormatter formatter = new SimpleFormatter();

        APP_LOGGER.setUseParentHandlers(false); // без стандартного обробника кореневого логера
        APP_LOGGER.setLevel(Level.FINE);

        ConsoleHandler console = new ConsoleHandler();
        console.setLevel(Level.WARNING);
        console.setFormatter(formatter);
        APP_LOGGER.addHandler(console);

        try {
            Files.createDirectories(LOG_FILE.getParent());
            FileHandler file = new FileHandler(LOG_FILE.toString(), true); // true - дописувати
            file.setLevel(Level.FINE);
            file.setFormatter(formatter);
            file.setEncoding("UTF-8");
            APP_LOGGER.addHandler(file);
        } catch (IOException e) {
            APP_LOGGER.log(Level.SEVERE, "Cannot open log file " + LOG_FILE, e);
        }
    }
}
