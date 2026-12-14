import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Усі запити до бази даних company. Параметри передаються
 * через PreparedStatement, тому SQL-ін'єкція неможлива.
 */
public class CompanyDao {
    private static final String EMPLOYEE_SELECT = """
            SELECT e.employee_id, e.last_name, e.first_name, e.position,
                   e.department_id, d.name AS department_name
            FROM employees e
            JOIN departments d ON d.department_id = e.department_id
            """;

    private static final String TASK_SELECT = """
            SELECT t.task_id, t.description, t.employee_id,
                   e.last_name || ' ' || e.first_name AS employee_name
            FROM tasks t
            JOIN employees e ON e.employee_id = t.employee_id
            """;

    private final Connection connection;

    public CompanyDao(Connection connection) {
        this.connection = connection;
    }

    /** 1. Список усіх співробітників. */
    public List<Employee> findAllEmployees() throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(EMPLOYEE_SELECT + "ORDER BY e.employee_id")) {
            return readEmployees(rs);
        }
    }

    /** 2. Список усіх завдань. */
    public List<Task> findAllTasks() throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(TASK_SELECT + "ORDER BY t.task_id")) {
            return readTasks(rs);
        }
    }

    /** 3. Співробітники зазначеного відділу. */
    public List<Employee> findEmployeesByDepartment(int departmentId) throws SQLException {
        String sql = EMPLOYEE_SELECT + "WHERE e.department_id = ? ORDER BY e.employee_id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return readEmployees(rs);
            }
        }
    }

    /** 4. Додати завдання співробітнику. Повертає номер нового завдання. */
    public int addTask(int employeeId, String description) throws SQLException {
        String sql = "INSERT INTO tasks (description, employee_id) VALUES (?, ?)"
                + " RETURNING task_id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setInt(2, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("task_id");
            }
        }
    }

    /** 5. Завдання зазначеного співробітника. */
    public List<Task> findTasksByEmployee(int employeeId) throws SQLException {
        String sql = TASK_SELECT + "WHERE t.employee_id = ? ORDER BY t.task_id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                return readTasks(rs);
            }
        }
    }

    /**
     * 6. Видалити співробітника. Спочатку видаляються його завдання (зовнішній ключ),
     * потім сам співробітник. Обидва запити виконуються в одній транзакції.
     * @return кількість видалених завдань або -1, якщо співробітника не знайдено
     */
    public int deleteEmployee(int employeeId) throws SQLException {
        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try (PreparedStatement delTasks = connection.prepareStatement(
                     "DELETE FROM tasks WHERE employee_id = ?");
             PreparedStatement delEmployee = connection.prepareStatement(
                     "DELETE FROM employees WHERE employee_id = ?")) {
            delTasks.setInt(1, employeeId);
            int tasksDeleted = delTasks.executeUpdate();
            delEmployee.setInt(1, employeeId);
            int employeesDeleted = delEmployee.executeUpdate();

            if (employeesDeleted == 0) {
                connection.rollback();
                return -1;
            }
            connection.commit();
            return tasksDeleted;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }

    /** Пошук співробітника за номером (для перевірки введених даних). */
    public Employee findEmployee(int employeeId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                EMPLOYEE_SELECT + "WHERE e.employee_id = ?")) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Employee> list = readEmployees(rs);
                return list.isEmpty() ? null : list.get(0);
            }
        }
    }

    /** Чи існує відділ із таким номером. */
    public String findDepartmentName(int departmentId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT name FROM departments WHERE department_id = ?")) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                // CHAR(30) доповнюється пробілами, тому trim()
                return rs.next() ? rs.getString("name").trim() : null;
            }
        }
    }

    private static List<Employee> readEmployees(ResultSet rs) throws SQLException {
        List<Employee> result = new ArrayList<>();
        while (rs.next()) {
            result.add(new Employee(
                    rs.getInt("employee_id"),
                    rs.getString("last_name"),
                    rs.getString("first_name"),
                    rs.getString("position"),              // може бути NULL
                    rs.getInt("department_id"),
                    rs.getString("department_name").trim()));
        }
        return result;
    }

    private static List<Task> readTasks(ResultSet rs) throws SQLException {
        List<Task> result = new ArrayList<>();
        while (rs.next()) {
            result.add(new Task(
                    rs.getInt("task_id"),
                    rs.getString("description"),
                    rs.getInt("employee_id"),
                    rs.getString("employee_name")));
        }
        return result;
    }
}
