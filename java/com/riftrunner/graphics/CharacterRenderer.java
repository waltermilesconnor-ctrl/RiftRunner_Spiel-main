package com.riftrunner.graphics;

import com.riftrunner.logic.Player;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Zeichnet die Spielfigur (Human oder Dragon) als einfache Formen.
 * Hält die tatsächlichen Sprite-Details vom restlichen Rendering getrennt.
 */
public final class CharacterRenderer {
    /** Utility-Klasse: soll nicht instanziiert werden. */
    private CharacterRenderer() {
    }

    /**
     * Zeichnet den Spieler mit Kamera-Offsets.
     * @param g Zeichenkontext.
     * @param player Referenz auf Spieler (liefert Form und Position).
     * @param offsetX Kameraversatz in X-Richtung.
     * @param offsetY Kameraversatz in Y-Richtung.
     */
    public static void drawPlayer(Graphics2D g, Player player, int offsetX, int offsetY) {
        int drawX = player.getX() + offsetX;
        int drawY = player.getY() + offsetY;
        java.awt.Composite old = g.getComposite();
        if (player.isPhaseActive()) {
            g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.5f));
        }
        if (player.isDragonForm()) {
            drawFilledDragon(g, drawX, drawY);
        } else {
            drawHuman(g, drawX, drawY);
        }
        g.setComposite(old);
    }

    /**
     * Zeichnet die menschliche Figur als stilisierte Ikone mit Rucksack und Kontur,
     * damit sie klarer erkennbar ist.
     */
    private static void drawHuman(Graphics2D g, int x, int y) {
        // Körper mit leichter Schattierung
        g.setColor(new Color(45, 120, 220));
        g.fillRoundRect(x + 4, y + 12, 32, 48, 8, 8);
        g.setColor(new Color(70, 150, 250, 120));
        g.fillRoundRect(x + 6, y + 14, 28, 18, 8, 8);
        // Kontur
        g.setColor(new Color(10, 40, 90));
        g.drawRoundRect(x + 4, y + 12, 32, 48, 8, 8);
        // Kopf mit Schattierung
        g.setColor(new Color(250, 210, 180));
        g.fillOval(x + 8, y - 14, 24, 24);
        g.setColor(new Color(230, 190, 160, 140));
        g.fillOval(x + 10, y - 12, 16, 10);
        g.setColor(new Color(10, 40, 90));
        g.drawOval(x + 8, y - 14, 24, 24);
        // Augen
        g.setColor(Color.BLACK);
        g.fillOval(x + 14, y - 6, 4, 4);
        g.fillOval(x + 22, y - 6, 4, 4);
        // Mund
        g.setColor(new Color(120, 80, 60));
        g.drawLine(x + 16, y, x + 24, y);
       
        // Gürtel
        g.setColor(new Color(20, 40, 80));
        g.fillRect(x + 6, y + 36, 28, 4);
        // Hände/Arme
        g.setColor(new Color(45, 120, 220));
        g.fillRoundRect(x - 4, y + 22, 10, 12, 6, 6);
        g.fillRoundRect(x + 30, y + 22, 10, 12, 6, 6);
        // Füße
        g.setColor(new Color(30, 30, 30));
        g.fillRect(x + 10, y + 60, 8, 6);
        g.fillRect(x + 22, y + 60, 8, 6);
    }

    /**
     * Zeichnet die Drachenfigur als minimalen Drachen mit Flügeln, Auge und Maul-Highlight.
     */
    private static void drawDragon(Graphics2D g, int x, int y) {
        // Farben für den Drachen (einheitliche, weiche Formen)
        Color body = new Color(38, 150, 78);
        Color bodyDark = new Color(22, 90, 46);
        Color bodyLight = new Color(92, 210, 130, 140);
        Color belly = new Color(230, 205, 150, 220);

        // Einfacher, schlanker Körper als Ellipse mit leichtem Licht
        int bodyX = x + 4;
        int bodyY = y + 12;
        int bodyW = 72;
        int bodyH = 20;
        g.setColor(body);
        g.fillRoundRect(bodyX, bodyY, bodyW, bodyH, 12, 12);
        g.setColor(bodyLight);
        g.fillRoundRect(bodyX + 8, bodyY + 4, bodyW - 28, 10, 10, 10);
        g.setColor(bodyDark);
        g.drawRoundRect(bodyX, bodyY, bodyW, bodyH, 12, 12);

        // Bauch-Panzerung
        g.setColor(belly);
        g.fillRoundRect(bodyX + 10, bodyY + 10, 24, 8, 8, 8);
        g.fillRoundRect(bodyX + 38, bodyY + 10, 20, 8, 8, 8);

        // Kopf (runde Form) mit Auge und Maul
        int headX = bodyX + bodyW - 2;
        int headY = bodyY - 4;
        g.setColor(body);
        g.fillOval(headX, headY, 20, 18);
        g.setColor(bodyDark);
        g.drawOval(headX, headY, 20, 18);
        g.setColor(Color.WHITE);
        g.fillOval(headX + 10, headY + 6, 6, 6);
        g.setColor(Color.BLACK);
        g.fillOval(headX + 12, headY + 8, 3, 3);
        g.setColor(bodyDark);
        g.fillOval(headX + 6, headY + 12, 3, 3);
        g.setColor(new Color(230, 120, 40));
        g.fillRect(headX + 6, headY + 16, 12, 3);

       

        // Schwanz ansetzen und leicht verjüngen
        int tailX = bodyX - 12;
        int tailY = bodyY + 6;
        g.setColor(body);
        g.fillRoundRect(tailX, tailY, 16, 12, 6, 6);
        g.setColor(bodyDark);
        g.drawRoundRect(tailX, tailY, 16, 12, 6, 6);
    }

    /**
     * Gefüllte Drachen-Version im Stil des Menschen (klare Flächen statt Linien).
     */
    private static void drawFilledDragon(Graphics2D g, int x, int y) {
        // Farbschema: Körper (body), Bauch (belly), Kontur (outline)
        Color body = new Color(45, 140, 90);           // Hauptfarbe des Drachenkörpers
        Color belly = new Color(220, 200, 150);        // Hellere Bauchschuppen
        Color outline = new Color(15, 60, 40);         // Dunkle Kontur für Silhouette

        // Rumpf: zentrales Rechteck mit runden Ecken, gibt dem Drachen Volumen
        g.setColor(body);
        g.fillRoundRect(x - 6, y + 10, 90, 26, 14, 14);
        g.setColor(outline);
        g.drawRoundRect(x - 6, y + 10, 90, 26, 14, 14);

        // Bauch: zwei hellere Segmente, die den Unterbauch hervorheben
        g.setColor(belly);
        g.fillRoundRect(x + 8, y + 18, 36, 10, 8, 8);
        g.fillRoundRect(x + 46, y + 18, 28, 10, 8, 8);
        g.setColor(outline);
        g.drawRoundRect(x + 8, y + 18, 36, 10, 8, 8);
        g.drawRoundRect(x + 46, y + 18, 28, 10, 8, 8);

        // Kopf: ovaler Kopf mit Auge und Maul, klar umrissen
        g.setColor(body);
        g.fillOval(x + 70, y, 26, 24);
        g.setColor(outline);
        g.drawOval(x + 70, y, 26, 24);
        // Auge: hell + Pupille für Fokus nach vorn
        g.setColor(Color.WHITE);
        g.fillOval(x + 82, y + 8, 6, 6);
        g.setColor(Color.BLACK);
        g.fillOval(x + 84, y + 10, 3, 3);
        // Maul: kontrastfarbener Balken für das Maul
        g.setColor(new Color(230, 120, 40));
        g.fillRect(x + 78, y + 16, 16, 4);
        g.setColor(outline);
        g.drawRect(x + 78, y + 16, 16, 4);

        // Hörner: zwei gebogene Linien oben am Kopf für die Silhouette
        g.drawArc(x + 74, y - 10, 14, 12, 200, 120);
        g.drawArc(x + 68, y - 6, 14, 12, 220, 120);

        // Rückenstacheln: kurze Linien, die den Rücken definieren
        g.drawLine(x + 4, y + 8, x + 10, y - 2);
        g.drawLine(x + 20, y + 6, x + 26, y - 4);
        g.drawLine(x + 36, y + 8, x + 42, y - 2);
        g.drawLine(x + 52, y + 10, x + 58, y);
        g.drawLine(x + 68, y + 12, x + 74, y + 2);

        // Flügel: zwei weiche, gefüllte Segel, nach hinten gerichtet
        g.setColor(new Color(60, 170, 110, 200));
        g.fillRoundRect(x + 6, y, 40, 18, 10, 10);
        g.fillRoundRect(x + 32, y - 6, 34, 18, 10, 10);
        g.setColor(outline);
        g.drawRoundRect(x + 6, y, 40, 18, 10, 10);
        g.drawRoundRect(x + 32, y - 6, 34, 18, 10, 10);

        // Beine: zwei kräftige Hinterbeine mit Krallen
        g.setColor(body);
        g.fillRoundRect(x + 18, y + 30, 12, 12, 6, 6);
        g.fillRoundRect(x + 42, y + 30, 12, 12, 6, 6);
        g.setColor(outline);
        g.drawRoundRect(x + 18, y + 30, 12, 12, 6, 6);
        g.drawRoundRect(x + 42, y + 30, 12, 12, 6, 6);
        // Krallen: kurze Linien als Greifer
        g.drawLine(x + 18, y + 42, x + 14, y + 46);
        g.drawLine(x + 24, y + 42, x + 20, y + 46);
        g.drawLine(x + 42, y + 42, x + 38, y + 46);
        g.drawLine(x + 48, y + 42, x + 44, y + 46);

        // Schwanz: kurzer Ansatz + angedeutete Spitze
        g.setColor(body);
        g.fillRoundRect(x - 18, y + 18, 16, 12, 6, 6);
        g.setColor(outline);
        g.drawRoundRect(x - 18, y + 18, 16, 12, 6, 6);
        g.drawLine(x - 2, y + 20, x + 4, y + 22);
    }
}
