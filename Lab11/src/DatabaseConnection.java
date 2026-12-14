import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Окремий тип для створення з'єднання з базою даних.
 * Параметри (url, user, password) читаються з файлу властивостей db.properties.
 */
public class DatabaseConnection {
    private final String url;
    private final String user;
    private final String password;

    public DatabaseConnection(Path propertiesFile) throws IOException {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(propertiesFile)) {
            props.load(in);
        }
        url = require(props, "db.url");
        user = require(props, "db.user");
        password = props.getProperty("db.password", "");
    }

    private static String require(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Property '" + key + "' is missing in db.properties");
        }
        return value.trim();
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }
}
