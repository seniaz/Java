package ua.kpi.lab2;

import ua.kpi.lab2.cache.LruCache;
import ua.kpi.lab2.collections.MyArrayList;
import ua.kpi.lab2.collections.MyLinkedHashSet;
import ua.kpi.lab2.collections.MyLinkedList;
import ua.kpi.lab2.collections.MyList;

import java.util.Arrays;
import java.util.RandomAccess;

/** Демонстрація Hard Task: MyArrayList, MyLinkedList, MyLinkedHashSet, LruCache. */
public final class HardTaskDemo {

    private HardTaskDemo() {
    }

    public static void run() {
        listDemo(new MyArrayList());
        listDemo(new MyLinkedList());
        setDemo();
        cacheDemo();
    }

    private static void listDemo(MyList list) {
        String name = list.getClass().getSimpleName();
        System.out.println("=== " + name + " (RandomAccess: " + (list instanceof RandomAccess) + ") ===");
        list.add("A");
        list.add("D");
        list.add(1, "B");
        System.out.println("add A, D, add(1, B)          -> " + list);
        list.addAll(new Object[]{"E", "F"});
        System.out.println("addAll([E, F])               -> " + list);
        list.addAll(2, new Object[]{"C1", "C2"});
        System.out.println("addAll(2, [C1, C2])          -> " + list);
        System.out.println("get(3) = " + list.get(3) + ", indexOf(\"E\") = " + list.indexOf("E")
                + ", indexOf(\"Z\") = " + list.indexOf("Z"));
        list.set(2, "C");
        Object removed = list.remove(3);
        System.out.println("set(2, C), remove(3)=" + removed + "    -> " + list);
        System.out.println("size = " + list.size() + ", toArray = " + Arrays.toString(list.toArray()));
        System.out.println();
    }

    private static void setDemo() {
        System.out.println("=== MyLinkedHashSet ===");
        MyLinkedHashSet set = new MyLinkedHashSet();
        for (String s : new String[]{"кіт", "пес", "їжак", "кіт", "сова", "пес"}) {
            boolean added = set.add(s);
            System.out.println("add(" + s + ") -> " + added);
        }
        System.out.println("Порядок вставки збережено: " + set);
        set.remove("пес");
        set.add("пес");
        System.out.println("remove(пес) + add(пес) -> пес у кінці: " + set);
        System.out.println("contains(їжак) = " + set.contains("їжак") + ", size = " + set.size());
        System.out.println();
    }

    private static void cacheDemo() {
        System.out.println("=== LruCache (maxSize = 3, TTL = 1000 мс, штучний годинник) ===");
        long[] now = {0};
        LruCache cache = new LruCache(3, 1000, () -> now[0]);
        cache.setRemovalListener((k, v, cause) ->
                System.out.println("  [" + cause + "] " + k + "=" + v));

        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        System.out.println("put a, b, c          -> " + cache);
        cache.get("a");
        System.out.println("get(a) — a стає 'свіжим' -> " + cache);
        System.out.println("put d (місця немає, витісняється найдавніший — b):");
        cache.put("d", 4);
        System.out.println("                     -> " + cache);

        now[0] = 500;
        System.out.println("t=500, put e (витісняється c):");
        cache.put("e", 5);
        System.out.println("                     -> " + cache);
        now[0] = 1200;
        System.out.println("t=1200, a і d застаріли (записані при t=0), e ще живий (до t=1500):");
        System.out.println("get(a) = " + cache.get("a") + ", size = " + cache.size() + " -> " + cache);

        try {
            cache.put(null, "x");
        } catch (NullPointerException e) {
            System.out.println("put(null, x) -> NullPointerException: " + e.getMessage());
        }
        System.out.println("hits=" + cache.hits() + ", misses=" + cache.misses()
                + ", evictions=" + cache.evictions() + ", expirations=" + cache.expirations());
        System.out.println();
    }
}
