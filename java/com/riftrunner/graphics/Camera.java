package com.riftrunner.graphics;

import com.riftrunner.logic.Player;
import com.riftrunner.util.Config;

/**
 * Verwaltet die Kameraposition und den sichtbaren Ausschnitt.
 * Folgt dem Spieler horizontal, begrenzt auf Levelgrenzen und liefert Offsets für das Rendering.
 */
public class Camera {
    /** Aktuelle Welt-X-Position der Kamera (linke Kante des Sichtfelds). */
    private int x; 
    /** Aktuelle Welt-Y-Position der Kamera (oben, hier immer 0). */
    private int y; 
    /** Sichtbare Breite (entspricht Fensterbreite). */
    private final int width = Config.WIDTH;
    /** Sichtbare Höhe (entspricht Fensterhöhe). */
    private final int height = Config.HEIGHT;
    /** Maximale Breite, bis wohin die Kamera nach rechts fahren darf (Levelgrenze). */
    private int maxLevelWidth; 
    /** Minimale X-Position, bis wohin die Kamera nach links fahren darf (z. B. nach Portaleinstieg). */
    private int minLevelX; 
    /** Glättungsfaktor für weiches Nachziehen. */
    private static final int SMOOTHING = 10; 

    public Camera() {
        this.x = 0;
        this.y = 0;
        this.maxLevelWidth = Config.WIDTH;
        this.minLevelX = 0;
    }

    /**
     * Aktualisiert die Kameraposition, um dem Spieler weich zu folgen.
     * @param player Referenz auf den Spieler, dessen Position verfolgt wird.
     */
    public void update(Player player) {
        // Ziel: Spieler horizontal in der Mitte halten.
        int targetX = player.getX() + player.getWidth() / 2 - width / 2;
        
        // Kamera-Bewegung auf erlaubten Bereich begrenzen.
        targetX = Math.max(minLevelX, Math.min(targetX, maxLevelWidth - width));
        
        // Sanftes Nachziehen per linearer Annäherung.
        x = x + (targetX - x) / SMOOTHING;
        
        // Vertikal bleibt die Kamera fix auf 0 (kein Scrollen nach oben/unten).
        y = 0;
    }

    /**
     * Setzt die maximale Levelbreite, damit die Kamera nicht über das Level hinausläuft.
     * @param width Neue Maximalbreite.
     */
    public void setMaxLevelWidth(int width) {
        this.maxLevelWidth = width;
    }

    /**
     * Setzt die minimale X-Position der Kamera (z. B. um Zurückscrollen einzuschränken).
     * @param minLevelX minimal erlaubte X-Position.
     */
    public void setMinLevelX(int minLevelX) {
        this.minLevelX = Math.max(0, minLevelX);
    }

    /** @return aktuelle Kamera-X-Position. */
    public int getX() {
        return x;
    }

    /** @return aktuelle Kamera-Y-Position (hier immer 0). */
    public int getY() {
        return y;
    }

    /**
     * Liefert den X-Offset, der von Weltkoordinaten subtrahiert wird, um Bildschirmkoordinaten zu erhalten.
     */
    public int getOffsetX() {
        return -x;
    }

    /**
     * Liefert den Y-Offset, der von Weltkoordinaten subtrahiert wird (hier 0).
     */
    public int getOffsetY() {
        return -y;
    }

    /** @return Breite des Sichtfensters. */
    public int getWidth() {
        return width;
    }

    /** @return Höhe des Sichtfensters. */
    public int getHeight() {
        return height;
    }

    /**
     * Prüft, ob ein Objekt (Position + Größe) im aktuellen Sichtbereich liegt.
     * @param worldX Welt-X-Koordinate des Objekts.
     * @param worldY Welt-Y-Koordinate des Objekts.
     * @param objectWidth Breite des Objekts.
     * @param objectHeight Höhe des Objekts.
     * @return true, wenn das Objekt im aktuellen Kamerafenster sichtbar ist.
     */
    public boolean isVisible(int worldX, int worldY, int objectWidth, int objectHeight) {
        return worldX + objectWidth > x && worldX < x + width &&
               worldY + objectHeight > y && worldY < y + height;
    }
}
