# Backlog do lab

Ideias por camada. Percepção = o que o NPC sabe; decisão = o que ele escolhe fazer; social = como age com outros NPCs.

## Percepção
- [x] **Audição** (`HeardNoise`): eventos de som, queda pela distância, paredes abafam, posição imprecisa. Ver `audicao.md`.
- [x] **Passos do jogador:** andando, correndo e em disparada, pulo e queda, deduzidos do estado de movimento. Agachado é silencioso.
- [ ] **Mais fontes de som:** golpe; NPCs emitem briga, morte, corrida.
- [ ] **Cheiro com rastro** (`SmelledScent`): carne na mão deixa um rastro que decai; o lobo fareja (`SniffAir`) e segue a trilha (`Track`). Não depende de linha de visão; água apaga, vento leva para um lado. O engine só tem `ItemInHand` (raio instantâneo, sem rastro).

## Prioridade do lobo (do estudo de comportamento real, 12-05)
1. ✅ **Caça calculada + cerco:** avaliar a presa (de costas, isolada, ferida, fugindo) por utility; atacar ou desistir se ela enfrentar; papéis no bando: pressionar por trás e cortar pelos flancos. Inclui a emboscada.
2. ✅ **Neofobia:** bloco colocado, fogueira ou objeto novo no território: circular à distância antes de chegar perto. Recuar rosnando diante de fogo ou grupo grande.
3. ✅ **Uivo de chamado e resposta em coro** (Beacon).
4. ✅ **Cheiro com rastro** (feito). Marcas de território: a fazer.
5. **Vida social e patrulha:** saudação ao líder, descansar junto, brincadeira, fila atrás do líder.
- Depois: terreno (trilhas, pontos altos, descanso), carcaças, corvos, disputa com urso, toca e filhotes.
- Animações que o lobo não tem: convite para brincar, marcar, lamber, rosnar, comer. Adaptar ou pedir à artista.

## Decisão
- [x] **Comer carne largada:** fareja com o focinho no chão (`Track` + som), vai até a carne, mastiga (`Track` + som) e ela some. Peças do engine (`DroppedItem`, `Seek`, `PickUpItem` `Destroy`).
- [x] **Emboscada:** se viu o alvo e o alvo não está olhando para ele, espreita em silêncio (andar lento, sem som de passo) e ataca de perto, em vez de ameaçar. Escolha por utility (de costas, distância, sozinho). Stalker usa `CrouchWalk`; o lobo só anda devagar.
- [ ] **Stalker:** rondar, desconfiar, investigar, procurar, caçar (ver `audicao.md`) + o Director.

## Social
- [x] **Uivar para chamar o bando** ao avistar um inimigo, antes de atacar. O template já tem uivo de ameaça (`ThreatenAnimation: Howl`) e chamado de bando (`Beacon` `Flock_Attack`); falta o chamado vir antes do ataque e alcançar quem está longe.
- [x] **Cooperação:** um lobo ouve e passa para o bando (feito); o líder leva para o bando a comida que achou.
- [ ] **Filhotes:** o jogo não tem modelo de filhote de lobo; testar um `Wolf_Black` em escala menor como asset próprio. Bando = líder, adultos, filhotes. Referência da Hypixel: `_Core/Tests/Test_Wolf_Pack.json` e `Test_Beacon_Wolf_Leader.json`.
- [x] **Lugar de descanso:** escolher onde deitar por pontuação (EQS): cobertura acima (sombra, folhas), abrigo do vento, perto do bando, longe de ameaça. Hoje ele deita onde estiver.
- [ ] **Brincar:** lobos do mesmo bando brincam entre si quando não há ameaça (`Greet`, `Sit`).

## Achados sobre o engine (para o doc de design)
- A audição das Roles é um raio de presença que atravessa parede e trava no alvo: ouvir vira ver.
- `HearingRange: 0` é documentado como "desliga", mas o template reusa o valor como `Range` (Beacon, troca de alvo, `/2` no investigar) e zero falha a validação. Usar 0.1.
- Passo, pulo e queda só existem no cliente (`FootstepIntervals`); o servidor não sabe que houve um passo.
- O A* desiste com 400 nós; o lobo "fica perdido" contornando um muro de 30 blocos.
- O predador perde o alvo atrás de uma parede e desiste em poucos segundos.
- Lobos não comem carne do chão, embora as peças existam (Trork e goblins usam).
- Não há modelo de filhote de lobo; outras espécies têm (`Calf`, `Piglet`, `Feran_Cub`).
- O lobo do Hytale uiva sem som: não existe som de uivo de lobo nos assets; a animação `Howl` é só visual.
- Uma instrução que agrupa outras sem sensor usa o `NullSensor` (sempre verdadeiro): num Component, ela "vence" sempre e bloqueia tudo depois dela. Todo Component com várias instruções precisa de um sensor de entrada.
- O engine recusa `Once` num sensor que controla uma etapa com movimento (`BodyMotion`).
- Estado não pode ser parâmetro calculado; dentro de Component, sair para um estado do template exige `ParentState` + `_ImportStates`/`_ExportStates`.
- O lobo do Hytale usa o uivo (`Howl`) como animação de ameaça (`ThreatenAnimation`), embora o modelo tenha `Threaten`. No combate em bando, quem espera a vez fica "uivando" em vez de rosnar.
- O movimento dos NPCs não evita blocos que causam dano (fogueira): `MaintainDistance` (rodear) e a perseguição passam por cima e o NPC se queima. Uma regra reativa ("fogo a menos de 3 blocos, afaste-se") oscila e não resolve; o certo é custo de perigo no pathfinding e no steering do engine, para todo NPC.
