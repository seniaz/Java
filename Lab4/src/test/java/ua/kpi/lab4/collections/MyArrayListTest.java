package ua.kpi.lab4.collections;

import org.junit.jupiter.api.Test;

import java.util.RandomAccess;

import static org.junit.jupiter.api.Assertions.*;

class MyArrayListTest extends MyListContractTest {

    @Override
    protected <T> MyList<T> create() {
        return new MyArrayList<>();
    }

    @Test
    void implementsRandomAccess() {
        assertTrue(new MyArrayList<String>() instanceof RandomAccess);
        assertFalse(new MyLinkedList<String>() instanceof RandomAccess);
    }

    @Test
    void growsAndClears() {
        MyArrayList<Integer> l = new MyArrayList<>(0);
        for (int i = 0; i < 100; i++) {
            l.add(i);
        }
        assertEquals(100, l.size());
        assertEquals(99, l.get(99));
        l.clear();
        assertTrue(l.isEmpty());
    }

    @Test
    void copyConstructorWithWildcard() {
        MyList<Integer> ints = new MyLinkedList<>();
        ints.addAll(new Integer[]{1, 2, 3});
        MyArrayList<Number> numbers = new MyArrayList<>(ints);
        assertEquals(3, numbers.size());
        assertEquals(1, numbers.get(0));
    }
}
