# Architecture — ECHO 3.0

## Modules

- `core` — pure Java + LibGDX simulation and rendering. The simulation
  (world, vision, AI, player, inventory, save) is GL-free and unit-tested
  headless; screens render it.
- `desktop` — LWJGL3 backend, launcher (`--smoke`/`--version` headless
  modes), packaging task (`desktop:dist` fat jar with `assets/` inside).

## Layers

```
input/InputController ──► screens/GameScreen ──► entities/Player
                                  │                     │
                                  ▼                     ▼
                        graphics/EchoVision ◄── world/World (tiles, occlusion,
                        (pulse sim + reveal)      sound events, memory decay)
                                  │                     ▲
                                  ▼                     │
                          ai/EnemyManager ──► ai/ListenerEnemy / StalkerEnemy
                          (drains World sound events each frame)

world/ChapterOne — pure map construction (rooms, corridors, props, pickups),
                   connectivity-tested: spawn → fuse → generator → exit.
systems/SaveSystem — schema-versioned envelope + CRC-32 + atomic rename,
                     pure java.nio (injectable dir for tests).
screens/ScreenManager — queued push/pop stack; resume() on return, show()
                        only once (show builds the world).
```

## Key decisions

1. **Simulation is GL-free.** `EchoVision` writes `reveal`/`memory` floats
   into tiles; `GameScreen` maps those to per-tile brightness. Every
   mechanic is unit-testable without a window.
2. **Sound events, not telepathy.** AI consumes `World.SoundEvent`s drained
   once per frame. Walls muffle events; creatures only know positions a
   sound legitimately revealed, and strikes land on the heard position.
   Drained events are recycled only after dispatch, never while held.
3. **Assets by manifest.** `Assets` loads an explicit file list (directory
   listing does not work inside the fat jar) and caches regions.
4. **Save schema.** `SaveData` is plain data, sanitized on load;
   `SaveSystem` wraps it in a versioned envelope (current 4, reads 3) with
   CRC-32 and temp-file + atomic rename writes.
5. **Chapter as data.** The map is built by `ChapterOne.build()` with no
   engine types, so reachability of every objective is a unit test, and
   `--smoke` proves it from the packaged jar.

## Performance notes

- Pulses are pooled; sound events are pooled with explicit recycle.
- Reveal writes only the expanding ring band, capped at max radius.
- Rendering culls to the camera window; texture regions are cached.
