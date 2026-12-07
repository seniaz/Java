package reflection;

import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * Змінює вміст уже створеного об'єкта String через рефлексію.
 * До Java 8 рядок зберігав символи в полі private final char[] value.
 * Починаючи з Java 9 (JEP 254, Compact Strings) це поле має тип byte[],
 * а кодування задає поле coder (0 - LATIN1, 1 - UTF16).
 * Клас підтримує обидва варіанти.
 */
public final class StringModifier {

    private StringModifier() {
    }

    /** Записує в target вміст рядка newValue, не створюючи нового об'єкта. */
    public static void replaceValue(String target, String newValue) throws ReflectiveOperationException {
        Field value = String.class.getDeclaredField("value");
        value.setAccessible(true); // доступ до закритого поля

        if (value.getType() == char[].class) {          // Java 8 і старіші
            value.set(target, newValue.toCharArray());
        } else {                                        // Java 9+
            Field coder = String.class.getDeclaredField("coder");
            coder.setAccessible(true);
            byte[] newBytes = ((byte[]) value.get(newValue)).clone();
            value.set(target, newBytes);
            coder.setByte(target, coder.getByte(newValue));
        }
        resetHash(target);
    }

    /** Повертає опис внутрішнього масиву рядка: тип, кодування, вміст. */
    public static String describe(String s) throws ReflectiveOperationException {
        Field value = String.class.getDeclaredField("value");
        value.setAccessible(true);
        Object arr = value.get(s);
        if (arr instanceof char[] chars) {
            return "char[" + chars.length + "] " + Arrays.toString(chars);
        }
        Field coder = String.class.getDeclaredField("coder");
        coder.setAccessible(true);
        byte[] bytes = (byte[]) arr;
        String enc = coder.getByte(s) == 0 ? "LATIN1" : "UTF16";
        return "byte[" + bytes.length + "], coder=" + enc + " " + Arrays.toString(bytes);
    }

    /** Скидає закешований hashCode, щоб він перерахувався для нового вмісту. */
    private static void resetHash(String target) throws ReflectiveOperationException {
        Field hash = String.class.getDeclaredField("hash");
        hash.setAccessible(true);
        hash.setInt(target, 0);
        try {
            Field hashIsZero = String.class.getDeclaredField("hashIsZero"); // є з Java 13
            hashIsZero.setAccessible(true);
            hashIsZero.setBoolean(target, false);
        } catch (NoSuchFieldException ignored) {
        }
    }
}
