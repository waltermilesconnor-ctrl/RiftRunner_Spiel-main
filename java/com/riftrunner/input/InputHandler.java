package com.riftrunner.input;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Liest Tastatur- und Mauseingaben aus und stellt Abfragen bereit,
 * die jeweils nur einmal pro Tastendruck/Klick true liefern.
 */
public class InputHandler extends MouseAdapter implements KeyListener {
    /** Merkt gedrückte Tasten (KeyCode als Index). */
    private final boolean[] keys = new boolean[256];
    /** Wurde SPACE seit dem letzten Abfragen gedrückt? */
    private boolean spacePressed;
    /** Wurde ein Sprung-Trigger (SPACE oder W) gedrückt? */
    private boolean jumpPressed;
    /** Wurde Shockwave-Taste (R) seit dem letzten Abfragen gedrückt? */
    private boolean shockwavePressed;
    /** Wurde die Restart-Taste (R) seit dem letzten Abfragen gedrückt? */
    private boolean restartPressed;
    /** Wurde die Menü-Taste (M) seit dem letzten Abfragen gedrückt? */
    private boolean menuPressed;
    /** Wurde Phase-Dodge (E) gedrückt? */
    private boolean phasePressed;
    /** Wurde Laser-Beam (F) gedrückt? */
    private boolean laserPressed;
    /** Wurde Blink-Dash (Shift) gedrückt? */
    private boolean blinkPressed;
    /** Wurde Ground Slam (S/Down) angetippt? */
    private boolean slamPressed;
    /** Wurde seit dem letzten Abfragen die Maus geklickt? */
    private boolean mouseClicked;
    /** X-Position des letzten Klicks. */
    private int mouseX;
    /** Y-Position des letzten Klicks. */
    private int mouseY;

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code < keys.length) {
            keys[code] = true;
        }
        if (code == KeyEvent.VK_SPACE) {
            spacePressed = true;
            jumpPressed = true;
        }
        if (code == KeyEvent.VK_R) {
            shockwavePressed = true;
            restartPressed = true;
        }
        if (code == KeyEvent.VK_M) {
            menuPressed = true;
        }
        if (code == KeyEvent.VK_W) {
            jumpPressed = true; // W löst Sprung aus
        }
        if (code == KeyEvent.VK_E) {
            phasePressed = true;
        }
        if (code == KeyEvent.VK_F) {
            laserPressed = true;
        }
        if (code == KeyEvent.VK_SHIFT) {
            blinkPressed = true;
        }
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            slamPressed = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code < keys.length) {
            keys[code] = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Not used
    }

    @Override
    public void mousePressed(MouseEvent e) {
        mouseClicked = true;
        mouseX = e.getX();
        mouseY = e.getY();
    }

    /** @return true, wenn links (A oder Pfeil links) gehalten wird. */
    public boolean isLeftPressed() {
        return keys[KeyEvent.VK_A] || keys[KeyEvent.VK_LEFT];
    }

    /** @return true, wenn rechts (D oder Pfeil rechts) gehalten wird. */
    public boolean isRightPressed() {
        return keys[KeyEvent.VK_D] || keys[KeyEvent.VK_RIGHT];
    }

    /** @return true, wenn oben (W oder Pfeil oben) gehalten wird. */
    public boolean isUpPressed() {
        return keys[KeyEvent.VK_W] || keys[KeyEvent.VK_UP];
    }

    /** @return true, wenn unten (S oder Pfeil unten) gehalten wird. */
    public boolean isDownPressed() {
        return keys[KeyEvent.VK_S] || keys[KeyEvent.VK_DOWN];
    }

    /**
     * Returns true only once per key press to allow single actions such as jumping or firing.
     */
    public boolean consumeSpacePress() {
        if (spacePressed) {
            spacePressed = false;
            return true;
        }
        return false;
    }

    /**
     * Liefert true genau einmal pro Sprung-Tastendruck (SPACE oder W).
     */
    public boolean consumeJumpPress() {
        if (jumpPressed) {
            jumpPressed = false;
            return true;
        }
        return false;
    }

    /**
     * Returns true only once per key press to trigger a shockwave.
     */
    public boolean consumeShockwavePress() {
        if (shockwavePressed) {
            shockwavePressed = false;
            return true;
        }
        return false;
    }

    /**
     * Returns true only once per key press to trigger a restart (z. B. nach dem Tod).
     */
    public boolean consumeRestartPress() {
        if (restartPressed) {
            restartPressed = false;
            return true;
        }
        return false;
    }

    /**
     * Returns true only once per key press to jump zurück ins Menü (z. B. aus dem Todesscreen).
     */
    public boolean consumeMenuPress() {
        if (menuPressed) {
            menuPressed = false;
            return true;
        }
        return false;
    }

    /** Returns true once for Phase-Dodge. */
    public boolean consumePhasePress() {
        if (phasePressed) {
            phasePressed = false;
            return true;
        }
        return false;
    }

    /** Returns true once for Laser-Beam. */
    public boolean consumeLaserPress() {
        if (laserPressed) {
            laserPressed = false;
            return true;
        }
        return false;
    }

    /** Returns true once for Blink Dash. */
    public boolean consumeBlinkPress() {
        if (blinkPressed) {
            blinkPressed = false;
            return true;
        }
        return false;
    }

    /** Returns true once for Ground Slam tap. */
    public boolean consumeSlamPress() {
        if (slamPressed) {
            slamPressed = false;
            return true;
        }
        return false;
    }

    /**
     * Returns click position once when a mouse button is pressed.
     */
    public Point consumeClick() {
        if (mouseClicked) {
            mouseClicked = false;
            return new Point(mouseX, mouseY);
        }
        return null;
    }
}
