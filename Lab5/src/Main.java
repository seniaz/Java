import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectStreamException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Lab 5: I/O Streams. Консольне меню для завдань 1, 3, 4
 * і збереження / завантаження статистики тегів через об'єктні потоки.
 */
public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final FileManager files = new FileManager();
    private static final TextAnalyzer analyzer = new TextAnalyzer();
    private static final CryptoService crypto = new CryptoService(files);
    private static final TagCounter tagCounter = new TagCounter();

    private static TagStatistics statistics; // поточний набір даних

    public static void main(String[] args) {
        System.out.println("=== Lab 5: I/O Streams ===");
        printMenu();
        while (true) {
            String input = ask("\nChoose option (m - menu): ");
            if (input.equalsIgnoreCase("m")) {
                printMenu();
                continue;
            }
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Error: enter a number from 0 to 9.");
                continue;
            }
            try {
                switch (choice) {
                    case 1 -> maxWordsLine();
                    case 2 -> encrypt();
                    case 3 -> decrypt();
                    case 4 -> countTags();
                    case 5 -> printTags(false);
                    case 6 -> printTags(true);
                    case 7 -> saveStatistics();
                    case 8 -> loadStatistics();
                    case 9 -> searchTag();
                    case 0 -> {
                        System.out.println("Program finished.");
                        return;
                    }
                    default -> System.out.println("Error: no such option.");
                }
            } catch (FileNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (InvalidClassException | ClassNotFoundException e) {
                System.out.println("Error: file has incompatible object data (" + e.getMessage() + ")");
            } catch (ObjectStreamException e) {
                System.out.println("Error: file is not a saved TagStatistics object (" + e.getMessage() + ")");
            } catch (IOException e) {
                System.out.println("I/O error: " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("1 - Line with max number of words (task 1)");
        System.out.println("2 - Encrypt file (task 3)");
        System.out.println("3 - Decrypt file (task 3)");
        System.out.println("4 - Count tags by URL (task 4)");
        System.out.println("5 - Show tags: lexicographic order (4a)");
        System.out.println("6 - Show tags: by frequency ascending (4b)");
        System.out.println("7 - Save tag statistics to file");
        System.out.println("8 - Load tag statistics from file");
        System.out.println("9 - Search tag in statistics");
        System.out.println("0 - Exit");
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private static String askNotEmpty(String prompt) {
        String value = ask(prompt);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("value must not be empty");
        }
        return value;
    }

    private static char askKey() {
        String key = ask("Key character: ");
        if (key.length() != 1) {
            throw new IllegalArgumentException("key must be exactly one character");
        }
        return key.charAt(0);
    }

    private static void maxWordsLine() throws IOException {
        List<String> lines = files.readLines(askNotEmpty("File path: "));
        TextAnalyzer.Result r = analyzer.findLineWithMaxWords(lines);
        System.out.printf("Line %d has the most words (%d):%n%s%n", r.lineNumber(), r.wordCount(), r.line());
    }

    private static void encrypt() throws IOException {
        String source = askNotEmpty("Source file: ");
        String target = askNotEmpty("Encrypted file: ");
        char key = askKey();
        crypto.encrypt(source, target, key);
        String encrypted = String.join("", files.readLines(target));
        System.out.println("Encrypted. Preview: " + encrypted.substring(0, Math.min(30, encrypted.length())) + "...");
    }

    private static void decrypt() throws IOException {
        String source = askNotEmpty("Encrypted file: ");
        String target = askNotEmpty("Decrypted file: ");
        char key = askKey();
        crypto.decrypt(source, target, key);
        System.out.println("Decrypted. First line: " + files.readLines(target).get(0));
    }

    private static void countTags() throws IOException {
        String url = askNotEmpty("URL: ");
        statistics = tagCounter.count(url);
        System.out.printf("Found %d different tags on %s%n", statistics.size(), url);
    }

    private static TagStatistics requireStatistics() {
        if (statistics == null) {
            throw new IllegalStateException("no statistics yet: use option 4 or 8 first");
        }
        return statistics;
    }

    private static void printTags(boolean byFrequency) {
        TagStatistics s = requireStatistics();
        List<Map.Entry<String, Integer>> list = byFrequency ? s.sortedByFrequency() : s.sortedByName();
        System.out.println(byFrequency ? "Tags by frequency (ascending):" : "Tags in lexicographic order:");
        for (Map.Entry<String, Integer> e : list) {
            System.out.printf("  %-10s %d%n", e.getKey(), e.getValue());
        }
    }

    private static void saveStatistics() throws IOException {
        TagStatistics s = requireStatistics();
        String fileName = askNotEmpty("Save to (path and file name): ");
        files.saveObject(s, fileName);
        System.out.println("Saved " + s.size() + " tags to " + fileName);
    }

    private static void loadStatistics() throws IOException, ClassNotFoundException {
        String fileName = askNotEmpty("Load from (path and file name): ");
        statistics = files.loadObject(fileName, TagStatistics.class);
        System.out.printf("Loaded %d tags for %s (created %s)%n",
                statistics.size(), statistics.getUrl(), statistics.getCreatedAt());
    }

    private static void searchTag() {
        TagStatistics s = requireStatistics();
        String tag = askNotEmpty("Tag to search: ");
        Integer count = s.find(tag);
        System.out.println(count == null
                ? "Tag <" + tag + "> not found"
                : "Tag <" + tag.toLowerCase() + "> occurs " + count + " time(s)");
    }
}
