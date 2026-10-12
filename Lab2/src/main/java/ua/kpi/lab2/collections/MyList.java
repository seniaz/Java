package ua.kpi.lab2.collections;

/**
 * Hard Task, п.1: інтерфейс списку.
 * Працює з Object — у лабораторній 4 (Generics) буде параметризований.
 */
public interface MyList extends Iterable<Object> {

    /** Додає елемент в кінець списку. */
    void add(Object e);

    /** Додає елемент у вказане місце списку (0 <= index <= size). */
    void add(int index, Object element);

    /** Додає масив елементів в кінець списку. */
    void addAll(Object[] c);

    /** Додає масив елементів у вказане місце списку (0 <= index <= size). */
    void addAll(int index, Object[] c);

    /** Повертає елемент за індексом. */
    Object get(int index);

    /** Видаляє елемент за індексом і повертає його. */
    Object remove(int index);

    /** Змінює значення елемента. */
    void set(int index, Object element);

    /** Індекс першого входження елемента (за equals) або -1. */
    int indexOf(Object o);

    /** Розмір списку. */
    int size();

    /** Перетворює список у масив об'єктів (новий масив). */
    Object[] toArray();

    default boolean isEmpty() {
        return size() == 0;
    }

    default boolean contains(Object o) {
        return indexOf(o) >= 0;
    }
}
