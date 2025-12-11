package com.riftrunner.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Stores persistent player coins and unlocked gadgets.
 */
/**
 * Speichert den Spielfortschritt (Coins und freigeschaltete Upgrades) dauerhaft in einer Datei.
 * Nutzung: GameLoop -> LevelManager ruft addCoins auf, Shop ruft unlock... auf.
 * Warum: Persistenz sorgt dafür, dass gesammelte Münzen/Upgrades auch nach Beenden des Spiels erhalten bleiben.
 */
public class PlayerProfile {
    /** Schlüsselname für die Coin-Anzahl in der Properties-Datei. */
    private static final String KEY_COINS = "coins";
    /** Schlüsselname, ob Double Jump freigeschaltet wurde. */
    private static final String KEY_DOUBLE_JUMP = "doubleJump";
    /** Schlüsselname, ob Shockwave freigeschaltet wurde. */
    private static final String KEY_SHOCKWAVE = "shockwave";
    /** Schlüsselname, ob der Drachen-Level über das Menü verfügbar ist. */
    private static final String KEY_DRAGON_UNLOCKED = "dragonUnlocked";
    /** Schlüsselname Phase-Dodge. */
    private static final String KEY_PHASE_DODGE = "phaseDodge";
    /** Schlüsselname Ground Slam. */
    private static final String KEY_GROUND_SLAM = "groundSlam";
    /** Schlüsselname Laser-Beam. */
    private static final String KEY_LASER_BEAM = "laserBeam";
    /** Schlüsselname Blink Dash. */
    private static final String KEY_BLINK_DASH = "blinkDash";
    /** Pfad zur Datei, in der das Profil gespeichert wird (Properties-Format). */
    private final Path savePath;
    /** Aktuell verfügbare Coins, die über alle Sessions erhalten bleiben. */
    private int coins;
    /** Flag, ob Double Jump gekauft wurde. */
    private boolean doubleJumpUnlocked;
    /** Flag, ob Shockwave gekauft wurde. */
    private boolean shockwaveUnlocked;
    /** Flag, ob der Drachen-Level freigeschaltet wurde (für Level-Menü). */
    private boolean dragonUnlocked;
    private boolean phaseDodgeUnlocked;
    private boolean groundSlamUnlocked;
    private boolean laserBeamUnlocked;
    private boolean blinkDashUnlocked;

    /**
     * Erstellt ein Profil mit dem Standard-Speicherpfad "profile.dat".
     */
    public PlayerProfile() {
        this(Paths.get("profile.dat"));
    }

    /**
     * Erstellt ein Profil mit einem expliziten Speicherpfad.
     * @param savePath Pfad zur Datei, in der die Daten gesichert werden.
     */
    public PlayerProfile(Path savePath) {
        this.savePath = savePath;
        load(); // Lädt bestehende Daten oder setzt Standardwerte, falls Datei fehlt/fehlerhaft ist.
    }

    /**
     * @return Aktuell gespeicherte Coin-Anzahl (thread-sicher gelesen).
     */
    public synchronized int getCoins() {
        return coins;
    }

    /**
     * @return true, wenn Double Jump bereits gekauft wurde.
     */
    public synchronized boolean hasDoubleJump() {
        return doubleJumpUnlocked;
    }

    /**
     * @return true, wenn Shockwave bereits gekauft wurde.
     */
    public synchronized boolean hasShockwave() {
        return shockwaveUnlocked;
    }

    public synchronized boolean hasPhaseDodge() {
        return phaseDodgeUnlocked;
    }

    public synchronized boolean hasGroundSlam() {
        return groundSlamUnlocked;
    }

    public synchronized boolean hasLaserBeam() {
        return laserBeamUnlocked;
    }

    public synchronized boolean hasBlinkDash() {
        return blinkDashUnlocked;
    }

    /**
     * @return true, wenn der Drachen-Level im Level-Menü anwählbar ist.
     */
    public synchronized boolean isDragonUnlocked() {
        return dragonUnlocked;
    }

    /**
     * Fügt Coins hinzu (z. B. beim Einsammeln im Human-Level) und speichert das Ergebnis sofort.
     * Persistenz direkt hier verhindert Datenverlust bei Absturz zwischen Sessions.
     * @param amount Anzahl der hinzuzufügenden Coins; ignoriert, wenn <= 0.
     */
    public synchronized void addCoins(int amount) {
        if (amount <= 0) {
            return;
        }
        coins += amount;
        save();
    }

    /**
     * Versucht, eine bestimmte Anzahl Coins auszugeben (Shop-Kauf).
     * @param cost Kosten in Coins.
     * @return true, wenn genug Coins vorhanden waren und abgebucht wurden.
     */
    public synchronized boolean spendCoins(int cost) {
        if (cost <= 0) {
            return true; // Kostenfrei gilt als erfolgreich.
        }
        if (coins < cost) {
            return false; // Nicht genug Coins vorhanden.
        }
        coins -= cost;
        save();
        return true;
    }

    /**
     * Kauft das Double-Jump-Upgrade, wenn noch nicht freigeschaltet und genug Coins vorhanden sind.
     * @param cost Preis des Upgrades.
     * @return true, wenn erfolgreich freigeschaltet (oder bereits freigeschaltet).
     */
    public synchronized boolean unlockDoubleJump(int cost) {
        if (doubleJumpUnlocked) {
            return true; // Bereits gekauft.
        }
        if (!spendCoins(cost)) {
            return false; // Zu wenig Coins.
        }
        doubleJumpUnlocked = true;
        save();
        return true;
    }

    /**
     * Kauft das Shockwave-Upgrade, wenn noch nicht freigeschaltet und genug Coins vorhanden sind.
     * @param cost Preis des Upgrades.
     * @return true, wenn erfolgreich freigeschaltet (oder bereits freigeschaltet).
     */
    public synchronized boolean unlockShockwave(int cost) {
        if (shockwaveUnlocked) {
            return true; // Bereits gekauft.
        }
        if (!spendCoins(cost)) {
            return false;
        }
        shockwaveUnlocked = true;
        save();
        return true;
    }

    /**
     * Lädt Profildaten von der Festplatte. Bei Problemen werden Standardwerte genutzt.
     * Rationale: Spiel soll nicht abstürzen, wenn die Datei fehlt oder korrupt ist.
     */
    private void load() {
        Properties props = new Properties();
        if (Files.exists(savePath)) {
            try (InputStream in = Files.newInputStream(savePath)) {
                props.load(in);
            } catch (IOException e) {
                // Bei Fehlern werden einfach Defaultwerte verwendet.
            }
        }
        coins = parseInt(props.getProperty(KEY_COINS), 0);
        doubleJumpUnlocked = Boolean.parseBoolean(props.getProperty(KEY_DOUBLE_JUMP, "false"));
        shockwaveUnlocked = Boolean.parseBoolean(props.getProperty(KEY_SHOCKWAVE, "false"));
        dragonUnlocked = Boolean.parseBoolean(props.getProperty(KEY_DRAGON_UNLOCKED, "false"));
        phaseDodgeUnlocked = Boolean.parseBoolean(props.getProperty(KEY_PHASE_DODGE, "false"));
        groundSlamUnlocked = Boolean.parseBoolean(props.getProperty(KEY_GROUND_SLAM, "false"));
        laserBeamUnlocked = Boolean.parseBoolean(props.getProperty(KEY_LASER_BEAM, "false"));
        blinkDashUnlocked = Boolean.parseBoolean(props.getProperty(KEY_BLINK_DASH, "false"));
    }

    /**
     * Speichert aktuelle Profildaten in die Datei. Fehler werden still ignoriert,
     * damit das Spiel weiterläuft, selbst wenn kein Schreibzugriff möglich ist.
     * Speichern wird nach jeder Änderung aufgerufen, um Datenverlust zu minimieren.
     */
    private void save() {
        Properties props = new Properties();
        props.setProperty(KEY_COINS, Integer.toString(coins));
        props.setProperty(KEY_DOUBLE_JUMP, Boolean.toString(doubleJumpUnlocked));
        props.setProperty(KEY_SHOCKWAVE, Boolean.toString(shockwaveUnlocked));
        props.setProperty(KEY_DRAGON_UNLOCKED, Boolean.toString(dragonUnlocked));
        props.setProperty(KEY_PHASE_DODGE, Boolean.toString(phaseDodgeUnlocked));
        props.setProperty(KEY_GROUND_SLAM, Boolean.toString(groundSlamUnlocked));
        props.setProperty(KEY_LASER_BEAM, Boolean.toString(laserBeamUnlocked));
        props.setProperty(KEY_BLINK_DASH, Boolean.toString(blinkDashUnlocked));
        try {
            if (savePath.getParent() != null) {
                Files.createDirectories(savePath.getParent());
            }
            try (OutputStream out = Files.newOutputStream(savePath)) {
                props.store(out, "RiftRunner player profile");
            }
        } catch (IOException e) {
            // Fehler beim Speichern werden nicht weitergereicht, um das Spiel nicht zu stoppen.
        }
    }

    /**
     * Hilfsmethode zum sicheren Parsen eines Integer-Werts mit Fallback.
     * @param value Wert aus Properties.
     * @param fallback Wert, der genutzt wird, falls Parsen fehlschlägt.
     * @return geparster Integer oder Fallback.
     */
    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /**
     * Schaltet den Drachen-Level frei und speichert den Status.
     */
    public synchronized void unlockDragonLevel() {
        if (!dragonUnlocked) {
            dragonUnlocked = true;
            save();
        }
    }

    public synchronized boolean unlockPhaseDodge(int cost) {
        if (phaseDodgeUnlocked) {
            return true;
        }
        if (!spendCoins(cost)) {
            return false;
        }
        phaseDodgeUnlocked = true;
        save();
        return true;
    }

    public synchronized boolean unlockGroundSlam(int cost) {
        if (groundSlamUnlocked) {
            return true;
        }
        if (!spendCoins(cost)) {
            return false;
        }
        groundSlamUnlocked = true;
        save();
        return true;
    }

    public synchronized boolean unlockLaserBeam(int cost) {
        if (laserBeamUnlocked) {
            return true;
        }
        if (!spendCoins(cost)) {
            return false;
        }
        laserBeamUnlocked = true;
        save();
        return true;
    }

    public synchronized boolean unlockBlinkDash(int cost) {
        if (blinkDashUnlocked) {
            return true;
        }
        if (!spendCoins(cost)) {
            return false;
        }
        blinkDashUnlocked = true;
        save();
        return true;
    }
}
