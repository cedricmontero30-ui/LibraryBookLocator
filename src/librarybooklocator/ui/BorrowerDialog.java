package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import librarybooklocator.model.Borrower;
import librarybooklocator.service.LibraryException;

final class BorrowerDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    interface Saver {
        void save(String id, String name, String group) throws LibraryException;
    }

    private final JTextField id;
    private final JTextField name = new JTextField(26);
    private final JTextField group;
    private final JLabel message = Theme.message();
    private final Saver saver;
    private boolean saved;

    private BorrowerDialog(Component parent, boolean faculty, Borrower borrower, Saver saver) {
        super(SwingUtilities.getWindowAncestor(parent),
                (borrower == null ? "Add " : "Edit ") + (faculty ? "faculty member" : "student"),
                ModalityType.APPLICATION_MODAL);
        this.saver = saver;
        id = new HintField(faculty ? "Faculty ID number" : "e.g. 25-00123", 26);
        group = new HintField(faculty ? "e.g. Computer Science" : "e.g. BSCS 1", 26);
        if (borrower != null) {
            id.setText(borrower.getId());
            id.setEnabled(false);
            name.setText(borrower.getName());
            group.setText(borrower.getGroup());
        }

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(22, 26, 18, 26));
        root.add(Theme.heading(getTitle()), BorderLayout.NORTH);
        Form form = new Form();
        form.field(faculty ? "Faculty ID" : "Student ID", id);
        form.field("Full name", name);
        form.field(faculty ? "Department" : "Course and year", group);
        if (borrower == null) {
            form.line(Theme.muted("They set their own password with \u201cCreate an account\u201d on the sign-in screen."), 12);
        }
        form.line(message, 8);
        root.add(form, BorderLayout.CENTER);

        JButton save = Theme.primary("Save");
        JButton cancel = Theme.secondary("Cancel");
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(save);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(save);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    static boolean show(Component parent, boolean faculty, Borrower borrower, Saver saver) {
        BorrowerDialog dialog = new BorrowerDialog(parent, faculty, borrower, saver);
        dialog.setVisible(true);
        return dialog.saved;
    }

    private void save() {
        try {
            saver.save(id.getText(), name.getText(), group.getText());
            saved = true;
            dispose();
        } catch (LibraryException e) {
            Theme.fail(message, "<html><div style='width:240px'>" + Theme.html(e.getMessage()) + "</div></html>");
            pack();
        }
    }
}
