package ua.kpi.lab2.journal.model;

import ua.kpi.lab2.collections.MyArrayList;
import ua.kpi.lab2.collections.MyList;

/**
 * Модель: журнал куратора. Записи зберігаються у власному MyArrayList (Hard Task).
 */
public class CuratorJournal {

    private final MyList entries = new MyArrayList();

    /** @return false, якщо такий самий запис уже є (дублікати не додаються). */
    public boolean add(JournalEntry entry) {
        if (entry == null) {
            throw new NullPointerException("Запис не може бути null");
        }
        if (entries.contains(entry)) {
            return false;
        }
        entries.add(entry);
        return true;
    }

    public int size() {
        return entries.size();
    }

    public JournalEntry get(int index) {
        return (JournalEntry) entries.get(index);
    }

    /** Копія записів у вигляді масиву — зовнішній код не може змінити внутрішній список. */
    public JournalEntry[] getAll() {
        Object[] raw = entries.toArray();
        JournalEntry[] result = new JournalEntry[raw.length];
        for (int i = 0; i < raw.length; i++) {
            result[i] = (JournalEntry) raw[i];
        }
        return result;
    }
}
