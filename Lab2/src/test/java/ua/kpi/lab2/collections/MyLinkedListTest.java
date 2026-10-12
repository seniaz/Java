package ua.kpi.lab2.collections;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MyLinkedListTest extends MyListContractTest {

    @Override
    protected MyList newList() {
        return new MyLinkedList();
    }

    @Test
    void dequeOperations() {
        MyLinkedList l = new MyLinkedList();
        l.addLast("b");
        l.addFirst("a");
        l.addLast("c");
        assertEquals("a", l.getFirst());
        assertEquals("c", l.getLast());
        assertEquals("a", l.removeFirst());
        assertEquals("c", l.removeLast());
        assertEquals("b", l.removeLast());
        assertThrows(NoSuchElementException.class, l::removeFirst);
        assertThrows(NoSuchElementException.class, l::getLast);
    }

    @Test
    void clearEmptiesList() {
        MyLinkedList l = new MyLinkedList(new Object[]{1, 2, 3});
        l.clear();
        assertEquals(0, l.size());
        l.add(4);
        assertEquals(4, l.getFirst());
        assertEquals(4, l.getLast());
    }
}
