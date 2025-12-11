package com.riftrunner.logic;

import java.awt.Rectangle;

/**
 * Sammlung einfacher Kollisions-Helfer, damit Schnittmengenprüfungen zentral liegen.
 * Aktuell kaum genutzt, könnte aber für zukünftige Logik gesammelt werden.
 */
public final class Collision {
    /** Utility-Klasse: keine Instanzen erlaubt. */
    private Collision() {
    }

    /**
     * Prüft, ob Spieler und Hindernis kollidieren.
     */
    public static boolean hitObstacle(Player player, Obstacle obstacle) {
        return player.getBounds().intersects(obstacle.getBounds());
    }

    /**
     * Prüft, ob ein Feuerball ein Hindernis trifft.
     */
    public static boolean fireballHitsObstacle(Fireball fireball, Obstacle obstacle) {
        return fireball.getBounds().intersects(obstacle.getBounds());
    }

    /**
     * Allgemeine Rechteck-Schnittmenge.
     */
    public static boolean rectanglesIntersect(Rectangle first, Rectangle second) {
        return first.intersects(second);
    }
}
