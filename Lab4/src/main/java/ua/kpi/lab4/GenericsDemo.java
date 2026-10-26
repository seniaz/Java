package ua.kpi.lab4;

import ua.kpi.lab4.cache.Cache;
import ua.kpi.lab4.cache.LruCache;
import ua.kpi.lab4.collections.MyArrayList;
import ua.kpi.lab4.collections.MyLinkedHashSet;
import ua.kpi.lab4.collections.MyLinkedList;
import ua.kpi.lab4.collections.MyList;
import ua.kpi.lab4.collections.MyLists;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Демонстрація узагальнених колекцій і кешу (Hard Task 4). */
public final class GenericsDemo {

    private GenericsDemo() {
    }

    public static void run() {
        listsDemo();
        wildcardsDemo();
        setDemo();
        cacheDemo();
    }

    /**
     * 1. Типізовані списки: компілятор знає тип елементів, приведення не потрібні.
     */
    static void listsDemo() {
        System.out.println("=== 1. MyArrayList<String> і MyLinkedList<Integer> ===");
        MyList<String> names = new MyArrayList<>();
        names.addAll(new String[]{"Ольга", "Ірина", "Тарас"});
        names.add(1, "Оксана");
        String first = names.get(0);                 // без (String) — тип відомий
        System.out.println("names            = " + names);
        System.out.println("names.get(0)     = " + first
                + " (довжина " + first.length() + ")");
        System.out.println("indexOf(\"Тарас\") = " + names.indexOf("Тарас"));
        System.out.println("remove(2)        = " + names.remove(2) + " -> " + names);
        String[] array = names.toArray(new String[0]);  // типізований масив
        System.out.println("toArray(String[]): " + array.getClass().getSimpleName()
                + ", length " + array.length);

        MyLinkedList<Integer> ints = new MyLinkedList<>();
        // Рядок нижче не скомпілюється: String не можна додати до MyList<Integer>
        // ints.add("сорок");
        ints.addAll(new Integer[]{10, 20, 30});
        ints.addFirst(5);
        ints.set(3, 40);
        int total = 0;
        // автоматичне розпакування Integer → int
        for (int x : ints) {
            total += x;
        }
        System.out.println("ints             = " + ints + ", сума " + total);
        try {
            ints.get(10);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("ints.get(10)     -> IndexOutOfBoundsException: "
                    + e.getMessage());
        }
        System.out.println();
    }

    /** 2. Wildcards: ? extends (читання), ? super (запис), ? (будь-який тип). */
    static void wildcardsDemo() {
        System.out.println("=== 2. Wildcards (PECS) ===");
        MyList<Integer> ints = new MyArrayList<>();
        ints.addAll(new Integer[]{3, 9, 4});
        MyList<Double> doubles = new MyLinkedList<>();
        doubles.addAll(new Double[]{1.5, 2.5});

        MyList<Number> numbers = new MyArrayList<>();
        // addAll(MyList<? extends Number>)
        numbers.addAll(ints);
        numbers.addAll(doubles);
        System.out.println("numbers.addAll(ints, doubles) = " + numbers);
        System.out.println("sum(MyList<? extends Number>):  ints=" + MyLists.sum(ints)
                + ", doubles=" + MyLists.sum(doubles)
                + ", numbers=" + MyLists.sum(numbers));

        Comparator<Number> byValue = Comparator.comparingDouble(Number::doubleValue);
        System.out.println("max(ints, Comparator<Number>) = "
                + MyLists.max(ints, byValue));
        System.out.println("max(ints) [Comparable]        = " + MyLists.max(ints));
        System.out.println("count(numbers, n > 3)         = "
                + MyLists.count(numbers, (Number n) -> n.doubleValue() > 3));

        MyList<Object> objects = new MyLinkedList<>();
        objects.add("рядок");
        // copy(MyList<? super T>, MyList<? extends T>)
        MyLists.copy(objects, ints);
        System.out.println("copy(MyList<Object>, ints)    = " + objects);
        System.out.println("join(MyList<?>, \" | \")        = "
                + MyLists.join(objects, " | "));
        System.out.println();
    }

    /** 3. Множина зі збереженням порядку вставки. */
    static void setDemo() {
        System.out.println("=== 3. MyLinkedHashSet<String> ===");
        MyLinkedHashSet<String> set = new MyLinkedHashSet<>();
        System.out.println("add(\"java\")   = " + set.add("java"));
        System.out.println("add(\"kotlin\") = " + set.add("kotlin"));
        System.out.println("add(\"java\")   = " + set.add("java") + "  (дублікат)");
        // Iterable<? extends String>
        set.addAll(List.of("scala", "groovy", "kotlin"));
        System.out.println("addAll(List.of(scala, groovy, kotlin)) -> " + set);
        System.out.println("containsAll(List.of(\"java\", \"scala\")) = "
                + set.containsAll(List.of("java", "scala")));
        // Iterable<?>: тип елементів не важливий
        set.removeAll(List.of("kotlin", 42));
        System.out.println("removeAll(List.of(\"kotlin\", 42))      -> " + set);

        // з Iterable<Integer>
        MyLinkedHashSet<Number> numbers = new MyLinkedHashSet<>(List.of(1, 2, 3));
        numbers.add(2.5);
        System.out.println("MyLinkedHashSet<Number> з List<Integer> + 2.5 = "
                + numbers);
        System.out.println();
    }

    /**
     * 4. Кеш з generic-ключами і значеннями: витіснення, застарівання, заборона null.
     */
    static void cacheDemo() {
        System.out.println("=== 4. LruCache<String, Integer> ===");
        ManualClock clock = new ManualClock();
        // 3 записи, TTL 1000 мс
        LruCache<String, Integer> cache = new LruCache<>(3, 1000, clock);
        // Слухач <Object, Object> підходить завдяки RemovalListener<? super K, ...>
        LruCache.RemovalListener<Object, Object> logger =
                (key, value, cause) -> System.out.println(
                        "   [listener] " + key + "=" + value + " -> " + cause);
        cache.setRemovalListener(logger);

        Map<String, Integer> prices = new LinkedHashMap<>();
        prices.put("cpu", 9000);
        prices.put("ram", 2500);
        prices.put("ssd", 3100);
        // Map<? extends String, ? extends Integer>
        cache.putAll(prices);
        System.out.println("putAll(prices)      -> " + cache);
        System.out.println("get(\"cpu\")          = " + cache.get("cpu")
                + "  (cpu стає нещодавно використаним)");
        // перевищено maxSize = 3 → витісняється ram
        cache.put("gpu", 25000);
        System.out.println("put(\"gpu\", 25000)   -> " + cache);

        Function<Object, Integer> loader = key -> key.toString().length() * 100;
        System.out.println("getOrLoad(\"psu\", Function<Object, Integer>) = "
                + cache.getOrLoad("psu", loader));

        // минуло 1,5 с — усі записи застаріли
        clock.advance(1500);
        System.out.println("через 1500 мс: get(\"gpu\") = " + cache.get("gpu")
                + ", size() = " + cache.size());

        try {
            cache.put("null-value", null);
        } catch (NullPointerException e) {
            System.out.println("put(key, null)      -> NullPointerException: "
                    + e.getMessage());
        }
        try {
            cache.get(null);
        } catch (NullPointerException e) {
            System.out.println("get(null)           -> NullPointerException: "
                    + e.getMessage());
        }

        // робота через узагальнений інтерфейс
        Cache<String, Integer> asInterface = cache;
        asInterface.put("ram", 2600);
        System.out.printf("Статистика: hits=%d, misses=%d, evictions=%d, "
                        + "expirations=%d%n",
                cache.getHits(), cache.getMisses(),
                cache.getEvictions(), cache.getExpirations());
    }

    /** Керований годинник: дозволяє показати застарівання без Thread.sleep. */
    static final class ManualClock implements java.util.function.LongSupplier {
        private long now;

        void advance(long millis) {
            now += millis;
        }

        @Override
        public long getAsLong() {
            return now;
        }
    }
}
