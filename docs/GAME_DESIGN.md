# Game Design — ECHO 3.0

## Pillars
1. Sound is sight. Sound is danger.
2. The world exists when you're not looking.
3. Short, dense, fair horror.

## Chapter 1 — The Awakening (implemented)
Teaches: snap → whistle → pulse escalation; crouch vs run noise; distraction;
battery economy. Beats: wake in the ward → find the fuse in storage → survive
the Listener in the security wing → power the generator → escape through the
sector door.

## Enemies (2 implemented, 4 planned)

| Enemy | Sense | Implemented behavior |
|---|---|---|
| The Listener | Hearing 320px | IDLE→PATROL→LISTENING→INVESTIGATING→HUNTING→SEARCHING loop, driven by real sound events |
| The Stalker | Hearing 200px + patience | Tracks last known position, circles at ~70px, strikes on silence, retreats after hits |
| The Resonant | — | Planned: punishes electronic pulses, emits fake reveals |
| The Burrower | — | Planned: vibration through floors/metal |
| The Mimic | — | Planned: plays fake footstep/whistle events |
| The Warden | — | Planned: area boss, destroys cover |

## Objectives (Chapter 1)
`Find the emergency generator` → `Restore power to the sector door` (requires
FUSE from storage crate) → `Reach the sector exit` → Chapter complete +
autosave.

## Economy
- Battery: passive drain 0.35/s; snap 1, whistle 4, electronic 12, scream 25,
  amplified 40. Medkit +35 HP, battery pack +40 battery (pickups placed in ch. 1).
- Checkpoints: fuse pickup, generator activation, chapter completion, manual save in pause.

## Endings (planned, not in this release)
The Escape / The Truth / The Sacrifice / The Resonance / The Silence — gated by
documents found, generator choices and final-sector behavior.
