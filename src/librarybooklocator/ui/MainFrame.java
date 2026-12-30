package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import librarybooklocator.model.User;
import librarybooklocator.service.Library;
import librarybooklocator.view3d.LibraryScene;
import librarybooklocator.view3d.Motion;

abstract class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    protected final Library library;
    protected final JTabbedPane tabs;
    private final MovingTabs movingTabs;
    private final TransitionLayer transitions;
    private final IdleTimer idleTimer;
    private boolean leaving;

    MainFrame(Library library, int tabPlacement) {
        super("Library Book Locator");
        this.library = library;
        this.movingTabs = new MovingTabs(tabPlacement);
        this.tabs = movingTabs;
        this.transitions = new TransitionLayer(movingTabs::getSelectedComponent);
        this.idleTimer = new IdleTimer(() -> signOut("You were signed out after "
                + IdleTimer.describe() + " with no activity."));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    protected abstract void addTabs();

    protected abstract String accountText();

    protected void addTab(String title, LibraryPanel panel) {
        tabs.addTab(title, panel);
    }

    final void open() {
        addTabs();
        JPanel root = new JPanel(new BorderLayout());
        root.add(header(), BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
        setGlassPane(transitions);
        movingTabs.useLayer(transitions);
        tabs.addChangeListener(e -> refreshSelected());
        refreshSelected();
        setSize(1180, 720);
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
        if (Motion.on()) {
            transitions.play(null, tabs.getSelectedComponent(), LibraryScene.station("Deep aisle"),
                    LibraryScene.station(selectedTitle()), 1300, null);
        }
        setVisible(true);
        idleTimer.start();
    }

    private String selectedTitle() {
        int index = tabs.getSelectedIndex();
        return index < 0 ? null : tabs.getTitleAt(index);
    }

    void refreshSelected() {
        Component tab = tabs.getSelectedComponent();
        if (tab instanceof LibraryPanel) {
            ((LibraryPanel) tab).refresh();
        }
    }

    void showTab(LibraryPanel panel) {
        tabs.setSelectedComponent(panel);
    }

    void signOut(String notice) {
        if (leaving) {
            return;
        }
        leaving = true;
        idleTimer.stop();
        if (!Motion.on() || !isShowing()) {
            dispose();
            new LoginFrame(library, notice).setVisible(true);
            return;
        }
        transitions.play(MovingTabs.picture(tabs.getSelectedComponent()), null,
                LibraryScene.station(selectedTitle()), LibraryScene.station("Lobby"), 650, () -> {
                    new LoginFrame(library, notice, LibraryScene.station("Lobby")).setVisible(true);
                    dispose();
                });
    }

    private JPanel header() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.NAVY);
        bar.setBorder(new EmptyBorder(12, 20, 12, 16));

        JLabel name = new JLabel("Library Book Locator");
        name.setFont(Theme.font(Font.BOLD, 19));
        name.setForeground(Color.WHITE);
        bar.add(name, BorderLayout.WEST);

        JLabel account = new JLabel(accountText());
        account.setForeground(new Color(0xD6E2F3));
        account.setFont(Theme.font(Font.PLAIN, 14));
        JButton signOut = Theme.secondary("Sign out");
        signOut.addActionListener(e -> signOut(null));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.add(account);
        right.add(signOut);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    protected static String describe(User user) {
        return user.getName() + "  \u00b7  " + user.getRole();
    }
}
