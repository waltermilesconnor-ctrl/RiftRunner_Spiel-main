package com.riftrunner.logic;

import java.awt.Rectangle;

import com.riftrunner.util.Config;

/**
 * Tödliche Stachel-Falle im Human-Level. Berührung führt zum sofortigen Tod.
 */
public class Spike {
    private int x;
    private int y;
    private int width;
    private int height;

    public Spike(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = Config.SPIKE_WIDTH;
        this.height = Config.SPIKE_HEIGHT;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
