package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

import librarybooklocator.bst.SearchResult;
import librarybooklocator.model.Book;
import librarybooklocator.service.Dates;
import librarybooklocator.service.Library;

final class SearchPanel extends LibraryPanel {

    private static final long serialVersionUID = 1L;
    private final HintField field = new HintField("Type a book title, for example Philippine History", 34);
    private final JPanel result = Theme.card();
    {
        result.setBorder(Theme.cardBorder(14));
    }
    private String lastSearch;

    SearchPanel(Library library) {
        super(library);

        JButton search = Theme.primary("Search");
        JButton clear = Theme.secondary("Clear");
        field.setFont(Theme.font(Font.PLAIN, 16));
        field.addActionListener(e -> searchFor(field.getText()));
        search.addActionListener(e -> searchFor(field.getText()));
        clear.addActionListener(e -> clear());
        AutoComplete.attach(field, library, this::searchFor);

        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.add(field, BorderLayout.CENTER);
        bar.add(Theme.row(search, clear), BorderLayout.EAST);

        JPanel top = Theme.card();
        top.setBorder(Theme.cardBorder(14));
        top.add(bar, BorderLayout.CENTER);
        top.add(Theme.muted("Suggestions appear as you type. Capital letters and extra spaces do not matter."),
                BorderLayout.SOUTH);

        JPanel middle = new JPanel(new BorderLayout(0, 14));
        middle.setOpaque(false);
        middle.add(result, BorderLayout.NORTH);

        add(top, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);
        showIntro();
    }

    @Override
    void refresh() {
        if (lastSearch == null) {
            showIntro();
        } else {
            searchFor(lastSearch);
        }
    }

    void searchFor(String text) {
        String title = text == null ? "" : text.trim();
        if (title.isEmpty()) {
            clear();
            return;
        }
        if (!field.getText().equals(title)) {
            field.setText(title);
        }
        lastSearch = title;
        SearchResult found = library.search(title);
        if (found.isFound()) {
            showFound(found);
        } else {
            showNotFound(title, found);
        }
    }

    private void clear() {
        lastSearch = null;
        field.setText("");
        showIntro();
        field.requestFocusInWindow();
    }

    private void showIntro() {
        result.removeAll();
        result.add(wrapText("Search for a title to see its shelf location and whether a copy is on the "
                + "shelf. The catalog has " + library.getTitleCount() + " titles, and any search needs at most "
                + library.getTreeHeight() + " comparisons.", Theme.MUTED), BorderLayout.CENTER);
        result.revalidate();
        result.repaint();
    }

    private void showFound(SearchResult found) {
        Book book = found.getBook();
        result.removeAll();

        String by = book.getAuthor().isEmpty() ? book.getCategory() : "by " + book.getAuthor() + "  \u00b7  " + book.getCategory();
        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.setOpaque(false);
        heading.add(Theme.title(book.getTitle()), BorderLayout.NORTH);
        heading.add(Theme.muted(by), BorderLayout.CENTER);

        LocalDate next = library.nextDueDate(book);
        String status = book.isAvailable() ? "Available"
                : next == null ? "Borrowed" : "Due back " + Dates.formatShort(next);
        JPanel facts = new JPanel(new GridLayout(1, 3, 10, 0));
        facts.setOpaque(false);
        facts.add(fact("SHELF", book.getShelf(), Theme.BLUE, 26));
        facts.add(fact("ON THE SHELF", book.getAvailable() + " of " + book.getCopies(), Theme.TEXT, 20));
        facts.add(fact("STATUS", status, book.isAvailable() ? Theme.GREEN : Theme.RED, 17));

        JPanel head = new JPanel(new BorderLayout(16, 0));
        head.setOpaque(false);
        head.add(heading, BorderLayout.CENTER);
        head.add(facts, BorderLayout.EAST);

        result.add(head, BorderLayout.NORTH);
        result.add(pathText(found, book.getTitle()), BorderLayout.CENTER);
        result.revalidate();
        result.repaint();
    }

    private void showNotFound(String title, SearchResult found) {
        result.removeAll();
        JLabel heading = Theme.title("No book titled \u201c" + title + "\u201d");
        heading.setForeground(Theme.RED);
        result.add(heading, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        List<Book> close = library.didYouMean(title);
        if (close.isEmpty()) {
            body.add(Theme.muted("Check the spelling, or look through the Catalog A\u2013Z."), BorderLayout.NORTH);
        } else {
            JPanel line = Theme.row(new JLabel("Did you mean:"));
            for (Book book : close) {
                JButton link = Theme.link(book.getTitle());
                link.addActionListener(e -> searchFor(book.getTitle()));
                line.add(link);
            }
            body.add(line, BorderLayout.NORTH);
        }
        body.add(pathText(found, title), BorderLayout.CENTER);
        result.add(body, BorderLayout.CENTER);
        result.revalidate();
        result.repaint();
    }

    private JComponent pathText(SearchResult found, String title) {
        int linear = library.linearComparisons(title);
        String text = "BST search: " + found.getComparisons()
                + (found.getComparisons() == 1 ? " comparison" : " comparisons") + "  \u2014  "
                + found.describePath() + ".";
        String extra = found.isFound()
                ? "Checking a plain list one title at a time would take " + linear + "."
                : "The search reached an empty link in the tree, so the title is not in the catalog. "
                  + "A plain list would have to check all " + linear + " titles to know that.";
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(new Color(0xF4F7FC));
        box.setBorder(new EmptyBorder(10, 12, 10, 12));
        JTextArea main = wrapText(text, Theme.TEXT, box.getBackground());
        main.setFont(Theme.font(Font.BOLD, 14));
        box.add(main);
        box.add(Box.createVerticalStrut(4));
        box.add(wrapText(extra, Theme.MUTED, box.getBackground()));
        return box;
    }

    private static JPanel fact(String label, String value, Color color, int size) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setBackground(new Color(0xF4F7FC));
        panel.setBorder(new EmptyBorder(8, 14, 8, 14));
        panel.setPreferredSize(new java.awt.Dimension(150, 62));
        JLabel top = new JLabel(label);
        top.setFont(Theme.font(Font.BOLD, 11));
        top.setForeground(Theme.MUTED);
        JLabel big = new JLabel(value);
        big.setFont(Theme.font(Font.BOLD, size));
        big.setForeground(color);
        panel.add(top, BorderLayout.NORTH);
        panel.add(big, BorderLayout.CENTER);
        return panel;
    }

    static JTextArea wrapText(String text, Color color) {
        return wrapText(text, color, new Color(0, 0, 0, 0));
    }

    static JTextArea wrapText(String text, Color color, Color background) {
        JTextArea area = new JTextArea(text);
        area.setBackground(background);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setForeground(color);
        area.setFont(Theme.font(Font.PLAIN, 14));
        return area;
    }
}
