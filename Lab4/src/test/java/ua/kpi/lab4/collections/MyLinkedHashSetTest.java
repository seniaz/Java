package ua.kpi.lab4.collections;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MyLinkedHashSetTest {

    @Test
    void insertionOrderAndDuplicates() {
        MyLinkedHashSet<String> s = new MyLinkedHashSet<>();
        assertTrue(s.add("c"));
        assertTrue(s.add("a"));
        assertFalse(s.add("c"));
        assertTrue(s.add("b"));
        assertArrayEquals(new Object[]{"c", "a", "b"}, s.toArray());
        assertEquals("[c, a, b]", s.toString());
    }

    @Test
    void removeKeepsOrder() {
        MyLinkedHashSet<Integer> s = new MyLinkedHashSet<>(List.of(1, 2, 3, 4));
        assertTrue(s.remove(2));
        assertFalse(s.remove(2));
        s.add(2);
        assertArrayEquals(new Object[]{1, 3, 4, 2}, s.toArray());
    }

    @Test
    void oneNullAllowed() {
        MyLinkedHashSet<String> s = new MyLinkedHashSet<>();
        assertTrue(s.add(null));
        assertFalse(s.add(null));
        assertTrue(s.contains(null));
        assertTrue(s.remove(null));
        assertTrue(s.isEmpty());
    }

    /** Ключ з однаковим hashCode — перевірка ланцюжків у кошику. */
    record Collision(int id) {
        @Override
        public int hashCode() {
            return 7;
        }
    }

    @Test
    void collisions() {
        MyLinkedHashSet<Collision> s = new MyLinkedHashSet<>();
        for (int i = 0; i < 20; i++) {
            s.add(new Collision(i));
        }
        assertEquals(20, s.size());
        assertTrue(s.remove(new Collision(10)));
        assertFalse(s.contains(new Collision(10)));
        assertTrue(s.contains(new Collision(19)));
    }

    @Test
    void wildcardBulkOperations() {
        MyLinkedHashSet<Number> s = new MyLinkedHashSet<>();
        assertTrue(s.addAll(List.of(1, 2, 3)));     // Iterable<? extends Number>
        assertTrue(s.addAll(List.of(2.5)));
        assertFalse(s.addAll(List.of(1)));
        assertTrue(s.containsAll(List.of(1, 2.5)));  // Iterable<?>
        assertTrue(s.removeAll(List.of(1, "не число")));
        assertArrayEquals(new Object[]{2, 3, 2.5}, s.toArray());
    }

    @Test
    void iteratorRemove() {
        MyLinkedHashSet<Integer> s = new MyLinkedHashSet<>(List.of(1, 2, 3, 4));
        Iterator<Integer> it = s.iterator();
        while (it.hasNext()) {
            if (it.next() % 2 == 1) {
                it.remove();
            }
        }
        assertArrayEquals(new Object[]{2, 4}, s.toArray());
    }

    @Test
    void equalsIgnoresOrder() {
        assertEquals(new MyLinkedHashSet<>(List.of(1, 2)), new MyLinkedHashSet<>(List.of(2, 1)));
    }

    @Test
    void randomOperationsMatchLinkedHashSet() {
        Random r = new Random(40);
        MyLinkedHashSet<Integer> mine = new MyLinkedHashSet<>();
        LinkedHashSet<Integer> expected = new LinkedHashSet<>();
        for (int i = 0; i < 5000; i++) {
            int v = r.nextInt(300);
            if (r.nextBoolean()) {
                assertEquals(expected.add(v), mine.add(v));
            } else {
                assertEquals(expected.remove(v), mine.remove(v));
            }
        }
        List<Integer> actual = new ArrayList<>();
        mine.forEach(actual::add);
        assertEquals(new ArrayList<>(expected), actual);
        assertEquals(expected.size(), mine.size());
    }
}
