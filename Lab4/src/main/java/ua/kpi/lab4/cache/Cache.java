package ua.kpi.lab4.cache;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Кеш, параметризований типом ключа K і типом значення V.
 *
 * Схожість з Map: значення зберігаються за ключем, один ключ — одне значення,
 * рівність ключів визначається через equals/hashCode.
 *
 * Відмінності від Map:
 *  - ключі і значення не можуть бути null (будь-яка спроба -> NullPointerException);
 *  - записи можуть застарівати (expiry);
 *  - записи можуть витіснятися при перевищенні ліміту (eviction).
 */
public interface Cache<K, V> {

    /** Значення за ключем або null, якщо запису немає / він застарів. */
    V get(K key);

    /** Зберігає значення; якщо ключ вже був — значення замінюється. */
    void put(K key, V value);

    /**
     * Зберігає значення лише якщо актуального запису за ключем немає.
     * @return true, якщо збережено
     */
    boolean putIfAbsent(K key, V value);

    /** @return true, якщо актуальний запис існував і був видалений. */
    boolean remove(K key);

    boolean containsKey(K key);

    /** Кількість актуальних (не застарілих) записів. */
    int size();

    void clear();

    /**
     * Повертає значення з кешу, а якщо його немає — обчислює loader-ом і зберігає.
     * loader приймає K або його надтип (? super K)
     * і повертає V або його підтип (? extends V).
     */
    V getOrLoad(K key, Function<? super K, ? extends V> loader);

    /**
     * Додає всі пари з мапи:
     * Map<String, Integer> підходить для Cache<Object, Number>.
     */
    void putAll(Map<? extends K, ? extends V> entries);

    /** Обхід актуальних записів; дія може приймати надтипи K і V. */
    void forEach(BiConsumer<? super K, ? super V> action);
}
