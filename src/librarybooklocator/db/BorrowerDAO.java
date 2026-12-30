package librarybooklocator.db;

import java.sql.SQLException;
import java.util.List;

import librarybooklocator.model.Borrower;
import librarybooklocator.model.Faculty;
import librarybooklocator.model.Student;

public final class BorrowerDAO extends BaseDAO {

    public BorrowerDAO(DBConnection db) {
        super(db);
    }

    @Override
    protected String table() {
        return "borrowers";
    }

    public void insert(Borrower borrower) throws SQLException {
        execute("INSERT INTO borrowers (borrower_id, role, name, group_name, password_hash) VALUES (?, ?, ?, ?, ?)",
                borrower.getId(), borrower.getRole(), borrower.getName(), borrower.getGroup(),
                borrower.getStoredHash());
    }

    public List<Borrower> findAll() throws SQLException {
        return query("SELECT * FROM borrowers ORDER BY name", row -> {
            String id = row.getString("borrower_id");
            String name = row.getString("name");
            String group = row.getString("group_name");
            Borrower borrower = "Faculty".equals(row.getString("role"))
                    ? new Faculty(id, name, group) : new Student(id, name, group);
            borrower.restoreStoredHash(row.getString("password_hash"));
            return borrower;
        });
    }

    public void update(Borrower borrower) throws SQLException {
        execute("UPDATE borrowers SET name = ?, group_name = ?, password_hash = ? WHERE borrower_id = ?",
                borrower.getName(), borrower.getGroup(), borrower.getStoredHash(), borrower.getId());
    }

    public void delete(String borrowerId) throws SQLException {
        execute("DELETE FROM borrowers WHERE borrower_id = ?", borrowerId);
    }
}
