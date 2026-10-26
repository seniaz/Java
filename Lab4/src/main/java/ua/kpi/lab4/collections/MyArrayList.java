package ua.kpi.lab4.collections;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.RandomAccess;

/**
 * Список на основі динамічного масиву.
 * Реалізує маркерний інтерфейс RandomAccess — get(i) виконується за O(1).
 * Масив має тип Object[]: створити new E[] неможливо через стирання типів,
 * тому елементи приводяться до E при читанні (elementAt).
 */
public class MyArrayList<E> extends AbstractMyList<E> implements RandomAccess {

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
            throw new IllegalArgumentException(
                    "Від'ємна місткість: " + initialCapacity);
        }
        data = initialCapacity == 0 ? EMPTY : new Object[initialCapacity];
    }

    /** Конструктор-копія: MyArrayList<Number> можна створити з MyList<Integer>. */
    public MyArrayList(MyList<? extends E> source) {
        this(source.size());
        addAll(source);
    }

    @SuppressWarnings("unchecked")
    private E elementAt(int index) {
        return (E) data[index];
    }

    /** Гарантує місткість не менше minCapacity; росте в 1.5 рази. */
    private void ensureCapacity(int minCapacity) {
        if (minCapacity < 0) {                     // переповнення int
            throw new OutOfMemoryError("Required capacity too large");
        }
        if (minCapacity <= data.length) {
            return;
        }
        int grown = data.length + (data.length >> 1);
        int newCapacity = Math.max(DEFAULT_CAPACITY, grown);
        if (newCapacity < minCapacity) {
            newCapacity = minCapacity;
        }
        Object[] newData = new Object[newCapacity];
        System.arraycopy(data, 0, newData, 0, size);
        data = newData;
    }

    @Override
    public void add(E e) {
        add(size, e);
    }

    @Override
    public void add(int index, E element) {
        checkPositionIndex(index);
        ensureCapacity(size + 1);
        System.arraycopy(data, index, data, index + 1, size - index);
        data[index] = element;
        size++;
        modCount++;
    }

    @Override
    public void addAll(int index, E[] c) {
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
    public E get(int index) {
        checkElementIndex(index);
        return elementAt(index);
    }

    @Override
    public E remove(int index) {
        checkElementIndex(index);
        E old = elementAt(index);
        int tail = size - index - 1;
        if (tail > 0) {
            System.arraycopy(data, index + 1, data, index, tail);
        }
        data[--size] = null;                       // щоб GC зміг прибрати об'єкт
        modCount++;
        return old;
    }

    @Override
    public void set(int index, E element) {
        checkElementIndex(index);
        data[index] = element;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(o, data[i])) {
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

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int cursor;
            private int lastReturned = -1;
            private int expectedModCount = modCount;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            public E next() {
                checkForComodification();
                if (cursor >= size) {
                    throw new NoSuchElementException();
                }
                lastReturned = cursor;
                return elementAt(cursor++);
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
