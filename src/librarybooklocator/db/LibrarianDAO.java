package librarybooklocator.db;

import java.sql.SQLException;
import java.util.List;

import librarybooklocator.model.Librarian;

public final class LibrarianDAO extends BaseDAO {

    public LibrarianDAO(DBConnection db) {
        super(db);
    }

    @Override
    protected String table() {
        return "librarian";
    }

    public void save(Librarian librarian) throws SQLException {
        execute("INSERT INTO librarian (username, password_hash) VALUES (?, ?)"
                + " ON CONFLICT (username) DO UPDATE SET password_hash = excluded.password_hash",
                librarian.getId(), librarian.getStoredHash());
    }

    public Librarian find() throws SQLException {
        List<Librarian> rows = query("SELECT username, password_hash FROM librarian LIMIT 1", row -> {
            Librarian librarian = new Librarian(row.getString("username"));
            librarian.restoreStoredHash(row.getString("password_hash"));
            return librarian;
        });
        return rows.isEmpty() ? null : rows.get(0);
    }
}
