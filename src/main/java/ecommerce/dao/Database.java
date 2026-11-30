package ecommerce.dao;

import ecommerce.AppException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC connections plus small helpers so every DAO method is a few lines.
 * Every helper uses {@link PreparedStatement} with {@code ?} placeholders, so user input
 * is never part of the SQL text (no SQL injection).
 * <p>
 * Connection settings come from environment variables or a {@code .env} file in the working
 * directory ({@code DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD}); without them the
 * course defaults are used: localhost:3306/ecommerce_db, user myuser, password 1234.
 */
public final class Database {
    private Database() { }

    /**
     * Maps one result-set row to an object.
     *
     * @param <T> row type
     */
    @FunctionalInterface
    public interface RowMapper<T> {
        /**
         * @param rs result set positioned on a row
         * @return mapped object
         * @throws SQLException on column error
         */
        T map(ResultSet rs) throws SQLException;
    }

    private static final Map<String, String> ENV_FILE = readEnvFile(Path.of(".env"));
    private static final String HOST = setting("DB_HOST", "localhost");
    private static final String NAME = setting("DB_NAME", "ecommerce_db");
    private static final String URL = "jdbc:mysql://" + HOST + ":" + setting("DB_PORT", "3306") + "/" + NAME
            + "?useUnicode=true&characterEncoding=UTF-8&connectionTimeZone=SERVER&connectTimeout=5000";
    private static final String USER = setting("DB_USER", "myuser");
    private static final String PASSWORD = setting("DB_PASSWORD", "1234");

    /** One connection reused by the helpers (opening a remote connection is slow). */
    private static Connection shared;

    /** @return "database@host as user" (no password), for error messages */
    public static String describe() { return NAME + "@" + HOST + " as " + USER; }

    /**
     * Opens a NEW connection; use it for transactions (caller closes it).
     *
     * @return open connection
     * @throws AppException if the DB is unreachable
     */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new AppException("Cannot connect to database: " + e.getMessage(), e);
        }
    }

    /** @return null if the database is reachable, otherwise the reason */
    public static String connectionProblem() {
        try {
            return shared().isValid(5) ? null : "connection is not valid";
        } catch (SQLException | AppException e) {
            Throwable root = e;
            while (root.getCause() != null) { root = root.getCause(); }
            return root.getMessage();
        }
    }

    /** @return the shared connection, (re)opened when needed */
    private static synchronized Connection shared() throws SQLException {
        if (shared == null || shared.isClosed()) { shared = getConnection(); }
        return shared;
    }

    /** Drops the shared connection after an error so the next call reconnects. */
    private static void reset(SQLException e) {
        try {
            if (shared != null && !shared.isValid(2)) { shared.close(); shared = null; }
        } catch (SQLException ignored) {
            shared = null;
        }
        throw new AppException("Database error: " + e.getMessage(), e);
    }

    /**
     * Runs a SELECT.
     *
     * @param sql    SQL with {@code ?} placeholders
     * @param mapper row mapper
     * @param params values for the placeholders
     * @param <T>    row type
     * @return all rows
     */
    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (PreparedStatement ps = shared().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (rs.next()) { rows.add(mapper.map(rs)); }
                return rows;
            }
        } catch (SQLException e) {
            reset(e);
            return List.of();
        }
    }

    /**
     * @param sql    SQL with {@code ?} placeholders
     * @param mapper row mapper
     * @param params values
     * @param <T>    row type
     * @return first row or null
     */
    public static <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> rows = query(sql, mapper, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /**
     * @param sql    SELECT returning one value
     * @param params values
     * @return the value as text ("0" if NULL or no row)
     */
    public static String queryValue(String sql, Object... params) {
        String v = queryOne(sql, rs -> rs.getString(1), params);
        return v == null ? "0" : v;
    }

    /**
     * Runs INSERT / UPDATE / DELETE (auto-commit).
     *
     * @param sql    SQL with {@code ?} placeholders
     * @param params values
     * @return number of changed rows
     */
    public static int update(String sql, Object... params) {
        try {
            return update(shared(), sql, params);
        } catch (SQLException e) {
            reset(e);
            return 0;
        }
    }

    /**
     * Runs INSERT / UPDATE / DELETE inside a caller's transaction.
     *
     * @param c      open connection
     * @param sql    SQL with {@code ?} placeholders
     * @param params values
     * @return number of changed rows
     * @throws SQLException on DB error
     */
    public static int update(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    /**
     * Runs an INSERT and returns the generated id.
     *
     * @param sql    INSERT with {@code ?} placeholders
     * @param params values
     * @return generated id
     */
    public static int insert(String sql, Object... params) {
        try {
            return insert(shared(), sql, params);
        } catch (SQLException e) {
            reset(e);
            return 0;
        }
    }

    /**
     * @param c      open connection (transaction)
     * @param sql    INSERT with {@code ?} placeholders
     * @param params values
     * @return generated id
     * @throws SQLException on DB error
     */
    public static int insert(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    /** Binds values to placeholders; enums are stored by name. */
    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            ps.setObject(i + 1, p instanceof Enum<?> e ? e.name() : p);
        }
    }

    /** Environment variable first, then .env file, then default. */
    private static String setting(String key, String fallback) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) { v = ENV_FILE.get(key); }
        return v == null || v.isBlank() ? fallback : v;
    }

    /** Reads KEY=value lines; ignores comments, blank lines, "export " and surrounding quotes. */
    private static Map<String, String> readEnvFile(Path file) {
        Map<String, String> map = new HashMap<>();
        if (!Files.isRegularFile(file)) { return map; }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                line = line.trim();
                if (line.startsWith("export ")) { line = line.substring(7).trim(); }
                int eq = line.indexOf('=');
                if (line.isEmpty() || line.startsWith("#") || eq < 1) { continue; }
                String value = line.substring(eq + 1).trim();
                if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                        || value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                map.put(line.substring(0, eq).trim(), value);
            }
        } catch (IOException e) {
            // unreadable .env -> use defaults
        }
        return map;
    }
}
