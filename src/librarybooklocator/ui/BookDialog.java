package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import librarybooklocator.model.Book;
import librarybooklocator.service.LibraryException;

final class BookDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    interface Saver {
        void save(String title, String author, String category, String shelf, int copies) throws LibraryException;
    }

    private final JTextField title = new JTextField(28);
    private final JTextField author = new JTextField(28);
    private final JComboBox<String> category = new JComboBox<>();
    private final JTextField shelf = new HintField("e.g. B-4", 10);
    private final JSpinner copies;
    private final JLabel message = Theme.message();
    private final Saver saver;
    private boolean saved;

    private BookDialog(Component parent, String heading, Book book, List<String> categories, Saver saver) {
        super(SwingUtilities.getWindowAncestor(parent), heading, ModalityType.APPLICATION_MODAL);
        this.saver = saver;
        int minimum = book == null ? 1 : Math.max(1, book.getOnLoan());
        copies = new JSpinner(new SpinnerNumberModel(book == null ? 1 : book.getCopies(), minimum, 999, 1));
        category.setEditable(true);
        for (String name : categories) {
            category.addItem(name);
        }
        if (book != null) {
            title.setText(book.getTitle());
            author.setText(book.getAuthor());
            category.setSelectedItem(book.getCategory());
            shelf.setText(book.getShelf());
        } else {
            category.setSelectedItem("");
        }

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(22, 26, 18, 26));
        root.add(Theme.heading(heading), BorderLayout.NORTH);

        Form form = new Form();
        form.field("Title", title);
        form.field("Author (optional)", author);
        form.field("Category", category);
        form.field("Shelf location", shelf);
        form.field(book != null && book.getOnLoan() > 0
                ? "Copies (at least " + minimum + ", the number on loan)" : "Number of copies", copies);
        form.line(message, 12);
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

    static boolean show(Component parent, String heading, Book book, List<String> categories, Saver saver) {
        BookDialog dialog = new BookDialog(parent, heading, book, categories, saver);
        dialog.setVisible(true);
        return dialog.saved;
    }

    private void save() {
        try {
            copies.commitEdit();
        } catch (java.text.ParseException e) {
            Theme.fail(message, "Enter a whole number of copies.");
            return;
        }
        Object chosen = category.getEditor().getItem();
        try {
            saver.save(title.getText(), author.getText(), chosen == null ? "" : chosen.toString(),
                    shelf.getText(), (Integer) copies.getValue());
            saved = true;
            dispose();
        } catch (LibraryException e) {
            Theme.fail(message, "<html><div style='width:240px'>" + Theme.html(e.getMessage()) + "</div></html>");
            pack();
        }
    }
}
