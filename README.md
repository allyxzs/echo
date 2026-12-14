# ECHO 3.0 — The Sound of Darkness

[![CI](https://github.com/allyxzs/echo/actions/workflows/ci.yml/badge.svg)](https://github.com/allyxzs/echo/actions/workflows/ci.yml)
![versão](https://img.shields.io/badge/vers%C3%A3o-3.0.0-63F5E6)
![Java](https://img.shields.io/badge/Java-17%2B-E5AE56)
![LibGDX](https://img.shields.io/badge/LibGDX-1.12.1-2D8CFF)
![licença](https://img.shields.io/badge/licen%C3%A7a-MIT-405E4C)

![ECHO — pulso de ecolocalização revelando a enfermaria](docs/assets/cover.png)

**Todo som revela alguma coisa. Todo som atrai alguma coisa.**

Horror psicológico de furtividade em pixel art 2D top-down. Você acorda no
Complexo E-09, uma instalação de pesquisa subterrânea inundada. Seu
dispositivo experimental de ecolocalização é a única forma de *enxergar* —
e cada emissão é um farol para as criaturas que caçam pelo som.

![ECHO em movimento: da enfermaria ao laboratório, com o Stalker rastreando](docs/assets/demo.gif)

*Quadros renderizados headless a partir da simulação real do jogo (mesmo
mapa, mesma ecolocalização, mesma IA e mesmos sprites) — não é arte
conceitual.*

---

## O capítulo 1 — O Despertar

Enfermaria → depósito (o fusível) → gerador → saída do setor, passando por
laboratório destruído, sala de segurança, manutenção e uma passagem secreta
com um fragmento dos arquivos do E-09. Na 3.0.0 o capítulo é **completável
de ponta a ponta**: as salas da 2.5.0 eram caixas isoladas sem portas e o
jogador nunca saía da enfermaria (80 de 551 tiles alcançáveis; agora 586,
com teste de conectividade provando a rota).

![Mapa do capítulo 1 revelado por pulsos amplificados](docs/assets/mapa.png)

## Como joga

- **Visão por ecolocalização** — 7 tipos de emissão (estalo, passos, assobio,
  pulso eletrônico, grito, distrator arremessado, pulso amplificado), cada um
  com raio, custo de bateria e risco próprios. Os pulsos expandem como
  frentes de onda, são ocluídos por paredes, atenuam com a distância, reagem
  ao material do piso e deixam uma "memória visual" que desvanece.
- **IA movida a som de verdade** — as criaturas nunca leem sua posição; elas
  caçam eventos sonoros reais, abafados por paredes:
  - **O Listener** — cego e hipersensível; investiga qualquer ruído e corre
    para a origem do último pulso forte.
  - **O Stalker** — circula a última posição ouvida, espera o silêncio, ataca
    onde o som veio (se você saiu quieto, ele morde o escuro), recua e volta.
- **Sobrevivência** — vida, fôlego, bateria, inventário utilizável (kit
  médico, bateria sobressalente, distratores, fusível, documento), cadeia de
  objetivos, checkpoints automáticos (fusível e gerador) e manuais no menu
  de pausa, save versionado com checksum e escrita atômica em `~/.echo2`.
- **Interface em pt-BR**, resolução virtual 320×180 com upscale
  nearest-neighbor.

![Sala de segurança: o Listener revelado pelo pulso eletrônico](docs/assets/seguranca.png)

## Controles

| Tecla | Ação |
|---|---|
| WASD / setas | Mover |
| Shift | Correr (faz barulho) |
| Ctrl | Agachar (silencioso, lento) |
| Espaço | Estalo de dedos (curto, barato) |
| E | Assobio (médio) |
| Q | Pulso eletrônico (longo, arriscado) |
| F | Grito (longíssimo, extremo) |
| G | Arremessar distrator |
| R | Pulso amplificado (exige o gerador ligado) |
| X | Interagir / pegar item |
| 1 / 2 | Usar kit médico / bateria |
| Tab | Inventário |
| Esc | Pausar |

## Como rodar

Requisitos: Java 17+ e GPU com OpenGL 2.0+ (integrada serve). Linux,
Windows ou macOS.

```bash
# uma vez: busca o jar oficial do Gradle Wrapper (services.gradle.org)
python3 tools/install_wrapper.py

# jogar
./gradlew desktop:run

# testes (59) + validadores + smoke headless do mapa
make verify

# jar jogável com os assets dentro (roda de qualquer pasta)
./gradlew :desktop:dist
java -jar desktop/build/libs/echo-3.0.0.jar
java -jar desktop/build/libs/echo-3.0.0.jar --smoke   # checagem sem janela
```

![Verificação: testes, validadores e smoke](docs/assets/terminal.png)

## Estrutura do projeto

```
core/     simulação + telas (LibGDX; núcleo sem GL, testável headless)
desktop/  launcher LWJGL3 (+ --smoke/--version)
assets/   sprites/, tilesets/, ui/, audio/, artwork/, shaders/
tools/    validadores de assets/README, empacotamento, bootstrap do wrapper
docs/     design, direção de arte e imagens deste README (docs/assets/)
```

## Estado e limites honestos

**v3.0.0 — o capítulo jogável.** Correções e novidades completas no
[CHANGELOG](CHANGELOG.md). Resumo: mapa conectado e completável, fusível e
pickups reais, IA sem telepatia e com audição abafada por paredes, telas que
não resetam a partida ao pausar, fonte que não quebra na primeira tela,
save schema 4 (saves da 2.5.0 continuam carregando), jar com assets dentro
e 59 testes verdes.

Limites: só o capítulo 1 está implementado (2–6, outras 4 espécies, upgrades
e finais múltiplos são plano — ver `docs/GAME_DESIGN.md`); a verificação
desta versão foi headless (testes, smoke e quadros renderizados da
simulação), sem sessão jogada em janela real nem áudio ouvido de verdade;
a fonte pixel `assets/ui/font.fnt` segue sem o atlas `font.png` (a interface
usa a fonte embutida do LibGDX, que tem acentos).

## Licença

MIT — ver [LICENSE](LICENSE). Arte, áudio e código incluídos são materiais
originais do projeto.

## Créditos

Feito com [LibGDX](https://libgdx.com/). Referências conceituais: Darkwood,
SIGNALIS, Hyper Light Drifter — nenhum asset desses jogos é usado.
