package ua.kpi.lab2.cache;

/**
 * Hard Task, п.3: кеш.
 *
 * Схожість з Map: значення зберігаються за ключем, один ключ — одне значення,
 * рівність ключів визначається через equals/hashCode.
 *
 * Відмінності від Map:
 *  - ключі і значення не можуть бути null (будь-яка спроба -> NullPointerException);
 *  - записи можуть застарівати (expiry);
 *  - записи можуть витіснятися при перевищенні ліміту (eviction).
 *
 * Працює з Object — у лабораторній 4 (Generics) буде параметризований Cache<K, V>.
 */
public interface Cache {

    /** Значення за ключем або null, якщо запису немає / він застарів. */
    Object get(Object key);

    /** Зберігає значення; якщо ключ вже був — значення замінюється. */
    void put(Object key, Object value);

    /** Зберігає значення лише якщо актуального запису за ключем немає. @return true, якщо збережено. */
    boolean putIfAbsent(Object key, Object value);

    /** @return true, якщо актуальний запис існував і був видалений. */
    boolean remove(Object key);

    boolean containsKey(Object key);

    /** Кількість актуальних (не застарілих) записів. */
    int size();

    void clear();
}
