package com.riftrunner.core;

/**
 * High-level states the game can be in.
 */
/**
 * Beschreibt, in welcher Spielphase sich der Spieler befindet.
 * Diese Information steuert Physik (Schwerkraft vs. freies Fliegen),
 * Eingaben (Springen vs. Feuerball/Shockwave) und Rendering (Hintergrund, HUD).
 */
public enum GameState {
    /** Mensch-Phase: Plattformen, Springen, Münzen sammeln. */
    HUMAN,
    /** Drachen-Phase: Fliegen, Feuerbälle, Shockwave. */
    DRAGON,
    /** Level 3: Mensch-Gameplay mit fliegenden Vögeln/Kacke-Angriffen. */
    BIRD
}
