package com.riftrunner.graphics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

import com.riftrunner.logic.Dragon;

/**
 * Zeichnet einen Drachen in Seitenansicht nur mit Linien/Konturen.
 * Die Silhouette ist klar: Kopf mit Schnauze, Horn, Auge, stachelige Rückenlinie,
 * große Flügel, kräftige Beine und langer Schwanz mit Klinge.
 */
public final class DragonRenderer {
    private DragonRenderer() {
    }

    /**
     * Zeichnet den Drachen mit klaren Konturen (ohne Füllfarben).
     * @param g Graphics2D-Kontext
     * @param dragon Datenobjekt mit Position und Status (Maul geöffnet/geschlossen)
     * @param offsetX Kameraversatz X (optional, sonst 0)
     * @param offsetY Kameraversatz Y (optional, sonst 0)
     */
    public static void drawDragon(Graphics2D g, Dragon dragon, int offsetX, int offsetY) {
        int baseX = dragon.getX() + offsetX;
        int baseY = dragon.getY() + offsetY;

        // Linieinstellungen für klare Konturen
        Color lineColor = new Color(20, 40, 20);
        g.setColor(lineColor);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Maßstab des Drachen (Breite/Höhe)
        int w = 120;
        int h = 50;

        // Kopf (groß, langes Maul)
        int headX = baseX + w - 40;
        int headY = baseY + h / 2 - 12;
        // Schnauze: zwei Linien für Ober- und Unterkiefer
        g.drawLine(headX, headY + 10, headX + 24, headY + 4); // Oberkiefer
        if (dragon.isMouthOpen()) {
            g.drawLine(headX, headY + 12, headX + 22, headY + 18); // Unterkiefer geöffnet
        } else {
            g.drawLine(headX, headY + 12, headX + 22, headY + 12); // Unterkiefer geschlossen
        }
        // Kopf-Umriss
        g.drawOval(headX - 6, headY, 28, 24);
        // Auge
        g.drawOval(headX + 10, headY + 8, 6, 4);
        // Hörner (lang, geschwungen)
        g.drawArc(headX + 6, headY - 14, 20, 14, 200, 120);
        g.drawArc(headX, headY - 10, 18, 12, 220, 120);

        // Hals (kräftig)
        g.drawLine(headX - 8, headY + 8, headX - 26, headY + 2);
        g.drawLine(headX - 10, headY + 16, headX - 28, headY + 18);

        // Rückenlinie mit Stacheln (6–8 Stück)
        int backStartX = baseX + 10;
        int backStartY = baseY + h / 2;
        int backEndX = headX - 12;
        int backEndY = headY + 12;
        g.drawLine(backStartX, backStartY, backEndX, backEndY);
        int spikeCount = 7;
        for (int i = 0; i < spikeCount; i++) {
            int sx = backStartX + (i * (backEndX - backStartX)) / (spikeCount - 1);
            int sy = backStartY - 4 - (i % 2 == 0 ? 2 : -2);
            g.drawLine(sx, sy, sx + 6, sy - 10);
            g.drawLine(sx + 6, sy - 10, sx + 12, sy);
        }

        // Körper (langgestreckt, leicht gebogen) nur als Kontur
        int bellyY = baseY + h / 2 + 10;
        g.drawArc(baseX + 6, bellyY - 14, w - 30, 28, 180, 180); // Unterlinie

        // Flügel: nur Linienkontur
        int wingBaseX = baseX + 30;
        int wingBaseY = baseY + h / 2 - 6;
        Polygon wing = new Polygon();
        wing.addPoint(wingBaseX, wingBaseY);
        wing.addPoint(wingBaseX + 10, wingBaseY - 22);
        wing.addPoint(wingBaseX + 34, wingBaseY - 6);
        wing.addPoint(wingBaseX + 50, wingBaseY - 26);
        wing.addPoint(wingBaseX + 62, wingBaseY - 8);
        wing.addPoint(wingBaseX + 46, wingBaseY + 4);
        g.drawPolygon(wing);

        // Hinterbein 1
        int leg1X = baseX + 32;
        int leg1Y = bellyY + 6;
        g.drawLine(leg1X, leg1Y, leg1X - 8, leg1Y + 18); // Oberschenkel
        g.drawLine(leg1X - 8, leg1Y + 18, leg1X + 6, leg1Y + 24); // Unterschenkel
        g.drawLine(leg1X + 6, leg1Y + 24, leg1X + 12, leg1Y + 20); // Fuß
        g.drawLine(leg1X + 12, leg1Y + 20, leg1X + 16, leg1Y + 22); // Kralle 1
        g.drawLine(leg1X + 12, leg1Y + 20, leg1X + 14, leg1Y + 18); // Kralle 2

        // Hinterbein 2 (leicht versetzt)
        int leg2X = baseX + 56;
        int leg2Y = bellyY + 4;
        g.drawLine(leg2X, leg2Y, leg2X - 6, leg2Y + 18);
        g.drawLine(leg2X - 6, leg2Y + 18, leg2X + 8, leg2Y + 24);
        g.drawLine(leg2X + 8, leg2Y + 24, leg2X + 14, leg2Y + 20);
        g.drawLine(leg2X + 14, leg2Y + 20, leg2X + 18, leg2Y + 22);
        g.drawLine(leg2X + 14, leg2Y + 20, leg2X + 16, leg2Y + 18);

        // Schwanz mit spitzer Klinge
        int tailStartX = baseX + 6;
        int tailStartY = backStartY + 2;
        int tailEndX = baseX - 28;
        int tailEndY = tailStartY + 8;
        g.drawLine(tailStartX, tailStartY, tailEndX, tailEndY);
        // Klinge am Schwanzende
        g.drawLine(tailEndX, tailEndY, tailEndX - 10, tailEndY - 6);
        g.drawLine(tailEndX, tailEndY, tailEndX - 8, tailEndY + 6);
        g.drawLine(tailEndX - 10, tailEndY - 6, tailEndX - 8, tailEndY + 6);
    }
}
