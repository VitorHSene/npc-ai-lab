# Hearing for NPCs

## The problem
Hytale's hearing (`Component_Sensor_Standard_Detection`) is a presence radius:
- it notices anyone inside `HearingRange`, standing still or running; only crouching is ignored (`Not MovementState Crouching`);
- `ThroughWalls: true`: it goes through walls with no muffling;
- `LockOnTarget: true`: hearing locks onto the target, so the NPC knows exactly who and where. Hearing becomes seeing through walls, and stealth against NPCs is impossible;
- there are no sound events: breaking a block, a hit, a jump or a fall are never heard.

Investigating and searching exist (`.Investigate`, `.Prowl`, `Search.Confused` in `Template_Predator`), but they only fire from `BlockStepDetection` (stepping on a specific block, like a web) or when the target is lost. NPCs alert the pack with a `Beacon` (`Flock_Attack`).

The goal is a more alive world: NPCs that react to what happens around them (players, other NPCs, the world), starting with sound.

## What the engine already has (and we reuse)
| Piece | Where | Use |
|---|---|---|
| Range of each sound | `SoundEvent`: `Volume`, `StartAttenuationDistance` (2), `MaxDistance` (16) | Same range the player hears |
| Muffling per block | `PhysicalMaterial.AttenuationPerBlock` × `BlockType.SoundOcclusionOpacity` | Walls muffle like on the client |
| Voxel traversal | `BlockIterator.iterateFromTo` (Math) | Blocks between the sound and the listener |
| Spatial query | `KDTree` / `SpatialResource` per entity type | Find listeners inside the radius |
| Position memory | `StorePosition` / `ReadPosition` in Roles | The designer stores the sound's position |
| Sight | Engine sensors (`LineOfSight`, `ViewRange`) | Stays the engine's |

## Findings
- Footsteps, jumps and falls are played by the client only (synced to the animation through `FootstepIntervals`). The server never "plays" a footstep, so listening to server audio does not work.
- The final occlusion formula runs on the client and is not in the server source. The result here is close to what the player hears, calibrated in game.

## Decisions
1. **Stimulus events, not audio.** The system listens to what happened in the game and creates a noise with a position, a volume and who made it.
2. **Player sounds:** footstep, jump, fall, breaking a block, attacking. Eating, UI and music do not count.
3. **Volume comes from movement:** crouching is silent, walking and running reach different ranges. The same goes for NPCs: stalking is silent, running is heard.
4. **NPCs hear NPCs.** To keep the cost down:
   - only NPCs with the `HeardNoise` sensor in their Role are listeners;
   - NPCs only emit sounds that tell a story (a fight, a hit, a death, a roar, running). A small animal's light footstep does not.
5. **Nobody hears themselves.**
6. **Hearing is not seeing.** A sound says that something happened and roughly where. Only sight identifies the target and leads to an attack.
7. **Sound is imprecise.** The position handed over has an uncertainty radius that grows with distance and muffling.

## How it works
```
event (footstep, block break, hit...)
  → noise { position, range, who made it, kind }
  → KD-Tree: listeners inside the range (with the sensor, and not the source)
  → per listener: BlockIterator sums the muffling of the walls in between
  → volume that arrives = distance falloff × muffling
  → above the threshold: the listener stores { estimated position, uncertainty, volume, when }
```

The `HeardNoise` sensor hands the Role the estimated position, the uncertainty radius, the volume that arrived and how long ago. The designer decides the behaviour in JSON.

## Stalker behaviour (first use)
```
Roaming → (faint sound) Suspicious: stops and looks
        → (loud or repeated sound) Investigating: goes close to the sound
        → (saw nothing) Searching: sweeps around
        → (time with nothing) back to Roaming
Any state → (saw you) Hunting → Attacking
```
Suspicion builds up with sounds and decays over time.

First version: reuse the `.Investigate` and `.Prowl` states the template already has. The sensor stores the estimated position and switches the state; the investigate and search behaviour is the engine's.

## Starting values (config, tune by playing)
The tuned values live in `senses.properties` (`/aisenses` reloads it).

| Source | Range |
|---|---|
| Player crouching | 0 (silent) |
| Player walking | 8 blocks |
| Player running | 16 blocks |
| Jump / fall | 10 / 14 blocks |
| Floor | multiplier per material (wood and metal louder, grass and wool quieter) |

## Deferred
- Ambient sounds (doors, chests, falling blocks).
- Propagation along a path, around walls through doors, instead of a straight line.
- Question for Hypixel: how the client applies `AttenuationPerBlock` (linear, dB, multiplicative).
