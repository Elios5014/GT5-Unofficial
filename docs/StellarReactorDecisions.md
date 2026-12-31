# Stellar Confinement Reactor: Decision Log

Running record of the design decisions for the [reactor spec](EndgameMultiblockSpec.md). The copy of the spec on this branch is older than the author's local version, so it is left unchanged here. Where the log and the spec differ, a **decided** entry wins. A **proposed** entry is not agreed yet.

Last updated: 2026-12-31

## Decided

| Topic | Decision |
| --- | --- |
| Destination | GTNH upstream, so the design and finish must be ready for maintainer review. |
| Main purpose | Power. The star's output goes either to EU export or to crafting in the modules. While modules craft, nothing or almost nothing is exported. |
| Horizon Condensate | Stays. It is made by feeding the fourth fluid, molten Strange Matter, into the module. Producing it cancels power production, and it is gated by something UXV. |
| Power level | Must beat antimatter power at the stage where MHDCSM-stabilized SSASS are available. Players run up to 32 SSASS, so the comparison is with all of them, not with one. |
| Fourth material | Strange Matter. It does not come from a Tier II fusion recipe. |
| Strange Matter source | Made in the BEC from condensate and a solid reactant. A plain BEC Assembler recipe is acceptable at first; the preferred source is a condensate mixer. |
| Star operation | The star always keeps running, and its stabilizer needs change over time. Hatches must show whether it is stable and which stabilizer is wrong. |
| What changes the star | Crafts in the modules, a pseudo-random pattern and the power drawn. See the table below. |
| Several reactors | Allowed, but hard to run together, so they are not spammed. Every active star feeding the same team's wireless network destabilizes the others, at any distance and in any dimension. |
| Final look | A ring distorted by the star, keeping everything from the author's Tidal Fault concept (`AsterionTidalFault.svg`) except its rule against a continuous ring. Tier I is already distorted, but less than Tier II. |
| Ring layout | Both tiers share the four curved arms at offset levels, the coolant and DTR lines and the control deck outside the ring. Tier I uses plain arms around a small fusion core. The upgrade turns the arms into the four anchors, in place, and rebuilds only the spans with a stronger bend. Second block model: 47 x 35 blocks without the deck, 16 tall in Tier I and 20 tall in Tier II. |
| Singularity look | Smaller and darker than in the second block model. Visual details come later. |
| Collapse | The singularity pulls in the whole base, not only the reactor. It grows slowly to about 128 blocks, and what it absorbs is lost for good. A server config sets the radius and can turn it off. |

### Star Effects

"Power drawn" is the export level set by the player, or the full output while modules are crafting. Blocked demand cannot be used as a signal, because the wireless network accepts unlimited EU.

| Cause | Coolant need | DTR need |
| --- | --- | --- |
| Drawing more power | Falls | Rises |
| Fusion crafts | Rises | Small change |
| Bending, wire and cutting crafts | Small change | Rises |
| Pseudo-random pattern | Drifts | Drifts |

An idle star therefore heats up and needs more coolant. This replaces the spec's rule that power demand never affects safety.

## Proposed

| Topic | Proposal |
| --- | --- |
| Power target | About 2 x 10^16 EU/t net for one reactor at full load. |
| Condensate mixer | New BEC module: two condensates and a solid reactant in, continuous molten Strange Matter out. It replaces the BEC Assembler recipe before the upstream pull request. |
| Mixer ingredients | Quark Gluon Plasma condensate and a solid neutronium item. The second condensate is open: Universium is unlikely, and a new resource from an Eye of Harmony rework is possible. |
| Live distortion | The placed blocks never move. In Tier II they have the low-mass shape. The renderer adds deeper sag as star mass grows and breaks the spans at collapse. |
| Random pattern | Each star saves its own pattern, so reloading or copying another star's timings gives no advantage. |
| Critical alarm | 70% instability, as in the spec. |
| Holding state | Kept, for when a core material or output space is missing. |

## Crafting Modules

**Decided:** the overall module design, fusion and metalworking only, with no other recipe types. The player tunes the star to speed crafts up a lot. Whether the modules are too weak or too strong is judged in game.

The 64x maximum bonus is also decided.

**Proposed:** every other number, and the tuning rules.

### Modules and Slots

- Two module types: a **Fusion Module** for existing fusion recipes, and a **Metalworking Module** for existing bending, wiremill and cutting recipes. The metalworking operation is chosen while the module is idle. This merges the spec's three metalworking modules into one.
- One slot at the outer end of each anchor arm, so four slots, with any mix of modules. Modules are optional and Tier II only. In Tier I, fusion runs in the central core.
- Each module has its own item and fluid hatches and runs one recipe type at a time, in parallel batches. The controller switches each module on or off.

### Starting Values

Tier factor is 13 at UXV. "Parallel" is the number of recipes run at once.

| | Best existing machine | Module base, before the star bonus |
| --- | --- | --- |
| Bending | 6x speed, 6 parallel per tier (78) | 10x speed, 1,024 parallel |
| Wire | 0.5x speed per pipe casing tier, 4 parallel per tier (52) | 10x speed, 1,024 parallel |
| Cutting | 4.5x speed, 6 parallel per tier (78), best sawblade | 10x speed, 1,024 parallel |
| Fusion | Compact Fusion Mk V, 64 to 320 parallel | 1,024 parallel, speed to be measured |

Many cheap recipes already finish in one tick at this stage, so parallels matter more than speed.

### Tuning the Star for Crafting

- The controller has two settings, **target heat** and **target pressure**, each from 0% to 100%. The player reaches them with the coolant and DTR valves.
- Heat speeds up the Fusion Module, and pressure speeds up the Metalworking Module.
- The bonus doubles six times over the range: 1x at 0%, 8x at 50% and **64x at 100%**. Going from 90% to 100% is worth much more than going from 0% to 10%.
- The bonus shortens the batch first. Once a batch reaches one tick, the rest of the bonus becomes extra parallels, so it is never wasted.
- The price is stability. At 0% the safe window is +/-10% per stabilizer. At 100% it is +/-3%, the drift is stronger and both stabilizers cost more. The critical alarm still leaves at least 200 ticks to react.
- Both settings can be high together, which is the hardest way to run the star.
- The bonus applies only while the star is stable. Leaving the safe window returns it to 1x until the star is stable again.

### Effect of the Modules on the Star

- The push depends on how close a module is to its own maximum power, not on the number of crafts. Splitting or merging batches gives no advantage.
- It builds up over the first seconds of a batch and fades after it, so automation has time to react.

### Power While Crafting

- When a batch runs, the star's whole output after confinement goes to the modules instead of the network. Export returns to the player's setting when the last batch ends.
- Modules have no separate EU cost. The price of crafting is the export lost during the batch. This replaces the spec's internal energy target of 1 million EU against 1.5 million outside.
- Recipe voltage and fusion startup limits still apply, and both are checked against the star's output.
- The player sets a **minimum batch size** for each module. Without it, one tiny craft would stop all export.
- A batch starts only if its inputs and output space are available. Otherwise it waits, takes nothing and does not interrupt export.
- If the star drops to Holding, batches pause and keep their progress and inputs. A shutdown starts no new batches. In a collapse, everything inside the modules is lost.

## Power Levels (Proposed)

The player selects the load. More load means a heavier star, which needs more coolant.

| Load | Net output | Same as | Core use |
| --- | --- | --- | --- |
| Holding | 0 | - | None, but stabilizers are still used |
| 25% | 3 x 10^14 EU/t | Half an SSASS | 25% |
| 50% | 2.5 x 10^15 EU/t | 4 SSASS | 50% |
| 75% | 8.4 x 10^15 EU/t | 15 SSASS | 75% |
| 100% | 2 x 10^16 EU/t | 35 SSASS | 100% |

Output follows the cube of the load. An earlier draft gave too much power at low load. Output grows faster than core use, so a demanding load is also the most efficient one. Feed amounts stay open until they are measured against Eye of Harmony output.

## Horizon Condensate

**Decided:** producing condensate cancels power production, and it needs a UXV unlock.

**Proposed:**

- The star does one job at a time: **Export** EU, **Craft** in the modules, or **Condense**. The player chooses, and switching is gradual so the star has time to settle.
- In Condense, the star's output is spent turning extra molten Strange Matter into condensate in the fourth anchor. Nothing is exported and the modules wait.
- Condensate output follows the star's load in the same way as power, so each liter costs a fixed amount of lost EU. A heavier star produces more, with the same risk as in the other two jobs.
- **Unlock:** a one-time Condensation Core upgrade in the fourth anchor, built with UXV Field Generators. The UXV Field Generator recipe in this repository needs neither Horizon Condensate nor the Universal Collapser, so the unlock is not circular.
- Production needs a stable star and room in the output hatch. It stops during drift, Holding and shutdown.

## Failure Timings (Proposed)

| Event | Value |
| --- | --- |
| Full instability from zero, worst case | 800 ticks (40 s) |
| Critical alarm | 70%, which leaves 240 ticks (12 s) |
| Recovery with both flows correct | 1.5x as fast as the worst-case rise |
| Controlled shutdown | At least 160 ticks, and only complete at zero instability |
| Singularity growth to 128 blocks | About 15 minutes |

- The local prototype uses 600 ticks. With the alarm at 70%, that leaves only 180 ticks, below the spec's own minimum of 200. This is why the proposal is 800.
- A sphere of 128 blocks holds about 8.8 million positions. Checking 500 per tick takes about 15 minutes. The real server cost must be measured. Only loaded chunks are absorbed.

## Building It with Existing Tools

**Decided:** use GTNH's existing tools for the multiblock instead of custom systems. The parts below are the ones found in this repository.

| Need | Existing tool |
| --- | --- |
| Shape | Build it in Creative, then export it with the Debug Structure Writer (`MTEDebugStructureWriter`). |
| Structure check, hologram and auto-build | StructureLib through `ISurvivalConstructable`. |
| Controller base | `MTEExtendedPowerMultiBlockBase`, as used by the antimatter machines. |
| Hatches | `HatchElementBuilder`. |
| Linked modules | The Forge of the Gods pattern: `MTEBaseModule` with `connect()` and `disconnect()`. |
| Recipes in modules | `ProcessingLogic` with the existing recipe maps. |
| EU export | `WirelessNetworkManager`. |
| Singularity visuals | `BlackholeRenderer` as a starting point. |

## Still Open

- The mixer's second condensate, and whether the Eye of Harmony rework adds a resource for it.
- Final speed and parallel values for the crafting modules.
- Feed amounts for the four cores, and the Strange Matter to Horizon Condensate ratio.
- Exact Tier I unlock point.
- The real Universal Collapser recipe. This repository only contains its installation cost.
- Size of the star effects, and how strongly several stars destabilize each other.

## Antimatter Baseline

One SSASS peaks near **5.7 x 10^14 EU/t net**, so 32 make about **1.8 x 10^16 EU/t net**. This is calculated from `AntimatterForge.java` and `AntimatterGenerator.java`, not measured in game.

- Stabilizers: MagMatter, Eternity, MHDCSM and depleted naquadah fuel Mk VI.
- Catalyst: molten UMV superconductor base.
- Stored antimatter at the peak: about 6.8 x 10^7 L. Production is about 1.06 x 10^15 EU/t before the machine's own costs.
- Assumes perfectly balanced hatches and ignores the cost of the fluids.
