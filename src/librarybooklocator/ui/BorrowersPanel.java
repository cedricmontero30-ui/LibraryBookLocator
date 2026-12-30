package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import librarybooklocator.model.Borrower;
import librarybooklocator.model.Faculty;
import librarybooklocator.service.Library;

final class BorrowersPanel extends LibraryPanel {

    private static final long serialVersionUID = 1L;
    private final HintField filter = new HintField("Filter by name or ID", 18);
    private final JComboBox<String> type = new JComboBox<>(new String[] {"Everyone", "Students", "Faculty"});
    private final JLabel message = Theme.message();
    private final RowTableModel<Borrower> model;
    private final JTable table;

    BorrowersPanel(Library library) {
        super(library);
        model = new RowTableModel<Borrower>("ID", "Name", "Type", "Course / department", "Books out", "Account") {
            private static final long serialVersionUID = 1L;

            @Override
            protected Object value(Borrower b, int column) {
                switch (column) {
                    case 0:
                        return b.getId();
                    case 1:
                        return b.getName();
                    case 2:
                        return b.getRole();
                    case 3:
                        return b.getGroup().isEmpty() ? "\u2014" : b.getGroup();
                    case 4:
                        return library.getBooksOut(b) + " of " + b.getMaxBooks();
                    default:
                        return b.hasPassword() ? "Active" : "No password yet";
                }
            }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        model.paintRedWhen(table, b -> false);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    edit();
                }
            }
        });
        filter.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
        type.addActionListener(e -> refresh());

        JButton addStudent = Theme.primary("Add student");
        JButton addFaculty = Theme.primary("Add faculty");
        JButton edit = Theme.secondary("Edit");
        JButton remove = Theme.danger("Remove");
        JButton reset = Theme.secondary("Reset password");
        addStudent.addActionListener(e -> add(false));
        addFaculty.addActionListener(e -> add(true));
        edit.addActionListener(e -> edit());
        remove.addActionListener(e -> remove());
        reset.addActionListener(e -> resetPassword());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(Theme.row(addStudent, addFaculty, edit, remove, reset), BorderLayout.WEST);
        bar.add(Theme.row(type, filter), BorderLayout.EAST);

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(Theme.title("Borrowers"), BorderLayout.NORTH);
        north.add(bar, BorderLayout.CENTER);
        north.add(message, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(scroll(table), BorderLayout.CENTER);
    }

    @Override
    void refresh() {
        String text = filter.getText().trim().toLowerCase();
        String kind = (String) type.getSelectedItem();
        List<Borrower> shown = new ArrayList<>();
        for (Borrower b : library.getBorrowers()) {
            boolean kindOk = "Everyone".equals(kind)
                    || ("Faculty".equals(kind) == (b instanceof Faculty));
            boolean textOk = text.isEmpty() || b.getName().toLowerCase().contains(text)
                    || b.getId().toLowerCase().contains(text);
            if (kindOk && textOk) {
                shown.add(b);
            }
        }
        model.setRows(shown);
    }

    private Borrower selected() {
        Borrower b = model.getRow(table.getSelectedRow());
        if (b == null) {
            Theme.fail(message, "Select a borrower in the list first.");
        }
        return b;
    }

    private void add(boolean faculty) {
        Borrower[] added = new Borrower[1];
        if (BorrowerDialog.show(this, faculty, null,
                (id, name, group) -> added[0] = library.addBorrower(faculty, id, name, group))) {
            refresh();
            Theme.ok(message, "Added " + added[0].getName() + " (" + added[0].getRole().toLowerCase() + " "
                    + added[0].getId() + "). They can now create their password on the sign-in screen.");
        }
    }

    private void edit() {
        Borrower b = selected();
        if (b != null && BorrowerDialog.show(this, b instanceof Faculty, b,
                (id, name, group) -> library.updateBorrower(b.getId(), name, group))) {
            refresh();
            Theme.ok(message, "Saved " + b.getName() + ".");
        }
    }

    private void remove() {
        Borrower b = selected();
        if (b != null && Theme.confirm(this, "Remove borrower", "Remove " + b.getName() + " (" + b.getId() + ")?")
                && attempt(() -> library.deleteBorrower(b.getId()))) {
            refresh();
            Theme.ok(message, "Removed " + b.getName() + ".");
        }
    }

    private void resetPassword() {
        Borrower b = selected();
        if (b != null && Theme.confirm(this, "Reset password", "Clear the password of " + b.getName()
                + "?\n\nThey will set a new one with \u201cCreate an account\u201d on the sign-in screen.")
                && attempt(() -> library.resetPassword(b.getId()))) {
            refresh();
            Theme.ok(message, b.getName() + " can now set a new password with \u201cCreate an account\u201d.");
        }
    }
}
