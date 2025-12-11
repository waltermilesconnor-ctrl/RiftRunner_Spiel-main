package com.riftrunner.logic;

import java.awt.Rectangle;
import java.util.List;

import com.riftrunner.core.GameState;
import com.riftrunner.util.Config;

/**
 * Repräsentiert den steuerbaren Spieler. Enthält Position, Bewegung, Kollisionen
 * und Zustände (z. B. ob menschliche oder Drachen-Form aktiv ist).
 */
public class Player {
    /** Aktuelle X-Position in Weltkoordinaten. */
    private int x;
    /** Aktuelle Y-Position in Weltkoordinaten (oben ist 0). */
    private int y;
    /** Y-Position aus dem vorherigen Frame für Kollisionsvergleiche. */
    private int previousY;
    /** Horizontale Geschwindigkeit. */
    private int vx;
    /** Vertikale Geschwindigkeit. */
    private int vy;
    /** Flag, ob der Spieler gerade auf festem Untergrund steht. */
    private boolean onGround;
    /** Flag, ob der Spieler sich in der Drachen-Form befindet. */
    private boolean dragonForm;
    /** Ob Double Jump freigeschaltet wurde. */
    private boolean doubleJumpUnlocked;
    /** Wie viele Sprünge aktuell noch verfügbar sind (1 oder 2 mit Double Jump). */
    private int jumpsAvailable;
    /** Phase-Dodge aktiv? Währenddessen keine Hazard-Kollision. */
    private boolean phaseActive;
    /** Restdauer der Phase in Ticks. */
    private int phaseTicksRemaining;
    /** Cooldown für Phase-Dodge. */
    private int phaseCooldownTicks;
    /** Cooldown für Ground Slam. */
    private int groundSlamCooldownTicks;
    /** Stun-Zeit nach Ground Slam Landung. */
    private int groundSlamStunTicks;
    /** Flag, ob ein Slam ausgelöst wurde und auf Landung wartet. */
    private boolean groundSlamArmed;

    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.vx = 0;
        this.vy = 0;
        this.onGround = false;
        this.dragonForm = false;
        this.doubleJumpUnlocked = false;
        this.jumpsAvailable = 1;
    }

    /**
     * Aktualisiert Position und Kollisionen.
     * Vorgehen: erst horizontal bewegen und seitliche Kollisionen auflösen,
     * dann (im Human-Modus) Gravitation anwenden und vertikal Kollisionen prüfen.
     * Dadurch wird vermieden, dass seitliche Kollisionen den Spieler nach oben "klettern" lassen.
     * @param platforms Liste aller Plattformen (statisch + beweglich + Boden-Segmente).
     */
    public void update(List<Platform> platforms) {
        previousY = y;
        int previousX = x;

        // Cooldowns/Timer für Fähigkeiten
        if (phaseCooldownTicks > 0) {
            phaseCooldownTicks--;
        }
        if (phaseActive) {
            phaseTicksRemaining--;
            if (phaseTicksRemaining <= 0) {
                phaseActive = false;
            }
        }
        if (groundSlamCooldownTicks > 0) {
            groundSlamCooldownTicks--;
        }

        int horizontalMove = vx;
        if (groundSlamStunTicks > 0) {
            groundSlamStunTicks--;
            horizontalMove = 0;
        }

        // Horizontale Bewegung
        x += horizontalMove;
        Rectangle bounds = getBounds();
        for (Platform platform : platforms) {
            Rectangle plat = platform.getBounds();
            if (bounds.intersects(plat)) {
                if (vx > 0) {
                    // Von links gegen Plattform laufen: rechtskante des Spielers an linke Kante der Plattform anlegen
                    x = plat.x - getWidth();
                } else if (vx < 0) {
                    // Von rechts gegen Plattform laufen
                    x = plat.x + plat.width;
                }
                bounds = getBounds();
            }
        }

        if (dragonForm) {
            // Drachenform: freie vertikale Bewegung, nur Bildschirm- und Bodenbegrenzung.
            y += vy;
            int groundY = Config.HEIGHT - Config.GROUND_HEIGHT;
            y = Math.max(0, Math.min(y, groundY - getHeight()));
        } else {
            // Human-Form: Gravitation anwenden und vertikale Kollisionen getrennt behandeln.
            vy = Math.min(vy + 1, Config.MAX_FALL_SPEED);
            y += vy;
            onGround = false;
            bounds = getBounds();

            // Vertikale Kollisionen mit Plattformen prüfen.
            for (Platform platform : platforms) {
                Rectangle plat = platform.getBounds();
                if (bounds.intersects(plat)) {
                    // Von oben auf die Plattform fallen (toleranter, falls der Spawn leicht überlappt)
                    if (vy >= 0 && previousY + getHeight() <= plat.y + 24) {
                        y = plat.y - getHeight();
                        vy = 0;
                        onGround = true;
                        resetJumps();
                        if (groundSlamArmed) {
                            groundSlamArmed = false;
                            groundSlamStunTicks = Config.GROUND_SLAM_STUN_TICKS;
                        }
                        bounds = getBounds();
                        break;
                    }
                    // Von unten anstoßen
                    else if (vy < 0 && previousY >= plat.y + plat.height - 2) {
                        y = plat.y + plat.height;
                        vy = 0;
                        bounds = getBounds();
                        break;
                    }
                }
            }
            // Nur gegen oberen Rand klemmen, nach unten darf der Spieler fallen (Tod durch LevelManager).
            y = Math.max(0, y);
        }

        // Spieler darf nach rechts hinauslaufen; Kamera regelt die Ansicht.
        x = Math.max(0, x);
    }

    /**
     * Setzt die horizontale Geschwindigkeit (aus Eingabe berechnet).
     * @param velocity neue horizontale Geschwindigkeit.
     */
    public void setHorizontalVelocity(int velocity) {
        this.vx = velocity;
    }

    /**
     * Setzt die vertikale Geschwindigkeit (nur im Drachenmodus relevant).
     * @param velocity neue vertikale Geschwindigkeit.
     */
    public void setVerticalVelocity(int velocity) {
        this.vy = velocity;
    }

    /**
     * Führt einen Sprung aus, sofern noch Sprünge verfügbar sind.
     * Reduziert die Sprunganzahl und setzt vertikale Geschwindigkeit nach oben.
     */
    public void jump() {
        if (jumpsAvailable > 0) {
            this.vy = -Config.JUMP_STRENGTH;
            this.onGround = false;
            jumpsAvailable--;
        }
    }

    /**
     * Transformiert zwischen Human- und Dragon-Form: setzt Geschwindigkeiten zurück,
     * passt die Höhe an und setzt die Y-Position auf den Startwert.
     * @param state Ziel-Spielphase (Human oder Dragon).
     */
    public void transform(GameState state) {
        this.dragonForm = state == GameState.DRAGON;
        this.vx = 0;
        this.vy = 0;
        this.x = Config.PLAYER_START_X;
        this.y = state == GameState.DRAGON ? Config.DRAGON_START_Y : Config.HUMAN_START_Y;
        if (!dragonForm) {
            resetJumps();
        }
        // Fähigkeiten zurücksetzen beim Formwechsel
        phaseActive = false;
        phaseTicksRemaining = 0;
        groundSlamArmed = false;
        groundSlamStunTicks = 0;
    }

    /** @return Rechteck für Kollisionen basierend auf aktueller Position/Größe. */
    public Rectangle getBounds() {
        return new Rectangle(x, y, getWidth(), getHeight());
    }

    /** @return Breite abhängig von der aktuellen Form (Human/Dragon). */
    public int getWidth() {
        return dragonForm ? Config.DRAGON_WIDTH : Config.HUMAN_WIDTH;
    }

    /** @return Höhe abhängig von der aktuellen Form (Human/Dragon). */
    public int getHeight() {
        return dragonForm ? Config.DRAGON_HEIGHT : Config.HUMAN_HEIGHT;
    }

    /** @return aktuelle X-Position. */
    public int getX() {
        return x;
    }

    /** @return aktuelle Y-Position. */
    public int getY() {
        return y;
    }

    /** @return true, wenn aktuell Drachenform aktiv ist. */
    public boolean isDragonForm() {
        return dragonForm;
    }

    /** @return true, wenn Spieler auf dem Boden/Plattform steht. */
    public boolean isOnGround() {
        return onGround;
    }

    /**
     * Aktiviert/Deaktiviert Double Jump und setzt verfügbare Sprünge neu.
     * @param unlocked true, wenn Double Jump gekauft wurde.
     */
    public void setDoubleJumpUnlocked(boolean unlocked) {
        if (this.doubleJumpUnlocked != unlocked) {
            this.doubleJumpUnlocked = unlocked;
            resetJumps();
        }
    }

    /**
     * Setzt die verfügbaren Sprünge je nach Upgrade (1 ohne, 2 mit Double Jump).
     */
    private void resetJumps() {
        jumpsAvailable = doubleJumpUnlocked ? 2 : 1;
    }

    /**
     * Wird genutzt, um den Spieler zusammen mit einer beweglichen Plattform mitzunehmen.
     * @param deltaX Verschiebung der Plattform in diesem Frame.
     */
    public void addHorizontalOffset(int deltaX) {
        this.x += deltaX;
    }

    /** Aktiviert Phase-Dodge, wenn kein Cooldown läuft. */
    public void triggerPhaseDodge() {
        if (phaseActive || phaseCooldownTicks > 0) {
            return;
        }
        phaseActive = true;
        phaseTicksRemaining = Config.PHASE_DURATION_TICKS;
        phaseCooldownTicks = Config.PHASE_COOLDOWN_TICKS;
    }

    /** Löst Ground Slam in der Luft aus. */
    public void triggerGroundSlam() {
        if (onGround || groundSlamCooldownTicks > 0) {
            return;
        }
        vy = Config.GROUND_SLAM_FORCE;
        onGround = false;
        groundSlamArmed = true;
        groundSlamCooldownTicks = Config.GROUND_SLAM_COOLDOWN_TICKS;
    }

    public boolean isPhaseActive() {
        return phaseActive;
    }

    public int getPhaseCooldownTicks() {
        return phaseCooldownTicks;
    }

    public int getPhaseDurationTicks() {
        return phaseTicksRemaining;
    }

    public int getGroundSlamCooldownTicks() {
        return groundSlamCooldownTicks;
    }

    public int getGroundSlamStunTicks() {
        return groundSlamStunTicks;
    }
}
