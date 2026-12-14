/** Рядок таблиці employees разом із назвою відділу. */
public record Employee(int id, String lastName, String firstName,
                       String position, int departmentId, String departmentName) {
}
