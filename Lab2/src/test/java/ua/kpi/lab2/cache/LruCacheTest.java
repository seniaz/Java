package ua.kpi.lab2.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LruCacheTest {

    private long now;

    @BeforeEach
    void resetClock() {
        now = 0;
    }

    private LruCache cache(int maxSize, long ttl) {
        return new LruCache(maxSize, ttl, () -> now);
    }

    @Test
    void putGetLikeMap() {
        Cache c = cache(10, LruCache.NO_EXPIRY);
        c.put("a", 1);
        c.put("a", 2);                       // один ключ — одне значення
        assertEquals(2, c.get("a"));
        assertEquals(1, c.size());
        assertNull(c.get("missing"));
        assertTrue(c.remove("a"));
        assertFalse(c.remove("a"));
    }

    @Test
    void nullKeysAndValuesAreForbidden() {
        Cache c = cache(10, LruCache.NO_EXPIRY);
        assertThrows(NullPointerException.class, () -> c.put(null, 1));
        assertThrows(NullPointerException.class, () -> c.put("a", null));
        assertThrows(NullPointerException.class, () -> c.get(null));
        assertThrows(NullPointerException.class, () -> c.remove(null));
        assertThrows(NullPointerException.class, () -> c.containsKey(null));
        assertThrows(NullPointerException.class, () -> c.putIfAbsent("a", null));
    }

    @Test
    void evictsLeastRecentlyUsed() {
        LruCache c = cache(3, LruCache.NO_EXPIRY);
        c.put("a", 1);
        c.put("b", 2);
        c.put("c", 3);
        c.get("a");                          // тепер найдавніший — b
        c.put("d", 4);
        assertFalse(c.containsKey("b"));
        assertArrayEquals(new Object[]{"c", "a", "d"}, c.keysInLruOrder());
        assertEquals(1, c.evictions());
        assertEquals(3, c.size());
    }

    @Test
    void containsKeyDoesNotAffectLruOrder() {
        LruCache c = cache(2, LruCache.NO_EXPIRY);
        c.put("a", 1);
        c.put("b", 2);
        c.containsKey("a");
        c.put("c", 3);
        assertFalse(c.containsKey("a"));
    }

    @Test
    void entriesExpireAfterTtl() {
        LruCache c = cache(10, 100);
        c.put("a", 1);
        now = 50;
        c.put("b", 2);
        now = 99;
        assertEquals(1, c.get("a"));
        now = 100;
        assertNull(c.get("a"));
        assertEquals(2, c.get("b"));
        assertEquals(1, c.size());
        now = 150;
        assertEquals(0, c.size());
        assertEquals(2, c.expirations());
    }

    @Test
    void putRefreshesTtl() {
        LruCache c = cache(10, 100);
        c.put("a", 1);
        now = 80;
        c.put("a", 2);
        now = 150;
        assertEquals(2, c.get("a"));
    }

    @Test
    void expiredEntriesAreRemovedBeforeEvictingLiveOnes() {
        List<String> log = new ArrayList<>();
        LruCache c = cache(2, 100);
        c.setRemovalListener((k, v, cause) -> log.add(k + ":" + cause));
        c.put("old", 1);
        now = 60;
        c.get("old");                        // "old" найсвіжіший за доступом, але записаний раніше
        c.put("live", 2);
        now = 120;                           // "old" застарів, "live" ще ні
        c.put("new", 3);
        assertTrue(c.containsKey("live"));
        assertTrue(c.containsKey("new"));
        assertEquals(List.of("old:EXPIRED"), log);
        assertEquals(0, c.evictions());
    }

    @Test
    void putIfAbsent() {
        LruCache c = cache(10, 100);
        assertTrue(c.putIfAbsent("a", 1));
        assertFalse(c.putIfAbsent("a", 2));
        assertEquals(1, c.get("a"));
        now = 200;
        assertTrue(c.putIfAbsent("a", 3));   // застарілий запис не вважається присутнім
        assertEquals(3, c.get("a"));
    }

    @Test
    void statistics() {
        LruCache c = cache(10, LruCache.NO_EXPIRY);
        c.put("a", 1);
        c.get("a");
        c.get("a");
        c.get("b");
        assertEquals(2, c.hits());
        assertEquals(1, c.misses());
    }

    @Test
    void invalidConfigurationRejected() {
        assertThrows(IllegalArgumentException.class, () -> new LruCache(0));
        assertThrows(IllegalArgumentException.class, () -> new LruCache(1, -5));
        assertThrows(NullPointerException.class, () -> new LruCache(1, 0, null));
    }

    @Test
    void manyEntriesStayBounded() {
        LruCache c = cache(100, LruCache.NO_EXPIRY);
        for (int i = 0; i < 10_000; i++) {
            c.put(i, "v" + i);
        }
        assertEquals(100, c.size());
        assertEquals("v9999", c.get(9999));
        assertNull(c.get(9899));
        assertEquals("v9900", c.get(9900));
        c.clear();
        assertEquals(0, c.size());
    }
}
