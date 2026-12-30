package librarybooklocator.ui;

import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.JTabbedPane;

import librarybooklocator.view3d.LibraryScene;
import librarybooklocator.view3d.Motion;

final class MovingTabs extends JTabbedPane {

    private static final long serialVersionUID = 1L;
    private transient TransitionLayer layer;

    MovingTabs(int placement) {
        super(placement);
    }

    void useLayer(TransitionLayer transitions) {
        this.layer = transitions;
    }

    @Override
    public void setSelectedIndex(int index) {
        int old = getSelectedIndex();
        if (layer == null || !Motion.on() || old < 0 || index < 0 || index == old || !isShowing()) {
            super.setSelectedIndex(index);
            return;
        }
        layer.finish();
        BufferedImage before = picture(getComponentAt(old));
        String fromTitle = getTitleAt(old);
        super.setSelectedIndex(index);
        validate();
        layer.play(before, getSelectedComponent(), LibraryScene.station(fromTitle),
                LibraryScene.station(getTitleAt(index)), 820, null);
    }

    static BufferedImage picture(Component component) {
        int w = Math.max(1, component.getWidth());
        int h = Math.max(1, component.getHeight());
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Theme.BG);
        g.fillRect(0, 0, w, h);
        component.paint(g);
        g.dispose();
        return image;
    }
}
