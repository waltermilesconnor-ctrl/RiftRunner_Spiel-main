package com.riftrunner.graphics;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

import com.riftrunner.core.GameState;
import com.riftrunner.util.Config;

/**
 * Zeichnet den Hintergrund abhängig vom aktuellen GameState.
 * Nutzt einfache Farbverläufe und Deko-Elemente (Sonne/Wolken bzw. Lava-Glühen),
 * damit Human- und Dragon-Phase optisch unterscheidbar sind.
 */
public final class BackgroundPainter {
    /** Utility-Klasse: soll nicht instanziiert werden. */
    private BackgroundPainter() {
    }

    /**
     * Malt den gesamten Hintergrundbereich des Fensters.
     * @param g Zeichenkontext.
     * @param state Aktueller Spielzustand (Human/Dragon) bestimmt Farbschema.
     */
    public static void draw(Graphics2D g, GameState state) {
        boolean lavaLevel = state == GameState.DRAGON;
        if (lavaLevel) {
            // Feuer/Lava-Farbverlauf von oben nach unten.
            GradientPaint gradient = new GradientPaint(0, 0, new Color(255, 120, 40), 0, Config.HEIGHT,
                    new Color(255, 80, 0));
            g.setPaint(gradient);
            g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);

            // Glühende Sonne/Feuerball in der Ecke.
            g.setColor(new Color(255, 255, 120, 220));
            g.fillOval(Config.WIDTH - 140, 40, 100, 100);
            g.setColor(new Color(255, 255, 200, 180));
            g.fillOval(Config.WIDTH - 120, 60, 60, 60);

            // Glühende Partikel am Boden für Lava-Gefühl.
            g.setColor(new Color(255, 200, 0, 120));
            for (int i = 0; i < 8; i++) {
                int cx = 60 + i * 100;
                int cy = Config.HEIGHT - 60 + (int) (Math.sin(i * 0.7) * 20);
                g.fillOval(cx, cy, 40, 18);
            }
        } else {
            // Himmel-Verlauf von Blau zu Hellblau.
            GradientPaint gradient = new GradientPaint(0, 0, new Color(120, 180, 255), 0, Config.HEIGHT,
                    new Color(220, 240, 255));
            g.setPaint(gradient);
            g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);

            // Sonne aus zwei hellen Kreisen.
            g.setColor(new Color(255, 255, 120, 220));
            g.fillOval(Config.WIDTH - 140, 40, 100, 100);
            g.setColor(new Color(255, 255, 200, 180));
            g.fillOval(Config.WIDTH - 120, 60, 60, 60);

            // Wolkenreihe, die leicht verschoben ist, um Bewegung anzudeuten.
            g.setColor(new Color(255, 255, 255, 180));
            for (int i = 0; i < 7; i++) {
                int cx = 80 + i * 120;
                int cy = 60 + (int) (Math.sin(i * 0.7) * 30);
                g.fillOval(cx, cy, 80, 38);
                g.fillOval(cx + 30, cy - 10, 60, 28);
            }
        }
    }
}
