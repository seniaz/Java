package ua.kpi.lab4.collections;

import java.lang.reflect.Array;
import java.util.Iterator;
import java.util.Objects;

/**
 * Спільна логіка списків: перевірка індексів, addAll зі списку,
 * equals/hashCode/toString.
 */
public abstract class AbstractMyList<E> implements MyList<E> {

    protected void checkElementIndex(int index) {
        if (index < 0 || index >= size()) {
            throw new IndexOutOfBoundsException(
                    "Index: " + index + ", Size: " + size());
        }
    }

    protected void checkPositionIndex(int index) {
        if (index < 0 || index > size()) {
            throw new IndexOutOfBoundsException(
                    "Index: " + index + ", Size: " + size());
        }
    }

    protected static void requireArray(Object[] c) {
        if (c == null) {
            throw new NullPointerException("Масив не може бути null");
        }
    }

    @Override
    public void addAll(E[] c) {
        addAll(size(), c);
    }

    @Override
    public void addAll(MyList<? extends E> c) {
        addAll(size(), c);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addAll(int index, MyList<? extends E> c) {
        Objects.requireNonNull(c, "Список не може бути null");
        // toArray() робить копію, тому list.addAll(list) теж працює коректно.
        // Приведення безпечне: усі елементи c мають тип ? extends E, тобто є E.
        addAll(index, (E[]) c.toArray());
    }

    @Override
    public int indexOf(Object o) {
        int i = 0;
        for (E e : this) {
            if (Objects.equals(o, e)) {
                return i;
            }
            i++;
        }
        return -1;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size()];
        int i = 0;
        for (E e : this) {
            result[i++] = e;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Objects.requireNonNull(a);
        int n = size();
        T[] result = a.length >= n ? a
                : (T[]) Array.newInstance(a.getClass().getComponentType(), n);
        int i = 0;
        for (E e : this) {
            // ArrayStoreException, якщо тип несумісний
            result[i++] = (T) e;
        }
        if (result.length > n) {
            result[n] = null;
        }
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MyList<?> other) || other.size() != size()) {
            return false;
        }
        Iterator<E> a = iterator();
        Iterator<?> b = other.iterator();
        while (a.hasNext()) {
            if (!Objects.equals(a.next(), b.next())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (E e : this) {
            h = 31 * h + Objects.hashCode(e);
        }
        return h;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            sb.append(it.next());
            if (it.hasNext()) {
                sb.append(", ");
            }
        }
        return sb.append(']').toString();
    }
}
