package ua.kpi.lab2.journal;

import org.junit.jupiter.api.Test;
import ua.kpi.lab2.journal.model.CuratorJournal;
import ua.kpi.lab2.journal.model.JournalEntry;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class JournalConsoleTest {

    private String run(CuratorJournal journal, String... lines) {
        String input = String.join("\n", lines) + "\n";
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buf, true, StandardCharsets.UTF_8);
        new JournalConsole(journal, new BufferedReader(new StringReader(input)), out).run();
        return buf.toString(StandardCharsets.UTF_8);
    }

    @Test
    void invalidFieldIsAskedAgainAndValidOnesAreKept() {
        CuratorJournal journal = new CuratorJournal();
        String output = run(journal,
                "1",
                "Клеценко",
                "оксана",          // помилка: мала літера
                "Оксана",
                "31.02.2006",      // помилка: такої дати немає
                "05.03.2006",
                "123",             // помилка: телефон
                "067 123 45 67",
                "вул. Політехнічна",
                "14А",
                "",                // квартири немає
                "2",
                "0");

        assertEquals(1, journal.size());
        JournalEntry e = journal.get(0);
        assertEquals("Клеценко", e.getLastName());   // прізвище не довелося вводити вдруге
        assertEquals("Оксана", e.getFirstName());
        assertEquals("+380671234567", e.getPhone());
        assertNull(e.getAddress().getApartment());

        assertEquals(3, output.split("Спробуйте ще раз", -1).length - 1);
        assertTrue(output.contains("Всього записів: 1"));
    }

    @Test
    void duplicateIsNotAdded() {
        CuratorJournal journal = new CuratorJournal();
        String[] entry = {"1", "Іваненко", "Петро", "01.01.2005", "+380501112233", "Хрещатик", "1", "1"};
        String[] all = new String[entry.length * 2 + 1];
        System.arraycopy(entry, 0, all, 0, entry.length);
        System.arraycopy(entry, 0, all, entry.length, entry.length);
        all[all.length - 1] = "0";
        String output = run(journal, all);
        assertEquals(1, journal.size());
        assertTrue(output.contains("уже є"));
    }

    @Test
    void emptyJournalMessageAndEofHandled() {
        CuratorJournal journal = new CuratorJournal();
        String output = run(journal, "2", "1", "Клеценко");   // EOF посеред введення
        assertTrue(output.contains("Журнал порожній"));
        assertTrue(output.contains("Введення перервано"));
        assertEquals(0, journal.size());
    }
}
