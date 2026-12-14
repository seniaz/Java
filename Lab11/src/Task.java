/** Рядок таблиці tasks разом з ім'ям виконавця. */
public record Task(int id, String description, int employeeId, String employeeName) {
}
