package ua.kpi.lab2.cache;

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
 * Перевірка лінива (при get/containsKey/...) плюс очищення застарілих перед витісненням,
 * щоб не викидати живий запис, коли є мертві.
 *
 * Час береться з LongSupplier — у тестах його можна підмінити, щоб не чекати реально.
 */
public class LruCache implements Cache {

    /** Слухач витіснення/застарівання — корисно для логування і тестів. */
    public interface RemovalListener {
        void onRemoval(Object key, Object value, RemovalCause cause);
    }

    public enum RemovalCause { EVICTED, EXPIRED }

    public static final long NO_EXPIRY = 0;

    private static final class Node {
        final Object key;
        final int hash;
        Object value;
        long expiresAt;          // Long.MAX_VALUE = ніколи
        Node nextInBucket;
        Node prev;               // порядок доступу
        Node next;

        Node(Object key, int hash, Object value, long expiresAt) {
            this.key = key;
            this.hash = hash;
            this.value = value;
            this.expiresAt = expiresAt;
        }
    }

    private final int maxSize;
    private final long ttlMillis;
    private final LongSupplier clock;
    private RemovalListener listener;

    private Node[] table;
    private Node lruHead;
    private Node lruTail;
    private int size;

    private long hits;
    private long misses;
    private long evictions;
    private long expirations;

    /** Кеш без обмеження часу життя. */
    public LruCache(int maxSize) {
        this(maxSize, NO_EXPIRY);
    }

    public LruCache(int maxSize, long ttlMillis) {
        this(maxSize, ttlMillis, System::currentTimeMillis);
    }

    public LruCache(int maxSize, long ttlMillis, LongSupplier clock) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize має бути > 0: " + maxSize);
        }
        if (ttlMillis < 0) {
            throw new IllegalArgumentException("ttlMillis не може бути від'ємним: " + ttlMillis);
        }
        if (clock == null) {
            throw new NullPointerException("clock");
        }
        this.maxSize = maxSize;
        this.ttlMillis = ttlMillis;
        this.clock = clock;
        int cap = 16;
        while (cap * 3 / 4 < maxSize) {           // таблиця одразу під maxSize — без resize
            cap <<= 1;
        }
        this.table = new Node[cap];
    }

    public void setRemovalListener(RemovalListener listener) {
        this.listener = listener;
    }

    // ---------------- API ----------------

    @Override
    public Object get(Object key) {
        requireKey(key);
        Node n = findLive(key);
        if (n == null) {
            misses++;
            return null;
        }
        hits++;
        moveToTail(n);
        return n.value;
    }

    @Override
    public void put(Object key, Object value) {
        requireKey(key);
        requireValue(value);
        Node n = findLive(key);
        if (n != null) {
            n.value = value;
            n.expiresAt = computeExpiry();
            moveToTail(n);
            return;
        }
        insert(key, value);
    }

    @Override
    public boolean putIfAbsent(Object key, Object value) {
        requireKey(key);
        requireValue(value);
        if (findLive(key) != null) {
            return false;
        }
        insert(key, value);
        return true;
    }

    @Override
    public boolean remove(Object key) {
        requireKey(key);
        Node n = findLive(key);
        if (n == null) {
            return false;
        }
        removeNode(n);
        return true;
    }

    @Override
    public boolean containsKey(Object key) {
        requireKey(key);
        return findLive(key) != null;      // не впливає на порядок LRU
    }

    @Override
    public int size() {
        purgeExpired();
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        lruHead = lruTail = null;
        size = 0;
    }

    public int maxSize() {
        return maxSize;
    }

    public long hits() {
        return hits;
    }

    public long misses() {
        return misses;
    }

    public long evictions() {
        return evictions;
    }

    public long expirations() {
        return expirations;
    }

    /** Ключі від найдавніше до найнедавніше використаного (для демонстрації і тестів). */
    public Object[] keysInLruOrder() {
        purgeExpired();
        Object[] result = new Object[size];
        int i = 0;
        for (Node n = lruHead; n != null; n = n.next) {
            result[i++] = n.key;
        }
        return result;
    }

    @Override
    public String toString() {
        purgeExpired();
        StringBuilder sb = new StringBuilder("LruCache{");
        for (Node n = lruHead; n != null; n = n.next) {
            sb.append(n.key).append('=').append(n.value);
            if (n.next != null) {
                sb.append(", ");
            }
        }
        return sb.append("} size=").append(size).append('/').append(maxSize).toString();
    }

    // ---------------- внутрішня логіка ----------------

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
        if (ttlMillis == NO_EXPIRY) {
            return Long.MAX_VALUE;
        }
        long now = clock.getAsLong();
        long t = now + ttlMillis;
        return t < now ? Long.MAX_VALUE : t;       // захист від переповнення
    }

    private boolean isExpired(Node n, long now) {
        return n.expiresAt != Long.MAX_VALUE && now >= n.expiresAt;
    }

    /** Знаходить запис; якщо він застарів — видаляє і повертає null. */
    private Node findLive(Object key) {
        int h = hash(key);
        for (Node n = table[h & (table.length - 1)]; n != null; n = n.nextInBucket) {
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

    private void insert(Object key, Object value) {
        purgeExpired();                            // спершу звільняємо місце від мертвих записів
        if (size >= maxSize) {
            Node victim = lruHead;
            removeNode(victim);
            evictions++;
            notifyRemoval(victim, RemovalCause.EVICTED);
        }
        int h = hash(key);
        int idx = h & (table.length - 1);
        Node n = new Node(key, h, value, computeExpiry());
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
        Node n = lruHead;
        while (n != null) {
            Node next = n.next;
            if (isExpired(n, now)) {
                expire(n);
            }
            n = next;
        }
    }

    private void expire(Node n) {
        removeNode(n);
        expirations++;
        notifyRemoval(n, RemovalCause.EXPIRED);
    }

    private void notifyRemoval(Node n, RemovalCause cause) {
        if (listener != null) {
            listener.onRemoval(n.key, n.value, cause);
        }
    }

    private void removeNode(Node n) {
        int idx = n.hash & (table.length - 1);
        Node prev = null;
        for (Node cur = table[idx]; cur != null; prev = cur, cur = cur.nextInBucket) {
            if (cur == n) {
                if (prev == null) {
                    table[idx] = cur.nextInBucket;
                } else {
                    prev.nextInBucket = cur.nextInBucket;
                }
                break;
            }
        }
        unlinkLru(n);
        size--;
    }

    private void appendToTail(Node n) {
        n.prev = lruTail;
        n.next = null;
        if (lruTail == null) {
            lruHead = n;
        } else {
            lruTail.next = n;
        }
        lruTail = n;
    }

    private void unlinkLru(Node n) {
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

    private void moveToTail(Node n) {
        if (n != lruTail) {
            unlinkLru(n);
            appendToTail(n);
        }
    }
}
