package librarybooklocator.db;

import java.sql.SQLException;
import java.util.List;

import librarybooklocator.model.BorrowingRules;

public final class RulesDAO extends BaseDAO {

    public RulesDAO(DBConnection db) {
        super(db);
    }

    @Override
    protected String table() {
        return "borrowing_rules";
    }

    public void save(String role, BorrowingRules rules) throws SQLException {
        execute("INSERT INTO borrowing_rules (role, loan_days, max_books, fine_per_day) VALUES (?, ?, ?, ?)"
                + " ON CONFLICT (role) DO UPDATE SET loan_days = excluded.loan_days,"
                + " max_books = excluded.max_books, fine_per_day = excluded.fine_per_day",
                role, rules.getLoanDays(), rules.getMaxBooks(), rules.getFinePerDay());
    }

    public boolean load(String role, BorrowingRules into) throws SQLException {
        List<double[]> rows = query("SELECT loan_days, max_books, fine_per_day FROM borrowing_rules WHERE role = ?",
                row -> new double[] {row.getInt(1), row.getInt(2), row.getDouble(3)}, role);
        if (rows.isEmpty()) {
            return false;
        }
        into.setLoanDays((int) rows.get(0)[0]);
        into.setMaxBooks((int) rows.get(0)[1]);
        into.setFinePerDay(rows.get(0)[2]);
        return true;
    }
}
