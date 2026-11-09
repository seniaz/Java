import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Lab 6, Hard Task: червоно-чорне дерево.
 * Дерево наповнюється випадковими числами (у довільному порядку або впорядкованими
 * за зростанням) чи числами з клавіатури; підтримуються видалення, обхід і відображення.
 */
public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final Random random = new Random();
    private static final RedBlackTree<Integer> tree = new RedBlackTree<>();

    public static void main(String[] args) {
        System.out.println("=== Lab 6 (Hard): Red-black tree ===");
        while (true) {
            printMenu();
            String choice = readLine("Choice: ");
            switch (choice) {
                case "1" -> fillRandom(false);
                case "2" -> fillRandom(true);
                case "3" -> fillFromKeyboard();
                case "4" -> deleteFromKeyboard();
                case "5" -> printTraversals();
                case "6" -> showTree();
                case "7" -> {
                    tree.clear();
                    System.out.println("Tree cleared.");
                }
                case "0" -> {
                    System.out.println("Program finished.");
                    return;
                }
                default -> System.out.println("Unknown option: " + choice);
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("[1] random  [2] sorted  [3] keyboard  [4] delete  "
                + "[5] traversals  [6] show  [7] clear  [0] exit");
    }

    /** Варіант 1 і 2: масив випадкових чисел, за потреби впорядкований по зростанню */
    private static void fillRandom(boolean sorted) {
        int count = readInt("How many numbers (1-30): ", 1, 30);
        int[] numbers = new int[count];
        for (int i = 0; i < count; i++) {
            numbers[i] = random.nextInt(100);
        }
        if (sorted) {
            Arrays.sort(numbers);
        }
        System.out.println((sorted ? "Sorted" : "Random") + " array (insertion order): "
                + Arrays.toString(numbers));
        List<Integer> skipped = new ArrayList<>();
        for (int n : numbers) {
            if (!tree.insert(n)) skipped.add(n);
        }
        if (!skipped.isEmpty()) {
            System.out.println("Duplicates skipped: " + skipped);
        }
        showTree();
    }

    /** Варіант 3: введення чисел з клавіатури через пробіл */
    private static void fillFromKeyboard() {
        String line = readLine("Enter integers separated by spaces: ");
        for (String token : line.split("\\s+")) {
            if (token.isEmpty()) continue;
            try {
                int n = Integer.parseInt(token);
                System.out.println(tree.insert(n) ? "  added " + n : "  " + n + " already exists");
            } catch (NumberFormatException e) {
                System.out.println("  '" + token + "' is not an integer, skipped");
            }
        }
        showTree();
    }

    private static void deleteFromKeyboard() {
        if (tree.isEmpty()) {
            System.out.println("Tree is empty.");
            return;
        }
        String line = readLine("Enter integers to delete: ");
        for (String token : line.split("\\s+")) {
            if (token.isEmpty()) continue;
            try {
                int n = Integer.parseInt(token);
                System.out.println(tree.delete(n) ? "  deleted " + n : "  " + n + " not found");
            } catch (NumberFormatException e) {
                System.out.println("  '" + token + "' is not an integer, skipped");
            }
        }
        showTree();
    }

    private static void printTraversals() {
        System.out.println("In-order    (LNR): " + tree.inOrder());
        System.out.println("Pre-order   (NLR): " + tree.preOrder());
        System.out.println("Post-order  (LRN): " + tree.postOrder());
        System.out.println("Level-order (BFS): " + tree.levelOrder());
    }

    private static void showTree() {
        System.out.println(tree.toTreeString());
        int bh = tree.checkProperties();
        System.out.printf("size = %d, height = %d, black height = %s%n",
                tree.size(), tree.height(), bh == -1 ? "INVALID" : String.valueOf(bh));
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt);
            try {
                int n = Integer.parseInt(s);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter an integer from " + min + " to " + max + ".");
        }
    }
}
