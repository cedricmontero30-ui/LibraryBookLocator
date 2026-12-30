package librarybooklocator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

final class Theme {

    static final Color NAVY = new Color(0x1E3A5F);
    static final Color BLUE = new Color(0x2563EB);
    static final Color BG = new Color(0xF3F5F9);
    static final Color CARD = Color.WHITE;
    static final Color BORDER = new Color(0xD5DBE5);
    static final Color TEXT = new Color(0x1F2937);
    static final Color MUTED = new Color(0x667085);
    static final Color GREEN = new Color(0x15803D);
    static final Color GREEN_BG = new Color(0xDCFCE7);
    static final Color RED = new Color(0xB91C1C);
    static final Color RED_BG = new Color(0xFDECEC);
    static final Color AMBER_BG = new Color(0xFFF4D6);
    static final Color PATH_BG = new Color(0xDBEAFE);

    private static String family = Font.SANS_SERIF;

    private Theme() {
    }

    static void install() {
        Set<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String wanted : new String[] {"Segoe UI", "Helvetica Neue", "Noto Sans", "DejaVu Sans"}) {
            if (installed.contains(wanted)) {
                family = wanted;
                break;
            }
        }
        UIManager.put("control", BG);
        UIManager.put("nimbusBase", new Color(0x2B4A73));
        UIManager.put("nimbusBlueGrey", new Color(0xB9C3D3));
        UIManager.put("nimbusFocus", BLUE);
        UIManager.put("nimbusSelectionBackground", BLUE);
        UIManager.put("text", TEXT);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
        }
        UIManager.getLookAndFeelDefaults().put("defaultFont", new Font(family, Font.PLAIN, 14));
        UIManager.put("Table.alternateRowColor", new Color(0xF7F9FC));
        UIManager.getLookAndFeelDefaults().put("TabbedPane:TabbedPaneTab.contentMargins", new java.awt.Insets(7, 16, 7, 16));
    }

    static Font font(int style, float size) {
        return new Font(family, style, Math.round(size));
    }

    static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, 22));
        label.setForeground(TEXT);
        return label;
    }

    static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, 16));
        label.setForeground(TEXT);
        return label;
    }

    static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, 13));
        label.setForeground(MUTED);
        return label;
    }

    static JLabel message() {
        JLabel label = new JLabel(" ");
        label.setFont(font(Font.PLAIN, 14));
        return label;
    }

    static void ok(JLabel label, String text) {
        label.setForeground(GREEN);
        label.setText(text);
    }

    static void fail(JLabel label, String text) {
        label.setForeground(RED);
        label.setText(text);
    }

    static JButton primary(String text) {
        return new FlatButton(text, BLUE, Color.WHITE, null);
    }

    static JButton secondary(String text) {
        return new FlatButton(text, Color.WHITE, TEXT, BORDER);
    }

    static JButton danger(String text) {
        return new FlatButton(text, Color.WHITE, RED, new Color(0xF0B4B4));
    }

    static JButton link(String text) {
        JButton button = new JButton("<html><u>" + html(text) + "</u></html>");
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setForeground(BLUE);
        button.setBorder(new EmptyBorder(2, 2, 2, 2));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static final class FlatButton extends JButton {

        private static final long serialVersionUID = 1L;
        private final Color fill;
        private final Color line;

        FlatButton(String text, Color fill, Color foreground, Color line) {
            super(text);
            this.fill = fill;
            this.line = line;
            setForeground(foreground);
            setFont(font(Font.BOLD, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 16, 8, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color color = fill;
            if (!isEnabled()) {
                color = mix(fill, BG, 0.55);
            } else if (getModel().isPressed()) {
                color = mix(fill, Color.BLACK, 0.18);
            } else if (getModel().isRollover()) {
                color = fill.equals(Color.WHITE) ? new Color(0xEEF2F8) : mix(fill, Color.BLACK, 0.08);
            }
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (line != null) {
                g2.setColor(line);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static Color mix(Color a, Color b, double amountOfB) {
        double k = 1 - amountOfB;
        return new Color((int) (a.getRed() * k + b.getRed() * amountOfB),
                (int) (a.getGreen() * k + b.getGreen() * amountOfB),
                (int) (a.getBlue() * k + b.getBlue() * amountOfB));
    }

    static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD);
        panel.setBorder(cardBorder(16));
        return panel;
    }

    static Border cardBorder(int padding) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(padding, padding, padding, padding));
    }

    static JPanel row(Component... parts) {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        for (Component part : parts) {
            panel.add(part);
        }
        return panel;
    }

    static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xE7EBF1));
        table.setSelectionBackground(new Color(0xCFE0FF));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setReorderingAllowed(false);
        JTableHeader header = table.getTableHeader();
        header.setFont(font(Font.BOLD, 13));
    }

    static void transparent(JComponent... components) {
        for (JComponent c : components) {
            c.setOpaque(false);
        }
    }

    static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Library Book Locator", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Library Book Locator", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirm(Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.OK_OPTION;
    }

    static String html(String text) {
        return text == null ? "" : text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
