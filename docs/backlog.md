# Backlog do lab

Ideias por camada. Percepção = o que o NPC sabe; decisão = o que ele escolhe fazer; social = como age com outros NPCs.

## Percepção
- [x] **Audição** (`HeardNoise`): eventos de som, queda pela distância, paredes abafam, posição imprecisa. Ver `audicao.md`.
- [ ] **Mais fontes de som:** passo andando e correndo (agachado e devagar não), pulo, queda, golpe; NPCs emitem briga, morte, corrida.
- [ ] **Cheiro com rastro** (`SmelledScent`): carne na mão deixa um rastro que decai; o lobo fareja (`SniffAir`) e segue a trilha (`Track`). Não depende de linha de visão; água apaga, vento leva para um lado. O engine só tem `ItemInHand` (raio instantâneo, sem rastro).

## Decisão
- [ ] **Comer carne largada:** ligar no template o `DroppedItem` `"*meat*"` + `PickUpItem` (as peças já existem, o Trork usa `Component_Trork_Sensor_Dropped_Meat`). Trabalho de JSON.
- [ ] **Emboscada:** se viu o alvo e o alvo não está olhando para ele, espreita em silêncio (andar lento, sem som de passo) e ataca de perto, em vez de ameaçar. Escolha por utility (de costas, distância, sozinho). Stalker usa `CrouchWalk`; o lobo só anda devagar.
- [ ] **Stalker:** rondar, desconfiar, investigar, procurar, caçar (ver `audicao.md`) + o Director.

## Social
- [ ] **Brincar:** lobos do mesmo bando brincam entre si quando não há ameaça (`Greet`, `Sit`).

## Achados sobre o engine (para o doc de design)
- A audição das Roles é um raio de presença que atravessa parede e trava no alvo: ouvir vira ver.
- `HearingRange: 0` é documentado como "desliga", mas o template reusa o valor como `Range` (Beacon, troca de alvo, `/2` no investigar) e zero falha a validação. Usar 0.1.
- Passo, pulo e queda só existem no cliente (`FootstepIntervals`); o servidor não sabe que houve um passo.
- O A* desiste com 400 nós; o lobo "fica perdido" contornando um muro de 30 blocos.
- O predador perde o alvo atrás de uma parede e desiste em poucos segundos.
