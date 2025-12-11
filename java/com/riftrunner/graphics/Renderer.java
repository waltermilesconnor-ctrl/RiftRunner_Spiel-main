package com.riftrunner.graphics;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferStrategy;

import com.riftrunner.core.AppScreen;
import com.riftrunner.core.GameState;
import com.riftrunner.core.PlayerProfile;
import com.riftrunner.levels.LevelManager;
import com.riftrunner.logic.Coin;
import com.riftrunner.logic.Fireball;
import com.riftrunner.logic.Obstacle;
import com.riftrunner.logic.Platform;
import com.riftrunner.logic.Player;
import com.riftrunner.logic.Portal;
import com.riftrunner.ui.UiLayout;
import com.riftrunner.util.Config;

/**
 * Zentrale Zeichenklasse. Rendert je nach AppScreen entweder Menü/Shop
 * oder die eigentliche Spielwelt inklusive HUD.
 */
public class Renderer {

    /**
     * Haupteinstieg zum Zeichnen. Entscheidet anhand des AppScreens,
     * ob Menüs oder die Spielwelt gerendert werden.
     * @param bufferStrategy Doppel-Puffer für flackerfreies Zeichnen.
     * @param appScreen Aktueller Bildschirm (Menu/Shop/Game).
     * @param state Aktueller Spielzustand (Human/Dragon).
     * @param player Spielerreferenz für Position/Form.
     * @param levelManager Leveldaten (Plattformen, Coins, Gegner, Stats).
     * @param camera Kamera für Offsets und Sichtbarkeit.
     * @param profile Persistente Spielerdaten (Coins/Upgrades).
     */
    public void render(BufferStrategy bufferStrategy, AppScreen appScreen, GameState state, Player player, LevelManager levelManager, Camera camera, PlayerProfile profile) {
        Graphics2D g = (Graphics2D) bufferStrategy.getDrawGraphics();
        if (appScreen == AppScreen.MENU) {
            drawMainMenu(g, profile);
        } else if (appScreen == AppScreen.SHOP) {
            drawShop(g, profile);
        } else if (appScreen == AppScreen.LEVEL_SELECT) {
            drawLevelSelect(g, profile);
        } else {
            BackgroundPainter.draw(g, state);

            if (state == GameState.HUMAN) {
                drawHumanLevel(g, player, levelManager, camera);
            } else if (state == GameState.BIRD) {
                drawBirdLevel(g, player, levelManager, camera, profile);
            } else {
                drawDragonGround(g, camera);
                drawDragonLevel(g, player, levelManager, camera);
            }
            drawCoinHud(g, profile, levelManager, state);
            if (state == GameState.HUMAN || state == GameState.BIRD) {
                drawHumanAbilityHud(g, levelManager, player, profile);
            } else {
                drawDragonAbilityHud(g, levelManager);
            }
        }

        g.dispose();
        bufferStrategy.show();
    }

    /**
     * Zeichnet den Human-Level: Spieler, Plattformen, Coins, Portal und HUD-Hinweise.
     */
    private void drawHumanLevel(Graphics2D g, Player player, LevelManager levelManager, Camera camera) {
        int offsetX = camera.getOffsetX();
        int offsetY = camera.getOffsetY();
        
        // Boden-Segmente (mit Gaps) zeichnen
        g.setColor(new Color(80, 60, 40));
        for (Platform ground : levelManager.getGroundSegments()) {
            if (!camera.isVisible(ground.getX(), ground.getY(), ground.getWidth(), 16)) {
                continue;
            }
            int screenX = ground.getX() + offsetX;
            g.fillRect(screenX, ground.getY(), ground.getWidth(), 16);
            g.setColor(new Color(120, 90, 60));
            g.fillRect(screenX, ground.getY(), ground.getWidth(), 4);
            g.setColor(new Color(80, 60, 40));
        }

        // Statische Plattformen
        g.setColor(new Color(90, 70, 50));
        for (Platform platform : levelManager.getStaticPlatforms()) {
            if (!camera.isVisible(platform.getX(), platform.getY(), platform.getWidth(), 16)) {
                continue;
            }
            int screenX = platform.getX() + offsetX;
            g.fillRect(screenX, platform.getY(), platform.getWidth(), 16);
            g.setColor(new Color(140, 110, 80));
            g.fillRect(screenX, platform.getY(), platform.getWidth(), 4);
            g.setColor(new Color(90, 70, 50));
        }

        // Bewegliche Plattformen
        g.setColor(new Color(70, 120, 150));
        for (Platform platform : levelManager.getMovingPlatforms()) {
            if (!camera.isVisible(platform.getX(), platform.getY(), platform.getWidth(), 16)) {
                continue;
            }
            int screenX = platform.getX() + offsetX;
            g.fillRoundRect(screenX, platform.getY(), platform.getWidth(), 16, 8, 8);
            g.setColor(new Color(140, 190, 210));
            g.fillRoundRect(screenX, platform.getY(), platform.getWidth(), 5, 8, 8);
            g.setColor(new Color(70, 120, 150));
        }

        // Spikes
        g.setColor(new Color(180, 180, 190));
        for (com.riftrunner.logic.Spike spike : levelManager.getSpikes()) {
            if (!camera.isVisible(spike.getX(), spike.getY(), spike.getWidth(), spike.getHeight())) {
                continue;
            }
            int baseX = spike.getX() + offsetX;
            int baseY = spike.getY() + spike.getHeight();
            int half = spike.getWidth() / 2;
            int[] xPoints = { baseX, baseX + half, baseX + spike.getWidth() };
            int[] yPoints = { baseY, spike.getY(), baseY };
            g.fillPolygon(xPoints, yPoints, 3);
            g.setColor(new Color(110, 110, 120));
            g.drawPolygon(xPoints, yPoints, 3);
            g.setColor(new Color(180, 180, 190));
        }

        for (Coin coin : levelManager.getCoins()) {
            if (!coin.isCollected()) {
                int screenX = coin.getX() + offsetX;
                if (camera.isVisible(coin.getX(), coin.getY(), 24, 24)) {
                    g.setColor(Color.ORANGE);
                    g.fillOval(screenX, coin.getY(), 24, 24);
                    g.setColor(Color.YELLOW);
                    g.drawOval(screenX, coin.getY(), 24, 24);
                }
            }
        }

        CharacterRenderer.drawPlayer(g, player, offsetX, offsetY);

        // Portal am Levelende (gesperrt/aktiv je nach Coins)
        if (levelManager.getPortal() != null) {
            Portal portal = levelManager.getPortal();
            int screenX = portal.getX() + offsetX;
            if (camera.isVisible(portal.getX(), portal.getY(), portal.getWidth(), portal.getHeight())) {
                boolean active = levelManager.isPortalActive();
                Color core = active ? new Color(80, 180, 255) : new Color(140, 140, 140);
                Color ring = active ? new Color(30, 70, 150) : new Color(90, 90, 90);
                g.setColor(core);
                g.fillOval(screenX + 16, portal.getY() + 10, 32, 60);
                g.setColor(ring);
                g.drawOval(screenX + 16, portal.getY() + 10, 32, 60);
                g.drawOval(screenX + 18, portal.getY() + 12, 28, 56);
                g.setColor(core.brighter());
                g.drawOval(screenX + 20, portal.getY() + 14, 24, 52);

                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 16));
                String label = active
                        ? "Portal aktiv: " + levelManager.getCollectedCoins() + "/" + Config.MIN_COINS_FOR_PORTAL
                        : "Next Level: " + Config.MIN_COINS_FOR_PORTAL + " Coins (du hast " + levelManager.getCollectedCoins() + ")";
                int textWidth = g.getFontMetrics().stringWidth(label);
                g.drawString(label, screenX + portal.getWidth() / 2 - textWidth / 2, portal.getY() - 10);
            }
        }

        // Tod-Overlay
        if (levelManager.isHumanDead()) {
            g.setColor(new Color(0, 0, 0, 160));
            g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);
            g.setColor(Color.WHITE);
            // Versuche eine ritterliche Schrift, fallback auf Serif
            Font gothic = new Font("Old English Text MT", Font.BOLD, 36);
            if (!gothic.getFamily().equals("Old English Text MT")) {
                gothic = new Font("Serif", Font.BOLD, 36);
            }
            g.setFont(gothic);
            String msg = levelManager.getDeathMessage();
            int tw = g.getFontMetrics().stringWidth(msg);
            int centerX = (Config.WIDTH - tw) / 2;
            g.drawString(msg, centerX, Config.HEIGHT / 2);

            g.setFont(new Font("Serif", Font.BOLD, 22));
            String sub = "R = Level neu starten    M = Menü";
            int subW = g.getFontMetrics().stringWidth(sub);
            g.drawString(sub, (Config.WIDTH - subW) / 2, Config.HEIGHT / 2 + 40);
        }
    }

    /**
     * Zeichnet das Vogel-Level: nutzt Human-Plattformen + zusätzliche Vögel/Kacke/Leben-HUD.
     */
    private void drawBirdLevel(Graphics2D g, Player player, LevelManager levelManager, Camera camera, PlayerProfile profile) {
        // Wiederverwenden der Human-Zeichnung für Boden/Plattformen/Spikes/Coins/Portal/Player/Death
        drawHumanLevel(g, player, levelManager, camera);

        int offsetX = camera.getOffsetX();
        // Vögel zeichnen
        g.setColor(new Color(200, 200, 40));
        for (com.riftrunner.logic.Bird bird : levelManager.getBirds()) {
            if (!camera.isVisible(bird.getX(), bird.getY(), 32, 24)) continue;
            int bx = bird.getX() + offsetX;
            g.fillOval(bx, bird.getY(), 32, 20);
            g.setColor(Color.BLACK);
            g.fillOval(bx + 20, bird.getY() + 6, 4, 4); // Auge
            g.setColor(new Color(200, 200, 40));
        }

        // Kacke zeichnen
        g.setColor(new Color(140, 90, 40));
        for (com.riftrunner.logic.Poop poop : levelManager.getPoops()) {
            if (!camera.isVisible(poop.getX(), poop.getY(), Config.POOP_SIZE, Config.POOP_SIZE)) continue;
            int px = poop.getX() + offsetX;
            g.fillOval(px, poop.getY(), Config.POOP_SIZE, Config.POOP_SIZE);
            g.setColor(new Color(90, 60, 30));
            g.drawOval(px, poop.getY(), Config.POOP_SIZE, Config.POOP_SIZE);
            g.setColor(new Color(140, 90, 40));
        }
    }

    /**
     * Zeichnet den Dragon-Level: Spieler, Feuerbälle, Hindernisse und Combat-HUD.
     */
    private void drawDragonLevel(Graphics2D g, Player player, LevelManager levelManager, Camera camera) {
        int offsetX = camera.getOffsetX();
        int offsetY = camera.getOffsetY();
        
        CharacterRenderer.drawPlayer(g, player, offsetX, offsetY);

        // Laser visual
        if (levelManager.isLaserActive()) {
            int beamX = player.getX() + offsetX + player.getWidth();
            int beamY = player.getY() + offsetY + player.getHeight() / 2 - Config.LASER_BEAM_WIDTH / 2;
            g.setColor(new Color(255, 120, 40, 160));
            g.fillRect(beamX, beamY, Config.LASER_BEAM_LENGTH, Config.LASER_BEAM_WIDTH);
            g.setColor(new Color(255, 200, 80));
            g.drawRect(beamX, beamY, Config.LASER_BEAM_LENGTH, Config.LASER_BEAM_WIDTH);
            g.setColor(new Color(255, 180, 80, 200));
            g.fillOval(player.getX() + offsetX + player.getWidth() - 6, player.getY() + offsetY + 6, 16, 12);
        }

        // Shockwave visual
        if (levelManager.getShockwaveFlashTicks() > 0) {
            int alpha = 60 + levelManager.getShockwaveFlashTicks() * 12;
            alpha = Math.min(alpha, 180);
            int radius = levelManager.getShockwaveRange();
            int centerX = player.getX() + offsetX + player.getWidth() / 2;
            int centerY = player.getY() + offsetY + player.getHeight() / 2;
            int diameter = radius * 2;
            g.setColor(new Color(0, 200, 255, alpha));
            g.fillOval(centerX - radius, centerY - radius, diameter, diameter);
            g.setColor(new Color(0, 255, 255, Math.min(220, alpha + 30)));
            g.drawOval(centerX - radius, centerY - radius, diameter, diameter);
        }
        if (levelManager.getBlinkFlashTicks() > 0) {
            int alpha = 120;
            int radius = 30;
            int cx = player.getX() + offsetX + player.getWidth();
            int cy = player.getY() + offsetY + player.getHeight() / 2;
            g.setColor(new Color(255, 255, 255, alpha));
            g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
        }

        for (Fireball fireball : levelManager.getFireballs()) {
            int screenX = fireball.getX() + offsetX;
            if (camera.isVisible(fireball.getX(), fireball.getY(), 24, 14)) {
                g.setColor(Color.RED);
                g.fillOval(screenX, fireball.getY(), 24, 14);
                g.setColor(Color.YELLOW);
                g.fillOval(screenX + 8, fireball.getY() + 4, 8, 6);
            }
        }

        for (Obstacle obstacle : levelManager.getObstacles()) {
            int screenX = obstacle.getX() + offsetX;
            if (camera.isVisible(obstacle.getX(), obstacle.getY(), 32, 32)) {
                g.setColor(Color.BLACK);
                g.fillRect(screenX, obstacle.getY(), 32, 32);
                g.setColor(Color.RED);
                g.drawRect(screenX, obstacle.getY(), 32, 32);
            }
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.drawString("Lava Level! Dodge obstacles, spit fire (SPACE)", 120, 60);
        g.drawString("Destroyed: " + levelManager.getDestroyedObstacles(), 20, Config.HEIGHT - 30);
        if (levelManager.isReloading()) {
            g.drawString("Reloading...", 20, Config.HEIGHT - 60);
        } else {
            g.drawString("Ammo: " + levelManager.getAmmo() + "/6", 20, Config.HEIGHT - 60);
        }
        String shockwaveLabel = levelManager.getShockwaveCooldown() > 0
                ? "Shockwave: cooldown " + (levelManager.getShockwaveCooldown() / 60 + 1) + "s"
                : "Shockwave R: " + levelManager.getShockwaveCharges() + "/" + Config.SHOCKWAVE_CHARGES;
        g.drawString(shockwaveLabel, 20, Config.HEIGHT - 90);
    }

    /**
     * Zeichnet den Boden im Drachen-Level gekachelt über die gesamte Kamerabreite.
     */
    private void drawDragonGround(Graphics2D g, Camera camera) {
        int offsetX = camera.getOffsetX();
        int groundY = Config.HEIGHT - Config.GROUND_HEIGHT;
        
        // Tile ground relative to camera so it always fills the view
        int groundWidth = camera.getWidth();
        int startSegment = camera.getX() / groundWidth - 1;
        for (int i = 0; i < 6; i++) {
            int segment = startSegment + i;
            int screenX = segment * groundWidth + offsetX;
            g.setColor(new Color(80, 60, 40));
            g.fillRect(screenX, groundY, groundWidth, Config.GROUND_HEIGHT);
            g.setColor(new Color(120, 90, 60));
            g.fillRect(screenX, groundY - 10, groundWidth, 10);
        }
    }

    /**
     * Zeichnet das Hauptmenü mit Titel, Coin-Anzeige und Buttons.
     */
    private void drawMainMenu(Graphics2D g, PlayerProfile profile) {
        g.setPaint(new GradientPaint(0, 0, new Color(30, 35, 80), 0, Config.HEIGHT, new Color(10, 10, 30)));
        g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);

        g.setColor(new Color(255, 255, 255, 40));
        g.fillRoundRect(100, 80, Config.WIDTH - 200, Config.HEIGHT - 160, 30, 30);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 52));
        g.drawString("Rift Runner", Config.WIDTH / 2 - 160, 150);

        g.setFont(new Font("Arial", Font.PLAIN, 22));
        g.drawString("Coins: " + profile.getCoins(), 120, 200);

        drawButton(g, UiLayout.START_BUTTON, "Start Game");
        drawButton(g, UiLayout.SHOP_BUTTON, "Shop");
        drawButton(g, UiLayout.LEVEL_MENU_BUTTON, "Level Auswahl");
    }

    /**
     * Zeichnet den Shop-Bildschirm, zeigt Coins und Kaufstatus/Preis der Upgrades.
     */
    private void drawShop(Graphics2D g, PlayerProfile profile) {
        g.setPaint(new GradientPaint(0, 0, new Color(50, 20, 70), Config.WIDTH, Config.HEIGHT, new Color(20, 10, 30)));
        g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);

        g.setColor(new Color(255, 255, 255, 40));
        g.fillRoundRect(80, 60, Config.WIDTH - 160, Config.HEIGHT - 120, 30, 30);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("Shop", Config.WIDTH / 2 - 50, 120);

        g.setFont(new Font("Arial", Font.PLAIN, 22));
        g.drawString("Coins: " + profile.getCoins(), 120, 170);

        String djLabel = profile.hasDoubleJump() ? "Double Jump (Owned)" : "Double Jump - " + Config.COST_DOUBLE_JUMP + " Coins";
        String swLabel = profile.hasShockwave() ? "Shockwave (Owned)" : "Shockwave - " + Config.COST_SHOCKWAVE + " Coins";
        String phaseLabel = profile.hasPhaseDodge() ? "Phase-Dodge (Owned)" : "Phase-Dodge - " + Config.COST_PHASE_DODGE + " Coins";
        String slamLabel = profile.hasGroundSlam() ? "Ground Slam (Owned)" : "Ground Slam - " + Config.COST_GROUND_SLAM + " Coins";
        String laserLabel = profile.hasLaserBeam() ? "Laser Beam (Owned)" : "Laser Beam - " + Config.COST_LASER_BEAM + " Coins";
        String blinkLabel = profile.hasBlinkDash() ? "Blink Dash (Owned)" : "Blink Dash - " + Config.COST_BLINK_DASH + " Coins";

        drawButton(g, UiLayout.DOUBLE_JUMP_BUTTON, djLabel);
        drawButton(g, UiLayout.SHOCKWAVE_BUTTON, swLabel);
        drawButton(g, UiLayout.PHASE_BUTTON, phaseLabel);
        drawButton(g, UiLayout.GROUND_SLAM_BUTTON, slamLabel);
        drawButton(g, UiLayout.LASER_BUTTON, laserLabel);
        drawButton(g, UiLayout.BLINK_BUTTON, blinkLabel);
        drawButton(g, UiLayout.BACK_BUTTON, "Back");
    }

    /**
     * Zeichnet das Level-Auswahl-Menü mit Human/Dragon-Optionen.
     */
    private void drawLevelSelect(Graphics2D g, PlayerProfile profile) {
        g.setPaint(new GradientPaint(0, 0, new Color(28, 32, 70), Config.WIDTH, Config.HEIGHT, new Color(10, 8, 30)));
        g.fillRect(0, 0, Config.WIDTH, Config.HEIGHT);

        // Rahmenfläche
        g.setColor(new Color(255, 255, 255, 35));
        g.fillRoundRect(100, 70, Config.WIDTH - 200, Config.HEIGHT - 140, 28, 28);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("Level wählen", Config.WIDTH / 2 - 120, 130);

        g.setFont(new Font("Arial", Font.PLAIN, 22));
        g.drawString("Coins: " + profile.getCoins(), 140, 190);

        String humanLabel = "Plattform-Run";
        String dragonLabel = profile.isDragonUnlocked() ? "Drachenflug" : "Drachenflug (Locked)";
        String birdLabel = "Vogel-Level (Level 3)";

        // Buttons mit Icons
        drawButtonWithIcon(g, UiLayout.HUMAN_LEVEL_BUTTON, humanLabel, true, profile.isDragonUnlocked() || true);
        drawButtonWithIcon(g, UiLayout.DRAGON_LEVEL_BUTTON, dragonLabel, false, profile.isDragonUnlocked());
        drawButton(g, UiLayout.BIRD_LEVEL_BUTTON, birdLabel);
        drawButton(g, UiLayout.BACK_BUTTON, "Back");
    }

    /**
     * Hilfsfunktion zum Zeichnen eines Buttons mit Schatten, Farbe und Label.
     * @param g Zeichenkontext.
     * @param rect Rechteckposition und -größe des Buttons.
     * @param label Text, der mittig angezeigt wird.
     */
    private void drawButton(Graphics2D g, java.awt.Rectangle rect, String label) {
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRoundRect(rect.x + 4, rect.y + 4, rect.width, rect.height, 18, 18);
        g.setColor(new Color(90, 150, 220));
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 18, 18);
        g.setColor(new Color(20, 30, 50));
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 18, 18);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        int textWidth = g.getFontMetrics().stringWidth(label);
        int textX = rect.x + (rect.width - textWidth) / 2;
        int textY = rect.y + (rect.height + g.getFontMetrics().getAscent()) / 2 - 4;
        g.drawString(label, textX, textY);
    }

    /**
     * Zeichnet die Coin-Anzeige während des Spiels (persistente Coins aus dem Profil).
     */
    private void drawCoinHud(Graphics2D g, PlayerProfile profile, LevelManager levelManager, GameState state) {
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRoundRect(12, 12, 230, 60, 10, 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Coins (gesamt): " + profile.getCoins(), 24, 38);
        if (state == GameState.HUMAN) {
            String runCoins = "Run: " + levelManager.getCollectedCoins() + "/" + Config.MIN_COINS_FOR_PORTAL;
            g.drawString(runCoins, 24, 60);
        } else if (state == GameState.BIRD) {
            g.drawString("Leben: " + levelManager.getBirdLives(), 24, 60);
        }
    }

    /** HUD für Human-Fähigkeiten Phase/Ground Slam. */
    private void drawHumanAbilityHud(Graphics2D g, LevelManager levelManager, Player player, PlayerProfile profile) {
        int x = Config.WIDTH - 220;
        int y = 16;
        if (profile.hasPhaseDodge()) {
            drawCooldownBar(g, x, y, 180, "Phase (E)", player.getPhaseCooldownTicks(), Config.PHASE_COOLDOWN_TICKS, player.isPhaseActive(), player.getPhaseDurationTicks(), Config.PHASE_DURATION_TICKS);
        }
        if (profile.hasGroundSlam()) {
            drawCooldownBar(g, x, y + 28, 180, "Ground Slam (S)", player.getGroundSlamCooldownTicks(), Config.GROUND_SLAM_COOLDOWN_TICKS, false, 0, 1);
        }
    }

    /** HUD für Drachen-Fähigkeiten Shockwave/Laser/Blink. */
    private void drawDragonAbilityHud(Graphics2D g, LevelManager levelManager) {
        int x = Config.WIDTH - 260;
        int y = 16;
        drawCooldownBar(g, x, y, 220, "Shockwave (R)", levelManager.getShockwaveCooldown(), Config.SHOCKWAVE_COOLDOWN_TICKS, levelManager.getShockwaveFlashTicks() > 0, levelManager.getShockwaveFlashTicks(), 12);
        drawCooldownBar(g, x, y + 28, 220, "Laser (F)", levelManager.getLaserCooldown(), Config.LASER_COOLDOWN_TICKS, levelManager.isLaserActive(), levelManager.getLaserTicks(), Config.LASER_DURATION_TICKS);
        drawCooldownBar(g, x, y + 56, 220, "Blink (Shift)", levelManager.getBlinkCooldown(), Config.BLINK_DASH_COOLDOWN_TICKS, levelManager.getBlinkFlashTicks() > 0, levelManager.getBlinkFlashTicks(), 8);
    }

    /**
     * Zeichnet einen einfachen Cooldown-Balken mit optionaler Active-Anzeige.
     */
    private void drawCooldownBar(Graphics2D g, int x, int y, int width, String label, int cooldown, int maxCooldown, boolean active, int activeTicks, int activeMax) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(x, y, width, 20, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString(label, x + 6, y + 14);

        if (active && activeTicks > 0) {
            float pct = Math.min(1f, activeTicks / (float) Math.max(1, activeMax));
            int bar = (int) ((width - 8) * pct);
            g.setColor(new Color(0, 220, 255, 180));
            g.fillRoundRect(x + width - bar - 4, y + 4, bar, 12, 6, 6);
        } else if (cooldown > 0) {
            float pct = cooldown / (float) maxCooldown;
            int bar = (int) ((width - 8) * pct);
            g.setColor(new Color(200, 80, 60, 200));
            g.fillRoundRect(x + width - bar - 4, y + 4, bar, 12, 6, 6);
        } else {
            g.setColor(new Color(90, 200, 120, 200));
            g.fillRoundRect(x + width - 100, y + 4, 96, 12, 6, 6);
        }
    }

    /**
     * Zeichnet einen Button mit einfachem Icon (Mensch oder Flügel) auf der linken Seite.
     */
    private void drawButtonWithIcon(Graphics2D g, java.awt.Rectangle rect, String label, boolean humanIcon, boolean enabled) {
        // Karte mit leicht anderen Farben für Enabled/Locked
        Color base = enabled ? new Color(90, 150, 220) : new Color(70, 70, 70);
        Color shade = enabled ? new Color(0, 0, 0, 60) : new Color(0, 0, 0, 90);
        Color border = new Color(20, 30, 50);

        g.setColor(shade);
        g.fillRoundRect(rect.x + 4, rect.y + 4, rect.width, rect.height, 18, 18);
        g.setColor(base);
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 18, 18);
        g.setColor(border);
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 18, 18);

        // Icon-Badge links
        g.setColor(new Color(0, 0, 0, 50));
        g.fillRoundRect(rect.x + 10, rect.y + 10, 46, rect.height - 20, 14, 14);
        g.setColor(new Color(255, 255, 255, 180));
        if (humanIcon) {
            // Plattform-Symbol (Block + Player-Icon)
            g.drawRect(rect.x + 16, rect.y + rect.height / 2, 34, 6);
            g.drawRect(rect.x + 24, rect.y + rect.height / 2 - 16, 14, 16);
            g.fillOval(rect.x + 26, rect.y + rect.height / 2 - 24, 10, 10);
        } else {
            // Kleiner Drachenkörper mit Flügel (Mini-Silhouette)
            int bx = rect.x + 14;
            int by = rect.y + 12;
            // Rumpf
            g.drawRoundRect(bx, by + 6, 26, 10, 6, 6);
            // Kopf + Schnauze
            g.drawOval(bx + 22, by + 2, 10, 10);
            g.drawLine(bx + 30, by + 7, bx + 36, by + 6);
            g.drawLine(bx + 30, by + 9, bx + 36, by + 10);
            // Auge
            g.fillOval(bx + 28, by + 6, 2, 2);
            // Horn
            g.drawLine(bx + 26, by + 2, bx + 22, by - 4);
            // Flügel (vereinfachte Segelform)
            g.drawArc(bx + 4, by, 16, 14, 200, 140);
            g.drawArc(bx + 8, by + 2, 12, 12, 200, 140);
            // Schwanz
            g.drawLine(bx + 2, by + 10, bx - 4, by + 8);
            g.drawLine(bx - 4, by + 8, bx - 2, by + 12);
        }

        // Text rechts vom Icon
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        int textWidth = g.getFontMetrics().stringWidth(label);
        int textX = rect.x + 70 + (rect.width - 80 - textWidth) / 2;
        int textY = rect.y + (rect.height + g.getFontMetrics().getAscent()) / 2 - 4;
        g.drawString(label, textX, textY);
    }
}
