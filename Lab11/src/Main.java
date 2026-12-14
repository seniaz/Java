import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Lab 11: робота з базою даних company (PostgreSQL) через JDBC.
 * Програма з'єднується з базою, виконує запити з консольного меню
 * і виводить отримані дані на консоль.
 */
public class Main {
    private static final String MENU = """

            ---------------- MENU ----------------
            1 - All employees
            2 - All tasks
            3 - Employees of a department
            4 - Add a task to an employee
            5 - Tasks of an employee
            6 - Delete an employee
            0 - Exit""";

    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        Path propsFile = Path.of(args.length > 0 ? args[0] : "db.properties");
        System.out.println("=== Lab 11: Databases (PostgreSQL + JDBC) ===");

        DatabaseConnection db;
        try {
            db = new DatabaseConnection(propsFile);
        } catch (Exception e) {
            System.out.println("Cannot read " + propsFile.toAbsolutePath()
                    + ": " + e.getMessage());
            return;
        }

        try (Connection connection = db.open()) {
            var meta = connection.getMetaData();
            System.out.println("Connected to " + db.getUrl() + " ("
                    + meta.getDatabaseProductName() + " "
                    + meta.getDatabaseProductVersion() + ")");
            CompanyDao dao = new CompanyDao(connection);
            System.out.println(MENU);

            while (true) {
                String choice = ask("\nChoose an option [0-6]: ");
                if (choice == null || choice.equals("0")) {
                    break;
                }
                try {
                    switch (choice) {
                        case "1" -> printEmployees("All employees",
                                dao.findAllEmployees());
                        case "2" -> printTasks("All tasks", dao.findAllTasks());
                        case "3" -> showDepartment(dao);
                        case "4" -> addTask(dao);
                        case "5" -> showEmployeeTasks(dao);
                        case "6" -> deleteEmployee(dao);
                        default -> System.out.println("Unknown option: " + choice);
                    }
                } catch (SQLException e) {
                    System.out.println("Database error [" + e.getSQLState() + "]: "
                            + e.getMessage());
                }
            }
            System.out.println("Connection closed. Program finished.");
        } catch (SQLException e) {
            System.out.println("Cannot connect to " + db.getUrl() + ": " + e.getMessage());
        }
    }

    private static void showDepartment(CompanyDao dao) throws SQLException {
        Integer id = askInt("Department id: ");
        if (id == null) return;
        String name = dao.findDepartmentName(id);
        if (name == null) {
            System.out.println("Department #" + id + " not found.");
            return;
        }
        printEmployees("Employees of department #" + id + " (" + name + ")",
                dao.findEmployeesByDepartment(id));
    }

    private static void addTask(CompanyDao dao) throws SQLException {
        Employee employee = askEmployee(dao);
        if (employee == null) return;
        String description = ask("Task description: ");
        if (description == null || description.isBlank()) {
            System.out.println("Description cannot be empty.");
            return;
        }
        if (description.length() > 50) {
            System.out.println("Description is too long (max 50 characters).");
            return;
        }
        int taskId = dao.addTask(employee.id(), description);
        System.out.println("Task #" + taskId + " added for " + fullName(employee) + ".");
    }

    private static void showEmployeeTasks(CompanyDao dao) throws SQLException {
        Employee employee = askEmployee(dao);
        if (employee == null) return;
        printTasks("Tasks of " + fullName(employee) + " (#" + employee.id() + ")",
                dao.findTasksByEmployee(employee.id()));
    }

    private static void deleteEmployee(CompanyDao dao) throws SQLException {
        Employee employee = askEmployee(dao);
        if (employee == null) return;
        int tasksDeleted = dao.deleteEmployee(employee.id());
        if (tasksDeleted < 0) {
            System.out.println("Employee #" + employee.id() + " not found.");
        } else {
            System.out.println("Employee #" + employee.id() + " " + fullName(employee)
                    + " deleted together with " + tasksDeleted + " task(s).");
        }
    }

    private static Employee askEmployee(CompanyDao dao) throws SQLException {
        Integer id = askInt("Employee id: ");
        if (id == null) return null;
        Employee employee = dao.findEmployee(id);
        if (employee == null) {
            System.out.println("Employee #" + id + " not found.");
        }
        return employee;
    }

    private static void printEmployees(String title, List<Employee> employees) {
        System.out.println(title + ":");
        if (employees.isEmpty()) {
            System.out.println("  (no employees)");
            return;
        }
        String format = "%-4s| %-12s| %-11s| %-16s| %s%n";
        System.out.printf(format, "Id", "Last name", "First name", "Position", "Department");
        System.out.println("-".repeat(65));
        for (Employee e : employees) {
            System.out.printf(format, e.id(), e.lastName(), e.firstName(),
                    e.position() == null ? "-" : e.position(),
                    e.departmentId() + " " + e.departmentName());
        }
        System.out.println("Total: " + employees.size());
    }

    private static void printTasks(String title, List<Task> tasks) {
        System.out.println(title + ":");
        if (tasks.isEmpty()) {
            System.out.println("  (no tasks)");
            return;
        }
        String format = "%-4s| %-38s| %s%n";
        System.out.printf(format, "Id", "Description", "Employee");
        System.out.println("-".repeat(70));
        for (Task t : tasks) {
            System.out.printf(format, t.id(), t.description(),
                    t.employeeId() + " " + t.employeeName());
        }
        System.out.println("Total: " + tasks.size());
    }

    private static String fullName(Employee e) {
        return e.lastName() + " " + e.firstName();
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) return null;
        return in.nextLine().trim();
    }

    private static Integer askInt(String prompt) {
        String line = ask(prompt);
        if (line == null) return null;
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("'" + line + "' is not a number.");
            return null;
        }
    }
}
