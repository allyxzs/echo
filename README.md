# Echo 2.0 — The Sound of Darkness

Terror psicológico, sobrevivência, exploração, stealth e aventura.
**Cada som revela algo. Cada som atrai algo.**

---

## Sobre

O jogador acorda no Complexo E-09, uma instalação subterrânea abandonada. Um
incidente experimental eliminou quase toda a iluminação e libertou criaturas que
caçam através de vibrações sonoras. O dispositivo experimental de ecolocalização
revela o ambiente temporariamente — mas também revela a posição do jogador para
as ameaças.

**Stack:** Java 17 · LibGDX 1.12.1 · Gradle · OpenGL · GLSL · OpenAL (via LibGDX) · Tiled · JUnit

---

## Direção artística

- Pixel art autêntica (tiles 16×16)
- Resolução interna reduzida com upscaling nearest-neighbor
- Iluminação dinâmica, névoa volumétrica simulada, partículas
- Paleta original por bioma (sombreamento, texturas desgastadas, animações ambientais)

## Mecânicas principais

- Ecolocalização avançada com ondas radiais, atenuação, reflexão e memória visual
- Áudio posicional com atenuação por superfície
- IA de inimigos baseada em estados (IDLE, PATROL, LISTENING, INVESTIGATING, TRACKING, HUNTING, SEARCHING, ATTACKING, RETREATING, STUNNED)
- Inimigos: The Listener, The Stalker, The Resonant, The Burrower, The Mimic, The Warden
- Inventário, distrações, progressão de equipamentos, checkpoints
- Sistema de salvamento local versionado
- Presets gráficos: Low / Medium / High / Ultra

---

## Estrutura

```text
EchoGame-v2.0.0/
├── core/src/main/java/com/echo/   (áudio, IA, gráficos, mundo, UI, sistemas, salvamento)
├── desktop/                       (launcher)
├── assets/                        (sprites, tilesets, shaders, áudio, mapas, fontes)
├── docs/                          (documentação de design)
├── build.gradle / settings.gradle / gradle.properties
├── .gitignore
├── LICENSE
└── README.md
```

---

## Build e execução

```bash
./gradlew desktop:run
```

---

## Status

Reconstrução em andamento. Este release entrega a base técnica e a primeira
vertical slice do Capítulo 1 — The Awakening.

Não inclui instruções de publicação no GitHub.

## Development Status

Echo 2.0 is an experimental development preview.
The pixel art and audio assets have been generated,
but their integration into the game remains incomplete.
Some required Java classes may be missing.
Compilation, gameplay and automated tests have not yet been validated.
