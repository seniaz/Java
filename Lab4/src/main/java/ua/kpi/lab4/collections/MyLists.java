package ua.kpi.lab4.collections;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * Узагальнені методи для MyList, що показують wildcards за правилом PECS
 * ("Producer Extends, Consumer Super"):
 *  - з колекції лише читаємо (producer)      → ? extends T;
 *  - у колекцію лише записуємо (consumer)    → ? super T;
 *  - тип елементів не важливий               → ?.
 */
public final class MyLists {

    private MyLists() {
    }

    /** Копіює src у dest: MyList<Integer> → MyList<Number> або MyList<Object>. */
    public static <T> void copy(MyList<? super T> dest, MyList<? extends T> src) {
        for (T t : src) {
            dest.add(t);
        }
    }

    /**
     * Сума будь-якого списку чисел: MyList<Integer>, MyList<Double>, MyList<Number>.
     */
    public static double sum(MyList<? extends Number> list) {
        double s = 0;
        for (Number n : list) {
            s += n.doubleValue();
        }
        return s;
    }

    /**
     * Максимум з компаратором: для MyList<Integer> підходить і Comparator<Number>.
     */
    public static <T> T max(MyList<? extends T> list, Comparator<? super T> cmp) {
        if (list.isEmpty()) {
            throw new NoSuchElementException("Список порожній");
        }
        T best = list.get(0);
        for (T t : list) {
            if (cmp.compare(t, best) > 0) {
                best = t;
            }
        }
        return best;
    }

    /**
     * Максимум для Comparable-типів. Comparable<? super T> дозволяє, наприклад,
     * java.sql.Date.
     */
    public static <T extends Comparable<? super T>> T max(MyList<? extends T> list) {
        return max(list, Comparator.naturalOrder());
    }

    /**
     * Кількість елементів, що задовольняють умову (Predicate — consumer → ? super T).
     */
    public static <T> int count(MyList<? extends T> list,
                                Predicate<? super T> condition) {
        int c = 0;
        for (T t : list) {
            if (condition.test(t)) {
                c++;
            }
        }
        return c;
    }

    /** Друк будь-якого списку: тип елементів не важливий — unbounded wildcard. */
    public static String join(MyList<?> list, String separator) {
        StringBuilder sb = new StringBuilder();
        for (Object o : list) {
            if (sb.length() > 0) {
                sb.append(separator);
            }
            sb.append(o);
        }
        return sb.toString();
    }
}
