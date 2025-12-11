package com.riftrunner.core;

/**
 * Top-level application screens.
 */
/**
 * Repräsentiert die aktuelle, übergeordnete Ansicht der Anwendung.
 * Wird vom GameLoop genutzt, um zu entscheiden, ob Eingaben/Rendering
 * an Menü, Shop oder das eigentliche Spiel delegiert werden.
 * So verhindert man, dass Spiellogik weiterläuft, während der Spieler im Menü ist.
 */
public enum AppScreen {
    /** Hauptmenü mit Start- und Shop-Button. */
    MENU,
    /** Level-Auswahl-Bildschirm. */
    LEVEL_SELECT,
    /** Shop-Bildschirm, auf dem Upgrades gekauft werden können. */
    SHOP,
    /** Aktive Spielansicht (Human- oder Dragon-Phase). */
    GAME
}
