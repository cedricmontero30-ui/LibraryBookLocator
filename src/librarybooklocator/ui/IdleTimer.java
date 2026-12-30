package librarybooklocator.ui;

import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;

import javax.swing.Timer;

final class IdleTimer implements AWTEventListener {

    static final int SECONDS = Integer.getInteger("lbl.idleSeconds", 180);

    private static final long EVENTS = AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK
            | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.MOUSE_WHEEL_EVENT_MASK;

    private final Timer timer;

    IdleTimer(Runnable whenIdle) {
        timer = new Timer(SECONDS * 1000, e -> {
            stop();
            whenIdle.run();
        });
        timer.setRepeats(false);
    }

    void start() {
        Toolkit.getDefaultToolkit().addAWTEventListener(this, EVENTS);
        timer.start();
    }

    void stop() {
        Toolkit.getDefaultToolkit().removeAWTEventListener(this);
        timer.stop();
    }

    @Override
    public void eventDispatched(AWTEvent event) {
        timer.restart();
    }

    static String describe() {
        if (SECONDS % 60 == 0) {
            int minutes = SECONDS / 60;
            return minutes + (minutes == 1 ? " minute" : " minutes");
        }
        return SECONDS + " seconds";
    }
}
