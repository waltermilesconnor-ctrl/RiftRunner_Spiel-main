package com.riftrunner.logic;

import java.awt.Rectangle;

/**
 * Statische Plattform im Human-Level, auf der der Spieler laufen/springen kann.
 * Enthält Position und Breite, die Höhe ist fest auf 16 Pixel gesetzt (Kollision).
 */
public class Platform {
    /** Linke X-Position der Plattform. */
    protected int x;
    /** Y-Position (oberes Ende) der Plattform. */
    protected int y;
    /** Breite der Plattform. */
    protected int width;

    public Platform(int x, int y, int width) {
        this.x = x;
        this.y = y;
        this.width = width;
    }

    /**
     * Liefert das Kollisionsrechteck der Plattform.
     * @return Rectangle mit x/y/width und fester Höhe 16.
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, 16);
    }

    /** @return X-Position. */
    public int getX() {
        return x;
    }

    /** @return Y-Position. */
    public int getY() {
        return y;
    }

    /** @return Breite. */
    public int getWidth() {
        return width;
    }
}
