package ua.kpi.lab4.collections;

import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/** Узагальнені методи з wildcards. */
class MyListsTest {

    private static MyList<Integer> ints(Integer... values) {
        MyList<Integer> l = new MyArrayList<>();
        l.addAll(values);
        return l;
    }

    @Test
    void copyFromExtendsToSuper() {
        MyList<Number> numbers = new MyLinkedList<>();
        MyLists.copy(numbers, ints(1, 2, 3));
        MyList<Object> objects = new MyArrayList<>();
        MyLists.<Integer>copy(objects, ints(4));
        assertArrayEquals(new Object[]{1, 2, 3}, numbers.toArray());
        assertArrayEquals(new Object[]{4}, objects.toArray());
    }

    @Test
    void sumOfDifferentNumberTypes() {
        MyList<Double> d = new MyLinkedList<>();
        d.addAll(new Double[]{1.5, 2.5});
        assertEquals(6.0, MyLists.sum(ints(1, 2, 3)), 1e-9);
        assertEquals(4.0, MyLists.sum(d), 1e-9);
    }

    @Test
    void maxWithSuperComparator() {
        Comparator<Number> byValue = Comparator.comparingDouble(Number::doubleValue);
        assertEquals(9, MyLists.max(ints(4, 9, 2), byValue));
        assertEquals(9, MyLists.max(ints(4, 9, 2)));
        assertThrows(NoSuchElementException.class, () -> MyLists.max(ints()));
    }

    @Test
    void countAndJoin() {
        assertEquals(2, MyLists.count(ints(1, 5, 7), (Number n) -> n.intValue() > 3));
        assertEquals("1-5-7", MyLists.join(ints(1, 5, 7), "-"));
    }
}
