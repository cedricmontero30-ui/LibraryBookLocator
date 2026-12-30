package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

import librarybooklocator.model.Loan;
import librarybooklocator.service.Dates;
import librarybooklocator.service.Library;

final class DashboardPanel extends LibraryPanel {

    private static final long serialVersionUID = 1L;
    private final Runnable openSettings;
    private final JPanel warning = new JPanel(new BorderLayout(10, 0));
    private final JPanel metrics = new JPanel(new GridLayout(1, 6, 12, 0));
    private final JPanel activity = new JPanel();
    private final JLabel overdueTitle = Theme.heading("Overdue books");
    private final RowTableModel<Loan> overdue;

    DashboardPanel(Library library, Runnable openSettings) {
        super(library);
        this.openSettings = openSettings;
        overdue = new RowTableModel<Loan>("Borrower", "Title", "Days late", "Fine so far") {
            private static final long serialVersionUID = 1L;

            @Override
            protected Object value(Loan loan, int column) {
                LocalDate today = library.today();
                switch (column) {
                    case 0:
                        return loan.getBorrowerName();
                    case 1:
                        return loan.getTitle();
                    case 2:
                        return String.valueOf(loan.getDaysOverdue(today));
                    default:
                        return Dates.money(loan.getFine(today));
                }
            }
        };
        JTable table = new JTable(overdue);
        Theme.styleTable(table);
        overdue.paintRedWhen(table, loan -> true);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);

        warning.setBackground(Theme.AMBER_BG);
        warning.setBorder(new EmptyBorder(10, 14, 10, 10));
        metrics.setOpaque(false);
        activity.setLayout(new BoxLayout(activity, BoxLayout.Y_AXIS));
        activity.setOpaque(false);

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(Theme.title("Dashboard"), BorderLayout.NORTH);
        north.add(warning, BorderLayout.CENTER);
        north.add(metrics, BorderLayout.SOUTH);

        JPanel overdueCard = Theme.card();
        overdueCard.add(overdueTitle, BorderLayout.NORTH);
        overdueCard.add(scroll(table), BorderLayout.CENTER);

        JPanel activityCard = Theme.card();
        activityCard.setPreferredSize(new Dimension(360, 0));
        activityCard.add(Theme.heading("Recent activity"), BorderLayout.NORTH);
        activityCard.add(activity, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(14, 0));
        center.setOpaque(false);
        center.add(overdueCard, BorderLayout.CENTER);
        center.add(activityCard, BorderLayout.EAST);

        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    @Override
    void refresh() {
        warning.removeAll();
        boolean defaultPassword = library.getLibrarian().usesDefaultPassword();
        warning.setVisible(defaultPassword);
        if (defaultPassword) {
            JLabel text = new JLabel("You are still using the default librarian password. Change it so students cannot sign in as the librarian.");
            text.setForeground(new Color(0x7A4B00));
            JButton change = Theme.secondary("Change password");
            change.addActionListener(e -> openSettings.run());
            warning.add(text, BorderLayout.CENTER);
            warning.add(change, BorderLayout.EAST);
        }

        List<Loan> late = library.getOverdueLoans();
        int onLoan = library.getActiveLoans().size();
        metrics.removeAll();
        metrics.add(metric("Titles", String.valueOf(library.getTitleCount()), "in the tree", Theme.TEXT));
        metrics.add(metric("Copies on shelf", String.valueOf(library.getCopiesOnShelf()), "ready to lend", Theme.GREEN));
        metrics.add(metric("On loan", String.valueOf(onLoan), onLoan == 1 ? "book out" : "books out", Theme.BLUE));
        metrics.add(metric("Overdue", String.valueOf(late.size()), "past the due date", late.isEmpty() ? Theme.TEXT : Theme.RED));
        metrics.add(metric("Borrowers", String.valueOf(library.getBorrowers().size()),
                "<html>" + library.countBorrowers("Student") + " students<br>" + library.countBorrowers("Faculty") + " faculty</html>", Theme.TEXT));
        metrics.add(metric("Tree height", String.valueOf(library.getTreeHeight()),
                "best possible: " + library.getBestHeight(),
                library.getTreeHeight() > library.getBestHeight() ? Theme.RED : Theme.TEXT));

        overdue.setRows(late);
        overdueTitle.setText(late.isEmpty() ? "Overdue books \u2014 none" : "Overdue books (" + late.size() + ")");

        activity.removeAll();
        List<String> lines = library.getRecentActivity(10);
        if (lines.isEmpty()) {
            activity.add(Theme.muted("No borrowing yet."));
        }
        for (String line : lines) {
            JLabel label = new JLabel("<html><div style='width:205px'>" + Theme.html(line) + "</div></html>");
            label.setBorder(new EmptyBorder(5, 0, 5, 0));
            activity.add(label);
        }
        revalidate();
        repaint();
    }

    private static JPanel metric(String label, String value, String note, Color color) {
        JPanel card = Theme.card();
        card.setBorder(Theme.cardBorder(12));
        JLabel top = new JLabel(label.toUpperCase());
        top.setFont(Theme.font(Font.BOLD, 11));
        top.setForeground(Theme.MUTED);
        JLabel big = new JLabel(value);
        big.setFont(Theme.font(Font.BOLD, 28));
        big.setForeground(color);
        JLabel small = Theme.muted(note);
        small.setFont(Theme.font(Font.PLAIN, 12));
        card.add(top, BorderLayout.NORTH);
        card.add(big, BorderLayout.CENTER);
        card.add(small, BorderLayout.SOUTH);
        return card;
    }
}
