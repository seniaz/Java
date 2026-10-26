package ua.kpi.lab4.collections;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Власна реалізація LinkedHashSet, параметризована типом елементів E.
 *
 * Будова:
 *  - хеш-таблиця з ланцюжками (масив кошиків, у кожному — однозв'язний список
 *    вузлів);
 *  - всі вузли додатково зв'язані у двозв'язний список у порядку вставки
 *    (before/after), тому ітерація йде в порядку додавання елементів.
 *
 * add/remove/contains — O(1) в середньому. Допускається один null-елемент.
 */
public class MyLinkedHashSet<E> implements Iterable<E> {

    private static final int DEFAULT_CAPACITY = 16;      // завжди степінь двійки
    private static final float LOAD_FACTOR = 0.75f;

    private static final class Entry<E> {
        final E value;
        final int hash;
        Entry<E> nextInBucket;     // ланцюжок у кошику
        Entry<E> before;           // порядок вставки
        Entry<E> after;

        Entry(E value, int hash, Entry<E> nextInBucket) {
            this.value = value;
            this.hash = hash;
            this.nextInBucket = nextInBucket;
        }
    }

    private Entry<E>[] table;
    private Entry<E> head;          // найстаріший елемент
    private Entry<E> tail;          // найновіший елемент
    private int size;
    private int threshold;
    private int modCount;

    public MyLinkedHashSet() {
        initTable(DEFAULT_CAPACITY);
    }

    /** Множину MyLinkedHashSet<Number> можна заповнити з Iterable<Integer>. */
    public MyLinkedHashSet(Iterable<? extends E> source) {
        this();
        addAll(source);
    }

    @SuppressWarnings("unchecked")
    private void initTable(int capacity) {
        // Масив generic-типу створити не можна,
        // тому створюється Entry<?>[] і приводиться.
        table = (Entry<E>[]) new Entry<?>[capacity];
        threshold = (int) (capacity * LOAD_FACTOR);
    }

    private static int hash(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        return h ^ (h >>> 16);                   // підмішуємо старші біти до молодших
    }

    private static int indexFor(int hash, int length) {
        return hash & (length - 1);
    }

    private static boolean eq(Object a, Object b) {
        return Objects.equals(a, b);
    }

    private Entry<E> find(Object o) {
        int h = hash(o);
        int idx = indexFor(h, table.length);
        for (Entry<E> e = table[idx]; e != null; e = e.nextInBucket) {
            if (e.hash == h && eq(e.value, o)) {
                return e;
            }
        }
        return null;
    }

    /** @return true, якщо елемент додано (його ще не було у множині). */
    public boolean add(E o) {
        if (find(o) != null) {
            return false;                          // порядок вставки не змінюється
        }
        int h = hash(o);
        int idx = indexFor(h, table.length);
        Entry<E> e = new Entry<>(o, h, table[idx]);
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

    /**
     * Додає всі елементи джерела (producer → ? extends E).
     * @return true, якщо множина змінилась
     */
    public boolean addAll(Iterable<? extends E> source) {
        Objects.requireNonNull(source);
        boolean changed = false;
        for (E e : source) {
            changed |= add(e);
        }
        return changed;
    }

    public boolean contains(Object o) {
        return find(o) != null;
    }

    /**
     * Тип елементів джерела не важливий, з нього лише читаються Object,
     * тому Iterable<?>.
     */
    public boolean containsAll(Iterable<?> source) {
        for (Object o : source) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    /** @return true, якщо елемент був у множині і його видалено. */
    public boolean remove(Object o) {
        int h = hash(o);
        int idx = indexFor(h, table.length);
        Entry<E> prev = null;
        for (Entry<E> e = table[idx]; e != null; prev = e, e = e.nextInBucket) {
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

    public boolean removeAll(Iterable<?> source) {
        boolean changed = false;
        for (Object o : source) {
            changed |= remove(o);
        }
        return changed;
    }

    private void unlinkOrder(Entry<E> e) {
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
    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<E>[] newTable = (Entry<E>[]) new Entry<?>[table.length << 1];
        for (Entry<E> e = head; e != null; e = e.after) {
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
        initTable(DEFAULT_CAPACITY);
        head = tail = null;
        size = 0;
        modCount++;
    }

    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Entry<E> e = head; e != null; e = e.after) {
            result[i++] = e.value;
        }
        return result;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private Entry<E> next = head;
            private Entry<E> lastReturned;
            private int expectedModCount = modCount;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MyLinkedHashSet<?> other) || other.size != size) {
            return false;
        }
        return containsAll(other);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (Entry<E> e = head; e != null; e = e.after) {
            h += Objects.hashCode(e.value);
        }
        return h;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Entry<E> e = head; e != null; e = e.after) {
            sb.append(e.value);
            if (e.after != null) {
                sb.append(", ");
            }
        }
        return sb.append(']').toString();
    }
}
