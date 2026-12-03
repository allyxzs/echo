# CHANGELOG — ECHO

## 2.5.0 — CI and AI test corrections

### Fixed
- AI tests now route emitted sounds through `EnemyManager`, matching the real
  game event path instead of updating enemies without delivering events.
- Adjusted two test sound positions to stay within the Listener's hearing range
  and the Stalker's acquisition threshold.
- Pinned and checksum-verified the Gradle 9.9.3 distribution. The prior CI run
  reported that Gradle 8.10.2 was out of date.

### Improved
- CI now has separate Java compilation, core test, and desktop JAR steps, so
  GitHub Actions identifies which phase fails.
- Updated release labels, README, packaging output, and desktop artifact name
  to version 2.5.0.

## 2.2.0 — Build stability update

### Fixed
- Added the missing `Tile` import in `EchoVision`, which stopped Java
  compilation in the 2.1.0 GitHub Actions run.
- Removed an obsolete local `Array.java` placeholder; LibGDX's `Array` is used
  explicitly across the project.
- Removed a broken asset setup fallback that referred to generator scripts
  not included in the release. The bundled assets are complete and kept intact.
- Corrected the package script to create a ZIP with project files directly at
  its root, ready to unpack into an empty repository.

### Improved
- Updated the GitHub Actions runtimes and Gradle action. Cache access is
  disabled after the reported cache service outage; build, tests, and desktop
  packaging now run in one Gradle command.
- Aligned the Gradle wrapper bootstrap, project version, desktop title, and
  in-game version label to 2.5.0 / Gradle 9.9.3.
- Updated setup and project documentation to match the files actually shipped.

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
