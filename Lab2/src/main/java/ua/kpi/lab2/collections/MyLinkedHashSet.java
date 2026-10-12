package ua.kpi.lab2.collections;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Hard Task, п.2: власна реалізація LinkedHashSet.
 *
 * Будова:
 *  - хеш-таблиця з ланцюжками (масив кошиків, у кожному — однозв'язний список вузлів);
 *  - всі вузли додатково зв'язані у двозв'язний список у порядку вставки
 *    (before/after), тому ітерація йде в порядку додавання елементів.
 *
 * add/remove/contains — O(1) в середньому; ітерація — O(n) незалежно від розміру таблиці.
 * Допускається один null-елемент (як у java.util.LinkedHashSet).
 */
public class MyLinkedHashSet implements Iterable<Object> {

    private static final int DEFAULT_CAPACITY = 16;      // завжди степінь двійки
    private static final float LOAD_FACTOR = 0.75f;

    private static final class Entry {
        final Object value;
        final int hash;
        Entry nextInBucket;     // ланцюжок у кошику
        Entry before;           // порядок вставки
        Entry after;

        Entry(Object value, int hash, Entry nextInBucket) {
            this.value = value;
            this.hash = hash;
            this.nextInBucket = nextInBucket;
        }
    }

    private Entry[] table;
    private Entry head;          // найстаріший елемент
    private Entry tail;          // найновіший елемент
    private int size;
    private int threshold;
    private int modCount;

    public MyLinkedHashSet() {
        this(DEFAULT_CAPACITY);
    }

    public MyLinkedHashSet(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Illegal capacity: " + initialCapacity);
        }
        int cap = 1;
        while (cap < initialCapacity) {
            cap <<= 1;
        }
        table = new Entry[cap];
        threshold = (int) (cap * LOAD_FACTOR);
    }

    public MyLinkedHashSet(Object[] elements) {
        this(Math.max(DEFAULT_CAPACITY, (int) (elements.length / LOAD_FACTOR) + 1));
        for (Object e : elements) {
            add(e);
        }
    }

    /** Перемішуємо старші біти з молодшими — як у HashMap, бо індекс береться по масці. */
    private static int hash(Object o) {
        if (o == null) {
            return 0;
        }
        int h = o.hashCode();
        return h ^ (h >>> 16);
    }

    private static int indexFor(int hash, int length) {
        return hash & (length - 1);
    }

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private Entry find(Object o) {
        int h = hash(o);
        for (Entry e = table[indexFor(h, table.length)]; e != null; e = e.nextInBucket) {
            if (e.hash == h && eq(e.value, o)) {
                return e;
            }
        }
        return null;
    }

    /** @return true, якщо елемент додано (його ще не було у множині). */
    public boolean add(Object o) {
        if (find(o) != null) {
            return false;                          // порядок вставки не змінюється
        }
        int h = hash(o);
        int idx = indexFor(h, table.length);
        Entry e = new Entry(o, h, table[idx]);
        table[idx] = e;

        // додаємо в кінець списку порядку вставки
        e.before = tail;
        if (tail == null) {
            head = e;
        } else {
            tail.after = e;
        }
        tail = e;

        size++;
        modCount++;
        if (size > threshold) {
            resize();
        }
        return true;
    }

    public boolean contains(Object o) {
        return find(o) != null;
    }

    /** @return true, якщо елемент був у множині і його видалено. */
    public boolean remove(Object o) {
        int h = hash(o);
        int idx = indexFor(h, table.length);
        Entry prev = null;
        for (Entry e = table[idx]; e != null; prev = e, e = e.nextInBucket) {
            if (e.hash == h && eq(e.value, o)) {
                if (prev == null) {
                    table[idx] = e.nextInBucket;
                } else {
                    prev.nextInBucket = e.nextInBucket;
                }
                unlinkOrder(e);
                size--;
                modCount++;
                return true;
            }
        }
        return false;
    }

    private void unlinkOrder(Entry e) {
        if (e.before == null) {
            head = e.after;
        } else {
            e.before.after = e.after;
        }
        if (e.after == null) {
            tail = e.before;
        } else {
            e.after.before = e.before;
        }
        e.before = e.after = null;
    }

    /** Подвоює таблицю. Порядок вставки зберігається, бо before/after не чіпаємо. */
    private void resize() {
        Entry[] newTable = new Entry[table.length << 1];
        for (Entry e = head; e != null; e = e.after) {
            int idx = indexFor(e.hash, newTable.length);
            e.nextInBucket = newTable[idx];
            newTable[idx] = e;
        }
        table = newTable;
        threshold = (int) (newTable.length * LOAD_FACTOR);
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        head = tail = null;
        size = 0;
        modCount++;
    }

    /** Елементи у порядку вставки. */
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Entry e = head; e != null; e = e.after) {
            result[i++] = e.value;
        }
        return result;
    }

    @Override
    public Iterator<Object> iterator() {
        return new Iterator<>() {
            private Entry next = head;
            private Entry lastReturned;
            private int expectedModCount = modCount;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public Object next() {
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
                if (next == null) {
                    throw new NoSuchElementException();
                }
                lastReturned = next;
                next = next.after;
                return lastReturned.value;
            }

            @Override
            public void remove() {
                if (lastReturned == null) {
                    throw new IllegalStateException();
                }
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
                MyLinkedHashSet.this.remove(lastReturned.value);
                lastReturned = null;
                expectedModCount = modCount;
            }
        };
    }

    /** Множини рівні, якщо мають однакові елементи (порядок не важливий — як у Set). */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MyLinkedHashSet)) {
            return false;
        }
        MyLinkedHashSet other = (MyLinkedHashSet) o;
        if (size != other.size) {
            return false;
        }
        for (Entry e = head; e != null; e = e.after) {
            if (!other.contains(e.value)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (Entry e = head; e != null; e = e.after) {
            h += e.value == null ? 0 : e.value.hashCode();
        }
        return h;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Entry e = head; e != null; e = e.after) {
            sb.append(e.value);
            if (e.after != null) {
                sb.append(", ");
            }
        }
        return sb.append(']').toString();
    }
}
