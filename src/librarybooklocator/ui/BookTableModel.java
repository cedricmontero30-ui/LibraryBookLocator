package librarybooklocator.ui;

import librarybooklocator.model.Book;

final class BookTableModel extends RowTableModel<Book> {

    private static final long serialVersionUID = 1L;

    BookTableModel() {
        super("Title", "Author", "Category", "Shelf", "Copies on shelf", "Status");
    }

    @Override
    protected Object value(Book book, int column) {
        switch (column) {
            case 0:
                return book.getTitle();
            case 1:
                return book.getAuthor().isEmpty() ? "\u2014" : book.getAuthor();
            case 2:
                return book.getCategory();
            case 3:
                return book.getShelf();
            case 4:
                return book.getAvailable() + " of " + book.getCopies();
            default:
                return book.getStatus();
        }
    }
}
