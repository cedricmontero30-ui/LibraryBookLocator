package librarybooklocator.ui;

import javax.swing.JTabbedPane;

import librarybooklocator.model.Librarian;
import librarybooklocator.service.Library;

final class LibrarianFrame extends MainFrame {

    private static final long serialVersionUID = 1L;
    private final Librarian librarian;

    LibrarianFrame(Library library, Librarian librarian) {
        super(library, JTabbedPane.LEFT);
        this.librarian = librarian;
    }

    @Override
    protected void addTabs() {
        SearchPanel search = new SearchPanel(library);
        SettingsPanel settings = new SettingsPanel(library);
        addTab("Dashboard", new DashboardPanel(library, () -> showTab(settings)));
        addTab("Search books", search);
        addTab("Manage books", new ManageBooksPanel(library));
        addTab("Borrow & return", new CirculationPanel(library));
        addTab("Borrowers", new BorrowersPanel(library));
        addTab("Loan history", new HistoryPanel(library));
        addTab("Settings", settings);
    }

    @Override
    protected String accountText() {
        return librarian.getRole() + " (" + librarian.getId() + ")";
    }
}
