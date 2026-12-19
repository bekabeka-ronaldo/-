package edu.platform.util;

import edu.platform.exception.DataAccessException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Singleton үлгісі: дерекқорға қосылуды басқаратын жалғыз объект.
 * JDBC технологиясы (PostgreSQL драйвері) осы жерде қолданылады.
 */
public final class DatabaseManager {
    private static final DatabaseManager INSTANCE = new DatabaseManager();
    private final String url;
    private final String user;
    private final String password;
    private boolean initialized = false;

    private DatabaseManager() {
        Properties p = new Properties();
        try (InputStream in = DatabaseManager.class.getResourceAsStream("/db.properties")) {
            if (in != null) p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException ignored) { }
        // Басымдық: -D жүйелік параметр > орта айнымалысы > db.properties
        this.url = pick("edu.db.url", "EDU_DB_URL", p.getProperty("db.url", "jdbc:postgresql://localhost:5432/eduplatform"));
        this.user = pick("edu.db.user", "EDU_DB_USER", p.getProperty("db.user", "postgres"));
        this.password = pick("edu.db.password", "EDU_DB_PASSWORD", p.getProperty("db.password", "postgres"));
    }

    private static String pick(String prop, String env, String fallback) {
        String v = System.getProperty(prop);
        if (v == null || v.isBlank()) v = System.getenv(env);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    public static DatabaseManager getInstance() { return INSTANCE; }

    public Connection getConnection() throws DataAccessException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("PostgreSQL дерекқорына қосылу мүмкін болмады (" + url + "): " + e.getMessage(), e);
        }
    }

    /** schema.sql файлын орындап, кестелерді жасайды (бір рет). */
    public synchronized void init() throws DataAccessException {
        if (initialized) return;
        try (InputStream in = DatabaseManager.class.getResourceAsStream("/schema.sql")) {
            if (in == null) throw new DataAccessException("schema.sql табылмады");
            String sql = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
            try (Connection c = getConnection(); Statement st = c.createStatement()) {
                for (String part : sql.split(";")) {
                    if (!part.trim().isEmpty()) st.execute(part);
                }
            }
            initialized = true;
        } catch (IOException | SQLException e) {
            throw new DataAccessException("Дерекқорды баптау қатесі: " + e.getMessage(), e);
        }
    }
}
