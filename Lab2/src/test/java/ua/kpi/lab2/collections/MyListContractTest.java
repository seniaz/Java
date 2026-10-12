package ua.kpi.lab2.collections;

import org.junit.jupiter.api.Test;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Спільні тести для будь-якої реалізації MyList. */
abstract class MyListContractTest {

    protected abstract MyList newList();

    private MyList of(Object... items) {
        MyList l = newList();
        for (Object o : items) {
            l.add(o);
        }
        return l;
    }

    @Test
    void addAppendsToEnd() {
        MyList l = of("a", "b", "c");
        assertArrayEquals(new Object[]{"a", "b", "c"}, l.toArray());
        assertEquals(3, l.size());
    }

    @Test
    void addAtIndexBeginningMiddleEnd() {
        MyList l = of("b", "d");
        l.add(0, "a");
        l.add(2, "c");
        l.add(4, "e");
        assertArrayEquals(new Object[]{"a", "b", "c", "d", "e"}, l.toArray());
    }

    @Test
    void addAtInvalidIndexThrows() {
        MyList l = of("a");
        assertThrows(IndexOutOfBoundsException.class, () -> l.add(-1, "x"));
        assertThrows(IndexOutOfBoundsException.class, () -> l.add(2, "x"));
    }

    @Test
    void addAllToEndAndMiddle() {
        MyList l = of("a", "e");
        l.addAll(new Object[]{"f", "g"});
        l.addAll(1, new Object[]{"b", "c", "d"});
        l.addAll(0, new Object[]{});
        assertArrayEquals(new Object[]{"a", "b", "c", "d", "e", "f", "g"}, l.toArray());
    }

    @Test
    void addAllIntoEmptyAndAtStart() {
        MyList l = newList();
        l.addAll(0, new Object[]{"c", "d"});
        l.addAll(0, new Object[]{"a", "b"});
        assertArrayEquals(new Object[]{"a", "b", "c", "d"}, l.toArray());
        l.add("e");                     // перевірка, що tail коректний після addAll
        assertEquals("e", l.get(4));
    }

    @Test
    void addAllNullThrows() {
        assertThrows(NullPointerException.class, () -> newList().addAll(null));
    }

    @Test
    void getAndSet() {
        MyList l = of("a", "b", "c");
        assertEquals("b", l.get(1));
        l.set(1, "B");
        assertEquals("B", l.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> l.get(3));
        assertThrows(IndexOutOfBoundsException.class, () -> l.set(-1, "x"));
    }

    @Test
    void removeReturnsElementAndShifts() {
        MyList l = of("a", "b", "c", "d");
        assertEquals("a", l.remove(0));
        assertEquals("d", l.remove(2));
        assertEquals("b", l.remove(0));
        assertArrayEquals(new Object[]{"c"}, l.toArray());
        assertEquals("c", l.remove(0));
        assertTrue(l.isEmpty());
        assertThrows(IndexOutOfBoundsException.class, () -> l.remove(0));
        l.add("z");                     // список має лишитися робочим після спорожнення
        assertEquals("z", l.get(0));
    }

    @Test
    void indexOfUsesEqualsAndSupportsNull() {
        MyList l = of("a", null, new String("b"), "b");
        assertEquals(1, l.indexOf(null));
        assertEquals(2, l.indexOf("b"));
        assertEquals(-1, l.indexOf("z"));
        assertTrue(l.contains(null));
    }

    @Test
    void toArrayIsACopy() {
        MyList l = of("a");
        Object[] arr = l.toArray();
        arr[0] = "changed";
        assertEquals("a", l.get(0));
    }

    @Test
    void iteratorAndFailFast() {
        MyList l = of(1, 2, 3, 4);
        int sum = 0;
        for (Object o : l) {
            sum += (Integer) o;
        }
        assertEquals(10, sum);

        Iterator<Object> it = l.iterator();
        it.next();
        l.add(5);
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    @Test
    void iteratorRemove() {
        MyList l = of(1, 2, 3, 4);
        Iterator<Object> it = l.iterator();
        while (it.hasNext()) {
            if ((Integer) it.next() % 2 == 0) {
                it.remove();
            }
        }
        assertArrayEquals(new Object[]{1, 3}, l.toArray());
        Iterator<Object> it2 = l.iterator();
        assertThrows(IllegalStateException.class, it2::remove);
        it2.next();
        it2.next();
        assertThrows(NoSuchElementException.class, it2::next);
    }

    @Test
    void equalsAcrossImplementations() {
        MyList l = of("a", "b");
        MyList arr = new MyArrayList(new Object[]{"a", "b"});
        MyList linked = new MyLinkedList(new Object[]{"a", "b"});
        assertEquals(arr, l);
        assertEquals(linked, l);
        assertEquals(arr.hashCode(), linked.hashCode());
        assertNotEquals(of("b", "a"), l);
        assertEquals("[a, b]", l.toString());
    }

    /** Випадкові операції порівнюються з java.util.ArrayList як еталоном. */
    @Test
    void randomizedAgainstReference() {
        Random rnd = new Random(40);
        MyList my = newList();
        java.util.List<Object> ref = new java.util.ArrayList<>();
        for (int step = 0; step < 5000; step++) {
            int op = rnd.nextInt(6);
            int value = rnd.nextInt(100);
            switch (op) {
                case 0 -> { my.add(value); ref.add(value); }
                case 1 -> {
                    int i = rnd.nextInt(ref.size() + 1);
                    my.add(i, value); ref.add(i, value);
                }
                case 2 -> {
                    if (!ref.isEmpty()) {
                        int i = rnd.nextInt(ref.size());
                        assertEquals(ref.remove(i), my.remove(i));
                    }
                }
                case 3 -> {
                    if (!ref.isEmpty()) {
                        int i = rnd.nextInt(ref.size());
                        my.set(i, value); ref.set(i, value);
                    }
                }
                case 4 -> {
                    int i = rnd.nextInt(ref.size() + 1);
                    Object[] chunk = {value, value + 1, value + 2};
                    my.addAll(i, chunk); ref.addAll(i, java.util.Arrays.asList(chunk));
                }
                default -> assertEquals(ref.indexOf(value), my.indexOf(value));
            }
            assertEquals(ref.size(), my.size());
        }
        assertArrayEquals(ref.toArray(), my.toArray());
    }
}
