package si.display;

import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class PlayerListener {
    private boolean left;
    private boolean right;
    private boolean up;
    private boolean down;
    private boolean fire;
    private boolean pause;

    private boolean invincibleToggle;
    private boolean isInvincible;
    private boolean nextLevelPressed;
    private boolean prevLevelPressed;

    public void resetAll() {
        left = false;
        right = false;
        up = false;
        down = false;
        fire = false;
        pause = false;
        invincibleToggle = false;
        nextLevelPressed = false;
        prevLevelPressed = false;
    }

    public void resetPause() {
        pause = false;
    }

    public void resetTriggerKeys() {
        invincibleToggle = false;
        nextLevelPressed = false;
        prevLevelPressed = false;
    }

    public boolean isPressingLeft() {
        return left;
    }

    public boolean isPressingRight() {
        return right;
    }

    public boolean isPressingUp() {
        return up;
    }

    public boolean isPressingDown() {
        return down;
    }

    public boolean hasPressedPause() {
        return pause;
    }

    public boolean hasPressedInvincibleToggle() {
        return invincibleToggle;
    }

    public boolean hasPressedNextLevel() {
        return nextLevelPressed;
    }

    public boolean hasPressedPrevLevel() {
        return prevLevelPressed;
    }

    public void setInvincible(boolean invincible) {
        this.isInvincible = invincible;
    }

    //Player listener
    public void setListeners(Scene s) {
        s.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent e) {
                if (e.getCode() == KeyCode.LEFT) {
                    left = true;
                } else if (e.getCode() == KeyCode.RIGHT) {
                    right = true;
                } else if (e.getCode() == KeyCode.SPACE) {
                    fire = true;
                } else if (e.getCode() == KeyCode.P) {
                    pause = true;
                } else if (e.getCode() == KeyCode.UP) {
                    up = true;
                } else if (e.getCode() == KeyCode.DOWN) {
                    down = true;
                } else if (e.getCode() == KeyCode.C) {
                    invincibleToggle = true;
                } else if (e.getCode() == KeyCode.Q) {
                    nextLevelPressed = true;
                } else if (e.getCode() == KeyCode.E) {
                    prevLevelPressed = true;
                }
            }
        });

        s.setOnKeyReleased(new EventHandler<KeyEvent>() {

            @Override
            public void handle(KeyEvent e) {
                if (e.getCode() == KeyCode.LEFT) {
                    left = false;
                } else if (e.getCode() == KeyCode.RIGHT) {
                    right = false;
                } else if (e.getCode() == KeyCode.SPACE) {
                    fire = false;
                } else if (e.getCode() == KeyCode.UP) {
                    up = false;
                } else if (e.getCode() == KeyCode.DOWN) {
                    down = false;
                }
            }
        });
    }
}