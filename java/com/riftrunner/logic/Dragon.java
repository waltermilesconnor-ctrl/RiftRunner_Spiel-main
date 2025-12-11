package com.riftrunner.logic;

/**
 * Repräsentiert einen gezeichneten Drachen in Seitenansicht.
 * Enthält nur die nötigsten Eigenschaften für Rendering und Status.
 */
public class Dragon {
    /** Linke X-Position des Drachen (Basis für das Rendering). */
    private int x;
    /** Obere Y-Position des Drachen (Basis für das Rendering). */
    private int y;
    /** Flag, ob das Maul geöffnet ist (Rendering-Variation). */
    private boolean mouthOpen;

    public Dragon(int x, int y) {
        this.x = x;
        this.y = y;
        this.mouthOpen = false;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean isMouthOpen() {
        return mouthOpen;
    }

    public void setMouthOpen(boolean mouthOpen) {
        this.mouthOpen = mouthOpen;
    }
}
