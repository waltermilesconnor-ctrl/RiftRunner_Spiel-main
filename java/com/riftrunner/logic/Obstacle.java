package com.riftrunner.logic;

import java.awt.Rectangle;

import com.riftrunner.util.Config;

/**
 * Hindernis im Drachen-Level, das der Spieler meiden oder zerstören muss.
 */
public class Obstacle {
    /** Linke X-Position des Hindernisses. */
    private int x;
    /** Obere Y-Position des Hindernisses. */
    private final int y;

    public Obstacle(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Bewegt das Hindernis nach links (auf den Spieler zu) mit konstanter Geschwindigkeit.
     */
    public void update() {
        x -= Config.OBSTACLE_SPEED;
    }

    /**
     * Prüft, ob das Hindernis weit links aus dem Sichtfeld der Kamera heraus ist.
     * @param cameraX aktuelle Kamera-X-Position.
     * @return true, wenn das Objekt entfernt werden kann.
     */
    public boolean isOffScreen(int cameraX) {
        // Entfernen, sobald das Hindernis weit links an der Kamera vorbeigezogen ist.
        return x < cameraX - 100;
    }

    /**
     * Liefert das Kollisionsrechteck (32x32) für Kollisionen mit Spieler/Projektile.
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, 32, 32);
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
