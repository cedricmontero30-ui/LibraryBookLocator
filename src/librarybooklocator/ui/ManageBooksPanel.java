package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import librarybooklocator.bst.BookTree;
import librarybooklocator.model.Book;
import librarybooklocator.service.Library;

final class ManageBooksPanel extends LibraryPanel {

    private static final long serialVersionUID = 1L;
    private final BookTableModel model = new BookTableModel();
    private final JTable table = new JTable(model);
    private final HintField filter = new HintField("Filter by title", 18);
    private final JLabel message = Theme.message();
    private final JLabel height = Theme.muted(" ");

    ManageBooksPanel(Library library) {
        super(library);
        Theme.styleTable(table);
        model.paintRedWhen(table, book -> !book.isAvailable());
        table.getColumnModel().getColumn(0).setPreferredWidth(260);
        table.getSelectionModel().addListSelectionListener(e -> {
            Book book = selected();
            if (!e.getValueIsAdjusting() && book != null) {
                Theme.ok(message, "\u201c" + book.getTitle() + "\u201d is " + where(book) + ".");
            }
        });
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
                reload();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                reload();
            }
        });

        JButton add = Theme.primary("Add book");
        JButton edit = Theme.secondary("Edit");
        JButton remove = Theme.danger("Remove");
        JButton rebalance = Theme.secondary("Rebalance tree");
        add.addActionListener(e -> add());
        edit.addActionListener(e -> edit());
        remove.addActionListener(e -> remove());
        rebalance.addActionListener(e -> rebalance());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(Theme.row(add, edit, remove, rebalance), BorderLayout.WEST);
        bar.add(filter, BorderLayout.EAST);

        JPanel status = new JPanel(new BorderLayout(0, 4));
        status.setOpaque(false);
        status.add(message, BorderLayout.NORTH);
        status.add(height, BorderLayout.SOUTH);

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(Theme.title("Manage books"), BorderLayout.NORTH);
        north.add(bar, BorderLayout.CENTER);
        north.add(status, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(scroll(table), BorderLayout.CENTER);
    }

    @Override
    void refresh() {
        reload();
    }

    private void reload() {
        String text = filter.getText().trim().toLowerCase();
        List<Book> shown = new ArrayList<>();
        for (Book book : library.catalog()) {
            if (text.isEmpty() || book.getTitle().toLowerCase().contains(text)) {
                shown.add(book);
            }
        }
        model.setRows(shown);
        height.setText("Tree height: " + library.getTreeHeight() + " levels for " + library.getTitleCount()
                + " titles (best possible: " + library.getBestHeight() + ")");
    }

    private String where(Book book) {
        String place = library.placement(book);
        return place.startsWith("the ") ? place : "the " + place;
    }

    private Book selected() {
        return model.getRow(table.getSelectedRow());
    }

    private void add() {
        Book[] added = new Book[1];
        boolean saved = BookDialog.show(this, "Add a book", null, library.categories(),
                (title, author, category, shelf, copies) ->
                        added[0] = library.addBook(title, author, category, shelf, copies));
        if (saved) {
            reload();
            Theme.ok(message, "Added \u201c" + added[0].getTitle() + "\u201d. It is "
                    + where(added[0]) + ".");
        }
    }

    private void edit() {
        Book book = selected();
        if (book == null) {
            Theme.fail(message, "Select a book in the list first.");
            return;
        }
        boolean saved = BookDialog.show(this, "Edit book", book, library.categories(),
                (title, author, category, shelf, copies) ->
                        library.updateBook(book.getId(), title, author, category, shelf, copies));
        if (saved) {
            reload();
            Theme.ok(message, "Saved \u201c" + book.getTitle() + "\u201d.");
        }
    }

    private void remove() {
        Book book = selected();
        if (book == null) {
            Theme.fail(message, "Select a book in the list first.");
            return;
        }
        if (!Theme.confirm(this, "Remove book", "Remove \u201c" + book.getTitle() + "\u201d from the catalog?")) {
            return;
        }
        if (attempt(() -> library.deleteBook(book.getId()))) {
            refresh();
            Theme.ok(message, "Removed \u201c" + book.getTitle() + "\u201d. The tree was reconnected without it.");
        }
    }

    private void rebalance() {
        int[] heights = new int[2];
        if (attempt(() -> {
            int[] result = library.rebalance();
            heights[0] = result[0];
            heights[1] = result[1];
        })) {
            refresh();
            List<BookTree.Placed> layout = library.treeLayout();
            for (BookTree.Placed p : layout) {
                if (p.parent == null) {
                    Theme.ok(message, "Tree rebalanced: height " + heights[0] + " before, " + heights[1]
                            + " now. \u201c" + p.book.getTitle() + "\u201d, the middle title A\u2013Z, is the new root.");
                }
            }
        }
    }
}
