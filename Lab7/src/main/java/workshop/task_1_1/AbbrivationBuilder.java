package workshop.task_1_1;

import java.util.List;
import java.util.Objects;

/**
 * Task 1.1: рядок з перших літер кожного слова списку.
 * null і порожні рядки пропускаються.
 */
public class AbbrivationBuilder {

    public static String build(List<String> list) {
        return list.stream()
                .filter(Objects::nonNull)
                .filter(word -> !word.isEmpty())
                .map(word -> word.charAt(0))
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
                .toString();
    }
}
