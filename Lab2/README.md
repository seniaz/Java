# Лабораторна робота №2 — Hard Task

Клеценко Оксана, ІМ-42, №40.

## Запуск

```bash
mvn test                                   # усі unit-тести (JUnit 5 + EqualsVerifier)
mvn compile exec:java                      # інтерактивне меню
mvn compile exec:java -Dexec.args="demo"   # неінтерактивна демонстрація 2.1 + Hard Task
```

Потрібні JDK 17+ і Maven. Залежності: gson (JSON), junit-jupiter і equalsverifier (лише тести).

## Що де лежить

| Завдання | Клас | Суть |
|---|---|---|
| 2.1 | `person.Person` | `equals`/`hashCode` за прізвищем, ім'ям, віком; клас `final` |
| 2.1 | `person.PersonJsonDemo` | Person → JSON (gson) → Person, перевірка `equals` |
| 2.1 «Бажано» | `PersonTest` | контракт `equals` через EqualsVerifier |
| 2.2 | `journal.model.JournalEntry`, `Address` | сутність «Запис в журналі куратора» |
| 2.2 | `journal.model.Validator` | перевірка і нормалізація кожного поля |
| 2.2 | `journal.JournalConsole` | введення з консолі; помилкове поле перепитується, правильні зберігаються |
| 2.2 | `journal.model.CuratorJournal` | модель; записи зберігаються у власному `MyArrayList` |
| Hard 1 | `collections.MyList`, `MyArrayList`, `MyLinkedList` | власні списки без `java.util`-аналогів; `MyArrayList implements RandomAccess` |
| Hard 2 | `collections.MyLinkedHashSet` | хеш-таблиця з ланцюжками + двозв'язний список порядку вставки |
| Hard 3 | `cache.Cache`, `cache.LruCache` | кеш: null заборонені, витіснення LRU, застарівання за TTL |

## Ключові рішення (для захисту)

- **Person.equals**: `instanceof` + клас `final` → симетрія не порушується нащадками. `hashCode` рахується з тих самих полів, що й `equals`.
- **MyArrayList**: масив росте в 1.5 рази; `remove` обнуляє звільнену комірку, щоб GC міг прибрати об'єкт. `get` за O(1), тому є маркер `RandomAccess`.
- **MyLinkedList**: двозв'язний; вузол за індексом шукається з ближчого кінця (≤ n/2 кроків). `addAll(index, …)` вплітає ланцюжок за один прохід.
- **Ітератори** обох списків і множини fail-fast (`ConcurrentModificationException` через `modCount`) і підтримують `remove()`.
- **MyLinkedHashSet**: місткість — степінь двійки, індекс кошика `hash & (n-1)`, старші біти хешу підмішуються (`h ^ h>>>16`). При `resize` таблиця перебудовується, а порядок вставки зберігається, бо список before/after не чіпається.
- **Cache vs Map**: ключ/значення `null` → `NullPointerException`; записи застарівають (TTL) і витісняються при `size > maxSize` (LRU). Перед витісненням спершу прибираються застарілі записи, щоб не викинути живий. Годинник — `LongSupplier`, тож TTL тестується без `Thread.sleep`.
- Колекції та кеш працюють з `Object` — у лабораторній 4 (Generics) їх буде параметризовано (`MyList<E>`, `Cache<K, V>`).

## Тести

75 тестів. Для списків є спільний контрактний тест (`MyListContractTest`), який проганяється для обох реалізацій; списки й множина додатково звіряються з `java.util.ArrayList` / `LinkedHashSet` на тисячах випадкових операцій.
