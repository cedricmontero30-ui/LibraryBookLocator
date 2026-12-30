package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;

import librarybooklocator.model.Borrower;
import librarybooklocator.model.Loan;
import librarybooklocator.service.Dates;
import librarybooklocator.service.Library;

final class MyLoansPanel extends LibraryPanel {

    private static final long serialVersionUID = 1L;
    private final Borrower borrower;
    private final JTextArea summary = SearchPanel.wrapText(" ", Theme.TEXT);
    private final JTextArea warning = SearchPanel.wrapText(" ", Theme.RED);
    private final RowTableModel<Loan> model;
    private final JTable table;

    MyLoansPanel(Library library, Borrower borrower) {
        super(library);
        this.borrower = borrower;
        model = new RowTableModel<Loan>("Title", "Borrowed", "Due", "Status", "Fine") {
            private static final long serialVersionUID = 1L;

            @Override
            protected Object value(Loan loan, int column) {
                LocalDate today = library.today();
                switch (column) {
                    case 0:
                        return loan.getTitle();
                    case 1:
                        return Dates.format(loan.getBorrowedOn());
                    case 2:
                        return Dates.format(loan.getDueOn());
                    case 3:
                        return loan.getState(today);
                    default:
                        double fine = loan.isReturned() ? loan.getFinePaid() : loan.getFine(today);
                        return fine > 0 ? Dates.money(fine) + (loan.isReturned() ? " paid" : " so far") : "\u2014";
                }
            }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        model.paintRedWhen(table, loan -> loan.isOverdue(library.today()));
        table.getColumnModel().getColumn(0).setPreferredWidth(260);

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(Theme.title("My borrowed books"), BorderLayout.NORTH);
        top.add(summary, BorderLayout.CENTER);
        top.add(warning, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(scroll(table), BorderLayout.CENTER);
    }

    @Override
    void refresh() {
        List<Loan> loans = library.getLoansOf(borrower.getId());
        model.setRows(loans);
        LocalDate today = library.today();
        int out = library.getBooksOut(borrower);
        summary.setText("You have " + out + " of " + borrower.getMaxBooks() + " books out. As a "
                + borrower.getRole().toLowerCase() + " you borrow each book for " + borrower.getLoanDays()
                + " days, and a late book costs " + Dates.money(borrower.getFinePerDay()) + " a day.");
        int overdue = 0;
        double owed = 0;
        for (Loan loan : loans) {
            if (loan.isOverdue(today)) {
                overdue++;
                owed += loan.getFine(today);
            }
        }
        warning.setText(overdue == 0 ? "" : overdue + (overdue == 1 ? " book is" : " books are")
                + " overdue (" + Dates.money(owed) + " so far). Please return "
                + (overdue == 1 ? "it" : "them") + " at the library desk. You cannot borrow until then.");
    }
}
