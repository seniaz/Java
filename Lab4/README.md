# Лабораторна робота №4 — Generics (Hard Task: Custom Collections 2.0)

Клеценко Оксана, ІМ-42, № 40 у списку.

Колекції та кеш з Hard Task лабораторної №2 параметризовано за допомогою generics
і доповнено методами з wildcards.

| Клас | Що змінено порівняно з ЛР2 |
|------|-----------------------------|
| `collections.MyList<E>` | `Object` → `E`; нові `addAll(MyList<? extends E>)`, `<T> T[] toArray(T[])` |
| `collections.AbstractMyList<E>`, `MyArrayList<E>`, `MyLinkedList<E>` | типізовані елементи, вузли `Node<E>`, конструктори-копії з `MyList<? extends E>` |
| `collections.MyLinkedHashSet<E>` | `Entry<E>`; `addAll(Iterable<? extends E>)`, `containsAll/removeAll(Iterable<?>)` |
| `collections.MyLists` | узагальнені методи PECS: `copy`, `sum`, `max`, `count`, `join` |
| `cache.Cache<K, V>`, `cache.LruCache<K, V>` | типізовані ключі й значення; `getOrLoad(K, Function<? super K, ? extends V>)`, `putAll(Map<? extends K, ? extends V>)`, `forEach(BiConsumer<? super K, ? super V>)`, `RemovalListener<? super K, ? super V>` |

## Запуск
* Програма: `ua.kpi.lab4.Main` (у IntelliJ — зелена стрілка біля `main`).
* Тести: `mvn test` або правою кнопкою на `src/test/java` → *Run 'All Tests'*.

Потрібні JDK 17+ і Maven (вбудований в IntelliJ).
