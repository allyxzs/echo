# CHANGELOG — ECHO

## 2.1.0 — The Sound of Darkness

### Fixed
- Missing classes referenced by the entrypoint implemented completely:
  `ScreenManager`, `MainMenuScreen`, `GameScreen`, `InputController`,
  `SaveSystem` (+ `SaveData`), plus supporting systems (`Assets`, `Inventory`,
  `Prop`, `EnemyManager`, `PauseScreen`, `GameOverScreen`,
  `ChapterCompleteScreen`).
- `Tile.java` no longer declares multiple public top-level types (compile error).
- Shaders rewritten in GLSL 100 (were `#version 150` with `out` vars — broke on
  GL2/older drivers); LibGDX-standard attribute names used.
- `EchoVision` no longer touches GL in its constructor (was untestable and
  leaked a FrameBuffer); simulation is now pure and pooled.
- Build script: `java-library` plugin, pinned `junit-platform-launcher`,
  `desktop:run` working dir fixed to the repo root, fat-jar `dist` task.
- Gradle wrapper restored (gradlew, gradlew.bat, properties + bootstrap script
  that extracts the official jar from services.gradle.org).

### Added
- Handcrafted Chapter 1 map (7 areas + secret passage + exit), objective chain,
  checkpoints, autosave on chapter completion.
- Pixel-art asset pipeline (Pillow scripts) — protagonist 32x32 with 4
  directions x 4 frames, enemies, industrial tileset, props, UI, logo, banner.
- Procedural audio (stdlib WAV synthesis) integrated into `AudioManager` with
  distance attenuation and stereo pan; heartbeat by danger proximity.
- Real JUnit 5 suite: pulse physics, occlusion, decay, player movement/
  collision/battery, AI state transitions, inventory, save schema, asset
  integrity (PNG headers/dimensions, WAV headers).
- GitHub Actions CI: asset validation, README reference validation, build,
  tests, desktop jar artifact.
- Tools: `install_wrapper.py`, `copy_assets_from_v2.py`, `validate_readme.py`,
  `package.py`.

## 2.0.0
- Initial rebuild: LibGDX project skeleton, EchoVision concept, DynamicLighting
  stub, AudioManager, World/Tile, Player, Enemy base + Listener/Stalker drafts,
  GLSL 150 shaders (non-compiling states), asset generation scripts.

## 1.0 (previous repo)
- Prototype: touch-to-pulse demo, placeholder visuals.
