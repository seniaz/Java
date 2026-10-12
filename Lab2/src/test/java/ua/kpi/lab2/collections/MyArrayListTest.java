package ua.kpi.lab2.collections;

import org.junit.jupiter.api.Test;

import java.util.RandomAccess;

import static org.junit.jupiter.api.Assertions.*;

class MyArrayListTest extends MyListContractTest {

    @Override
    protected MyList newList() {
        return new MyArrayList();
    }

    @Test
    void implementsRandomAccess() {
        assertTrue(new MyArrayList() instanceof RandomAccess);
        assertFalse(new MyLinkedList() instanceof RandomAccess);
    }

    @Test
    void growsBeyondInitialCapacity() {
        MyArrayList l = new MyArrayList(2);
        for (int i = 0; i < 100; i++) {
            l.add(i);
        }
        assertEquals(100, l.size());
        assertEquals(99, l.get(99));
        assertTrue(l.capacity() >= 100);
    }

    @Test
    void clearEmptiesList() {
        MyArrayList l = new MyArrayList(new Object[]{1, 2, 3});
        l.clear();
        assertEquals(0, l.size());
        l.add(4);
        assertEquals(4, l.get(0));
    }
}
