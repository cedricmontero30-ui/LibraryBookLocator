package librarybooklocator.ui;

import javax.swing.JTabbedPane;

import librarybooklocator.model.Borrower;
import librarybooklocator.service.Library;

final class BorrowerFrame extends MainFrame {

    private static final long serialVersionUID = 1L;
    private final Borrower borrower;

    BorrowerFrame(Library library, Borrower borrower) {
        super(library, JTabbedPane.TOP);
        this.borrower = borrower;
    }

    @Override
    protected void addTabs() {
        SearchPanel search = new SearchPanel(library);
        addTab("Search books", search);
        addTab("Catalog A\u2013Z", new CatalogPanel(library, title -> {
            showTab(search);
            search.searchFor(title);
        }));
        addTab("My borrowed books", new MyLoansPanel(library, borrower));
    }

    @Override
    protected String accountText() {
        return describe(borrower) + " " + borrower.getId();
    }
}
