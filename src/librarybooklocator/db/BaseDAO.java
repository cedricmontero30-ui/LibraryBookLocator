package librarybooklocator.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseDAO {

    protected final DBConnection db;

    protected BaseDAO(DBConnection db) {
        this.db = db;
    }

    protected abstract String table();

    protected interface RowMapper<T> {
        T map(ResultSet row) throws SQLException;
    }

    public int count() throws SQLException {
        return queryInt("SELECT COUNT(*) FROM " + table());
    }

    protected int execute(String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = db.get().prepareStatement(sql)) {
            bind(statement, values);
            return statement.executeUpdate();
        }
    }

    protected <T> List<T> query(String sql, RowMapper<T> mapper, Object... values) throws SQLException {
        List<T> rows = new ArrayList<>();
        try (PreparedStatement statement = db.get().prepareStatement(sql)) {
            bind(statement, values);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    rows.add(mapper.map(result));
                }
            }
        }
        return rows;
    }

    protected int queryInt(String sql, Object... values) throws SQLException {
        List<Integer> rows = query(sql, row -> row.getInt(1), values);
        return rows.isEmpty() ? 0 : rows.get(0);
    }

    private static void bind(PreparedStatement statement, Object[] values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            Object value = values[i];
            statement.setObject(i + 1, value instanceof LocalDate ? value.toString() : value);
        }
    }

    protected static LocalDate date(String text) {
        return text == null || text.isEmpty() ? null : LocalDate.parse(text);
    }
}
