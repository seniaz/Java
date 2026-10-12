package ua.kpi.lab2.collections;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.RandomAccess;

/**
 * Список на основі динамічного масиву.
 * Реалізує маркерний інтерфейс RandomAccess — get(i) виконується за O(1).
 */
public class MyArrayList extends AbstractMyList implements RandomAccess {

    private static final int DEFAULT_CAPACITY = 10;
    private static final Object[] EMPTY = {};

    private Object[] data;
    private int size;
    private int modCount;

    public MyArrayList() {
        data = EMPTY;
    }

    public MyArrayList(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Illegal capacity: " + initialCapacity);
        }
        data = initialCapacity == 0 ? EMPTY : new Object[initialCapacity];
    }

    public MyArrayList(Object[] c) {
        this(c == null ? 0 : c.length);
        addAll(c);
    }

    /** Гарантує місткість не менше minCapacity; росте в 1.5 рази. */
    private void ensureCapacity(int minCapacity) {
        if (minCapacity < 0) {                     // переповнення int
            throw new OutOfMemoryError("Required capacity too large");
        }
        if (minCapacity <= data.length) {
            return;
        }
        int newCapacity = Math.max(DEFAULT_CAPACITY, data.length + (data.length >> 1));
        if (newCapacity < minCapacity) {
            newCapacity = minCapacity;
        }
        Object[] newData = new Object[newCapacity];
        System.arraycopy(data, 0, newData, 0, size);
        data = newData;
    }

    @Override
    public void add(Object e) {
        ensureCapacity(size + 1);
        data[size++] = e;
        modCount++;
    }

    @Override
    public void add(int index, Object element) {
        checkPositionIndex(index);
        ensureCapacity(size + 1);
        System.arraycopy(data, index, data, index + 1, size - index);
        data[index] = element;
        size++;
        modCount++;
    }

    @Override
    public void addAll(Object[] c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, Object[] c) {
        requireArray(c);
        checkPositionIndex(index);
        int n = c.length;
        if (n == 0) {
            return;
        }
        ensureCapacity(size + n);
        System.arraycopy(data, index, data, index + n, size - index);
        System.arraycopy(c, 0, data, index, n);
        size += n;
        modCount++;
    }

    @Override
    public Object get(int index) {
        checkElementIndex(index);
        return data[index];
    }

    @Override
    public Object remove(int index) {
        checkElementIndex(index);
        Object old = data[index];
        int tail = size - index - 1;
        if (tail > 0) {
            System.arraycopy(data, index + 1, data, index, tail);
        }
        data[--size] = null;                       // щоб GC зміг прибрати об'єкт
        modCount++;
        return old;
    }

    @Override
    public void set(int index, Object element) {
        checkElementIndex(index);
        data[index] = element;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (eq(o, data[i])) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        System.arraycopy(data, 0, result, 0, size);
        return result;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
        modCount++;
    }

    /** Поточна місткість внутрішнього масиву (для тестів/демонстрації). */
    int capacity() {
        return data.length;
    }

    @Override
    public Iterator<Object> iterator() {
        return new Iterator<>() {
            private int cursor;
            private int lastReturned = -1;
            private int expectedModCount = modCount;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            public Object next() {
                checkForComodification();
                if (cursor >= size) {
                    throw new NoSuchElementException();
                }
                lastReturned = cursor;
                return data[cursor++];
            }

            @Override
            public void remove() {
                if (lastReturned < 0) {
                    throw new IllegalStateException();
                }
                checkForComodification();
                MyArrayList.this.remove(lastReturned);
                cursor = lastReturned;
                lastReturned = -1;
                expectedModCount = modCount;
            }

            private void checkForComodification() {
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
            }
        };
    }
}
