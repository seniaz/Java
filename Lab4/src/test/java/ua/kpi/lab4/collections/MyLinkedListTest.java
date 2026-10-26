package ua.kpi.lab4.collections;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MyLinkedListTest extends MyListContractTest {

    @Override
    protected <T> MyList<T> create() {
        return new MyLinkedList<>();
    }

    @Test
    void operationsOnEnds() {
        MyLinkedList<Integer> l = new MyLinkedList<>();
        l.addLast(2);
        l.addFirst(1);
        l.addLast(3);
        assertEquals(1, l.getFirst());
        assertEquals(3, l.getLast());
        assertEquals(1, l.removeFirst());
        assertEquals(3, l.removeLast());
        assertArrayEquals(new Object[]{2}, l.toArray());
        l.clear();
        assertThrows(NoSuchElementException.class, l::removeFirst);
        assertThrows(NoSuchElementException.class, l::getLast);
    }
}
