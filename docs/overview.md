Rift Runner – Code Overview
===========================

This document explains the structure and behavior of the current codebase so you can navigate and extend it confidently.

High-Level Architecture
-----------------------
- Entry: `com.riftrunner.core.GameApplication` creates a `GameLoop` and window.
- Loop & screens: `GameLoop` owns the update/render loop, input, camera, level manager, player, and persistent profile. It switches between screens via `AppScreen` (MENU, SHOP, GAME) and game phases via `GameState` (HUMAN, DRAGON).
- Rendering: `graphics.Renderer` draws the active screen, delegating to helpers like `CharacterRenderer`, `BackgroundPainter`, and `Camera` for offsets/visibility.
- World data: `levels.LevelManager` builds and updates platforms, coins, obstacles, fireballs, and portal state, and ties in persistent coins/upgrades from `PlayerProfile`.
- Entities: `logic` package defines lightweight classes for player, platforms, coins, obstacles, fireballs, and portals.
- Input: `input.InputHandler` captures keyboard (WASD/arrow movement, SPACE fire/jump, R shockwave) and mouse clicks for menu/shop.
- Config: `util.Config` centralizes tunable constants (window size, speeds, costs, etc.).

Core Package
------------
- `GameLoop`
  - Manages the main 60 FPS loop, creating the buffer strategy and calling `update()` then `render()`.
  - Screen flow: handles MENU clicks (Start, Shop), SHOP clicks (buy, Back), and enters GAME when Start is pressed.
  - State: tracks `gameState` (HUMAN/DRAGON) and `appScreen` (MENU/SHOP/GAME), plus shared instances: `PlayerProfile`, `LevelManager`, `Player`, `Camera`, `Renderer`, `InputHandler`.
  - Update flow:
    - MENU/SHOP: short-circuits to handle clicks.
    - GAME: applies unlocked upgrades (double jump), reads input, sets velocities, and triggers jump/fire/shockwave.
    - Transitions: HUMAN → DRAGON occurs only when the player enters the portal; DRAGON → HUMAN on obstacle hit.
    - Camera bounds follow player and clamp within the generated level.
  - Start logic resets the human level, reapplies unlocked upgrades, and reinitializes camera bounds.
- `AppScreen`: Enum of top-level screens (MENU, SHOP, GAME).
- `GameState`: Enum of in-game phases (HUMAN, DRAGON).
- `PlayerProfile`
  - Persists coins and unlock flags (`doubleJump`, `shockwave`) to `profile.dat` using a `Properties` file.
  - Methods to add/spend coins and unlock gadgets (enforces cost; unlocks are idempotent).

Graphics Package
----------------
- `Renderer`
  - `render(...)` dispatches based on `AppScreen`: draws menu/shop UI or in-game world.
  - Menu/Shop: gradient backgrounds, frosted panels, rounded buttons; shows current coin total.
  - Game: draws backgrounds, ground tiles (camera-relative tiling), human/dragon levels, HUD (coins, ammo/reload, shockwave charges/cooldown).
  - Shockwave: radial cyan pulse around the dragon when triggered.
- `Camera`
  - Tracks world x/y, clamps to min/max bounds, exposes offsets and visibility checks.
  - Smoothing factor for horizontal follow; vertical locked to 0.
- `CharacterRenderer`
  - Minimal rectangles/ovals for human/dragon sprites; positions apply camera offsets.
- `BackgroundPainter`
  - Colors the backdrop differently per game state (not changed by shop/menu).

Logic Package
-------------
- `Player`
  - State: position, velocities, on-ground flag, dragon form flag, double-jump unlocked flag, and remaining jumps.
  - Movement:
    - Human: gravity + collision with ground/platforms; jump consumes one available jump; landing resets jumps (2 if double-jump unlocked, else 1).
    - Dragon: free vertical movement clamped above the ground; horizontal speed capped in `GameLoop`.
  - Transform resets velocities and Y based on target form; human transform resets jumps.
- `Platform`
  - Immutable x/y/width with bounds for collision.
- `Coin`
  - Axis-aligned rectangle pickup; once collected stays collected.
- `Obstacle`
  - Moves left at `Config.OBSTACLE_SPEED`; off-screen cull uses camera-relative check.
- `Fireball`
  - Moves right at `Config.FIREBALL_SPEED`; culled once far past the camera view.
- `Portal`
  - Static rectangle used to transition to dragon when intersected.

Levels Package
--------------
- `LevelManager`
  - Holds lists of platforms, coins, fireballs, obstacles, and portal plus procedural generation state.
  - Human level:
    - `generateHumanLevel` seeds platforms with reasonable spacing/height and initial coins.
    - `extendLevel` lazily adds platforms/coins ahead of the player; `maybeAddGroundCoin` adds rare floor coins (1/200 chance).
    - `updateHuman` handles coin collection (increments both level count and persistent profile coins), spawns a portal on the nearest platform ahead after `Config.COINS_NEEDED_FOR_PORTAL` coins, and returns true only when the player intersects the portal.
  - Dragon level:
    - `enterDragonLevel` clears human objects and resets ammo/shockwave state.
    - `updateDragon` moves/culls obstacles/fireballs, spawns new flying obstacles ahead of the camera, resolves projectile hits, and signals player collision.
  - Combat:
    - Fireballs: 6-shot magazine with 2s reload; blocked during reload.
    - Shockwave: purchasable gadget. Two charges; when empty, a 10s cooldown refills both. Radial effect clears obstacles within `SHOCKWAVE_RANGE` of the dragon center and triggers a short visual flash.
  - Stats/HUD data: exposes ammo/reload state, destroyed obstacles, shockwave charges/cooldown/flash timer, coins collected in the current level, and total coins.
  - Persistence hook: holds a `PlayerProfile` reference; every collected coin calls `profile.addCoins(1)`.

Input Package
-------------
- `InputHandler`
  - Keyboard: WASD/arrow movement, SPACE (jump/fire), R (shockwave), E not used.
  - Mouse: click position for menu/shop buttons.
  - “Consume” methods return true once per press (SPACE, R, mouse click) to avoid repeat firing.

UI Package
----------
- `UiLayout`
  - Central rectangles for menu/shop buttons (Start, Shop, Back, Double Jump, Shockwave) sized for 1024x640.

Util Package
------------
- `Config`
  - Screen sizes, movement speeds, jump strength, fireball/obstacle speeds, player/dragon dimensions, spawn positions, portal coin requirement, and shop costs.
  - Shockwave config: 2 charges, 10-second cooldown, radial range (220px).

Game Flow Summary
-----------------
1) Start → Main Menu (AppScreen.MENU). Click Start → Game begins in HUMAN. Click Shop → Shop screen.
2) Shop shows coins from `PlayerProfile`; clicking an item spends coins and sets unlock flags. Back returns to menu.
3) Human mode: run/jump, collect coins (persistent), reach portal after coin threshold, and enter it to switch to dragon.
4) Dragon mode: fly, fire SPACE (with reload), trigger shockwave with R (if purchased) up to 2 charges before 10s cooldown, avoid obstacles; collision resets to human with a fresh level.
5) HUD shows coins (persistent), ammo/reload, shockwave charges/cooldown, and destroyed obstacle count.

Controls
--------
- Movement: A/Left, D/Right (and W/S or Up/Down in dragon).
- Jump/Fire: SPACE (jump in human; fireball in dragon).
- Shockwave: R (if purchased).
- Mouse: Menu/Shop buttons.
