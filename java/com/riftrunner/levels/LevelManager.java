package com.riftrunner.levels;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import com.riftrunner.core.GameState;
import com.riftrunner.core.PlayerProfile;
import com.riftrunner.logic.Coin;
import com.riftrunner.logic.Fireball;
import com.riftrunner.logic.MovingPlatform;
import com.riftrunner.logic.Obstacle;
import com.riftrunner.logic.Platform;
import com.riftrunner.logic.Player;
import com.riftrunner.logic.Portal;
import com.riftrunner.logic.Spike;
import com.riftrunner.util.Config;

/**
 * Verwaltet alle Leveldaten und Gameplay-Objekte für Human- und Dragon-Phase.
 * Die Human-Phase ist nun fest definiert: fixe Länge, Portal am Ende mit Coin-Anforderung,
 * prozedurale Muster für Plattformen, Pits, Spikes und seltene bewegliche Plattformen.
 */
public class LevelManager {
    private final PlayerProfile profile;
    private final Random random = new Random();

    // Human-Level Objekte
    private final List<Platform> groundSegments = new ArrayList<>();
    private final List<Platform> staticPlatforms = new ArrayList<>();
    private final List<MovingPlatform> movingPlatforms = new ArrayList<>();
    private final List<Spike> spikes = new ArrayList<>();
    private final List<Coin> coins = new ArrayList<>();
    private Portal portal = null;

    // Dragon-Level Objekte
    private final List<Fireball> fireballs = new ArrayList<>();
    private final List<Obstacle> obstacles = new ArrayList<>();
    // Bird-Level Objekte
    private final List<com.riftrunner.logic.Bird> birds = new ArrayList<>();
    private final List<com.riftrunner.logic.Poop> poops = new ArrayList<>();
    private boolean birdLevelActive = false;

    private int collectedCoins = 0;
    private int destroyedObstacles = 0;
    private int levelWidth = Config.WIDTH;
    private int birdLives = Config.BIRD_LIVES;
    private int damageCooldown = 0;

    // Kampf-/Cooldown-Status für Dragon-Phase
    private static final int MAG_SIZE = 6;
    private static final int RELOAD_TICKS = 120; // ~2 Sekunden bei 60fps
    private static final int SHOCKWAVE_RANGE = 220; // radius around player
    private int ammo = MAG_SIZE;
    private int reloadCooldown = 0;
    private int shockwaveCooldown = 0;
    private int shockwaveCharges = Config.SHOCKWAVE_CHARGES;
    private int shockwaveFlashTicks = 0;
    // Neue Drachenfähigkeiten
    private boolean laserActive = false;
    private int laserTicks = 0;
    private int laserCooldown = 0;
    private int blinkCooldown = 0;
    private int blinkFlashTicks = 0;

    // Human-Death-Status
    private boolean humanDead = false;
    private String deathMessage = "";

    public LevelManager() {
        this(new PlayerProfile());
    }

    public LevelManager(PlayerProfile profile) {
        this.profile = profile;
        generateHumanLevel();
    }

    /**
     * Baut den kompletten Human-Level neu: Plattformen, Pits, Spikes, Coins, bewegliche Plattformen
     * und ein fixes Portal am Ende. Setzt Status zurück.
     */
    public void generateHumanLevel() {
        groundSegments.clear();
        staticPlatforms.clear();
        movingPlatforms.clear();
        spikes.clear();
        coins.clear();
        portal = null;
        collectedCoins = 0;
        humanDead = false;
        deathMessage = "";
        birdLevelActive = false;
        birdLives = Config.BIRD_LIVES;
        damageCooldown = 0;

        // Grundparameter
        int groundY = Config.HEIGHT - Config.GROUND_HEIGHT - 16;
        int x = Config.PLAYER_START_X;
        int targetX = Config.HUMAN_LEVEL_LENGTH;
        int minPlatformWidth = 120;
        int maxPlatformWidth = 160;

        // Starte mit einem sicheren Bodenstück unter dem Spawn, damit der Spieler nicht in ein Gap fällt.
        int startWidth = 260;
        Platform startGround = new Platform(x, groundY, startWidth);
        groundSegments.add(startGround);
        maybePlaceCoinLine(startGround.getX() + 20, startGround.getY() - 40, startGround.getWidth() - 40, 3);
        x += startWidth + 80;

        // Wir platzieren Segment für Segment bis zur Ziel-Länge
        while (x < targetX - 300) { // Platz lassen für Endplattform
            // Entscheide Segment-Typ: 0=normal,1=spike,2=gap,3=moving
            int choice = random.nextInt(100);
            if (choice < 45) {
                x = addNormalSegment(x, groundY, minPlatformWidth, maxPlatformWidth);
            } else if (choice < 65) {
                x = addSpikeSegment(x, groundY, minPlatformWidth, maxPlatformWidth);
            } else if (choice < 80) {
                x = addGapSegment(x, minPlatformWidth);
            } else {
                x = addMovingPlatformSegment(x, groundY);
            }
        }

        // Endplattform + Portal
        int endWidth = 200;
        Platform endPlatform = new Platform(targetX - endWidth, groundY, endWidth);
        groundSegments.add(endPlatform);
        int portalX = endPlatform.getX() + (endPlatform.getWidth() - 64) / 2;
        int portalY = endPlatform.getY() - 80;
        portal = new Portal(portalX, portalY);

        levelWidth = targetX;

        // Sicherstellen, dass genug Coins vorhanden sind
        while (coins.size() < Config.MIN_COINS_FOR_PORTAL + 5) { // kleiner Puffer
            int cx = Config.PLAYER_START_X + random.nextInt(targetX - Config.PLAYER_START_X - 200);
            int cy = groundY - 40 - random.nextInt(120);
            coins.add(new Coin(cx, cy));
        }
    }

    private int addNormalSegment(int startX, int groundY, int minW, int maxW) {
        int width = minW + random.nextInt(maxW - minW + 1);
        Platform ground = new Platform(startX, groundY, width);
        groundSegments.add(ground);
        // Optional höher liegende Plattform
        if (random.nextInt(100) < 40) {
            int y = groundY - 60 - random.nextInt(60);
            staticPlatforms.add(new Platform(startX + 20, y, width - 40));
            maybePlaceCoinLine(startX + 30, y - 30, width - 60, 3);
        }
        placeCoinOnGround(ground);
        return startX + width + random.nextInt(80); // kleiner Abstand zum nächsten Segment
    }

    private int addSpikeSegment(int startX, int groundY, int minW, int maxW) {
        int width = minW + random.nextInt(maxW - minW + 1);
        Platform ground = new Platform(startX, groundY, width);
        groundSegments.add(ground);
        placeCoinOnGround(ground);

        // Spike-Gruppe: max 2 nebeneinander
        int spikesInGroup = 1 + random.nextInt(Config.MAX_SPIKES_IN_GROUP);
        int spikeStart = startX + 10 + random.nextInt(Math.max(10, width - (spikesInGroup * Config.SPIKE_WIDTH) - 20));
        for (int i = 0; i < spikesInGroup; i++) {
            int sx = spikeStart + i * Config.SPIKE_WIDTH;
            spikes.add(new Spike(sx, groundY - Config.SPIKE_HEIGHT));
        }

        // Nach Spike-Gruppe etwas Abstand
        return startX + width + 80;
    }

    private int addGapSegment(int startX, int minW) {
        int gapWidth = 60 + random.nextInt(Math.max(1, Config.MAX_PIT_WIDTH - 60));
        gapWidth = Math.min(gapWidth, Config.MAX_PIT_WIDTH);
        // Start- und Landeplattform, damit der Sprung fair bleibt
        int takeoffWidth = minW;
        int landingWidth = minW;
        int groundY = Config.HEIGHT - Config.GROUND_HEIGHT - 16;
        groundSegments.add(new Platform(startX, groundY, takeoffWidth));
        int landingX = startX + takeoffWidth + gapWidth;
        groundSegments.add(new Platform(landingX, groundY, landingWidth));
        return landingX + landingWidth + random.nextInt(60);
    }

    private int addMovingPlatformSegment(int startX, int groundY) {
        int width = 120;
        int left = startX + 20;
        int right = left + 180;
        int y = groundY - 100 - random.nextInt(40);
        MovingPlatform mp = new MovingPlatform(left, y, width, left - 40, right + 40);
        movingPlatforms.add(mp);
        // Unter der beweglichen Plattform ein Bodenstück, damit der Sprung fair ist
        groundSegments.add(new Platform(startX, groundY, 200));
        maybePlaceCoinLine(left + 20, y - 30, width - 40, 3);
        return startX + 260;
    }

    private void placeCoinOnGround(Platform ground) {
        if (random.nextInt(100) < 60) {
            int cx = ground.getX() + 20 + random.nextInt(Math.max(10, ground.getWidth() - 40));
            int cy = ground.getY() - 30;
            coins.add(new Coin(cx, cy));
        }
    }

    private void maybePlaceCoinLine(int startX, int y, int span, int count) {
        for (int i = 0; i < count; i++) {
            coins.add(new Coin(startX + (i * span) / Math.max(1, count - 1), y));
        }
    }

    /**
     * Human-Level Update: bewegt bewegliche Plattformen, zieht den Spieler mit,
     * sammelt Coins ein, prüft Spikes/Pits/Portal.
     * @return true, wenn der Spieler das Portal aktiv und betreten hat.
     */
    public boolean updateHuman(Player player) {
        if (humanDead) {
            return false;
        }

        // Bewegliche Plattformen updaten
        for (MovingPlatform mp : movingPlatforms) {
            mp.update();
        }

        // Spieler mit Plattform mitnehmen, wenn er darauf steht
        for (MovingPlatform mp : movingPlatforms) {
            if (player.isOnGround() && player.getBounds().intersects(mp.getBounds())) {
                player.addHorizontalOffset(mp.getLastDelta());
            }
        }

        // Spieler bewegen inkl. Kollisionen
        player.update(getAllPlatforms());

        // Tod durch Fall ins Void
        if (player.getY() > Config.HEIGHT + Config.DEATH_FALL_MARGIN) {
            humanDead = true;
            deathMessage = "You fell down. Press R to restart.";
            return false;
        }

        // Spike-Kollision
        if (!player.isPhaseActive()) {
            for (Spike spike : spikes) {
                if (player.getBounds().intersects(spike.getBounds())) {
                    humanDead = true;
                    deathMessage = "You were hit by spikes. Press R to restart.";
                    return false;
                }
            }
        }

        // Coins einsammeln
        for (Coin coin : coins) {
            if (coin.tryCollect(player.getBounds())) {
                collectedCoins++;
                profile.addCoins(1);
            }
        }

        // Portal-Check (aktiv nur mit genug Coins)
        boolean portalActive = collectedCoins >= Config.MIN_COINS_FOR_PORTAL;
        if (portal != null && portalActive && player.getBounds().intersects(portal.getBounds())) {
            return true;
        }

        return false;
    }

    /**
     * Dragon-Level Update unverändert (Bewegung + Kollisionen).
     */
    public boolean updateDragon(Player player, int cameraX) {
        if (laserCooldown > 0) {
            laserCooldown--;
        }
        if (blinkCooldown > 0) {
            blinkCooldown--;
        }
        if (blinkFlashTicks > 0) {
            blinkFlashTicks--;
        }
        if (laserActive) {
            laserTicks--;
            if (laserTicks <= 0) {
                laserActive = false;
            }
        }

        if (reloadCooldown > 0) {
            reloadCooldown--;
            if (reloadCooldown == 0) {
                ammo = MAG_SIZE;
            }
        }
        if (shockwaveCooldown > 0) {
            shockwaveCooldown--;
            if (shockwaveCooldown == 0) {
                shockwaveCharges = Config.SHOCKWAVE_CHARGES;
            }
        }
        if (shockwaveFlashTicks > 0) {
            shockwaveFlashTicks--;
        }

        Iterator<Obstacle> obstacleIterator = obstacles.iterator();
        while (obstacleIterator.hasNext()) {
            Obstacle obstacle = obstacleIterator.next();
            obstacle.update();
            if (obstacle.isOffScreen(cameraX)) {
                obstacleIterator.remove();
            }
        }

        if (random.nextInt(20) == 0) {
            int y = 100 + random.nextInt(Config.HEIGHT - 200);
            int spawnX = cameraX + Config.WIDTH + 120 + random.nextInt(120);
            obstacles.add(new Obstacle(spawnX, y));
        }

        Iterator<Fireball> fireballIterator = fireballs.iterator();
        while (fireballIterator.hasNext()) {
            Fireball fireball = fireballIterator.next();
            fireball.update();
            if (fireball.isOffScreen(cameraX)) {
                fireballIterator.remove();
                continue;
            }

            Iterator<Obstacle> obstacleIter = obstacles.iterator();
            boolean hitObstacle = false;
            while (obstacleIter.hasNext()) {
                Obstacle obstacle = obstacleIter.next();
                if (fireball.getBounds().intersects(obstacle.getBounds())) {
                    obstacleIter.remove();
                    destroyedObstacles++;
                    hitObstacle = true;
                    break;
                }
            }

            if (hitObstacle) {
                fireballIterator.remove();
            }
        }

        // Laser-Beam entfernt Hindernisse im Strahl
        if (laserActive) {
            int beamX = player.getX() + player.getWidth();
            int beamY = player.getY() + player.getHeight() / 2 - Config.LASER_BEAM_WIDTH / 2;
            java.awt.Rectangle beam = new java.awt.Rectangle(beamX, beamY, Config.LASER_BEAM_LENGTH, Config.LASER_BEAM_WIDTH);
            Iterator<Obstacle> laserIter = obstacles.iterator();
            while (laserIter.hasNext()) {
                Obstacle obstacle = laserIter.next();
                if (beam.intersects(obstacle.getBounds())) {
                    laserIter.remove();
                    destroyedObstacles++;
                }
            }
        }

        for (Obstacle obstacle : obstacles) {
            if (player.getBounds().intersects(obstacle.getBounds())) {
                return true;
            }
        }
        return false;
    }

    public void activateShockwave(Player player) {
        if (shockwaveCooldown > 0 || shockwaveCharges <= 0) {
            return;
        }
        int centerX = player.getX() + player.getWidth() / 2;
        int centerY = player.getY() + player.getHeight() / 2;
        int radiusSq = SHOCKWAVE_RANGE * SHOCKWAVE_RANGE;
        Iterator<Obstacle> obstacleIterator = obstacles.iterator();
        while (obstacleIterator.hasNext()) {
            Obstacle obstacle = obstacleIterator.next();
            int obstacleCenterX = obstacle.getX() + 16;
            int obstacleCenterY = obstacle.getY() + 16;
            int dx = obstacleCenterX - centerX;
            int dy = obstacleCenterY - centerY;
            if (dx * dx + dy * dy <= radiusSq) {
                obstacleIterator.remove();
                destroyedObstacles++;
            }
        }
        shockwaveCharges--;
        if (shockwaveCharges == 0) {
            shockwaveCooldown = Config.SHOCKWAVE_COOLDOWN_TICKS;
        }
        shockwaveFlashTicks = 12;
    }

    /** Aktiviert den Laser-Beam im Drachenmodus. */
    public void activateLaserBeam(Player player) {
        if (laserActive || laserCooldown > 0) {
            return;
        }
        laserActive = true;
        laserTicks = Config.LASER_DURATION_TICKS;
        laserCooldown = Config.LASER_COOLDOWN_TICKS;
    }

    /** Teleportiert den Drachen nach vorn (Blink Dash). */
    public void activateBlinkDash(Player player) {
        if (blinkCooldown > 0) {
            return;
        }
        player.addHorizontalOffset(Config.BLINK_DASH_DISTANCE);
        blinkCooldown = Config.BLINK_DASH_COOLDOWN_TICKS;
        blinkFlashTicks = 8;
    }

    public void spawnFireball(Player player) {
        if (laserActive || reloadCooldown > 0 || ammo <= 0) {
            return;
        }
        int fireballX = player.getX() + player.getWidth();
        int fireballY = player.getY() + player.getHeight() / 2;
        fireballs.add(new Fireball(fireballX, fireballY));
        ammo--;
        if (ammo == 0) {
            reloadCooldown = RELOAD_TICKS;
        }
    }

    /**
     * Setzt den Human-Level (inkl. Tod-Status) zurück.
     */
    public void resetToHuman() {
        portal = null;
        fireballs.clear();
        obstacles.clear();
        destroyedObstacles = 0;
        ammo = MAG_SIZE;
        reloadCooldown = 0;
        shockwaveCooldown = 0;
        shockwaveCharges = Config.SHOCKWAVE_CHARGES;
        shockwaveFlashTicks = 0;
        laserActive = false;
        laserTicks = 0;
        laserCooldown = 0;
        blinkCooldown = 0;
        blinkFlashTicks = 0;
        birds.clear();
        poops.clear();
        birdLives = Config.BIRD_LIVES;
        damageCooldown = 0;
        birdLevelActive = false;
        generateHumanLevel();
    }

    /**
     * Bereitet die Drachenphase vor: setzt Projektile/Hindernisse zurück und munitioniert nach.
     */
    public void enterDragonLevel() {
        fireballs.clear();
        obstacles.clear();
        destroyedObstacles = 0;
        ammo = MAG_SIZE;
        reloadCooldown = 0;
        shockwaveCharges = Config.SHOCKWAVE_CHARGES;
        shockwaveCooldown = 0;
        shockwaveFlashTicks = 0;
        laserActive = false;
        laserTicks = 0;
        laserCooldown = 0;
        blinkCooldown = 0;
        blinkFlashTicks = 0;
        birds.clear();
        poops.clear();
        birdLives = Config.BIRD_LIVES;
        damageCooldown = 0;
        birdLevelActive = false;
    }

    public List<Platform> getGroundSegments() {
        return groundSegments;
    }

    public List<Platform> getStaticPlatforms() {
        return staticPlatforms;
    }

    public List<MovingPlatform> getMovingPlatforms() {
        return movingPlatforms;
    }

    public List<Spike> getSpikes() {
        return spikes;
    }

    public List<Coin> getCoins() {
        return coins;
    }

    public List<Fireball> getFireballs() {
        return fireballs;
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    public Portal getPortal() {
        return portal;
    }

    public int getCollectedCoins() {
        return collectedCoins;
    }

    public int getTotalCoins() {
        return coins.size();
    }

    public int getLevelWidth() {
        return levelWidth;
    }

    public int getDestroyedObstacles() {
        return destroyedObstacles;
    }

    public int getAmmo() {
        return ammo;
    }

    public boolean isReloading() {
        return reloadCooldown > 0;
    }

    public int getShockwaveCharges() {
        return shockwaveCharges;
    }

    public int getShockwaveCooldown() {
        return shockwaveCooldown;
    }

    public int getShockwaveFlashTicks() {
        return shockwaveFlashTicks;
    }

    public int getShockwaveRange() {
        return SHOCKWAVE_RANGE;
    }

    public boolean isLaserActive() {
        return laserActive;
    }

    public int getLaserTicks() {
        return laserTicks;
    }

    public int getLaserCooldown() {
        return laserCooldown;
    }

    public int getBlinkCooldown() {
        return blinkCooldown;
    }

    public int getBlinkFlashTicks() {
        return blinkFlashTicks;
    }

    public int getBirdLives() {
        return birdLives;
    }

    public List<com.riftrunner.logic.Bird> getBirds() {
        return birds;
    }

    public List<com.riftrunner.logic.Poop> getPoops() {
        return poops;
    }

    public boolean isHumanDead() {
        return humanDead;
    }

    public String getDeathMessage() {
        return deathMessage;
    }

    public void clearDeath() {
        humanDead = false;
        deathMessage = "";
    }

    public boolean isPortalActive() {
        return collectedCoins >= Config.MIN_COINS_FOR_PORTAL;
    }

    /**
     * Kombiniert alle Plattformen (Boden, statisch, beweglich) für Kollisionen.
     */
    public List<Platform> getAllPlatforms() {
        List<Platform> all = new ArrayList<>();
        all.addAll(groundSegments);
        all.addAll(staticPlatforms);
        all.addAll(movingPlatforms);
        return all;
    }

    /**
     * Generiert das Vogel-Level (Level 3) ähnlich dem Human-Level, aber ohne Coin-Anforderung.
     */
    public void generateBirdLevel() {
        birdLevelActive = true;
        groundSegments.clear();
        staticPlatforms.clear();
        movingPlatforms.clear();
        spikes.clear();
        coins.clear();
        birds.clear();
        poops.clear();
        portal = null;
        collectedCoins = 0;
        humanDead = false;
        deathMessage = "";
        birdLives = Config.BIRD_LIVES;
        damageCooldown = 0;

        int groundY = Config.HEIGHT - Config.GROUND_HEIGHT - 16;
        int x = Config.PLAYER_START_X;
        int targetX = Config.HUMAN_LEVEL_LENGTH;
        int minPlatformWidth = 120;
        int maxPlatformWidth = 160;

        // Startboden
        int startWidth = 260;
        Platform startGround = new Platform(x, groundY, startWidth);
        groundSegments.add(startGround);
        x += startWidth + 80;

        while (x < targetX - 300) {
            int choice = random.nextInt(100);
            if (choice < 50) {
                x = addNormalSegment(x, groundY, minPlatformWidth, maxPlatformWidth);
            } else if (choice < 70) {
                x = addGapSegment(x, minPlatformWidth);
            } else {
                x = addMovingPlatformSegment(x, groundY);
            }
            // Chance, einen Vogel über diesem Abschnitt zu platzieren
            if (random.nextInt(100) < 30) {
                int birdY = groundY - 140 - random.nextInt(80);
                birds.add(new com.riftrunner.logic.Bird(x - 120, birdY, x - 200, x + 200));
            }
        }

        // Endplattform + Portal (immer aktiv)
        int endWidth = 200;
        Platform endPlatform = new Platform(targetX - endWidth, groundY, endWidth);
        groundSegments.add(endPlatform);
        int portalX = endPlatform.getX() + (endPlatform.getWidth() - 64) / 2;
        int portalY = endPlatform.getY() - 80;
        portal = new Portal(portalX, portalY);
        levelWidth = targetX;
    }

    /**
     * Update-Logik für Vogel-Level: Vögel bewegen, Kacke droppen, Schaden/Leben prüfen, Portal.
     */
    public boolean updateBird(Player player) {
        // Bewegliche Plattformen updaten
        for (MovingPlatform mp : movingPlatforms) {
            mp.update();
        }
        for (MovingPlatform mp : movingPlatforms) {
            if (player.isOnGround() && player.getBounds().intersects(mp.getBounds())) {
                player.addHorizontalOffset(mp.getLastDelta());
            }
        }

        // Spieler bewegen
        player.update(getAllPlatforms());

        int groundY = Config.HEIGHT - Config.GROUND_HEIGHT - 16;

        // Vögel updaten und ggf. Kacke droppen
        for (com.riftrunner.logic.Bird bird : birds) {
            bird.update();
            if (bird.shouldDrop()) {
                poops.add(new com.riftrunner.logic.Poop(bird.getX(), bird.getY() + 20));
                bird.resetCooldown();
            }
        }

        // Kacke updaten und entfernen, wenn abgelaufen
        Iterator<com.riftrunner.logic.Poop> poopIter = poops.iterator();
        while (poopIter.hasNext()) {
            com.riftrunner.logic.Poop poop = poopIter.next();
            poop.update(groundY);
            if (poop.shouldDespawn()) {
                poopIter.remove();
            }
        }

        // Coins einsammeln, damit der Spieler auch hier Fortschritt hat
        for (Coin coin : coins) {
            if (coin.tryCollect(player.getBounds())) {
                collectedCoins++;
                profile.addCoins(1);
            }
        }

        // Schaden durch Pits
        if (player.getY() > Config.HEIGHT + Config.DEATH_FALL_MARGIN) {
            applyDamage("Du bist gefallen! -1 Leben");
            player.transform(GameState.BIRD);
        }

        if (damageCooldown > 0) {
            damageCooldown--;
        }

        // Kollision mit Spikes (nur -1 Leben, nicht sofort tot)
        if (!player.isPhaseActive() && damageCooldown == 0) {
            for (Spike spike : spikes) {
                if (player.getBounds().intersects(spike.getBounds())) {
                    applyDamage("Stachel getroffen! -1 Leben");
                    break;
                }
            }
        }

        // Kollision mit Kacke (fliegend oder am Boden)
        if (damageCooldown == 0) {
            for (com.riftrunner.logic.Poop poop : poops) {
                if (player.getBounds().intersects(poop.getBounds())) {
                    applyDamage("Kacke getroffen! -1 Leben");
                    break;
                }
            }
        }

        // Portal immer aktiv im Vogel-Level
        if (portal != null && player.getBounds().intersects(portal.getBounds())) {
            return true;
        }

        // Wenn keine Leben mehr: als Tod behandeln
        if (birdLives <= 0) {
            humanDead = true;
            deathMessage = "Keine Leben mehr. R = Restart, M = Menü";
        }
        return false;
    }

    /** Hilfsfunktion: zieht Leben ab und setzt kurzen Unverwundbarkeits-Timer. */
    private void applyDamage(String message) {
        birdLives--;
        damageCooldown = Config.DAMAGE_COOLDOWN_TICKS;
        deathMessage = message;
        if (birdLives <= 0) {
            humanDead = true;
        }
    }
}
