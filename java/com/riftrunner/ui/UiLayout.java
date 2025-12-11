package com.riftrunner.ui;

import java.awt.Rectangle;

import com.riftrunner.util.Config;

/**
 * Zentrale Definition der Rechtecke für Buttons in Menü und Shop.
 * Hält die Koordinaten/Größen gebündelt, damit Rendering und Klick-Logik konsistent sind.
 */
public final class UiLayout {
    /** Rechteck des Start-Buttons im Hauptmenü. */
    public static final Rectangle START_BUTTON = new Rectangle(Config.WIDTH / 2 - 120, 220, 240, 60);
    /** Rechteck des Shop-Buttons im Hauptmenü. */
    public static final Rectangle SHOP_BUTTON = new Rectangle(Config.WIDTH / 2 - 120, 300, 240, 60);
    /** Rechteck, um ins Level-Menü zu gelangen (alternativ zum Start-Button). */
    public static final Rectangle LEVEL_MENU_BUTTON = new Rectangle(Config.WIDTH / 2 - 120, 380, 240, 60);
    /** Button für Human-Level im Level-Menü. */
    public static final Rectangle HUMAN_LEVEL_BUTTON = new Rectangle(Config.WIDTH / 2 - 180, 220, 360, 70);
    /** Button für Dragon-Level im Level-Menü. */
    public static final Rectangle DRAGON_LEVEL_BUTTON = new Rectangle(Config.WIDTH / 2 - 180, 320, 360, 70);
    /** Button für Vogel-Level (Level 3) im Level-Menü. */
    public static final Rectangle BIRD_LEVEL_BUTTON = new Rectangle(Config.WIDTH / 2 - 180, 420, 360, 70);
    /** Button-Overlay im Spiel, um nach Abschluss zum nächsten Level-Menü zu springen. */
    public static final Rectangle NEXT_LEVEL_BUTTON = new Rectangle(Config.WIDTH - 200, 20, 160, 50);
    /** Rechteck des Zurück-Buttons im Shop. */
    public static final Rectangle BACK_BUTTON = new Rectangle(40, Config.HEIGHT - 100, 160, 50);
    /** Rechteck des Double-Jump-Kauf-Buttons. */
    public static final Rectangle DOUBLE_JUMP_BUTTON = new Rectangle(Config.WIDTH / 2 - 360, 200, 320, 60);
    /** Rechteck des Shockwave-Kauf-Buttons. */
    public static final Rectangle SHOCKWAVE_BUTTON = new Rectangle(Config.WIDTH / 2 + 40, 200, 320, 60);
    /** Phase-Dodge. */
    public static final Rectangle PHASE_BUTTON = new Rectangle(Config.WIDTH / 2 - 360, 280, 320, 60);
    /** Ground Slam. */
    public static final Rectangle GROUND_SLAM_BUTTON = new Rectangle(Config.WIDTH / 2 + 40, 280, 320, 60);
    /** Laser-Beam. */
    public static final Rectangle LASER_BUTTON = new Rectangle(Config.WIDTH / 2 - 360, 360, 320, 60);
    /** Blink Dash. */
    public static final Rectangle BLINK_BUTTON = new Rectangle(Config.WIDTH / 2 + 40, 360, 320, 60);

    /** Utility-Klasse: keine Instanziierung vorgesehen. */
    private UiLayout() {
    }
}
