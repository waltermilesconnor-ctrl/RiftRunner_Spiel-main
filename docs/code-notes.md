Codebase Notes (Per File)
=========================
Short, direct descriptions of every class and key method/field.

core/
-----
- `GameApplication` – Entry point; builds the `GameLoop` and window, sets title.
- `GameLoop`
  - Owns the main loop (60 FPS), buffer strategy, and dispatches to update/render.
  - Holds input, renderer, player, camera, profile, level manager, and screen/state enums.
  - Screen flow: `AppScreen` MENU/SHOP/GAME; handles mouse clicks for Start/Shop/Back and purchases.
  - Game flow: applies upgrades (double jump), processes input (movement, jump/fire/shockwave), updates player/world, switches HUMAN↔DRAGON, updates camera, renders via `Renderer`.
  - Start resets to human phase, reapplies unlocked upgrades, resets camera bounds.
- `GameState` – Enum for HUMAN vs DRAGON gameplay phase.
- `AppScreen` – Enum for top-level screens: MENU, SHOP, GAME.
- `PlayerProfile`
  - Persists coins and gadget unlocks to `profile.dat` (Java `Properties`).
  - `addCoins`, `spendCoins`, `unlockDoubleJump`, `unlockShockwave`; getters for coins/unlocks.
  - Handles IO gracefully (ignores save errors, defaults on load failure).

graphics/
---------
- `Renderer`
  - `render` chooses between menu, shop, or in-game rendering.
  - Menu/Shop: gradient backgrounds, frosted panels, rounded buttons; shows persistent coin total.
  - Game: draws backgrounds, tiled ground, human/dragon worlds, HUD (coins, ammo/reload, shockwave charges/cooldown, destroyed obstacles).
  - Shockwave visualization: radial cyan pulse around the dragon based on flash timer/range.
- `Camera`
  - Tracks world position; smoothing follow on X; clamps between min/max bounds; Y fixed at 0.
  - Provides offsets and visibility checks for rendering, plus viewport size getters.
- `CharacterRenderer`
  - Draws minimal human/dragon sprites using camera-adjusted positions.
- `BackgroundPainter`
  - Paints background colors based on `GameState` (human vs dragon atmosphere).

input/
------
- `InputHandler`
  - Key listener + mouse adapter; tracks WASD/arrow movement, SPACE (jump/fire), R (shockwave), mouse clicks.
  - “Consume” methods return true once per press for SPACE, shockwave, and mouse click to avoid repeat firing.

levels/
-------
- `LevelManager`
  - Holds procedural level data (platforms, coins, fireballs, obstacles, portal) and ties to `PlayerProfile`.
  - Human:
    - `generateHumanLevel` seeds platforms/coins with spacing bounds; rare ground coins.
    - `extendLevel` adds more platforms/coins ahead of the player lazily.
    - `updateHuman` collects coins (adds to profile), spawns portal on nearest platform ahead after coin threshold, and returns true only when player intersects the portal.
  - Dragon:
    - `enterDragonLevel` clears human objects and resets combat state.
    - `updateDragon` moves/culls obstacles/fireballs, spawns obstacles ahead of camera, resolves projectile hits, and signals collision with player.
  - Combat:
    - Fireballs: 6-shot magazine, 2s reload (`spawnFireball` gated by ammo/reload).
    - Shockwave: requires unlock; 2 charges, 10s cooldown to refill; radial obstacle clear; flash timer for visuals.
  - Exposes HUD data: ammo, reload flag, shockwave charges/cooldown/flash, destroyed obstacles, level coins, total coins, level width, objects lists, portal reference.

logic/
------
- `Player`
  - Position/velocity state, ground flag, dragon form flag, double-jump unlock flag, remaining jumps.
  - Human: gravity + collisions with ground/platforms; landing resets jumps (2 if double jump unlocked).
  - Dragon: free vertical move clamped above ground; horizontal speed capped in `GameLoop`.
  - `jump` consumes available jump; `transform` swaps form/reset velocities/height; `setDoubleJumpUnlocked` adjusts jump count.
- `Platform` – Immutable x/y/width rectangle provider for collision/bounds.
- `Coin` – Collectible; axis-aligned bounds; single-collection toggle.
- `Obstacle` – Moving hazard in dragon mode; shifts left; off-screen cull relative to camera.
- `Fireball` – Projectile; moves right; culled when far past camera.
- `Portal` – Static bounds used to transition to dragon phase.
- `Collision` – (If used) helper for collision logic; currently unused in flow.

ui/
---
- `UiLayout`
  - Central button rectangles for menu/shop (Start, Shop, Back, Double Jump, Shockwave) sized for 1024x640 UI coordinates.

util/
-----
- `Config`
  - All tunables: screen size, ground height, speeds, jump strength, fireball/obstacle speeds, entity sizes, start positions, portal coin requirement, shop costs, dragon speed, shockwave charges/cooldown/range via LevelManager constant, ammo/reload config, etc.

How Pieces Work Together
------------------------
- `GameApplication` → `GameLoop` (window) → `Renderer` for drawing, `InputHandler` for controls, `Camera` for view, `LevelManager` for world data, `PlayerProfile` for persistent coins/unlocks, `Player` for avatar state.
- Menu/Shop clicks change `AppScreen`; Shop uses `PlayerProfile` to spend coins and set unlocks.
- Starting the game resets human level, reapplies unlocks to `Player`, and begins HUMAN play.
- HUMAN: `LevelManager` generates/extends platforms/coins; coins add to profile; portal spawns after coin threshold; entering portal switches to DRAGON.
- DRAGON: obstacles spawn/move; player fires (SPACE) or shockwaves (R if unlocked) limited by ammo/charges/cooldowns; collision sends player back to human with a fresh level.
- Rendering always pulls lists/state from `LevelManager`, positions are offset by `Camera`, and HUD shows persistent coins and combat state.
