package com.riftrunner.logic;

import java.awt.Rectangle;

/**
 * Portal, das nach genug eingesammelten Coins erscheint.
 * Betritt der Spieler das Portal, wechselt das Spiel in den Drachenmodus.
 */
public class Portal {
    /** Linke X-Position des Portals. */
    private final int x;
    /** Obere Y-Position des Portals. */
    private final int y;
    /** Breite des Portals (fix). */
    private static final int WIDTH = 64;
    /** Höhe des Portals (fix). */
    private static final int HEIGHT = 80;

    public Portal(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Kollisionsrechteck für den Übergang in den Drachen-Level.
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    /** @return X-Position. */
    public int getX() {
        return x;
    }

    /** @return Y-Position. */
    public int getY() {
        return y;
    }

    /** @return Breite des Portals. */
    public int getWidth() {
        return WIDTH;
    }

    /** @return Höhe des Portals. */
    public int getHeight() {
        return HEIGHT;
    }
}
