package librarybooklocator.db;

import java.sql.SQLException;
import java.util.List;

import librarybooklocator.model.Loan;

public final class LoanDAO extends BaseDAO {

    public LoanDAO(DBConnection db) {
        super(db);
    }

    @Override
    protected String table() {
        return "loans";
    }

    public void insert(Loan loan) throws SQLException {
        execute("INSERT INTO loans (loan_id, book_id, title, borrower_id, borrower_name, borrower_role,"
                + " borrowed_on, due_on, fine_per_day, returned_on, fine_paid)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                loan.getId(), loan.getBookId(), loan.getTitle(), loan.getBorrowerId(), loan.getBorrowerName(),
                loan.getBorrowerRole(), loan.getBorrowedOn(), loan.getDueOn(), loan.getFinePerDay(),
                loan.getReturnedOn(), loan.getFinePaid());
    }

    public List<Loan> findAll() throws SQLException {
        return query("SELECT * FROM loans ORDER BY loan_id", row -> {
            String borrowerId = row.getString("borrower_id");
            return new Loan(row.getInt("loan_id"), row.getInt("book_id"), row.getString("title"),
                    borrowerId == null ? "" : borrowerId, row.getString("borrower_name"),
                    row.getString("borrower_role"), date(row.getString("borrowed_on")),
                    date(row.getString("due_on")), row.getDouble("fine_per_day"),
                    date(row.getString("returned_on")), row.getDouble("fine_paid"));
        });
    }

    public void markReturned(Loan loan) throws SQLException {
        execute("UPDATE loans SET returned_on = ?, fine_paid = ? WHERE loan_id = ?",
                loan.getReturnedOn(), loan.getFinePaid(), loan.getId());
    }

    public int maxId() throws SQLException {
        return queryInt("SELECT COALESCE(MAX(loan_id), 0) FROM loans");
    }
}
