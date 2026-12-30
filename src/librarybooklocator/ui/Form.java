package librarybooklocator.ui;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

final class Form extends JPanel {

    private static final long serialVersionUID = 1L;
    private int row;

    Form() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    Form field(String label, JComponent input) {
        JLabel text = new JLabel(label);
        text.setFont(Theme.font(Font.BOLD, 13));
        text.setForeground(Theme.TEXT);
        text.setLabelFor(input);
        put(text, 10, 4);
        put(input, 0, 0);
        return this;
    }

    Form line(JComponent component, int spaceAbove) {
        put(component, spaceAbove, 0);
        return this;
    }

    private void put(JComponent component, int top, int bottom) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(top, 0, bottom, 0);
        add(component, c);
    }

    Form end() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row++;
        c.weighty = 1;
        add(new JLabel(), c);
        return this;
    }
}
