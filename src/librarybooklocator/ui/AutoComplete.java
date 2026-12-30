package librarybooklocator.ui;

import java.awt.Component;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JWindow;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import librarybooklocator.model.Book;
import librarybooklocator.service.Library;

final class AutoComplete {

    private final JTextField field;
    private final Library library;
    private final Consumer<String> onChoose;
    private final DefaultListModel<Book> items = new DefaultListModel<>();
    private final JList<Book> list = new JList<>(items);
    private final Timer delay;
    private JWindow popup;
    private boolean typingByProgram;

    private AutoComplete(JTextField field, Library library, Consumer<String> onChoose) {
        this.field = field;
        this.library = library;
        this.onChoose = onChoose;
        delay = new Timer(120, e -> update());
        delay.setRepeats(false);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFocusable(false);
        list.setFixedCellHeight(30);
        list.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                          boolean selected, boolean focus) {
                Book book = (Book) value;
                String typed = field.getText().trim().replaceAll("\\s+", " ");
                int bold = Math.min(typed.length(), book.getTitle().length());
                String text = "<html><b>" + Theme.html(book.getTitle().substring(0, bold)) + "</b>"
                        + Theme.html(book.getTitle().substring(bold))
                        + " <font color='#667085'>&nbsp;&middot; Shelf " + Theme.html(book.getShelf())
                        + "</font></html>";
                super.getListCellRendererComponent(l, text, index, selected, focus);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int index = list.locationToIndex(e.getPoint());
                if (index >= 0) {
                    choose(items.get(index));
                }
            }
        });

        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                changed();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                changed();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                changed();
            }
        });
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                keyPressedInField(e);
            }
        });
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                hide();
            }
        });
        field.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentHidden(ComponentEvent e) {
                hide();
            }
        });
    }

    static void attach(JTextField field, Library library, Consumer<String> onChoose) {
        new AutoComplete(field, library, onChoose);
    }

    private void changed() {
        if (!typingByProgram) {
            delay.restart();
        }
    }

    private void update() {
        String text = field.getText();
        if (text.trim().isEmpty() || !field.isShowing() || !field.hasFocus()) {
            hide();
            return;
        }
        List<Book> found = library.suggestions(text, Library.SUGGESTION_LIMIT);
        if (found.isEmpty() || (found.size() == 1 && found.get(0).getTitle().equalsIgnoreCase(text.trim()))) {
            hide();
            return;
        }
        items.clear();
        for (Book book : found) {
            items.addElement(book);
        }
        list.clearSelection();
        show();
    }

    private void show() {
        Window owner = SwingUtilities.getWindowAncestor(field);
        if (owner == null) {
            return;
        }
        if (popup == null || popup.getOwner() != owner) {
            popup = new JWindow(owner);
            popup.setFocusableWindowState(false);
            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            popup.getContentPane().add(scroll);
            owner.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentMoved(ComponentEvent e) {
                    hide();
                }
            });
        }
        Point at = field.getLocationOnScreen();
        popup.setBounds(at.x, at.y + field.getHeight() + 2, field.getWidth(),
                items.size() * list.getFixedCellHeight() + 4);
        popup.setVisible(true);
    }

    private void hide() {
        if (popup != null) {
            popup.setVisible(false);
        }
    }

    private boolean isOpen() {
        return popup != null && popup.isVisible();
    }

    private void keyPressedInField(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_UP) {
            if (!isOpen()) {
                update();
                return;
            }
            int index = list.getSelectedIndex() + (key == KeyEvent.VK_DOWN ? 1 : -1);
            index = Math.max(0, Math.min(items.size() - 1, index));
            list.setSelectedIndex(index);
            list.ensureIndexIsVisible(index);
            e.consume();
        } else if (key == KeyEvent.VK_ENTER && isOpen() && list.getSelectedIndex() >= 0) {
            choose(list.getSelectedValue());
            e.consume();
        } else if (key == KeyEvent.VK_ESCAPE && isOpen()) {
            hide();
            e.consume();
        }
    }

    private void choose(Book book) {
        delay.stop();
        typingByProgram = true;
        field.setText(book.getTitle());
        typingByProgram = false;
        hide();
        if (onChoose != null) {
            onChoose.accept(book.getTitle());
        }
    }
}
