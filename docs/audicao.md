# Audição para NPCs

## O problema
A audição do Hytale (`Component_Sensor_Standard_Detection`) é um raio de presença:
- percebe quem está dentro do `HearingRange`, parado ou correndo; só agachado é ignorado (`Not MovementState Crouching`);
- `ThroughWalls: true`: atravessa paredes sem abafar;
- `LockOnTarget: true`: ouvir trava no alvo, então o NPC sabe exatamente quem e onde. Ouvir vira ver através da parede, e stealth contra NPC fica impossível;
- não existem eventos de som: quebrar bloco, golpe, pulo e queda não são ouvidos.

Investigar e vasculhar existem (`.Investigate`, `.Prowl`, `Search.Confused` no `Template_Predator`), mas só disparam por `BlockStepDetection` (pisar num bloco específico, como teia) ou ao perder o alvo. NPCs avisam o bando com `Beacon` (`Flock_Attack`).

O objetivo é um mundo mais vivo: NPCs que reagem ao que acontece em volta (jogador, outros NPCs, o mundo), começando pelo som.

## O que o engine já tem (e vamos reaproveitar)
| Peça | Onde | Uso |
|---|---|---|
| Alcance de cada som | `SoundEvent`: `Volume`, `StartAttenuationDistance` (2), `MaxDistance` (16) | Mesmo alcance que o jogador ouve |
| Abafamento por bloco | `PhysicalMaterial.AttenuationPerBlock` × `BlockType.SoundOcclusionOpacity` | Paredes abafam como no cliente |
| Travessia de voxels | `BlockIterator.iterateFromTo` (Math) | Blocos entre o som e o ouvinte |
| Consulta espacial | `KDTree` / `SpatialResource` por tipo de entity | Achar ouvintes dentro do raio |
| Memória de posição | `StorePosition` / `ReadPosition` nas Roles | O designer guarda a posição do som |
| Visão | Sensores do engine (`LineOfSight`, `ViewRange`) | Continua a do engine |

## Achados
- Passo, pulo e queda são tocados só pelo cliente (sincronizados com a animação por `FootstepIntervals`). O servidor nunca "toca" um passo, então ouvir o áudio do servidor não serve.
- A fórmula final da oclusão roda no cliente e não está na fonte do servidor. O resultado aqui é próximo do que o jogador ouve, calibrado no jogo.

## Decisões
1. **Eventos de estímulo, não áudio.** O sistema escuta o que aconteceu no jogo e gera um barulho com posição, volume e quem fez.
2. **Sons do jogador:** passo, pulo, queda, quebrar bloco, ataque. Comer, UI e música não contam.
3. **Volume vem do movimento:** agachado é silencioso, andando e correndo têm alcances diferentes. Vale também para NPCs: espreitar é silencioso, correr é ouvido.
4. **NPCs ouvem NPCs.** Para o custo não explodir:
   - só é ouvinte quem tem o sensor `HeardNoise` na Role;
   - NPCs só emitem sons que contam uma história (briga, golpe, morte, rugido, corrida). Passo leve de bicho pequeno não.
5. **Ninguém ouve a si mesmo.**
6. **Ouvir não é ver.** O som informa que algo aconteceu e mais ou menos onde. Só a visão identifica o alvo e leva ao ataque.
7. **O som é impreciso.** A posição entregue tem um raio de incerteza que cresce com a distância e o abafamento.

## Como funciona
```
evento (passo, quebra, golpe...)
  → barulho { posição, alcance, quem fez, tipo }
  → KD-Tree: ouvintes dentro do alcance (com o sensor, e não é quem fez)
  → para cada ouvinte: BlockIterator soma o abafamento das paredes
  → volume que chega = queda pela distância × abafamento
  → se passou do limiar: o ouvinte guarda { posição estimada, incerteza, volume, quando }
```

O sensor `HeardNoise` entrega à Role: posição estimada, raio de incerteza, volume que chegou e há quanto tempo. O designer decide o comportamento em JSON.

## Comportamento do Stalker (primeiro uso)
```
Rondando → (som fraco) Desconfiado: para e olha
         → (som forte ou repetido) Investigando: vai até perto do som
         → (não viu nada) Procurando: vasculha em volta
         → (tempo sem nada) volta a Rondando
Qualquer estado → (te viu) Caçando → Atacando
```
A desconfiança acumula com os sons e cai com o tempo.

Primeira versão: reaproveitar os estados `.Investigate` e `.Prowl` que o template já tem. O sensor guarda a posição estimada e troca o estado; o comportamento de investigar e vasculhar é o do engine.

## Valores iniciais (config, ajustar jogando)
| Fonte | Alcance |
|---|---|
| Jogador agachado | 0 (silencioso) |
| Jogador andando | 8 blocos |
| Jogador correndo | 16 blocos |
| Pulo / queda | 10 / 14 blocos |
| Chão | multiplicador por material (madeira e metal mais altos, grama e lã mais baixos) |

## Adiado
- Sons do ambiente (porta, baú, blocos caindo).
- Propagação por caminho, contornando paredes por portas, em vez de linha reta.
- Pergunta para a Hypixel: como o cliente aplica `AttenuationPerBlock` (linear, dB, multiplicativo).
