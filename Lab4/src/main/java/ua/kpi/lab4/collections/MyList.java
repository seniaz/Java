package ua.kpi.lab4.collections;

/**
 * Hard Task 4: узагальнена версія інтерфейсу MyList з лабораторної №2.
 * Object замінено параметром типу E. Додано методи з wildcard:
 * addAll(MyList<? extends E>) приймає список будь-якого підтипу E.
 */
public interface MyList<E> extends Iterable<E> {

    /** Додає елемент в кінець списку. */
    void add(E e);

    /** Додає елемент у вказане місце списку (0 <= index <= size). */
    void add(int index, E element);

    /** Додає масив елементів в кінець списку. */
    void addAll(E[] c);

    /** Додає масив елементів у вказане місце списку (0 <= index <= size). */
    void addAll(int index, E[] c);

    /**
     * Додає всі елементи іншого списку в кінець.
     * Джерело лише читається (producer), тому ? extends E.
     */
    void addAll(MyList<? extends E> c);

    /** Додає всі елементи іншого списку у вказане місце. */
    void addAll(int index, MyList<? extends E> c);

    /** Повертає елемент за індексом. */
    E get(int index);

    /** Видаляє елемент за індексом і повертає його. */
    E remove(int index);

    /** Змінює значення елемента. */
    void set(int index, E element);

    /**
     * Індекс першого входження елемента (за equals) або -1.
     * Шукати можна будь-який Object.
     */
    int indexOf(Object o);

    /** Розмір списку. */
    int size();

    /** Перетворює список у масив об'єктів (новий масив). */
    Object[] toArray();

    /**
     * Типізоване перетворення: результат має тип масиву-зразка, наприклад String[].
     */
    <T> T[] toArray(T[] a);

    default boolean isEmpty() {
        return size() == 0;
    }

    default boolean contains(Object o) {
        return indexOf(o) >= 0;
    }
}
