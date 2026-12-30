package librarybooklocator.ui;

import java.awt.BorderLayout;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import librarybooklocator.service.Library;
import librarybooklocator.service.LibraryException;

abstract class LibraryPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    protected final Library library;

    interface Action {
        void run() throws LibraryException;
    }

    LibraryPanel(Library library) {
        super(new BorderLayout(0, 14));
        this.library = library;
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));
    }

    abstract void refresh();

    protected boolean attempt(Action action) {
        try {
            action.run();
            return true;
        } catch (LibraryException e) {
            Theme.error(this, e.getMessage());
            return false;
        }
    }

    protected static JScrollPane scroll(JComponent content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        return scroll;
    }
}
