# ECHO 3.0.0 — o capítulo jogável

## O que estava quebrado na 2.5.0 (reproduzido antes de corrigir)

- **Capítulo impossível**: salas isoladas sem portas (80/551 tiles
  alcançáveis, preso na enfermaria), nenhum fusível no mundo, porta de
  saída fora da parede e nunca aberta pelo gerador.
- **Crash na primeira tela**: `font.fnt` referencia `font.png`, que nunca
  existiu no repo; menu, HUD, pausa, game over e capítulo completo
  construíam a fonte a partir dele.
- **IA telepática**: Stalker lia `player.pos` no ataque/recuo (seguia
  teleporte silencioso); Listener corria para (0,0) em som médio; audição
  atravessava paredes em força total.
- **Pilha de telas**: um único slot pendente fazia `pop();pop();push()`
  descartar operações e dispor a tela nova; voltar da pausa chamava
  `show()` e reconstruía a partida; "salvar checkpoint" não salvava;
  game over era empilhado a cada frame.
- **Save**: inventário/pickups não persistiam, escrita apagava o save
  anterior antes de mover o novo, valores não eram validados.
- **Jar empacotado sem assets** e loader por listagem de diretório
  (não funciona dentro de jar). `LICENSE` linkado e inexistente.

## Verificação (headless, nesta rodada)

- Compilação completa core+desktop (javac, Java 21, deps do Maven Central).
- JUnit: **59 testes, 0 falhas** (36 anteriores + 23 novos: conectividade
  do capítulo, regressões dos bugs acima, save em disco/migração, telas).
- Smoke do launcher: `reachable=586 fuse=true generator=true exitHall=true`.
- GIF/prints do README renderizados da simulação real (mapa, ecolocalização,
  IA e sprites do jogo) e inspecionados visualmente.
- Validadores de assets/README verdes.

## Limites honestos

- Sem sessão em janela real nem áudio ouvido nesta rodada (executor sem
  DISPLAY): renderização LibGDX e som seguem o mesmo caminho de código,
  mas não foram exercitados ao vivo.
- Só o capítulo 1; capítulos 2–6 e demais espécies são plano.
- Fonte pixel segue sem atlas; a interface usa a fonte embutida do LibGDX.
