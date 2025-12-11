package com.riftrunner.logic;

import java.awt.Rectangle;

import com.riftrunner.util.Config;

/**
 * Gefallene Kacke der Vögel: fällt nach unten, bleibt am Boden kurz liegen und verursacht Schaden.
 */
public class Poop {
    private int x;
    private int y;
    private int vy = Config.POOP_FALL_SPEED;
    private boolean onGround = false;
    private int groundTicks = 0;

    public Poop(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /** Bewegt die Kacke nach unten, zählt Liegezeit am Boden. */
    public void update(int groundY) {
        if (!onGround) {
            y += vy;
            if (y + Config.POOP_SIZE >= groundY) {
                y = groundY - Config.POOP_SIZE;
                onGround = true;
            }
        } else {
            groundTicks++;
        }
    }

    /** @return true, wenn die Kacke länger als erlaubt liegt und gelöscht werden kann. */
    public boolean shouldDespawn() {
        return onGround && groundTicks > Config.POOP_GROUND_LIFETIME;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, Config.POOP_SIZE, Config.POOP_SIZE);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isOnGround() { return onGround; }
}
