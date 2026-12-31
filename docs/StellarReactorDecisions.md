# Stellar Confinement Reactor: Decision Log

Running record of the design decisions for the [reactor spec](EndgameMultiblockSpec.md). The copy of the spec on this branch is older than the author's local version, so it is left unchanged here. Where the log and the spec differ, a **decided** entry wins. A **proposed** entry is not agreed yet.

Last updated: 2026-12-31

## Decided

| Topic | Decision |
| --- | --- |
| Destination | GTNH upstream, so the design and finish must be ready for maintainer review. |
| Main purpose | Power. The player spends it on EU export or on crafting in the reactor's modules. |
| Power level | Must beat antimatter power at the stage where MHDCSM-stabilized SSASS are available. Players run up to 32 SSASS, so the comparison is with all of them, not with one. |
| Fourth material | Strange Matter. It does not come from a Tier II fusion recipe. |
| Strange Matter source | Made in the BEC from condensate and a solid reactant. A plain BEC Assembler recipe is acceptable at first; the preferred source is a condensate mixer. |
| Star operation | The star always keeps running, and its stabilizer needs change over time. Hatches must show whether it is stable and which stabilizer is wrong. |
| What changes the star | Crafts in the modules, a pseudo-random pattern and the power drawn. See the table below. |
| Several reactors | Allowed, but hard to run together, so they are not spammed. Every active star feeding the same team's wireless network destabilizes the others, at any distance and in any dimension. |
| Final look | A ring distorted by the star, keeping everything from the author's Tidal Fault concept (`AsterionTidalFault.svg`) except its rule against a continuous ring. Tier I is already distorted, but less than Tier II. |
| Collapse | The singularity pulls in the whole base, not only the reactor. It grows slowly to about 128 blocks, and what it absorbs is lost for good. A server config sets the radius and can turn it off. |

### Star Effects

"Power drawn" is the export level set by the player plus the power used by the modules. Blocked demand cannot be used as a signal, because the wireless network accepts unlimited EU.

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
| Ring layout | Both tiers share the four curved arms at offset levels, the coolant and DTR lines and the control deck outside the ring. Tier I uses plain arms around a small fusion core. The upgrade turns the arms into the four anchors, in place, and rebuilds only the spans with a stronger bend. Second block model: 47 x 35 blocks without the deck, 16 tall in Tier I and 20 tall in Tier II. |
| Live distortion | The placed blocks never move. In Tier II they have the low-mass shape. The renderer adds deeper sag as star mass grows and breaks the spans at collapse. |
| Random pattern | Each star saves its own pattern, so reloading or copying another star's timings gives no advantage. |
| Critical alarm | 70% instability, as in the spec. |
| Holding state | Kept, for when a core material or output space is missing. |

## Still Open

- The mixer's second condensate, and whether the Eye of Harmony rework adds a resource for it.
- Internal crafting speed multiplier.
- Exact Tier I unlock point.
- The real Universal Collapser recipe. This repository only contains its installation cost.
- Size of the star effects, and how strongly several stars destabilize each other.

## Antimatter Baseline

One SSASS peaks near **5.7 x 10^14 EU/t net**, so 32 make about **1.8 x 10^16 EU/t net**. This is calculated from `AntimatterForge.java` and `AntimatterGenerator.java`, not measured in game.

- Stabilizers: MagMatter, Eternity, MHDCSM and depleted naquadah fuel Mk VI.
- Catalyst: molten UMV superconductor base.
- Stored antimatter at the peak: about 6.8 x 10^7 L. Production is about 1.06 x 10^15 EU/t before the machine's own costs.
- Assumes perfectly balanced hatches and ignores the cost of the fluids.
