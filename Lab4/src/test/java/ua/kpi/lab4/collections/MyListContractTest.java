package ua.kpi.lab4.collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Спільний контракт MyList<E>; проганяється для обох реалізацій. */
abstract class MyListContractTest {

    protected abstract <T> MyList<T> create();

    private MyList<String> list;

    @BeforeEach
    void setUp() {
        list = create();
    }

    @Test
    void addAndGetAreTyped() {
        list.add("a");
        list.add("b");
        String s = list.get(1);                    // без приведення типу
        assertEquals("b", s);
        assertEquals(2, list.size());
    }

    @Test
    void addAtIndex() {
        list.addAll(new String[]{"a", "c"});
        list.add(1, "b");
        list.add(0, "start");
        list.add(4, "end");
        assertArrayEquals(new Object[]{"start", "a", "b", "c", "end"}, list.toArray());
    }

    @Test
    void addAllArrayAtIndex() {
        list.addAll(new String[]{"a", "d"});
        list.addAll(1, new String[]{"b", "c"});
        list.addAll(0, new String[0]);
        assertArrayEquals(new Object[]{"a", "b", "c", "d"}, list.toArray());
    }

    @Test
    void addAllWithExtendsWildcard() {
        MyList<Integer> ints = create();
        ints.addAll(new Integer[]{1, 2});
        MyList<Number> numbers = create();
        numbers.add(0.5);
        numbers.addAll(ints);                      // MyList<? extends Number>
        numbers.addAll(0, ints);
        assertArrayEquals(new Object[]{1, 2, 0.5, 1, 2}, numbers.toArray());
    }

    @Test
    void addAllFromItself() {
        list.addAll(new String[]{"x", "y"});
        list.addAll(list);
        assertArrayEquals(new Object[]{"x", "y", "x", "y"}, list.toArray());
    }

    @Test
    void removeAndSet() {
        list.addAll(new String[]{"a", "b", "c"});
        assertEquals("b", list.remove(1));
        list.set(1, "z");
        assertArrayEquals(new Object[]{"a", "z"}, list.toArray());
    }

    @Test
    void indexOfAndNulls() {
        list.addAll(new String[]{"a", null, "b", "a"});
        assertEquals(0, list.indexOf("a"));
        assertEquals(1, list.indexOf(null));
        assertEquals(-1, list.indexOf("q"));
        // шукати можна об'єкт будь-якого типу
        assertEquals(-1, list.indexOf(42));
        assertTrue(list.contains("b"));
    }

    @Test
    void typedToArray() {
        list.addAll(new String[]{"a", "b"});
        String[] small = list.toArray(new String[0]);
        assertEquals(String[].class, small.getClass());
        assertArrayEquals(new String[]{"a", "b"}, small);
        String[] big = list.toArray(new String[]{"1", "2", "3", "4"});
        assertNull(big[2]);
    }

    @Test
    void indexBounds() {
        list.add("a");
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(3, "x"));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(1, "x"));
        assertThrows(NullPointerException.class, () -> list.addAll((String[]) null));
    }

    @Test
    void iteratorIsFailFastAndSupportsRemove() {
        list.addAll(new String[]{"a", "b", "c"});
        Iterator<String> it = list.iterator();
        assertEquals("a", it.next());
        it.remove();
        assertArrayEquals(new Object[]{"b", "c"}, list.toArray());
        Iterator<String> it2 = list.iterator();
        list.add("d");
        assertThrows(ConcurrentModificationException.class, it2::next);
        Iterator<String> it3 = this.<String>create().iterator();
        assertThrows(NoSuchElementException.class, it3::next);
    }

    @Test
    void equalsAcrossImplementations() {
        list.addAll(new String[]{"a", "b"});
        MyList<String> other = new MyArrayList<>();
        other.addAll(new String[]{"a", "b"});
        MyList<String> linked = new MyLinkedList<>();
        linked.addAll(new String[]{"a", "b"});
        assertEquals(other, list);
        assertEquals(linked, list);
        assertEquals(other.hashCode(), list.hashCode());
        assertEquals("[a, b]", list.toString());
    }

    @Test
    void randomOperationsMatchArrayList() {
        Random r = new Random(40);
        MyList<Integer> mine = create();
        List<Integer> expected = new ArrayList<>();
        for (int i = 0; i < 3000; i++) {
            int op = r.nextInt(4);
            if (op == 0 || expected.isEmpty()) {
                int idx = r.nextInt(expected.size() + 1);
                mine.add(idx, i);
                expected.add(idx, i);
            } else if (op == 1) {
                int idx = r.nextInt(expected.size());
                assertEquals(expected.remove(idx), mine.remove(idx));
            } else if (op == 2) {
                int idx = r.nextInt(expected.size());
                mine.set(idx, -i);
                expected.set(idx, -i);
            } else {
                int idx = r.nextInt(expected.size());
                assertEquals(expected.get(idx), mine.get(idx));
            }
        }
        assertArrayEquals(expected.toArray(), mine.toArray());
    }
}
