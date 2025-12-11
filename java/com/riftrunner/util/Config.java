package com.riftrunner.util;

/**
 * Zentrale Konfiguration aller einstellbaren Werte des Spiels
 * (Fenstergröße, Geschwindigkeiten, Kosten, Abmessungen usw.).
 * Dient als Sammelstelle, damit Werte an einer Stelle gepflegt werden können.
 */
public final class Config {
    /** Breite des Spielfensters/Kamerafensters. */
    public static final int WIDTH = 1024;
    /** Höhe des Spielfensters/Kamerafensters. */
    public static final int HEIGHT = 640;
    /** Höhe des Bodens (wird vom unteren Bildschirmrand nach oben gemessen). */
    public static final int GROUND_HEIGHT = 80;
    /** Basisgeschwindigkeit des Spielers in der Horizontalen. */
    public static final int PLAYER_SPEED = 7;
    /** Sprungstärke (negative Vertikalgeschwindigkeit). */
    public static final int JUMP_STRENGTH = 16;
    /** Maximale Fallgeschwindigkeit (begrenzt Gravitation). */
    public static final int MAX_FALL_SPEED = 16;
    /** Geschwindigkeit der Feuerbälle im Drachenmodus. */
    public static final int FIREBALL_SPEED = 16;
    /** Geschwindigkeit der Hindernisse (linkes Scrolling) im Drachenmodus. */
    public static final int OBSTACLE_SPEED = 8;
    /** Breite des Drachen-Sprites. */
    public static final int DRAGON_WIDTH = 80;
    /** Höhe des Drachen-Sprites. */
    public static final int DRAGON_HEIGHT = 40;
    /** Breite des Human-Sprites. */
    public static final int HUMAN_WIDTH = 40;
    /** Höhe des Human-Sprites. */
    public static final int HUMAN_HEIGHT = 60;
    /** Start-X-Position des Spielers. */
    public static final int PLAYER_START_X = 100;
    /** Start-Y-Position im Human-Level. */
    public static final int HUMAN_START_Y = HEIGHT - GROUND_HEIGHT - HUMAN_HEIGHT - 32;
    /** Start-Y-Position im Dragon-Level. */
    public static final int DRAGON_START_Y = HEIGHT - 140;
    /** Horizontale Geschwindigkeit im Drachenmodus (begrenzt). */
    public static final int DRAGON_SPEED = 5;
    /** Vertikale Geschwindigkeit im Drachenmodus. */
    public static final int DRAGON_VERTICAL_SPEED = 5;
    /** Länge des Human-Levels in Pixeln (fix, nicht endlos). */
    public static final int HUMAN_LEVEL_LENGTH = 4800;
    /** Mindestanzahl Coins pro Human-Run, um das Portal zu aktivieren. */
    public static final int MIN_COINS_FOR_PORTAL = 15;
    /** Geschwindigkeit für bewegliche Plattformen im Human-Level. */
    public static final int MOVING_PLATFORM_SPEED = 2;
    /** Maximale Breite eines Pits (in Pixeln). */
    public static final int MAX_PIT_WIDTH = 140;
    /** Horizontale Breite einer Spike-Falle. */
    public static final int SPIKE_WIDTH = 28;
    /** Höhe einer Spike-Falle. */
    public static final int SPIKE_HEIGHT = 18;
    /** Marge, ab der ein Fall in die Tiefe als Tod zählt. */
    public static final int DEATH_FALL_MARGIN = 80;
    /** Maximale Anzahl Spikes nebeneinander. */
    public static final int MAX_SPIKES_IN_GROUP = 2;
    /** Kosten des Double-Jump-Upgrades im Shop. */
    public static final int COST_DOUBLE_JUMP = 4;
    /** Kosten des Shockwave-Upgrades im Shop. */
    public static final int COST_SHOCKWAVE = 5;
    /** Kosten Phase-Dodge. */
    public static final int COST_PHASE_DODGE = 8;
    /** Kosten Ground Slam. */
    public static final int COST_GROUND_SLAM = 9;
    /** Kosten Laser-Beam. */
    public static final int COST_LASER_BEAM = 100;
    /** Kosten Blink Dash. */
    public static final int COST_BLINK_DASH = 12;
    /** Cooldown in Ticks für Shockwave-Refresh (10 Sekunden bei 60 FPS). */
    public static final int SHOCKWAVE_COOLDOWN_TICKS = 600; // 10 seconds at 60fps
    /** Anzahl Shockwave-Charges, die ohne Cooldown genutzt werden können. */
    public static final int SHOCKWAVE_CHARGES = 2;
    /** Dauer des Phase-Dodge in Ticks (0.5s bei 60fps). */
    public static final int PHASE_DURATION_TICKS = 30;
    /** Cooldown des Phase-Dodge in Ticks (6s). */
    public static final int PHASE_COOLDOWN_TICKS = 360;
    /** Cooldown des Ground Slam in Ticks (4s). */
    public static final int GROUND_SLAM_COOLDOWN_TICKS = 240;
    /** Stun-Dauer nach Ground Slam Landung (0.1s). */
    public static final int GROUND_SLAM_STUN_TICKS = 6;
    /** Fallgeschwindigkeit des Ground Slam (positive Werte = nach unten). */
    public static final int GROUND_SLAM_FORCE = 26;
    /** Dauer des Laser-Beams in Ticks (3s). */
    public static final int LASER_DURATION_TICKS = 180;
    /** Cooldown des Laser-Beams in Ticks (15s). */
    public static final int LASER_COOLDOWN_TICKS = 900;
    /** Länge des Laser-Beams nach rechts. */
    public static final int LASER_BEAM_LENGTH = 700;
    /** Vertikale Breite des Laser-Beams. */
    public static final int LASER_BEAM_WIDTH = 48;
    /** Cooldown des Blink Dash in Ticks (8s). */
    public static final int BLINK_DASH_COOLDOWN_TICKS = 480;
    /** Distanz des Blink Dash nach rechts. */
    public static final int BLINK_DASH_DISTANCE = 200;
    /** Geschwindigkeit der Vögel im Level 3. */
    public static final int BIRD_SPEED = 2;
    /** Minimaler Cooldown bis ein Vogel Kacke fallen lässt (Ticks). */
    public static final int BIRD_DROP_COOLDOWN_MIN = 120;
    /** Maximaler Cooldown für Kacke (Ticks). */
    public static final int BIRD_DROP_COOLDOWN_MAX = 240;
    /** Fallgeschwindigkeit der Kacke. */
    public static final int POOP_FALL_SPEED = 6;
    /** Zeit, die Kacke am Boden liegen bleibt (Ticks ~2s). */
    public static final int POOP_GROUND_LIFETIME = 120;
    /** Größe der Kacke (Breite/Höhe). */
    public static final int POOP_SIZE = 18;
    /** Lebenspunkte im Vogel-Level. */
    public static final int BIRD_LIVES = 3;
    /** Kurzer Unverwundbarkeits-Timer nach Treffer (Ticks). */
    public static final int DAMAGE_COOLDOWN_TICKS = 30;

    private Config() {
        // Utility class
    }
}
