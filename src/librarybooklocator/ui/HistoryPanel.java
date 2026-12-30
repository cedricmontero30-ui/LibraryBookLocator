package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

import librarybooklocator.model.Loan;
import librarybooklocator.service.Dates;
import librarybooklocator.service.Library;

final class HistoryPanel extends LibraryPanel {

    private static final long serialVersionUID = 1L;
    private final JComboBox<String> filter = new JComboBox<>(new String[] {"All loans", "On loan", "Overdue", "Returned"});
    private final JLabel count = Theme.muted(" ");
    private final RowTableModel<Loan> model;
    private final JTable table;

    HistoryPanel(Library library) {
        super(library);
        model = new RowTableModel<Loan>("Title", "Borrower", "ID", "Type", "Borrowed", "Due", "Returned", "Status", "Fine") {
            private static final long serialVersionUID = 1L;

            @Override
            protected Object value(Loan loan, int column) {
                return cell(loan, column, library.today());
            }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        model.paintRedWhen(table, loan -> loan.isOverdue(library.today()));
        table.getColumnModel().getColumn(0).setPreferredWidth(200);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        filter.addActionListener(e -> refresh());
        JButton export = Theme.secondary("Export CSV");
        export.addActionListener(e -> export());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(Theme.row(new JLabel("Show"), filter, count), BorderLayout.WEST);
        bar.add(export, BorderLayout.EAST);
        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(Theme.title("Loan history"), BorderLayout.NORTH);
        north.add(bar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(scroll(table), BorderLayout.CENTER);
    }

    private static String cell(Loan loan, int column, LocalDate today) {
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
                return Dates.format(loan.getBorrowedOn());
            case 5:
                return Dates.format(loan.getDueOn());
            case 6:
                return loan.isReturned() ? Dates.format(loan.getReturnedOn()) : "\u2014";
            case 7:
                return loan.getState(today);
            default:
                double fine = loan.isReturned() ? loan.getFinePaid() : loan.getFine(today);
                return fine > 0 ? Dates.money(fine) + (loan.isReturned() ? " paid" : " so far") : "\u2014";
        }
    }

    @Override
    void refresh() {
        List<Loan> loans = library.getHistory((String) filter.getSelectedItem());
        model.setRows(loans);
        count.setText("   " + loans.size() + (loans.size() == 1 ? " loan" : " loans"));
    }

    private void export() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("loan_history.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        LocalDate today = library.today();
        try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8.name())) {
            out.print('\uFEFF');
            for (int c = 0; c < model.getColumnCount(); c++) {
                out.print((c > 0 ? "," : "") + csv(model.getColumnName(c)));
            }
            out.println();
            for (Loan loan : model.getRows()) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    out.print((c > 0 ? "," : "") + csv(cell(loan, c, today)));
                }
                out.println();
            }
            Theme.info(this, "Saved " + model.getRowCount() + " loans to\n" + file.getAbsolutePath());
        } catch (IOException e) {
            Theme.error(this, "Could not save the file: " + e.getMessage());
        }
    }

    private static String csv(String value) {
        String text = "\u2014".equals(value) ? "" : value;
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
