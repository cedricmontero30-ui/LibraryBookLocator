package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

import librarybooklocator.model.Book;
import librarybooklocator.service.Library;

final class CatalogPanel extends LibraryPanel {

    private static final long serialVersionUID = 1L;
    private static final String ALL = "All categories";

    private final JComboBox<String> category = new JComboBox<>();
    private final JCheckBox availableOnly = new JCheckBox("Available only");
    private final JLabel count = Theme.muted(" ");
    private final BookTableModel model = new BookTableModel();
    private final JTable table = new JTable(model);
    private boolean loading;

    CatalogPanel(Library library, Consumer<String> openInSearch) {
        super(library);
        Theme.styleTable(table);
        model.paintRedWhen(table, book -> !book.isAvailable());
        table.getColumnModel().getColumn(0).setPreferredWidth(260);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Book book = model.getRow(table.getSelectedRow());
                if (e.getClickCount() == 2 && book != null) {
                    openInSearch.accept(book.getTitle());
                }
            }
        });
        category.addActionListener(e -> {
            if (!loading) {
                reload();
            }
        });
        availableOnly.setOpaque(false);
        availableOnly.addActionListener(e -> reload());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel left = new JPanel(new BorderLayout(0, 2));
        left.setOpaque(false);
        left.add(Theme.title("Catalog A\u2013Z"), BorderLayout.NORTH);
        left.add(Theme.muted("Listed by an in-order traversal of the tree. Double-click a title to open it in Search books. "
                + "Red rows have no copy on the shelf."), BorderLayout.SOUTH);
        top.add(left, BorderLayout.WEST);

        JPanel filters = Theme.row(new JLabel("Category"), category, availableOnly, count);
        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(filters, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(scroll(table), BorderLayout.CENTER);
    }

    @Override
    void refresh() {
        loading = true;
        Object chosen = category.getSelectedItem();
        category.removeAllItems();
        category.addItem(ALL);
        for (String name : library.categories()) {
            category.addItem(name);
        }
        category.setSelectedItem(chosen == null ? ALL : chosen);
        if (category.getSelectedIndex() < 0) {
            category.setSelectedIndex(0);
        }
        loading = false;
        reload();
    }

    private void reload() {
        String chosen = (String) category.getSelectedItem();
        List<Book> all = library.catalog();
        List<Book> shown = new ArrayList<>();
        for (Book book : all) {
            boolean categoryOk = chosen == null || ALL.equals(chosen) || book.getCategory().equals(chosen);
            if (categoryOk && (!availableOnly.isSelected() || book.isAvailable())) {
                shown.add(book);
            }
        }
        model.setRows(shown);
        count.setText("   " + shown.size() + (shown.size() == 1 ? " title" : " titles") + " shown  \u00b7  "
                + all.size() + " in the catalog");
    }
}
