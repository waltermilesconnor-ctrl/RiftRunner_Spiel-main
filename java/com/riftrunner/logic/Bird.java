package com.riftrunner.logic;

import java.awt.Rectangle;

import com.riftrunner.util.Config;

/**
 * Vogel, der im Level 3 horizontal pendelt und regelmäßig Kacke fallen lässt.
 */
public class Bird {
    private int x;
    private int y;
    private int leftBound;
    private int rightBound;
    private int direction = 1;
    private int dropCooldown;

    public Bird(int x, int y, int leftBound, int rightBound) {
        this.x = x;
        this.y = y;
        this.leftBound = leftBound;
        this.rightBound = rightBound;
        resetCooldown();
    }

    /** Bewegt den Vogel hin und her, zählt den Drop-Cooldown herunter. */
    public void update() {
        x += direction * Config.BIRD_SPEED;
        if (x < leftBound) {
            x = leftBound;
            direction = 1;
        } else if (x > rightBound) {
            x = rightBound;
            direction = -1;
        }
        if (dropCooldown > 0) {
            dropCooldown--;
        }
    }

    /** Prüft, ob jetzt Kacke fallen soll. */
    public boolean shouldDrop() {
        return dropCooldown <= 0;
    }

    /** Setzt den Drop-Cooldown neu auf einen Zufallswert im Bereich. */
    public void resetCooldown() {
        this.dropCooldown = Config.BIRD_DROP_COOLDOWN_MIN
                + (int) (Math.random() * (Config.BIRD_DROP_COOLDOWN_MAX - Config.BIRD_DROP_COOLDOWN_MIN + 1));
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, 32, 24);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
