package ua.kpi.lab4.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class LruCacheTest {

    private long now;
    private final List<String> removed = new ArrayList<>();

    @BeforeEach
    void reset() {
        now = 0;
        removed.clear();
    }

    private <K, V> LruCache<K, V> cache(int maxSize, long ttl) {
        LruCache<K, V> c = new LruCache<>(maxSize, ttl, () -> now);
        LruCache.RemovalListener<Object, Object> listener = (k, v, cause) -> removed.add(k + ":" + cause);
        // RemovalListener<? super K, ? super V>
        c.setRemovalListener(listener);
        return c;
    }

    @Test
    void nullKeysAndValuesAreForbidden() {
        LruCache<String, String> c = cache(3, LruCache.NO_EXPIRY);
        assertThrows(NullPointerException.class, () -> c.put(null, "v"));
        assertThrows(NullPointerException.class, () -> c.put("k", null));
        assertThrows(NullPointerException.class, () -> c.get(null));
        assertThrows(NullPointerException.class, () -> c.containsKey(null));
        assertThrows(NullPointerException.class, () -> c.remove(null));
        assertThrows(NullPointerException.class, () -> c.getOrLoad("k", k -> null));
    }

    @Test
    void typedGetWithoutCast() {
        LruCache<String, Integer> c = cache(3, LruCache.NO_EXPIRY);
        c.put("a", 1);
        int value = c.get("a");                    // Integer → int без приведення
        assertEquals(1, value);
        c.put("a", 2);
        assertEquals(2, c.get("a"));
        assertEquals(1, c.size());
    }

    @Test
    void evictsLeastRecentlyUsed() {
        LruCache<String, Integer> c = cache(2, LruCache.NO_EXPIRY);
        c.put("a", 1);
        c.put("b", 2);
        c.get("a");                                // b стає найдавніше використаним
        c.put("c", 3);
        assertFalse(c.containsKey("b"));
        assertTrue(c.containsKey("a"));
        assertEquals(List.of("b:EVICTED"), removed);
        assertEquals(1, c.getEvictions());
    }

    @Test
    void entriesExpire() {
        LruCache<String, Integer> c = cache(10, 100);
        c.put("a", 1);
        now = 50;
        c.put("b", 2);
        now = 100;
        assertNull(c.get("a"));
        assertEquals(2, c.get("b"));
        now = 150;
        assertEquals(0, c.size());
        assertEquals(List.of("a:EXPIRED", "b:EXPIRED"), removed);
        assertEquals(2, c.getExpirations());
    }

    @Test
    void expiredEntriesArePurgedBeforeEviction() {
        LruCache<String, Integer> c = cache(2, 100);
        c.put("old", 1);
        now = 60;
        c.put("live", 2);
        now = 120;                                 // old застарів, live ще живий
        c.put("new", 3);
        assertTrue(c.containsKey("live"));
        assertEquals(List.of("old:EXPIRED"), removed);
    }

    @Test
    void putIfAbsentAndRemove() {
        LruCache<String, Integer> c = cache(5, LruCache.NO_EXPIRY);
        assertTrue(c.putIfAbsent("a", 1));
        assertFalse(c.putIfAbsent("a", 2));
        assertEquals(1, c.get("a"));
        assertTrue(c.remove("a"));
        assertFalse(c.remove("a"));
        c.put("x", 1);
        c.clear();
        assertEquals(0, c.size());
    }

    @Test
    void getOrLoadWithWildcardFunction() {
        LruCache<String, Number> c = cache(5, LruCache.NO_EXPIRY);
        int[] calls = {0};
        Function<Object, Integer> loader = k -> {
            calls[0]++;
            return k.toString().length();
        };
        // Function<? super String, ? extends Number>
        assertEquals(5, c.getOrLoad("hello", loader));
        assertEquals(5, c.getOrLoad("hello", loader));
        assertEquals(1, calls[0]);
    }

    @Test
    void putAllAndForEachWithWildcards() {
        LruCache<Object, Number> c = cache(10, LruCache.NO_EXPIRY);
        Map<String, Integer> src = new LinkedHashMap<>();
        src.put("one", 1);
        src.put("two", 2);
        // Map<? extends Object, ? extends Number>
        c.putAll(src);
        Map<Object, Object> out = new HashMap<>();
        // BiConsumer<? super Object, ? super Number>
        c.forEach(out::put);
        assertEquals(Map.of("one", 1, "two", 2), out);
    }

    @Test
    void statistics() {
        LruCache<String, Integer> c = cache(5, LruCache.NO_EXPIRY);
        c.put("a", 1);
        c.get("a");
        c.get("a");
        c.get("b");
        assertEquals(2, c.getHits());
        assertEquals(1, c.getMisses());
    }

    @Test
    void sizeNeverExceedsLimit() {
        LruCache<Integer, Integer> c = cache(50, LruCache.NO_EXPIRY);
        for (int i = 0; i < 1000; i++) {
            c.put(i, i);
            assertTrue(c.size() <= 50);
        }
        assertEquals(950, c.getEvictions());
        assertTrue(c.containsKey(999));
        assertFalse(c.containsKey(0));
    }

    @Test
    void invalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new LruCache<String, String>(0));
        assertThrows(IllegalArgumentException.class, () -> new LruCache<String, String>(1, -5));
    }
}
