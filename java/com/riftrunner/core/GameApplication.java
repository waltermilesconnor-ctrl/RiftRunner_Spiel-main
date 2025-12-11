package com.riftrunner.core;

import java.awt.EventQueue;
import javax.swing.JFrame;

/**
 * Entry point that wires up the window and starts the game loop.
 */
/**
 * Einstiegspunkt der Anwendung. Erstellt den GameLoop und öffnet das Fenster.
 * Trennung der Verantwortung: Diese Klasse kennt nur das Bootstrapping,
 * während GameLoop die eigentliche Spiel-Logik enthält.
 */
public final class GameApplication {
    /**
     * Privater Konstruktor verhindert Instanziierung, da nur die main-Methode genutzt wird.
     */
    private GameApplication() {
    }

    /**
     * Startet die Anwendung auf dem AWT-Event-Thread.
     * @param args Kommandozeilenargumente (werden hier nicht verwendet).
     */
    public static void main(String[] args) {
        // EventQueue.invokeLater stellt sicher, dass Swing/AWT auf dem richtigen Thread läuft.
        EventQueue.invokeLater(() -> {
            GameLoop loop = new GameLoop(); // Erstellt den eigentlichen Spiel-Loop.
            JFrame frame = GameLoop.createWindowAndStart(loop); // Baut Fenster und startet Spiel.
            frame.setTitle("Rift Runner"); // Setzt den Fenstertitel.
        });
    }
}
