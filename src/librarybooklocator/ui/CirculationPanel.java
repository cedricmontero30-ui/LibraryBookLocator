package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import librarybooklocator.model.Borrower;
import librarybooklocator.model.Loan;
import librarybooklocator.service.Dates;
import librarybooklocator.service.Library;

final class CirculationPanel extends LibraryPanel {

    private static final long serialVersionUID = 1L;
    private final HintField borrowerId = new HintField("Student or faculty ID", 16);
    private final JLabel borrowerInfo = Theme.muted(" ");
    private final HintField title = new HintField("Start typing a title", 26);
    private final JSpinner days = new JSpinner(new SpinnerNumberModel(7, 1, 365, 1));
    private final JLabel dueLabel = Theme.muted(" ");
    private final JLabel message = Theme.message();
    private final RowTableModel<Loan> model;
    private final JTable table;

    CirculationPanel(Library library) {
        super(library);
        model = new RowTableModel<Loan>("Title", "Borrower", "ID", "Type", "Due", "Status", "Fine today") {
            private static final long serialVersionUID = 1L;

            @Override
            protected Object value(Loan loan, int column) {
                LocalDate today = library.today();
                switch (column) {
                    case 0:
                        return loan.getTitle();
                    case 1:
                        return loan.getBorrowerName();
                    case 2:
                        return loan.getBorrowerId();
                    case 3:
                        return loan.getBorrowerRole();
                    case 4:
                        return Dates.format(loan.getDueOn());
                    case 5:
                        return loan.getState(today);
                    default:
                        double fine = loan.getFine(today);
                        return fine > 0 ? Dates.money(fine) : "\u2014";
                }
            }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        model.paintRedWhen(table, loan -> loan.isOverdue(library.today()));
        table.getColumnModel().getColumn(0).setPreferredWidth(210);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);

        AutoComplete.attach(title, library, null);
        borrowerId.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                showBorrower();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                showBorrower();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                showBorrower();
            }
        });
        days.addChangeListener(e -> showDueDate());
        JButton lend = Theme.primary("Lend book");
        lend.addActionListener(e -> lend());
        title.addActionListener(e -> lend());

        JPanel lendCard = Theme.card();
        lendCard.add(Theme.heading("Lend a book"), BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        put(grid, 0, 0, new JLabel("Borrower ID"));
        put(grid, 1, 0, borrowerId);
        put(grid, 2, 0, borrowerInfo);
        put(grid, 0, 1, new JLabel("Book title"));
        put(grid, 1, 1, title);
        put(grid, 0, 2, new JLabel("Loan period"));
        put(grid, 1, 2, Theme.row(days, new JLabel("days"), dueLabel));
        put(grid, 1, 3, Theme.row(lend, message));
        lendCard.add(grid, BorderLayout.CENTER);

        JButton giveBack = Theme.primary("Record return");
        giveBack.addActionListener(e -> recordReturn());
        JPanel loansTop = new JPanel(new BorderLayout());
        loansTop.setOpaque(false);
        JPanel loansText = new JPanel(new BorderLayout(0, 2));
        loansText.setOpaque(false);
        loansText.add(Theme.heading("Books on loan"), BorderLayout.NORTH);
        loansText.add(Theme.muted("Soonest due first. Overdue books are red. Select a loan, then record its return."),
                BorderLayout.SOUTH);
        loansTop.add(loansText, BorderLayout.WEST);
        loansTop.add(giveBack, BorderLayout.EAST);
        JPanel loansCard = Theme.card();
        loansCard.add(loansTop, BorderLayout.NORTH);
        loansCard.add(scroll(table), BorderLayout.CENTER);

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(Theme.title("Borrow & return"), BorderLayout.NORTH);
        north.add(lendCard, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(loansCard, BorderLayout.CENTER);
    }

    private static void put(JPanel grid, int x, int y, JComponent part) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(5, 0, 5, 14);
        c.fill = x == 1 ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        c.weightx = x == 2 ? 1 : 0;
        grid.add(part, c);
    }

    @Override
    void refresh() {
        model.setRows(library.getActiveLoans());
        showBorrower();
    }

    private void showBorrower() {
        String id = borrowerId.getText().trim();
        Borrower borrower = id.isEmpty() ? null : library.findBorrower(id);
        if (id.isEmpty()) {
            borrowerInfo.setForeground(Theme.MUTED);
            borrowerInfo.setText(" ");
        } else if (borrower == null) {
            borrowerInfo.setForeground(Theme.RED);
            borrowerInfo.setText("No borrower with this ID");
        } else {
            borrowerInfo.setForeground(Theme.GREEN);
            borrowerInfo.setText(borrower.getName() + "  \u00b7  " + borrower.getRole() + "  \u00b7  "
                    + library.getBooksOut(borrower) + " of " + borrower.getMaxBooks() + " books out");
            days.setValue(borrower.getLoanDays());
        }
        showDueDate();
    }

    private void showDueDate() {
        dueLabel.setText("   due " + Dates.format(library.today().plusDays((Integer) days.getValue())));
    }

    private void lend() {
        Loan[] loan = new Loan[1];
        if (attempt(() -> loan[0] = library.borrow(borrowerId.getText(), title.getText(), (Integer) days.getValue()))) {
            Theme.ok(message, "Lent \u201c" + loan[0].getTitle() + "\u201d to " + loan[0].getBorrowerName()
                    + ". Due " + Dates.format(loan[0].getDueOn()) + ".");
            title.setText("");
            refresh();
        }
    }

    private void recordReturn() {
        Loan loan = model.getRow(table.getSelectedRow());
        if (loan == null) {
            Theme.fail(message, "Select a loan in the list first.");
            return;
        }
        LocalDate today = library.today();
        double fine = loan.getFine(today);
        String question = "Return \u201c" + loan.getTitle() + "\u201d from " + loan.getBorrowerName() + "?\n\n"
                + (fine > 0 ? "It is " + loan.getDaysOverdue(today) + " days late. Fine to collect: " + Dates.money(fine) + "."
                            : "It is on time. No fine.");
        if (!Theme.confirm(this, "Record return", question)) {
            return;
        }
        double[] paid = new double[1];
        if (attempt(() -> paid[0] = library.returnLoan(loan.getId()))) {
            Theme.ok(message, "Returned \u201c" + loan.getTitle() + "\u201d. "
                    + (paid[0] > 0 ? "Fine collected: " + Dates.money(paid[0]) + "." : "No fine."));
            refresh();
        }
    }
}
