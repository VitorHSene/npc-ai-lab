# Lab backlog

Ideas by layer. Perception = what the NPC knows; decision = what it chooses to do; social = how it acts with other NPCs.

## Perception
- [x] **Hearing** (`HeardNoise`): sound events, distance falloff, walls muffle, imprecise position. See `hearing.md`.
- [x] **Player footsteps:** walking, running and sprinting, jump and fall, derived from the movement state. Crouching is silent.
- [ ] **More sound sources:** hits; NPCs emit fights, deaths, running.
- [x] **Scent trail** (`ScentTrail`): meat in hand leaves a trail that decays; the wolf sniffs the air and follows the trail. It does not need line of sight. The engine only has `ItemInHand` (an instant radius, no trail).

## Wolf priorities (from a study of real wolf behaviour)
1. ✅ **Calculated hunt + encircling:** rate the prey (facing away, isolated, hurt, fleeing) with a utility score; attack, or give up if it stands its ground; pack roles: press from behind and cut off the flanks. Includes the ambush.
2. ✅ **Neophobia:** a placed block, campfire or new object in the territory: circle at a distance before coming close. Back off growling from fire or a large group.
3. ✅ **Call howl and chorus answer** (Beacon).
4. ✅ **Scent trail.** Territory marks: to do.
5. **Social life and patrol:** greeting the leader, resting together, play, single file behind the leader.
- Later: terrain (trails, high points, resting), carcasses, ravens, contests with bears, den and pups.
- Animations the wolf lacks: play bow, marking, licking, growling, eating. Adapt or ask an artist.

## Decision
- [x] **Eat dropped meat:** sniffs with its nose to the ground, goes to the meat, chews, and the meat is gone. Engine pieces (`DroppedItem`, `Seek`, `PickUpItem` `Destroy`).
- [x] **Ambush:** if it saw the target and the target is not looking at it, it stalks in silence (slow walk, no footstep sound) and attacks up close instead of threatening. Chosen by utility (facing away, distance, alone). The Stalker uses `CrouchWalk`; the wolf only walks slowly.
- [ ] **Stalker:** roam, grow suspicious, investigate, search, hunt (see `hearing.md`) + a Director.

## Social
- [x] **Howl to call the pack** on spotting an enemy, before attacking. The template already has a threat howl (`ThreatenAnimation: Howl`) and a pack call (`Beacon` `Flock_Attack`); what was missing was the call coming before the attack and reaching wolves far away.
- [x] **Cooperation:** one wolf hears and passes it to the pack; the leader brings food it found to the pack.
- [ ] **Pups:** the game has no wolf pup model; try a `Wolf_Black` at a smaller scale as its own asset. Pack = leader, adults, pups. Hypixel reference: `_Core/Tests/Test_Wolf_Pack.json` and `Test_Beacon_Wolf_Leader.json`.
- [x] **Resting spot:** choose where to lie down by score (EQS-style): cover above (shade, leaves), shelter from the wind, near the pack, away from threats. Before, it lay down wherever it was.
- [ ] **Play:** wolves of the same pack play with each other when there is no threat (`Greet`, `Sit`).

## Engine findings (for the design doc)
- Role hearing is a presence radius that goes through walls and locks onto the target: hearing becomes seeing.
- `HearingRange: 0` is documented as "off", but the template reuses the value as a `Range` (Beacon, target switch, `/2` when investigating) and zero fails validation. Use 0.1.
- Footsteps, jumps and falls only exist on the client (`FootstepIntervals`); the server never knows a step happened.
- The A* gives up at 400 nodes; a wolf "gets lost" going around a 30-block wall.
- The predator loses its target behind a wall and gives up within seconds.
- Wolves do not eat meat from the ground, although the pieces exist (Trorks and goblins use them).
- There is no wolf pup model; other species have one (`Calf`, `Piglet`, `Feran_Cub`).
- The wolf howls without sound: there is no wolf howl sound in the assets; the `Howl` animation is visual only.
- An instruction that groups others without a sensor uses the `NullSensor` (always true): inside a Component it always "wins" and blocks everything after it. Every Component with several instructions needs an entry sensor.
- The engine refuses `Once` on a sensor that drives a step with movement (`BodyMotion`).
- A state cannot be a computed parameter; inside a Component, leaving to a template state needs `ParentState` + `_ImportStates`/`_ExportStates`.
- The wolf uses the howl (`Howl`) as its threaten animation (`ThreatenAnimation`), although the model has `Threaten`. In pack combat, wolves waiting their turn "howl" instead of growling.
- NPC movement does not avoid damaging blocks (campfires): `MaintainDistance` (circling) and chasing walk over them and the NPC burns. A reactive rule ("fire within 3 blocks, back off") oscillates and does not solve it; the right fix is a hazard cost in the engine's pathfinding and steering, for every NPC.
