package librarybooklocator.db;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import librarybooklocator.bst.BookTree;
import librarybooklocator.model.Book;

public final class BookDAO extends BaseDAO {

    public BookDAO(DBConnection db) {
        super(db);
    }

    @Override
    protected String table() {
        return "books";
    }

    public void insert(Book book, int treeOrder) throws SQLException {
        execute("INSERT INTO books (book_id, title, title_key, author, category, shelf, copies, on_loan,"
                + " added_on, sequence_no, tree_order) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                book.getId(), book.getTitle(), BookTree.makeKey(book.getTitle()), book.getAuthor(),
                book.getCategory(), book.getShelf(), book.getCopies(), book.getOnLoan(),
                book.getAddedOn(), book.getSequence(), treeOrder);
    }

    public List<Book> findAllInTreeOrder() throws SQLException {
        return query("SELECT * FROM books ORDER BY tree_order, book_id", row -> {
            Book book = new Book(row.getInt("book_id"), row.getString("title"), row.getString("author"),
                    row.getString("category"), row.getString("shelf"), row.getInt("copies"),
                    row.getInt("sequence_no"), date(row.getString("added_on")));
            book.restoreOnLoan(row.getInt("on_loan"));
            return book;
        });
    }

    public void update(Book book) throws SQLException {
        execute("UPDATE books SET title = ?, title_key = ?, author = ?, category = ?, shelf = ?, copies = ?"
                + " WHERE book_id = ?",
                book.getTitle(), BookTree.makeKey(book.getTitle()), book.getAuthor(), book.getCategory(),
                book.getShelf(), book.getCopies(), book.getId());
    }

    public void setOnLoan(int bookId, int onLoan) throws SQLException {
        execute("UPDATE books SET on_loan = ? WHERE book_id = ?", onLoan, bookId);
    }

    public void saveTreeOrder(List<Book> preOrder) throws SQLException {
        try (PreparedStatement statement = db.get().prepareStatement(
                "UPDATE books SET tree_order = ? WHERE book_id = ?")) {
            for (int i = 0; i < preOrder.size(); i++) {
                statement.setInt(1, i);
                statement.setInt(2, preOrder.get(i).getId());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    public void delete(int bookId) throws SQLException {
        execute("DELETE FROM books WHERE book_id = ?", bookId);
    }

    public int maxId() throws SQLException {
        return queryInt("SELECT COALESCE(MAX(book_id), 0) FROM books");
    }

    public int maxSequence() throws SQLException {
        return queryInt("SELECT COALESCE(MAX(sequence_no), 0) FROM books");
    }
}
