import java.util.List;

/** Завдання 1: пошук рядка з максимальною кількістю слів. */
public class TextAnalyzer {

    public record Result(int lineNumber, int wordCount, String line) { }

    public static int countWords(String line) {
        String trimmed = line.trim();
        return trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
    }

    /** Повертає перший рядок з найбільшою кількістю слів. */
    public Result findLineWithMaxWords(List<String> lines) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        int bestIndex = 0;
        int bestCount = countWords(lines.get(0));
        for (int i = 1; i < lines.size(); i++) {
            int count = countWords(lines.get(i));
            if (count > bestCount) {
                bestCount = count;
                bestIndex = i;
            }
        }
        return new Result(bestIndex + 1, bestCount, lines.get(bestIndex));
    }
}
