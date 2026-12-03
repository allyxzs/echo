# ECHO 2.5 — The Sound of Darkness

![ECHO](assets/artwork/banner.png)

**Every sound reveals something. Every sound attracts something.**

A psychological-horror stealth game in 2D top-down pixel art. You wake in
Complex E-09, a drowned underground research facility. Your experimental
echolocation device is the only way to *see* — and every emission is a beacon
for the creatures hunting you by sound.

---

## Gameplay

- **Echolocation vision** — 7 emission types (finger snap, footsteps, whistle,
  electronic pulse, scream, thrown object, amplified pulse), each with its own
  radius, battery cost and risk. Pulses expand as wavefronts, are occluded by
  walls, attenuate with distance and leave a fading "visual memory".
- **Sound-driven AI** — creatures never read your position; they hunt real
  sound events. Two implemented species with distinct behaviors:
  - **The Listener** — blind, hypersensitive; investigates any noise and sprints
    to the last pulse origin.
  - **The Stalker** — circles at a distance, waits for silence, strikes when
    you are vulnerable, retreats and returns.
- **Handcrafted Chapter 1 — The Awakening** — hospital ward, corridors,
  destroyed lab, security room, storage, maintenance, generator room, secret
  passage and sector exit, decorated with beds, monitors, crates, puddles,
  emergency lights and overgrowth.
- **Survival systems** — health, stamina, battery, inventory (medkits, fuses,
  keycards), objective chain, checkpoints with schema-versioned saves
  (checksummed, atomic-ish writes), pause / game over / chapter-complete flows.

![cover](assets/artwork/cover.png)

*Concept art / asset previews — not captured gameplay footage.*

## Controls

| Key | Action |
|---|---|
| WASD / arrows | Move |
| Shift | Run (noise) |
| Ctrl | Crouch (quiet, slow) |
| Space | Finger snap (short, cheap) |
| E | Whistle (medium, medium risk) |
| Q | Electronic pulse (long, high risk) |
| F | Scream (very long, extreme risk) |
| G | Throw object |
| R | Amplified pulse (enormous, critical) |
| X | Interact |
| Tab | Inventory |
| Esc | Pause |

## Requirements

- Java 17+ (bundled via Gradle toolchain)
- OpenGL 2.0+ capable GPU (integrated is fine)
- Linux / Windows / macOS

## Build & run

```bash
# one-time: fetch the official Gradle wrapper jar (services.gradle.org)
python3 tools/install_wrapper.py

# run
./gradlew desktop:run
```

Tests:

```bash
./gradlew test
```

## Project layout

```
core/     engine, gameplay, AI, rendering, save (LibGDX, GLSL 100 shaders)
desktop/  LWJGL3 launcher
assets/   sprites/, tilesets/, ui/, audio/, artwork/, shaders/
tools/    asset validators, packaging, wrapper bootstrap
docs/     design documents
```

## Development status

**v2.5.0 — CI reliability update.** Chapter 1 complete and playable; chapters 2–6,
four additional enemy species, upgrades and multiple endings are planned (see
`docs/GAME_DESIGN.md` roadmap section and `CHANGELOG.md`).

Version 2.5.0 fixes the missing Java import from 2.1.0 and corrects AI tests
that bypassed the game's sound-event dispatcher. CI uses Gradle 9.9.3 and
separate compile, test, and packaging steps so failures identify their stage.
Gradle cache access is disabled in CI to avoid the cache service errors seen
in earlier runs.

## License

MIT — see [LICENSE](LICENSE). The included art, audio, and code are original
project materials.

## Credits

Built with [LibGDX](https://libgdx.com/). The included artwork and audio are
original project assets. Conceptual references: Darkwood, SIGNALIS, Hyper
Light Drifter — no assets from these games are used.
