# Architecture — ECHO 2.1

## Modules

- `core` — pure Java + LibGDX headless-safe simulation + rendering. Tests run
  on the JVM without GL.
- `desktop` — LWJGL3 backend, launcher, packaging task (`desktop:dist` fat jar).

## Layers

```
input/InputController ──► screens/GameScreen ──► entities/Player
                                  │                     │
                                  ▼                     ▼
                        graphics/EchoVision ◄── world/World (tiles, occlusion,
                        (pulse sim + reveal)      sound events, memory decay)
                                  │
                                  ▼
                          ai/EnemyManager ──► ai/ListenerEnemy / StalkerEnemy
                          (drains World.sound events each frame)
```

## Key decisions

1. **Simulation is GL-free.** `EchoVision` writes `reveal`/`memory` floats into
   tiles; `GameScreen` maps those to per-tile brightness. This keeps the pixel
   art crisp (no blurry lightmap), runs on integrated GPUs, and makes every
   mechanic unit-testable.
2. **Sound events, not telepathy.** AI consumes `World.SoundEvent`s drained
   once per frame (`EnemyManager.update`). Enemies only "know" the player when
   a real event legitimizes it.
3. **Assets by convention.** `Assets` scans `assets/{sprites,tilesets,ui,artwork,effects}`
   and registers textures with `Nearest` filtering. Missing files fail loudly
   (IllegalArgumentException) instead of rendering garbage.
4. **Save schema.** `SaveData` is plain data; `SaveSystem` wraps it in a
   versioned envelope with CRC-32 and temp-file+move writes. Corrupt/unknown
   versions are treated as "no save".

## Performance notes

- Tile render is viewport-culled (only visible tiles drawn).
- Pulses use an object pool; sound events are pooled and drained per frame.
- `SpriteBatch` is shared; texture binds minimized by directory-scan locality.
- AI thinking is O(enemies x events) per frame — trivial at current entity counts.
