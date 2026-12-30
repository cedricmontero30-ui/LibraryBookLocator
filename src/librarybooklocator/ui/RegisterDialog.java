package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import librarybooklocator.model.Borrower;
import librarybooklocator.service.Library;
import librarybooklocator.service.LibraryException;

final class RegisterDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private final Library library;
    private final boolean faculty;
    private final JTextField id;
    private final JTextField name = new JTextField(24);
    private final JTextField group;
    private final JPasswordField password = new JPasswordField(24);
    private final JPasswordField confirm = new JPasswordField(24);
    private final JLabel message = Theme.message();
    private Borrower created;

    private RegisterDialog(Window owner, Library library, String role) {
        super(owner, "Create a " + role.toLowerCase() + " account", ModalityType.APPLICATION_MODAL);
        this.library = library;
        this.faculty = "Faculty".equals(role);
        id = new HintField(faculty ? "As printed on your faculty ID" : "e.g. 25-00123", 24);
        group = new HintField(faculty ? "e.g. Computer Science" : "e.g. BSCS 1", 24);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(22, 26, 18, 26));
        root.add(Theme.heading("Create a " + role.toLowerCase() + " account"), BorderLayout.NORTH);

        Form form = new Form();
        form.field(role + " ID", id);
        form.field("Full name", name);
        form.field(faculty ? "Department" : "Course and year", group);
        form.field("Password (at least 6 characters)", password);
        form.field("Confirm password", confirm);
        form.line(message, 12);
        root.add(form, BorderLayout.CENTER);

        JButton create = Theme.primary("Create account");
        JButton cancel = Theme.secondary("Cancel");
        create.addActionListener(e -> create());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(create);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(create);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    static Borrower show(Window owner, Library library, String role) {
        RegisterDialog dialog = new RegisterDialog(owner, library, role);
        dialog.setVisible(true);
        return dialog.created;
    }

    private void create() {
        String pass = new String(password.getPassword());
        String again = new String(confirm.getPassword());
        try {
            created = faculty
                    ? library.registerFaculty(id.getText(), name.getText(), group.getText(), pass, again)
                    : library.registerStudent(id.getText(), name.getText(), group.getText(), pass, again);
            dispose();
        } catch (LibraryException e) {
            Theme.fail(message, "<html><div style='width:230px'>" + Theme.html(e.getMessage()) + "</div></html>");
            pack();
        }
    }
}
