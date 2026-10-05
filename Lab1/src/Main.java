import java.io.IOException;
import java.nio.file.ClosedWatchServiceException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.attribute.FileTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * Lab 1, Hard Task: гаряче перезавантаження класу TestModule.
 * Програма стежить за файлом module/TestModule.java. Після кожного збереження
 * файл перекомпілюється, байт-код завантажується новим HotReloadClassLoader,
 * створюється новий екземпляр і виводиться System.out.println(t).
 * Програма працює, доки користувач не введе exit.
 */
public class Main {
    private static final String CLASS_NAME = "TestModule";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static Path sourceFile;
    private static Path outputDir;
    private static ModuleCompiler compiler;

    private static Object current;       // поточний екземпляр TestModule
    private static int version = 0;      // скільки разів клас завантажено
    private static FileTime lastLoaded;  // час зміни файлу, який уже завантажено
    private static volatile boolean running = true;

    public static void main(String[] args) throws Exception {
        Path moduleDir = Path.of(args.length > 0 ? args[0] : "module").toAbsolutePath();
        sourceFile = moduleDir.resolve(CLASS_NAME + ".java");
        outputDir = moduleDir.resolveSibling("module-out");

        if (!Files.exists(sourceFile)) {
            System.out.println("File not found: " + sourceFile);
            return;
        }
        compiler = new ModuleCompiler();

        System.out.println("=== Lab 1 (Hard): Hot-reload class loader ===");
        System.out.println("Watching: " + sourceFile);
        System.out.println("Commands: reload | status | exit");
        reload("start");

        WatchService watcher = FileSystems.getDefault().newWatchService();
        moduleDir.register(watcher,
                StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.ENTRY_CREATE);
        startConsole(watcher);

        while (running) {
            WatchKey key;
            try {
                key = watcher.take();
            } catch (ClosedWatchServiceException | InterruptedException e) {
                break;
            }
            boolean changed = false;
            for (WatchEvent<?> event : key.pollEvents()) {
                Object name = event.context();
                if (name != null && name.toString().equals(CLASS_NAME + ".java")) {
                    changed = true;
                }
            }
            key.reset();
            if (changed) {
                Thread.sleep(300); // редактор може записувати файл у кілька кроків
                FileTime modified = Files.getLastModifiedTime(sourceFile);
                if (!modified.equals(lastLoaded)) {
                    reload("file changed");
                }
            }
        }
        System.out.println("Program finished.");
    }

    private static synchronized void reload(String reason) {
        System.out.println();
        System.out.printf("[%s] %s -> compiling %s.java...%n",
                LocalTime.now().format(TIME), reason, CLASS_NAME);
        try {
            lastLoaded = Files.getLastModifiedTime(sourceFile);
            if (!compiler.compile(sourceFile, outputDir)) {
                System.out.println("Compilation failed. Previous version stays loaded: " + current);
                return;
            }
            HotReloadClassLoader loader =
                    new HotReloadClassLoader(outputDir, CLASS_NAME, Main.class.getClassLoader());
            Class<?> cls = loader.loadClass(CLASS_NAME);
            Object t = cls.getDeclaredConstructor().newInstance();

            Object previous = current;
            current = t;
            version++;

            System.out.printf("Loaded #%d by %s@%x%n",
                    version, loader.getClass().getSimpleName(), System.identityHashCode(loader));
            if (previous != null) {
                System.out.println("Old instance: " + previous
                        + " | same Class object: " + (previous.getClass() == cls));
            }
            System.out.println(t); // System.out.println(t) з умови завдання
        } catch (Exception e) {
            System.out.println("Reload error: " + e);
        }
    }

    private static void startConsole(WatchService watcher) {
        Thread console = new Thread(() -> {
            Scanner in = new Scanner(System.in);
            while (running && in.hasNextLine()) {
                String cmd = in.nextLine().trim().toLowerCase();
                switch (cmd) {
                    case "reload" -> reload("manual reload");
                    case "status" -> System.out.printf("Current: %s (loaded %d time(s))%n", current, version);
                    case "exit" -> {
                        running = false;
                        try {
                            watcher.close();
                        } catch (IOException ignored) {
                        }
                    }
                    case "" -> { }
                    default -> System.out.println("Unknown command: " + cmd + " (use reload | status | exit)");
                }
            }
        });
        console.setDaemon(true);
        console.start();
    }
}
