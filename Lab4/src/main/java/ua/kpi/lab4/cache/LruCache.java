package ua.kpi.lab4.cache;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.LongSupplier;

/**
 * Кеш з політикою витіснення LRU (Least Recently Used) і часом життя запису (TTL).
 *
 * Будова (без java.util колекцій):
 *  - власна хеш-таблиця з ланцюжками — пошук за ключем O(1);
 *  - двозв'язний список у порядку доступу: голова — найдавніше використаний запис,
 *    хвіст — щойно використаний. При перевищенні maxSize витісняється голова.
 *
 * Expiry: кожен запис має момент, після якого він вважається недійсним.
 * Перевірка лінива (при get/containsKey/...) плюс очищення застарілих
 * перед витісненням, щоб не викидати живий запис, коли є мертві.
 *
 * Час береться з LongSupplier — у тестах його можна підмінити, щоб не чекати реально.
 */
public class LruCache<K, V> implements Cache<K, V> {

    /** Слухач витіснення/застарівання, параметризований тими самими K і V. */
    @FunctionalInterface
    public interface RemovalListener<K, V> {
        void onRemoval(K key, V value, RemovalCause cause);
    }

    public enum RemovalCause { EVICTED, EXPIRED }

    public static final long NO_EXPIRY = 0;

    private static final class Node<K, V> {
        final K key;
        final int hash;
        V value;
        long expiresAt;          // Long.MAX_VALUE = ніколи
        Node<K, V> nextInBucket;
        Node<K, V> prev;         // порядок доступу
        Node<K, V> next;

        Node(K key, int hash, V value, long expiresAt) {
            this.key = key;
            this.hash = hash;
            this.value = value;
            this.expiresAt = expiresAt;
        }
    }

    private final int maxSize;
    private final long ttlMillis;
    private final LongSupplier clock;
    /**
     * ? super K, ? super V: до кешу <String, Integer>
     * можна підключити слухача <Object, Object>.
     */
    private RemovalListener<? super K, ? super V> listener;

    private Node<K, V>[] table;
    private Node<K, V> lruHead;
    private Node<K, V> lruTail;
    private int size;

    private long hits;
    private long misses;
    private long evictions;
    private long expirations;

    public LruCache(int maxSize) {
        this(maxSize, NO_EXPIRY);
    }

    public LruCache(int maxSize, long ttlMillis) {
        this(maxSize, ttlMillis, System::currentTimeMillis);
    }

    @SuppressWarnings("unchecked")
    public LruCache(int maxSize, long ttlMillis, LongSupplier clock) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize має бути > 0");
        }
        if (ttlMillis < 0) {
            throw new IllegalArgumentException("ttlMillis не може бути від'ємним");
        }
        this.maxSize = maxSize;
        this.ttlMillis = ttlMillis;
        this.clock = Objects.requireNonNull(clock);
        int capacity = 16;
        while (capacity < maxSize * 4 / 3 + 1) {
            capacity <<= 1;
        }
        this.table = (Node<K, V>[]) new Node<?, ?>[capacity];
    }

    public void setRemovalListener(RemovalListener<? super K, ? super V> listener) {
        this.listener = listener;
    }

    // ------------------------------------------------------------ API

    @Override
    public V get(K key) {
        requireKey(key);
        Node<K, V> n = findLive(key);
        if (n == null) {
            misses++;
            return null;
        }
        hits++;
        moveToTail(n);
        return n.value;
    }

    @Override
    public void put(K key, V value) {
        requireKey(key);
        requireValue(value);
        Node<K, V> n = findLive(key);
        if (n != null) {
            n.value = value;
            n.expiresAt = computeExpiry();
            moveToTail(n);
            return;
        }
        insert(key, value);
    }

    @Override
    public boolean putIfAbsent(K key, V value) {
        requireKey(key);
        requireValue(value);
        if (findLive(key) != null) {
            return false;
        }
        insert(key, value);
        return true;
    }

    @Override
    public boolean remove(K key) {
        requireKey(key);
        Node<K, V> n = findLive(key);
        if (n == null) {
            return false;
        }
        removeNode(n);
        return true;
    }

    @Override
    public boolean containsKey(K key) {
        requireKey(key);
        return findLive(key) != null;
    }

    @Override
    public int size() {
        purgeExpired();
        return size;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void clear() {
        table = (Node<K, V>[]) new Node<?, ?>[table.length];
        lruHead = lruTail = null;
        size = 0;
    }

    @Override
    public V getOrLoad(K key, Function<? super K, ? extends V> loader) {
        Objects.requireNonNull(loader, "loader");
        V value = get(key);
        if (value == null) {
            value = loader.apply(key);
            // null від loader → NullPointerException
            put(key, value);
        }
        return value;
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> entries) {
        for (Map.Entry<? extends K, ? extends V> e : entries.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        purgeExpired();
        for (Node<K, V> n = lruHead; n != null; n = n.next) {
            action.accept(n.key, n.value);
        }
    }

    public long getHits() {
        return hits;
    }

    public long getMisses() {
        return misses;
    }

    public long getEvictions() {
        return evictions;
    }

    public long getExpirations() {
        return expirations;
    }

    public int getMaxSize() {
        return maxSize;
    }

    // ------------------------------------------------------------ внутрішня логіка

    private static void requireKey(Object key) {
        if (key == null) {
            throw new NullPointerException("Ключ кешу не може бути null");
        }
    }

    private static void requireValue(Object value) {
        if (value == null) {
            throw new NullPointerException("Значення кешу не може бути null");
        }
    }

    private static int hash(Object key) {
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private long computeExpiry() {
        return ttlMillis == NO_EXPIRY
                ? Long.MAX_VALUE
                : clock.getAsLong() + ttlMillis;
    }

    private static boolean isExpired(Node<?, ?> n, long now) {
        return n.expiresAt != Long.MAX_VALUE && now >= n.expiresAt;
    }

    /** Знаходить запис; якщо він застарів — видаляє і повертає null. */
    private Node<K, V> findLive(K key) {
        int h = hash(key);
        int idx = h & (table.length - 1);
        for (Node<K, V> n = table[idx]; n != null; n = n.nextInBucket) {
            if (n.hash == h && n.key.equals(key)) {
                if (isExpired(n, clock.getAsLong())) {
                    expire(n);
                    return null;
                }
                return n;
            }
        }
        return null;
    }

    private void insert(K key, V value) {
        // спершу звільняємо місце від мертвих записів
        purgeExpired();
        if (size >= maxSize) {
            Node<K, V> victim = lruHead;
            removeNode(victim);
            evictions++;
            notifyRemoval(victim, RemovalCause.EVICTED);
        }
        int h = hash(key);
        int idx = h & (table.length - 1);
        Node<K, V> n = new Node<>(key, h, value, computeExpiry());
        n.nextInBucket = table[idx];
        table[idx] = n;
        appendToTail(n);
        size++;
    }

    private void purgeExpired() {
        if (ttlMillis == NO_EXPIRY) {
            return;
        }
        long now = clock.getAsLong();
        Node<K, V> n = lruHead;
        while (n != null) {
            Node<K, V> next = n.next;
            if (isExpired(n, now)) {
                expire(n);
            }
            n = next;
        }
    }

    private void expire(Node<K, V> n) {
        removeNode(n);
        expirations++;
        notifyRemoval(n, RemovalCause.EXPIRED);
    }

    private void notifyRemoval(Node<K, V> n, RemovalCause cause) {
        if (listener != null) {
            listener.onRemoval(n.key, n.value, cause);
        }
    }

    /** Видаляє вузол і з кошика хеш-таблиці, і зі списку порядку доступу. */
    private void removeNode(Node<K, V> target) {
        int idx = target.hash & (table.length - 1);
        Node<K, V> prev = null;
        for (Node<K, V> n = table[idx]; n != null; prev = n, n = n.nextInBucket) {
            if (n == target) {
                if (prev == null) {
                    table[idx] = n.nextInBucket;
                } else {
                    prev.nextInBucket = n.nextInBucket;
                }
                break;
            }
        }
        unlinkLru(target);
        size--;
    }

    private void unlinkLru(Node<K, V> n) {
        if (n.prev == null) {
            lruHead = n.next;
        } else {
            n.prev.next = n.next;
        }
        if (n.next == null) {
            lruTail = n.prev;
        } else {
            n.next.prev = n.prev;
        }
        n.prev = n.next = null;
    }

    private void appendToTail(Node<K, V> n) {
        n.prev = lruTail;
        n.next = null;
        if (lruTail == null) {
            lruHead = n;
        } else {
            lruTail.next = n;
        }
        lruTail = n;
    }

    private void moveToTail(Node<K, V> n) {
        if (n != lruTail) {
            unlinkLru(n);
            appendToTail(n);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        forEach((k, v) -> {
            if (sb.length() > 1) {
                sb.append(", ");
            }
            sb.append(k).append('=').append(v);
        });
        return sb.append('}').toString();
    }
}
