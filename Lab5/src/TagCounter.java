import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Завдання 4: підрахунок частоти відкривних тегів на сторінці за URL. */
public class TagCounter {
    // <tag ...> або <tag> ; закривні теги </tag>, коментарі <!-- і <!DOCTYPE не враховуються
    private static final Pattern TAG = Pattern.compile("<([a-zA-Z][a-zA-Z0-9-]*)");

    public TagStatistics count(String url) throws IOException {
        URLConnection connection = URI.create(url).toURL().openConnection();
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Lab5 Java)");
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(10_000);

        Map<String, Integer> counts = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher m = TAG.matcher(line);
                while (m.find()) {
                    counts.merge(m.group(1).toLowerCase(), 1, Integer::sum);
                }
            }
        }
        return new TagStatistics(url, counts);
    }
}
