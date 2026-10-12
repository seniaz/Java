package ua.kpi.lab2.collections;

/**
 * Спільна логіка для обох реалізацій: перевірки індексів, equals/hashCode/toString.
 */
public abstract class AbstractMyList implements MyList {

    protected void checkElementIndex(int index) {
        if (index < 0 || index >= size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
        }
    }

    protected void checkPositionIndex(int index) {
        if (index < 0 || index > size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
        }
    }

    protected static void requireArray(Object[] c) {
        if (c == null) {
            throw new NullPointerException("Масив елементів не може бути null");
        }
    }

    protected static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    /** Два списки рівні, якщо містять однакові елементи в однаковому порядку (незалежно від реалізації). */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MyList)) {
            return false;
        }
        MyList other = (MyList) o;
        if (size() != other.size()) {
            return false;
        }
        java.util.Iterator<Object> it1 = iterator();
        java.util.Iterator<Object> it2 = other.iterator();
        while (it1.hasNext()) {
            if (!eq(it1.next(), it2.next())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (Object e : this) {
            h = 31 * h + (e == null ? 0 : e.hashCode());
        }
        return h;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Object e : this) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(e == this ? "(this list)" : e);
            first = false;
        }
        return sb.append(']').toString();
    }
}
