package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.sql.SQLException;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import librarybooklocator.model.Borrower;
import librarybooklocator.model.Librarian;
import librarybooklocator.service.Library;
import librarybooklocator.service.LibraryException;
import librarybooklocator.view3d.CameraPose;
import librarybooklocator.view3d.Easing;
import librarybooklocator.view3d.LibraryScene;
import librarybooklocator.view3d.Motion;
import librarybooklocator.view3d.SceneView;

public final class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String[] ROLES = {"Student", "Faculty", "Librarian"};

    private final transient Library library;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JButton[] signInButtons = new JButton[ROLES.length];
    private final JTextField[] idFields = new JTextField[ROLES.length];
    private final JLabel message = Theme.message();
    private final Backdrop backdrop;
    private final MotionPanel brand;
    private final MotionPanel card;
    private boolean leaving;

    public static void start(Path databaseFile) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                new LoginFrame(new Library(databaseFile), null, LibraryScene.station("Outside")).setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Could not open the database " + databaseFile.toAbsolutePath()
                        + ".\n\n" + e.getMessage(), "Library Book Locator", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    LoginFrame(Library library, String notice) {
        this(library, notice, null);
    }

    LoginFrame(Library library, String notice, CameraPose arriveFrom) {
        super("Library Book Locator \u2014 Sign in");
        this.library = library;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        boolean arriving = arriveFrom != null && Motion.on();

        backdrop = new Backdrop(arriving ? arriveFrom : LibraryScene.station(ROLES[0]));
        backdrop.setLayout(new BorderLayout());
        brand = new MotionPanel(new BorderLayout());
        brand.add(brandPanel());
        card = new MotionPanel(new GridBagLayout());
        card.add(signInCard());
        backdrop.add(brand, BorderLayout.WEST);
        backdrop.add(card, BorderLayout.CENTER);
        setContentPane(backdrop);

        if (notice != null) {
            message.setForeground(Theme.BLUE);
            message.setText(notice);
        }
        tabs.addChangeListener(e -> {
            int index = tabs.getSelectedIndex();
            getRootPane().setDefaultButton(signInButtons[index]);
            if (message.getForeground() == Theme.RED) {
                message.setText(" ");
            }
            if (!leaving) {
                backdrop.flyTo(LibraryScene.station(ROLES[index]), 1100, Easing.SMOOTH, null);
            }
        });
        getRootPane().setDefaultButton(signInButtons[0]);

        setSize(1000, 620);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);

        if (arriving) {
            brand.hideNow();
            card.hideNow();
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    arrive();
                }
            });
        } else {
            backdrop.setDrifting(true);
        }
    }

    private void arrive() {
        String role = ROLES[tabs.getSelectedIndex()];
        backdrop.flyTo(LibraryScene.station(role), 1800, Easing.SMOOTH, () -> backdrop.setDrifting(true));
        brand.animate(1f, 0.94, 1.0, 700, 800, Easing.SLOW_DOWN, null);
        card.animate(1f, 0.9, 1.0, 850, 800, Easing.SLOW_DOWN,
                () -> idFields[tabs.getSelectedIndex()].requestFocusInWindow());
    }

    private JPanel brandPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(44, 44, 34, 20));
        panel.setPreferredSize(new Dimension(400, 0));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel small = new JLabel("UNIVERSITY LIBRARY");
        small.setFont(Theme.font(Font.BOLD, 12));
        small.setForeground(new Color(0xF2C688));
        JLabel name = new JLabel("<html>Library Book<br>Locator</html>");
        name.setFont(Theme.font(Font.BOLD, 34));
        name.setForeground(Color.WHITE);
        JLabel about = new JLabel("<html><div style='width:250px'>Find where any book is shelved in a few "
                + "steps. The catalog is kept in a binary search tree sorted by title.</div></html>");
        about.setFont(Theme.font(Font.PLAIN, 14));
        about.setForeground(new Color(0xE4E9F2));
        top.add(small);
        top.add(Box.createVerticalStrut(8));
        top.add(name);
        top.add(Box.createVerticalStrut(12));
        top.add(about);
        panel.add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        for (String point : new String[] {"Search with suggestions as you type",
                                          "Browse the whole catalog A\u2013Z",
                                          "Borrow and return with due dates and fines"}) {
            JLabel line = new JLabel("\u2713   " + point);
            line.setFont(Theme.font(Font.PLAIN, 14));
            line.setForeground(Color.WHITE);
            bottom.add(line);
            bottom.add(Box.createVerticalStrut(8));
        }
        bottom.add(Box.createVerticalStrut(10));
        JLabel course = new JLabel("Data Structures \u00b7 Object-Oriented Programming");
        course.setFont(Theme.font(Font.PLAIN, 12));
        course.setForeground(new Color(0xB8C4D6));
        bottom.add(course);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel signInCard() {
        JPanel panel = new RoundedCard();
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(Theme.title("Sign in"));
        top.add(Box.createVerticalStrut(4));
        top.add(Theme.muted("Choose your account type."));
        panel.add(top, BorderLayout.NORTH);

        tabs.setOpaque(false);
        for (int i = 0; i < ROLES.length; i++) {
            tabs.addTab(ROLES[i], roleForm(i));
        }
        panel.add(tabs, BorderLayout.CENTER);
        panel.add(message, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel roleForm(int index) {
        String role = ROLES[index];
        boolean librarian = "Librarian".equals(role);
        JTextField id = new HintField(librarian ? "Librarian username"
                : "Student".equals(role) ? "e.g. 25-00123" : "Your faculty ID number", 20);
        idFields[index] = id;
        JPasswordField password = new JPasswordField(20);
        JButton signIn = Theme.primary("Sign in");
        signInButtons[index] = signIn;
        signIn.addActionListener(e -> signIn(role, id, password));

        Form form = new Form();
        form.field(librarian ? "Username" : role + " ID", id);
        form.field("Password", password);
        form.line(signIn, 18);
        if (!librarian) {
            JButton create = Theme.link("Create an account");
            create.addActionListener(e -> register(role));
            JPanel line = Theme.row(Theme.muted("No account yet?"), create);
            form.line(line, 10);
        }
        form.end();
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Color.WHITE);
        wrap.setBorder(new EmptyBorder(8, 14, 8, 14));
        wrap.add(form);
        return wrap;
    }

    private void signIn(String role, JTextField idField, JPasswordField passwordField) {
        if (leaving) {
            return;
        }
        String id = idField.getText();
        String password = new String(passwordField.getPassword());
        try {
            if ("Librarian".equals(role)) {
                Librarian librarian = library.signInLibrarian(id, password);
                enter(() -> new LibrarianFrame(library, librarian).open());
            } else {
                Borrower borrower = library.signIn(role, id, password);
                enter(() -> new BorrowerFrame(library, borrower).open());
            }
        } catch (LibraryException e) {
            Theme.fail(message, e.getMessage());
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    private void register(String role) {
        Borrower created = RegisterDialog.show(this, library, role);
        if (created != null) {
            enter(() -> new BorrowerFrame(library, created).open());
        }
    }

    private void enter(Runnable openMainWindow) {
        if (!Motion.on()) {
            dispose();
            openMainWindow.run();
            return;
        }
        leaving = true;
        JComponent blocker = new JComponent() {
            private static final long serialVersionUID = 1L;
        };
        blocker.addMouseListener(new MouseAdapter() {
        });
        setGlassPane(blocker);
        blocker.setVisible(true);
        brand.animate(0f, 1.0, 1.25, 0, 520, Easing.SPEED_UP, null);
        card.animate(0f, 1.0, 1.3, 0, 520, Easing.SPEED_UP, null);
        backdrop.flyTo(LibraryScene.station("Deep aisle"), 1500, Easing.GLIDE, () -> {
            openMainWindow.run();
            dispose();
        });
    }

    private static final class Backdrop extends SceneView {

        private static final long serialVersionUID = 1L;
        private static final Color SHADE = new Color(14, 22, 38);

        Backdrop(CameraPose start) {
            super(LibraryScene.get(), start);
        }

        @Override
        protected void paintOverlay(Graphics2D g, int w, int h) {
            g.setPaint(new GradientPaint(0, 0, alpha(SHADE, 225), 470, 0, alpha(SHADE, 0)));
            g.fillRect(0, 0, 470, h);
            g.setPaint(new GradientPaint(0, h - 230, alpha(SHADE, 0), 0, h, alpha(SHADE, 200)));
            g.fillRect(0, h - 230, w, 230);
            g.setPaint(new GradientPaint(0, 0, alpha(SHADE, 120), 0, 200, alpha(SHADE, 0)));
            g.fillRect(0, 0, w, 200);
            paintVignette(g, 0, 0, w, h);
        }

        private static Color alpha(Color c, int a) {
            return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
        }
    }

    private static final class RoundedCard extends JPanel {

        private static final long serialVersionUID = 1L;
        private static final int SHADOW = 14;

        RoundedCard() {
            super(new BorderLayout(0, 14));
            setOpaque(false);
            setBorder(new EmptyBorder(SHADOW + 24, SHADOW + 28, SHADOW + 16, SHADOW + 28));
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            return new Dimension(Math.max(440, size.width), size.height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            for (int i = 0; i < SHADOW; i++) {
                g2.setColor(new Color(0, 0, 0, 7));
                g2.fillRoundRect(i, i + 5, w - 2 * i, h - 2 * i - 5, 34 - i, 34 - i);
            }
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(SHADOW, SHADOW, w - 2 * SHADOW, h - 2 * SHADOW, 18, 18);
            g2.dispose();
        }
    }
}
