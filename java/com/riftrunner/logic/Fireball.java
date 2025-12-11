package com.riftrunner.logic;

import java.awt.Rectangle;

import com.riftrunner.util.Config;

/**
 * Feuerball-Projektil im Drachenmodus. Fliegt nach rechts und kann Hindernisse zerstören.
 */
public class Fireball {
    /** Linke X-Position des Feuerballs. */
    private int x;
    /** Obere Y-Position des Feuerballs. */
    private final int y;

    public Fireball(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Bewegt den Feuerball konstant nach rechts.
     */
    public void update() {
        x += Config.FIREBALL_SPEED;
    }

    /**
     * Prüft, ob der Feuerball weit rechts außerhalb des Kamerabereichs ist.
     * @param cameraX aktuelle Kamera-X-Position.
     * @return true, wenn er entfernt werden kann.
     */
    public boolean isOffScreen(int cameraX) {
        // Entfernen, sobald der Feuerball weit rechts vom Kamerarand verschwunden ist.
        return x > cameraX + Config.WIDTH + 200;
    }

    /**
     * Liefert das Kollisionsrechteck (24x14) für Trefferprüfungen.
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, 24, 14);
    }

    /** @return X-Position. */
    public int getX() {
        return x;
    }

    /** @return Y-Position. */
    public int getY() {
        return y;
    }
}
