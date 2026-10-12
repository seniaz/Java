package ua.kpi.lab2.collections;

import org.junit.jupiter.api.Test;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MyLinkedHashSetTest {

    @Test
    void keepsInsertionOrderAndRejectsDuplicates() {
        MyLinkedHashSet s = new MyLinkedHashSet();
        assertTrue(s.add("c"));
        assertTrue(s.add("a"));
        assertTrue(s.add("b"));
        assertFalse(s.add("a"));
        assertArrayEquals(new Object[]{"c", "a", "b"}, s.toArray());
        assertEquals(3, s.size());
    }

    @Test
    void reAddingExistingDoesNotChangeOrder() {
        MyLinkedHashSet s = new MyLinkedHashSet(new Object[]{1, 2, 3});
        s.add(1);
        assertArrayEquals(new Object[]{1, 2, 3}, s.toArray());
    }

    @Test
    void removeAndContains() {
        MyLinkedHashSet s = new MyLinkedHashSet(new Object[]{1, 2, 3});
        assertTrue(s.remove(2));
        assertFalse(s.remove(2));
        assertFalse(s.contains(2));
        assertTrue(s.contains(3));
        s.add(2);
        assertArrayEquals(new Object[]{1, 3, 2}, s.toArray());
    }

    @Test
    void supportsNull() {
        MyLinkedHashSet s = new MyLinkedHashSet();
        assertTrue(s.add(null));
        assertFalse(s.add(null));
        assertTrue(s.contains(null));
        assertTrue(s.remove(null));
        assertTrue(s.isEmpty());
    }

    /** Ключі з однаковим hashCode — перевірка ланцюжків у кошику. */
    @Test
    void handlesCollisions() {
        final class Key {
            final int id;
            Key(int id) { this.id = id; }
            @Override public boolean equals(Object o) { return o instanceof Key k && k.id == id; }
            @Override public int hashCode() { return 42; }
        }
        MyLinkedHashSet s = new MyLinkedHashSet();
        for (int i = 0; i < 50; i++) {
            s.add(new Key(i));
        }
        assertEquals(50, s.size());
        assertTrue(s.contains(new Key(25)));
        assertTrue(s.remove(new Key(0)));
        assertTrue(s.remove(new Key(49)));
        assertTrue(s.remove(new Key(25)));
        assertEquals(47, s.size());
        assertFalse(s.contains(new Key(25)));
    }

    @Test
    void resizePreservesOrder() {
        MyLinkedHashSet s = new MyLinkedHashSet(2);
        for (int i = 999; i >= 0; i--) {
            s.add(i);
        }
        Object[] arr = s.toArray();
        assertEquals(1000, arr.length);
        for (int i = 0; i < 1000; i++) {
            assertEquals(999 - i, arr[i]);
        }
    }

    @Test
    void iteratorRemoveAndFailFast() {
        MyLinkedHashSet s = new MyLinkedHashSet(new Object[]{1, 2, 3, 4});
        Iterator<Object> it = s.iterator();
        while (it.hasNext()) {
            if ((Integer) it.next() % 2 == 1) {
                it.remove();
            }
        }
        assertArrayEquals(new Object[]{2, 4}, s.toArray());

        Iterator<Object> it2 = s.iterator();
        s.add(5);
        assertThrows(ConcurrentModificationException.class, it2::next);
    }

    @Test
    void equalsIgnoresOrder() {
        MyLinkedHashSet a = new MyLinkedHashSet(new Object[]{1, 2, 3});
        MyLinkedHashSet b = new MyLinkedHashSet(new Object[]{3, 1, 2});
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals("[1, 2, 3]", a.toString());
    }

    @Test
    void randomizedAgainstReference() {
        Random rnd = new Random(40);
        MyLinkedHashSet my = new MyLinkedHashSet();
        java.util.LinkedHashSet<Object> ref = new java.util.LinkedHashSet<>();
        for (int i = 0; i < 20000; i++) {
            int v = rnd.nextInt(500);
            if (rnd.nextBoolean()) {
                assertEquals(ref.add(v), my.add(v));
            } else {
                assertEquals(ref.remove(v), my.remove(v));
            }
        }
        assertArrayEquals(ref.toArray(), my.toArray());
    }
}
