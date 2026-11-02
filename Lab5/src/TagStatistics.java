import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Результат підрахунку тегів. Серіалізується за замовчуванням (implements Serializable). */
public class TagStatistics implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String url;
    private final LocalDateTime createdAt;
    private final TreeMap<String, Integer> counts; // TreeMap = лексикографічний порядок

    public TagStatistics(String url, Map<String, Integer> counts) {
        this.url = url;
        this.createdAt = LocalDateTime.now().withNano(0);
        this.counts = new TreeMap<>(counts);
    }

    public String getUrl() { return url; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public int size() { return counts.size(); }

    /** а) теги в лексикографічному порядку */
    public List<Map.Entry<String, Integer>> sortedByName() {
        return new ArrayList<>(counts.entrySet());
    }

    /** б) за зростанням частоти; однакова частота — за іменем */
    public List<Map.Entry<String, Integer>> sortedByFrequency() {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort(Map.Entry.<String, Integer>comparingByValue()
                .thenComparing(Map.Entry.comparingByKey()));
        return list;
    }

    /** Пошук тегу; null, якщо тегу немає. */
    public Integer find(String tag) {
        return counts.get(tag.toLowerCase());
    }
}
