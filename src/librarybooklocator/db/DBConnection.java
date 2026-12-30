package librarybooklocator.db;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DBConnection implements AutoCloseable {

    static final String[] SCHEMA = {
        "CREATE TABLE IF NOT EXISTS borrowing_rules ("
            + " role TEXT PRIMARY KEY CHECK (role IN ('Student', 'Faculty')),"
            + " loan_days INTEGER NOT NULL,"
            + " max_books INTEGER NOT NULL,"
            + " fine_per_day REAL NOT NULL)",
        "CREATE TABLE IF NOT EXISTS librarian ("
            + " username TEXT PRIMARY KEY,"
            + " password_hash TEXT NOT NULL)",
        "CREATE TABLE IF NOT EXISTS books ("
            + " book_id INTEGER PRIMARY KEY,"
            + " title TEXT NOT NULL,"
            + " title_key TEXT NOT NULL UNIQUE,"
            + " author TEXT NOT NULL DEFAULT '',"
            + " category TEXT NOT NULL,"
            + " shelf TEXT NOT NULL,"
            + " copies INTEGER NOT NULL CHECK (copies >= 1),"
            + " on_loan INTEGER NOT NULL DEFAULT 0 CHECK (on_loan >= 0 AND on_loan <= copies),"
            + " added_on TEXT NOT NULL,"
            + " sequence_no INTEGER NOT NULL,"
            + " tree_order INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS borrowers ("
            + " borrower_id TEXT PRIMARY KEY,"
            + " role TEXT NOT NULL REFERENCES borrowing_rules (role),"
            + " name TEXT NOT NULL,"
            + " group_name TEXT NOT NULL DEFAULT '',"
            + " password_hash TEXT NOT NULL DEFAULT '')",
        "CREATE TABLE IF NOT EXISTS loans ("
            + " loan_id INTEGER PRIMARY KEY,"
            + " book_id INTEGER REFERENCES books (book_id) ON DELETE SET NULL,"
            + " title TEXT NOT NULL,"
            + " borrower_id TEXT REFERENCES borrowers (borrower_id) ON DELETE SET NULL,"
            + " borrower_name TEXT NOT NULL,"
            + " borrower_role TEXT NOT NULL,"
            + " borrowed_on TEXT NOT NULL,"
            + " due_on TEXT NOT NULL,"
            + " fine_per_day REAL NOT NULL,"
            + " returned_on TEXT,"
            + " fine_paid REAL NOT NULL DEFAULT 0)",
    };

    private final Path file;
    private final Connection connection;

    public interface Work {
        void run() throws SQLException;
    }

    public DBConnection(Path file) throws SQLException {
        this.file = file.toAbsolutePath();
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("The SQLite driver is missing. Add lib/sqlite-jdbc-3.47.1.0.jar to the build path.");
        }
        connection = DriverManager.getConnection("jdbc:sqlite:" + this.file);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            for (String table : SCHEMA) {
                statement.execute(table);
            }
        }
    }

    public Connection get() {
        return connection;
    }

    public Path getFile() {
        return file;
    }

    public void inTransaction(Work work) throws SQLException {
        connection.setAutoCommit(false);
        try {
            work.run();
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
