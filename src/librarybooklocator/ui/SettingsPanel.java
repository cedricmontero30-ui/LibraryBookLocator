package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import librarybooklocator.model.BorrowingRules;
import librarybooklocator.service.Library;

final class SettingsPanel extends LibraryPanel {

    private static final long serialVersionUID = 1L;
    private final JSpinner studentDays = spinner(7, 1, 365, 1);
    private final JSpinner studentMax = spinner(3, 1, 50, 1);
    private final JSpinner studentFine = money();
    private final JSpinner facultyDays = spinner(30, 1, 365, 1);
    private final JSpinner facultyMax = spinner(10, 1, 50, 1);
    private final JSpinner facultyFine = money();
    private final JLabel rulesMessage = Theme.message();
    private final JPasswordField current = new JPasswordField(18);
    private final JPasswordField newPassword = new JPasswordField(18);
    private final JPasswordField confirm = new JPasswordField(18);
    private final JLabel passwordMessage = Theme.message();
    private final JLabel dataFile = Theme.muted(" ");

    SettingsPanel(Library library) {
        super(library);

        JPanel rules = Theme.card();
        rules.add(Theme.heading("Borrowing rules"), BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        put(grid, 1, 0, bold("Students"));
        put(grid, 2, 0, bold("Faculty"));
        put(grid, 0, 1, new JLabel("Loan period (days)"));
        put(grid, 1, 1, studentDays);
        put(grid, 2, 1, facultyDays);
        put(grid, 0, 2, new JLabel("Most books at a time"));
        put(grid, 1, 2, studentMax);
        put(grid, 2, 2, facultyMax);
        put(grid, 0, 3, new JLabel("Fine per day late (\u20b1)"));
        put(grid, 1, 3, studentFine);
        put(grid, 2, 3, facultyFine);
        JButton saveRules = Theme.primary("Save rules");
        saveRules.addActionListener(e -> saveRules());
        JPanel rulesBottom = new JPanel(new BorderLayout(0, 8));
        rulesBottom.setOpaque(false);
        rulesBottom.add(SearchPanel.wrapText("New loans use these rules. Books already out keep their due date and fine.",
                Theme.MUTED, Theme.CARD), BorderLayout.NORTH);
        rulesBottom.add(Theme.row(saveRules, rulesMessage), BorderLayout.SOUTH);
        rules.add(grid, BorderLayout.CENTER);
        rules.add(rulesBottom, BorderLayout.SOUTH);

        JPanel password = Theme.card();
        password.add(Theme.heading("Librarian password"), BorderLayout.NORTH);
        Form form = new Form();
        form.field("Current password", current);
        form.field("New password (at least 6 characters)", newPassword);
        form.field("Confirm new password", confirm);
        JButton change = Theme.primary("Change password");
        change.addActionListener(e -> changePassword());
        form.line(Theme.row(change, passwordMessage), 14);
        password.add(form, BorderLayout.CENTER);

        JPanel data = Theme.card();
        data.add(Theme.heading("Database"), BorderLayout.NORTH);
        JPanel dataText = new JPanel(new BorderLayout(0, 6));
        dataText.setOpaque(false);
        dataText.add(dataFile, BorderLayout.NORTH);
        dataText.add(SearchPanel.wrapText("SQLite database. Every change is saved right away with INSERT, "
                + "UPDATE or DELETE. The tree_order column keeps each book's pre-order position, so the tree has "
                + "the same shape when the app starts again. Passwords are stored only as salted hashes.",
                Theme.MUTED, Theme.CARD), BorderLayout.CENTER);
        data.add(dataText, BorderLayout.CENTER);

        JPanel columns = new JPanel(new GridLayout(1, 2, 14, 0));
        columns.setOpaque(false);
        JPanel left = new JPanel(new BorderLayout(0, 14));
        left.setOpaque(false);
        left.add(rules, BorderLayout.NORTH);
        left.add(data, BorderLayout.CENTER);
        JPanel leftTop = new JPanel(new BorderLayout());
        leftTop.setOpaque(false);
        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(password, BorderLayout.NORTH);
        leftTop.add(left, BorderLayout.NORTH);
        columns.add(leftTop);
        columns.add(right);

        add(Theme.title("Settings"), BorderLayout.NORTH);
        add(columns, BorderLayout.CENTER);
    }

    private static JLabel bold(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 13));
        return label;
    }

    private static JSpinner spinner(int value, int min, int max, int step) {
        return new JSpinner(new SpinnerNumberModel(value, min, max, step));
    }

    private static JSpinner money() {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 1000.0, 0.5));
        spinner.setEditor(new JSpinner.NumberEditor(spinner, "0.00"));
        return spinner;
    }

    private static void put(JPanel grid, int x, int y, JComponent part) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.anchor = GridBagConstraints.WEST;
        c.fill = x == 0 ? GridBagConstraints.NONE : GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 14);
        c.weightx = x == 0 ? 0 : 1;
        grid.add(part, c);
    }

    @Override
    void refresh() {
        show(library.getStudentRules(), studentDays, studentMax, studentFine);
        show(library.getFacultyRules(), facultyDays, facultyMax, facultyFine);
        dataFile.setText(library.getDatabaseFile().toString());
    }

    private static void show(BorrowingRules rules, JSpinner days, JSpinner max, JSpinner fine) {
        days.setValue(rules.getLoanDays());
        max.setValue(rules.getMaxBooks());
        fine.setValue(rules.getFinePerDay());
    }

    private void saveRules() {
        try {
            for (JSpinner s : new JSpinner[] {studentDays, studentMax, studentFine, facultyDays, facultyMax, facultyFine}) {
                s.commitEdit();
            }
        } catch (java.text.ParseException e) {
            Theme.fail(rulesMessage, "Check the numbers.");
            return;
        }
        if (attempt(() -> library.updateRules((Integer) studentDays.getValue(), (Integer) studentMax.getValue(),
                ((Number) studentFine.getValue()).doubleValue(), (Integer) facultyDays.getValue(),
                (Integer) facultyMax.getValue(), ((Number) facultyFine.getValue()).doubleValue()))) {
            Theme.ok(rulesMessage, "Rules saved.");
        }
    }

    private void changePassword() {
        String now = new String(current.getPassword());
        String next = new String(newPassword.getPassword());
        String again = new String(confirm.getPassword());
        if (attempt(() -> library.changeLibrarianPassword(now, next, again))) {
            current.setText("");
            newPassword.setText("");
            confirm.setText("");
            Theme.ok(passwordMessage, "Password changed.");
        }
    }
}
