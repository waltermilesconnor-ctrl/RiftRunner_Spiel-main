package com.riftrunner.logic;

import com.riftrunner.util.Config;

/**
 * Bewegliche Plattform, die horizontal zwischen zwei Grenzen pendelt.
 */
public class MovingPlatform extends Platform {
    private final int leftBound;
    private final int rightBound;
    private int direction = 1;
    private int lastDelta = 0;

    public MovingPlatform(int startX, int y, int width, int leftBound, int rightBound) {
        super(startX, y, width);
        this.leftBound = leftBound;
        this.rightBound = rightBound;
    }

    /**
    * Aktualisiert die Position und speichert die letzte Verschiebung, damit der Spieler mitgenommen werden kann.
    */
    public void update() {
        lastDelta = direction * Config.MOVING_PLATFORM_SPEED;
        x += lastDelta;
        if (x < leftBound) {
            x = leftBound;
            direction = 1;
            lastDelta = 0;
        } else if (x + width > rightBound) {
            x = rightBound - width;
            direction = -1;
            lastDelta = 0;
        }
    }

    public int getLastDelta() {
        return lastDelta;
    }
}
