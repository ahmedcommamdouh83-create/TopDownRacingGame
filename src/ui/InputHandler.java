package ui;

import java.util.HashSet;
import java.util.Set;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Remembers every key that is held down, so both players can press keys at the same time.
 */
public class InputHandler {

    private final Set<KeyCode> pressed = new HashSet<>();
    private Runnable debugToggle;

    public void attach(Scene scene) {
        // event filters run before buttons, so the arrow keys are not stolen by the UI
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F3 && !pressed.contains(KeyCode.F3) && debugToggle != null) {
                debugToggle.run();
            }
            pressed.add(e.getCode());
            if (e.getCode().isArrowKey() || e.getCode() == KeyCode.SPACE) {
                e.consume();
            }
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            pressed.remove(e.getCode());
            if (e.getCode().isArrowKey()) {
                e.consume();
            }
        });
    }

    public boolean isDown(KeyCode code) {
        return pressed.contains(code);
    }

    public void clear() {
        pressed.clear();
    }

    public void setDebugToggle(Runnable action) {
        this.debugToggle = action;
    }
}
