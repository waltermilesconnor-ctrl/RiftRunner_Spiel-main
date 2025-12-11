package com.riftrunner.core;

import java.awt.Canvas;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferStrategy;

import javax.swing.JFrame;

import com.riftrunner.graphics.Camera;
import com.riftrunner.graphics.Renderer;
import com.riftrunner.input.InputHandler;
import com.riftrunner.levels.LevelManager;
import com.riftrunner.logic.Player;
import com.riftrunner.ui.UiLayout;
import com.riftrunner.util.Config;

/**
 * Zentrale Spielschleife. Verwaltet Zustände, Eingaben, Spiellogik-Update und Rendering.
 * Der Loop läuft im eigenen Thread und schaltet zwischen Menüs (AppScreen) und Spielphasen (GameState) um.
 */
public class GameLoop extends Canvas implements Runnable {
    /** Zeichnet Menü und Spielwelt. Wird einmal pro Frame genutzt. */
    private final Renderer renderer = new Renderer();
    /** Liest Tastatur- und Mausklicks aus. Teilt Tastenabfragen in "gedrückt" und "einmalig" auf. */
    private final InputHandler inputHandler = new InputHandler();
    /** Persistente Spielerdaten (Coins, Upgrades), werden an Level und HUD weitergereicht. */
    private final PlayerProfile profile = new PlayerProfile();
    /**
     * Verwalter für Level, Gegner, Projektile, Coins usw., nutzt das Profil für dauerhafte Coins.
     * Warum hier gehalten: GameLoop fragt ihn in jeder Phase ab, statt neue Instanzen zu erzeugen.
     */
    private final LevelManager levelManager = new LevelManager(profile);
    /** Kamera für Offset/Clamping der Welt, damit das Rendering weiß, was sichtbar ist. */
    private final Camera camera = new Camera();
    /** Spieler-Objekt mit Position, Physik und Form (Human/Dragon). */
    private final Player player = new Player(Config.PLAYER_START_X, Config.HUMAN_START_Y);

    /** Flag, ob der Loop weiterlaufen soll; wird beim Stoppen gesetzt. */
    private volatile boolean running;
    /** Thread, in dem der Loop getaktet wird; trennt Spielupdate von Event-Thread. */
    private Thread loopThread;
    /** Aktuelle Spielphase (Human/Dragon) bestimmt Bewegungslogik und Rendering. */
    private GameState gameState = GameState.HUMAN;
    /**
     * Aktueller Bildschirm (Menü/Shop/Level-Auswahl/Spiel) bestimmt,
     * ob Eingaben direkt zum Spiel gehen oder nur Buttons ausgewertet werden.
     */
    private AppScreen appScreen = AppScreen.MENU;
    /** Flag, ob der nächste Level freigeschaltet wurde (nach Portal). */
    private boolean nextLevelReady = false;

    /**
     * Richtet die Zeichenfläche ein und registriert Eingabe-Listener.
     * Setzt bevorzugte Größe und deaktiviert automatisches Repaint, da wir selbst rendern.
     * Wichtig: addKeyListener/addMouseListener koppeln InputHandler an dieses Canvas.
     */
    public GameLoop() {
        setPreferredSize(new Dimension(Config.WIDTH, Config.HEIGHT));
        setIgnoreRepaint(true);
        setFocusable(true);
        addKeyListener(inputHandler);
        addMouseListener(inputHandler);
    }

    /**
     * Startet den Loop in einem eigenen Thread, sofern er noch nicht läuft.
     * Warum Thread: Rendering/Update sollen unabhängig vom Event-Dispatch-Thread laufen.
     */
    public void start() {
        if (running) {
            return;
        }
        running = true;
        loopThread = new Thread(this, "RiftRunner-Loop");
        loopThread.start();
    }

    /**
     * Stoppt den Loop und wartet, bis der Thread beendet ist.
     * Sicherer Shutdown: join() blockiert, bis run() beendet wurde.
     */
    public void stop() {
        running = false;
        if (loopThread != null) {
            try {
                loopThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Hauptschleife: ruft Update und Render in fixer Frequenz (60 FPS) auf.
     * Nutzt BufferStrategy für doppelt gepuffertes Zeichnen.
     * Beendet sich, wenn running false gesetzt wird.
     */
    @Override
    public void run() {
        createBufferStrategy(2); // Zwei Puffer vermeiden Flackern.
        BufferStrategy bufferStrategy = getBufferStrategy(); // Merkt sich die Pufferstrategie für jeden Frame.
        long lastUpdate = System.nanoTime();
        final double targetDelta = 1_000_000_000.0 / 60.0; // Zeitbudget pro Frame.

        while (running) {
            long now = System.nanoTime();
            // Nur updaten/rendern, wenn das Zeitbudget erreicht ist (simple Fixed-Step-Loop).
            if (now - lastUpdate >= targetDelta) {
                update(); // Spiellogik.
                render(bufferStrategy); // Zeichnen.
                lastUpdate = now;
            }
            try {
                Thread.sleep(2); // Kleine Pause, um CPU zu schonen.
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Verarbeitet den aktuellen Bildschirmzustand und die Spiellogik.
     * - Menü/Shop: nur Mausklicks auswerten.
     * - Spiel: Eingaben lesen, Spieler bewegen, Level aktualisieren, Phasen wechseln, Kamera bewegen.
     * Wird pro Frame genau einmal aufgerufen, bevor gerendert wird.
     */
    private void update() {
        // Menü-Bildschirm: nur Button-Klicks auswerten, keine Spielphysik.
        if (appScreen == AppScreen.MENU) {
            handleMenu();
            return;
        }

        // Level-Auswahl: Klicks auswerten, keine Spielphysik.
        if (appScreen == AppScreen.LEVEL_SELECT) {
            handleLevelSelect();
            return;
        }

        // Shop-Bildschirm: Käufe und Zurück-Button auswerten.
        if (appScreen == AppScreen.SHOP) {
            handleShop();
            return;
        }

        // Upgrades aus dem Profil auf den Spieler anwenden (z. B. Double Jump).
        player.setDoubleJumpUnlocked(profile.hasDoubleJump());

        // Horizontale Eingaben sammeln.
        int horizontalVelocity = 0;
        if (inputHandler.isLeftPressed()) {
            horizontalVelocity -= Config.PLAYER_SPEED;
        }
        if (inputHandler.isRightPressed()) {
            horizontalVelocity += Config.PLAYER_SPEED;
        }
        if (gameState == GameState.DRAGON) {
            // Im Drachenmodus ist die Geschwindigkeit begrenzt, um das Spiel langsamer zu halten.
            horizontalVelocity = Math.max(-Config.DRAGON_SPEED, Math.min(horizontalVelocity, Config.DRAGON_SPEED));
        }
        player.setHorizontalVelocity(horizontalVelocity);

        // Aktionen auf Tastendruck (einmalig pro Druck).
        boolean spacePressed = inputHandler.consumeSpacePress();
        boolean jumpPressed = inputHandler.consumeJumpPress();
        if ((gameState == GameState.HUMAN || gameState == GameState.BIRD) && jumpPressed) {
            player.jump(); // Springt nur im Human-Modus.
        }
        if (gameState == GameState.DRAGON && spacePressed) {
            levelManager.spawnFireball(player); // Feuerball schießen im Drachenmodus.
        }
        if (gameState == GameState.DRAGON && profile.hasShockwave() && inputHandler.consumeShockwavePress()) {
            levelManager.activateShockwave(player); // Radiale Shockwave, falls gekauft.
        }
        if (gameState == GameState.HUMAN && profile.hasPhaseDodge() && inputHandler.consumePhasePress()) {
            player.triggerPhaseDodge();
        }
        if (gameState == GameState.HUMAN && profile.hasGroundSlam() && inputHandler.consumeSlamPress()) {
            player.triggerGroundSlam();
        }
        if (gameState == GameState.BIRD && profile.hasPhaseDodge() && inputHandler.consumePhasePress()) {
            player.triggerPhaseDodge();
        }
        if (gameState == GameState.BIRD && profile.hasGroundSlam() && inputHandler.consumeSlamPress()) {
            player.triggerGroundSlam();
        }
        if (gameState == GameState.DRAGON && profile.hasLaserBeam() && inputHandler.consumeLaserPress()) {
            levelManager.activateLaserBeam(player);
        }
        if (gameState == GameState.DRAGON && profile.hasBlinkDash() && inputHandler.consumeBlinkPress()) {
            levelManager.activateBlinkDash(player);
        }

        // Vertikale Bewegung nur im Drachenmodus lesen (freies Fliegen).
        if (gameState == GameState.DRAGON) {
            int verticalVelocity = 0;
            if (inputHandler.isUpPressed()) {
                verticalVelocity -= Config.DRAGON_VERTICAL_SPEED;
            }
            if (inputHandler.isDownPressed()) {
                verticalVelocity += Config.DRAGON_VERTICAL_SPEED;
            }
            player.setVerticalVelocity(verticalVelocity);
        }

        // Physik-Update des Spielers inkl. Kollisionen mit Plattformen/Boden.
        if (gameState == GameState.HUMAN || gameState == GameState.BIRD) {
            // Tod-Bildschirm: nur auf Restart warten.
            if (levelManager.isHumanDead()) {
                if (inputHandler.consumeRestartPress()) {
                    if (gameState == GameState.BIRD) {
                        levelManager.generateBirdLevel();
                        player.transform(GameState.BIRD);
                    } else {
                        levelManager.resetToHuman();
                        player.transform(GameState.HUMAN);
                    }
                    camera.setMaxLevelWidth(levelManager.getLevelWidth());
                    camera.setMinLevelX(0);
                } else if (inputHandler.consumeMenuPress()) {
                    // Zurück ins Hauptmenü
                    levelManager.resetToHuman();
                    player.transform(GameState.HUMAN);
                    gameState = GameState.HUMAN;
                    appScreen = AppScreen.MENU;
                    camera.setMaxLevelWidth(levelManager.getLevelWidth());
                    camera.setMinLevelX(0);
                }
                return;
            }

            // Human-Logik inkl. Plattform-/Spike-Kollisionen und Portal-Check.
            boolean finishedHuman = gameState == GameState.HUMAN
                    ? levelManager.updateHuman(player)
                    : levelManager.updateBird(player);
            camera.setMaxLevelWidth(levelManager.getLevelWidth());
            camera.setMinLevelX(0);
            if (finishedHuman) {
                // Portal erreicht: Drachen-Level freischalten und direkt starten.
                if (gameState == GameState.HUMAN) {
                    profile.unlockDragonLevel();
                    levelManager.enterDragonLevel();
                    gameState = GameState.DRAGON;
                    player.transform(GameState.DRAGON);
                    camera.setMaxLevelWidth(player.getX() + Config.WIDTH * 3);
                    camera.setMinLevelX(player.getX() - Config.WIDTH / 2);
                    nextLevelReady = false;
                } else {
                    // Vogel-Level fertig -> zurück zur Level-Auswahl
                    appScreen = AppScreen.LEVEL_SELECT;
                    gameState = GameState.HUMAN;
                    player.transform(GameState.HUMAN);
                    levelManager.resetToHuman();
                    camera.setMaxLevelWidth(levelManager.getLevelWidth());
                    camera.setMinLevelX(0);
                }
            }
        } else {
            // Drachenphase: Spieler bewegen, dann Gegner/Kollisionen prüfen.
            player.update(java.util.Collections.emptyList());
            camera.setMaxLevelWidth(player.getX() + Config.WIDTH * 3);
            boolean hitObstacle = levelManager.updateDragon(player, camera.getX());
            if (hitObstacle) {
                // Bei Kollision zurück ins Level-Menü, damit der Spieler erneut wählen kann.
                gameState = GameState.HUMAN;
                player.transform(gameState);
                levelManager.resetToHuman();
                camera.setMaxLevelWidth(levelManager.getLevelWidth());
                camera.setMinLevelX(0);
                appScreen = AppScreen.LEVEL_SELECT;
                nextLevelReady = false;
            }
        }

        // Kamera folgt dem Spieler (nach Positionsänderungen aufrufen).
        camera.update(player);
    }

    /**
     * Zeichnet den aktuellen Bildschirmzustand über den Renderer.
     * @param bufferStrategy Bereits erzeugte BufferStrategy zum Zeichnen ohne Flackern.
     */
    private void render(BufferStrategy bufferStrategy) {
        renderer.render(bufferStrategy, appScreen, gameState, player, levelManager, camera, profile);
    }

    /**
     * Reagiert auf Mausklicks im Hauptmenü: Start oder Shop öffnen.
     */
    /**
     * Reagiert auf Mausklicks im Hauptmenü: Start (Level-Auswahl) oder Shop oder direkt Level-Auswahl.
     * Hier wird kein Spiel-Update ausgeführt, nur Umschalten des AppScreens.
     */
    private void handleMenu() {
        java.awt.Point click = inputHandler.consumeClick();
        if (click != null) {
            if (UiLayout.START_BUTTON.contains(click)) {
                appScreen = AppScreen.LEVEL_SELECT;
            } else if (UiLayout.SHOP_BUTTON.contains(click)) {
                appScreen = AppScreen.SHOP;
            } else if (UiLayout.LEVEL_MENU_BUTTON.contains(click)) {
                appScreen = AppScreen.LEVEL_SELECT;
            }
        }
    }

    /**
     * Reagiert auf Mausklicks im Shop:
     * - Back: zurück ins Hauptmenü
     * - Upgrade-Buttons: versuchen zu kaufen (Coins werden im Profil abgebucht)
     */
    /**
     * Reagiert auf Mausklicks im Shop:
     * - Back: zurück ins Hauptmenü
     * - Upgrade-Buttons: versuchen zu kaufen (Coins werden im Profil abgebucht)
     */
    private void handleShop() {
        java.awt.Point click = inputHandler.consumeClick();
        if (click != null) {
            if (UiLayout.BACK_BUTTON.contains(click)) {
                appScreen = AppScreen.MENU;
                return;
            }
            if (UiLayout.DOUBLE_JUMP_BUTTON.contains(click)) {
                if (profile.unlockDoubleJump(Config.COST_DOUBLE_JUMP)) {
                    player.setDoubleJumpUnlocked(true);
                }
            }
            if (UiLayout.SHOCKWAVE_BUTTON.contains(click)) {
                profile.unlockShockwave(Config.COST_SHOCKWAVE);
            }
            if (UiLayout.PHASE_BUTTON.contains(click)) {
                profile.unlockPhaseDodge(Config.COST_PHASE_DODGE);
            }
            if (UiLayout.GROUND_SLAM_BUTTON.contains(click)) {
                profile.unlockGroundSlam(Config.COST_GROUND_SLAM);
            }
            if (UiLayout.LASER_BUTTON.contains(click)) {
                profile.unlockLaserBeam(Config.COST_LASER_BEAM);
            }
            if (UiLayout.BLINK_BUTTON.contains(click)) {
                profile.unlockBlinkDash(Config.COST_BLINK_DASH);
            }
        }
    }

    /**
     * Reagiert auf Klicks im Level-Menü: Human/Dragon starten oder zurück.
     */
    /**
     * Reagiert auf Klicks im Level-Menü: Human/Dragon starten oder zurück ins Hauptmenü.
     * Dragon kann nur gestartet werden, wenn er im Profil freigeschaltet ist.
     */
    private void handleLevelSelect() {
        java.awt.Point click = inputHandler.consumeClick();
        if (click != null) {
            if (UiLayout.BACK_BUTTON.contains(click)) {
                appScreen = AppScreen.MENU;
                return;
            }
            if (UiLayout.HUMAN_LEVEL_BUTTON.contains(click)) {
                startHumanLevel();
                return;
            }
            if (UiLayout.DRAGON_LEVEL_BUTTON.contains(click) && profile.isDragonUnlocked()) {
                startDragonLevel();
                return;
            }
            if (UiLayout.BIRD_LEVEL_BUTTON.contains(click)) {
                startBirdLevel();
            }
        }
    }

    /**
     * Setzt den Zustand für einen neuen Durchlauf im Human-Modus.
     * Wird beim Klick auf "Start Game" aufgerufen.
     */
    private void startHumanLevel() {
        appScreen = AppScreen.GAME;
        gameState = GameState.HUMAN;
        levelManager.resetToHuman();
        player.transform(GameState.HUMAN);
        player.setDoubleJumpUnlocked(profile.hasDoubleJump());
        camera.setMaxLevelWidth(levelManager.getLevelWidth());
        camera.setMinLevelX(0);
        nextLevelReady = false;
    }

    private void startDragonLevel() {
        appScreen = AppScreen.GAME;
        gameState = GameState.DRAGON;
        levelManager.enterDragonLevel();
        player.transform(GameState.DRAGON);
        camera.setMaxLevelWidth(player.getX() + Config.WIDTH * 3);
        camera.setMinLevelX(player.getX() - Config.WIDTH / 2);
        nextLevelReady = false;
    }

    // Level 3: Vogel-Level starten (Human-Physik, neue Gegner)
    private void startBirdLevel() {
        appScreen = AppScreen.GAME;
        gameState = GameState.BIRD;
        levelManager.generateBirdLevel();
        player.transform(GameState.BIRD);
        player.setDoubleJumpUnlocked(profile.hasDoubleJump());
        camera.setMaxLevelWidth(levelManager.getLevelWidth());
        camera.setMinLevelX(0);
        nextLevelReady = false;
    }

    /**
     * Baut ein Fenster, hängt den Loop als Canvas ein und startet den Spielthread.
     * @param loop Bereits erzeugter GameLoop.
     * @return Referenz auf das geöffnete JFrame.
     */
    public static JFrame createWindowAndStart(GameLoop loop) {
        JFrame frame = new JFrame("Rift Runner");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.add(loop);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                loop.stop();
                frame.dispose();
            }
        });
        loop.start();
        return frame;
    }
}
