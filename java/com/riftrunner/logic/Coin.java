package com.riftrunner.logic;

import java.awt.Rectangle;

import com.riftrunner.util.Config;

/**
 * Sammelbare Münze im Human-Level. Wird beim Kontakt eingesammelt.
 */
public class Coin {
    /** Linke X-Position der Münze. */
    private final int x;
    /** Obere Y-Position der Münze. */
    private final int y;
    /** Flag, ob die Münze schon eingesammelt wurde. */
    private boolean collected;

    public Coin(int x, int y) {
        this.x = x;
        this.y = y;
        this.collected = false;
    }

    /**
     * Prüft, ob der Spieler die Münze berührt und markiert sie als eingesammelt.
     * @param playerBounds Kollisionsrechteck des Spielers.
     * @return true, wenn die Münze in diesem Aufruf eingesammelt wurde.
     */
    public boolean tryCollect(Rectangle playerBounds) {
        if (collected) {
            return false;
        }
        Rectangle bounds = new Rectangle(x, y, Config.HUMAN_WIDTH, Config.HUMAN_WIDTH);
        if (bounds.intersects(playerBounds)) {
            collected = true;
            return true;
        }
        return false;
    }

    /** @return true, wenn die Münze bereits eingesammelt wurde. */
    public boolean isCollected() {
        return collected;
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
