# Stellar Confinement Reactor

**Status:** Design proposal, not implemented. **Progression:** UXV, with a fusion-processing first tier and a stellar upgrade after the Eye of Harmony (EoH) and Astral Array Fabricator, before the Universal Collapser.

## Purpose

The same multiblock starts as a high-throughput fusion crafter and can later be upgraded to contain a star. The first tier spends power to make existing fusion products faster. The stellar tier adds four core-forming modules, continuous wireless power and **Horizon Condensate**, a new fluid used to craft UXV components.

Do not add Eternity, SpaceTime, MagMatter or Eternal Singularities as new reactor recipe inputs. Existing progression hardware can have upstream costs; the reactor must not turn those costs into a tax on each cycle or each liter of condensate.

## Tier I: Fusion Crafting

- The BEC builds the base chamber. In this tier, the chamber requires fusion input and output hatches and an external power supply, but no stellar modules, stabilizer feeds or `4th material`. Its exact unlock within UXV is open; it does not depend on the stellar upgrade.
- Run existing fusion crafting recipes. Keep their ingredients, outputs, startup threshold and minimum voltage. Check that the chamber can meet the startup threshold and supply the accelerated run before consuming inputs. Do not copy or rebalance the recipes themselves.
- Start balancing at up to **4x processing speed** compared with recipe base duration, with a proportional increase in running EU/t to keep the energy cost per operation unchanged. Apply the acceleration once, not on top of existing fusion overclocks. The startup charge is separate and unchanged. Benchmark sustained throughput against the best existing fusion machine available at the same progression point before fixing a speed bonus.
- This tier is a power consumer only. It cannot export EU, ignite a star, produce Horizon Condensate or enter the stellar instability system. After upgrading, the chamber can still run fusion, but it cannot craft and contain a star at the same time. Switching requires an idle chamber and, when leaving stellar operation, a complete shutdown.

## Tier II: Stellar Modules and BEC Hardware

Place one of each module around the central chamber. The BEC builds the module hardware once; the reactor forms and consumes the cores on site. Existing BEC parts below are proposed construction ingredients, not new recipes for those parts.

| Module | Continuous feedstock | Proposed permanent hardware | Core function |
| --- | --- | --- | --- |
| White Dwarf | Molten White Dwarf Matter | Tier II Resonance Chamber, whose existing recipe uses White Dwarf Matter | Drives the reaction. |
| Black Dwarf | Molten Black Dwarf Matter | Tier III Field Manipulator, whose existing recipe uses Black Dwarf Matter | Counterbalances the reaction. |
| Universium | Molten Universium | Universium structural frame incorporated in a BEC-built module | Anchors the confinement field. |
| Fourth module | `4th material` (new material; form and source TBD) | BEC-built module; construction ingredients TBD | Forms the fourth core needed for power extraction and condensate production. |

The EoH supplies the first three molten feedstocks. Keep `4th material` as a placeholder, not a renamed existing fluid. Its first supply must be available before stellar ignition and the Universal Collapser; Tier I fusion is a candidate production route, not a decided recipe. Prefer the selected BEC parts over their highest-tier variants: some upgrades introduce the materials this design is trying to avoid. Use the existing Astral Array progression milestone, not a second disposable Fabricator. Do not require hardware made by the Universal Collapser or a pairing that needs it.

## Operating the Star

- Each of the four modules has a dedicated adjustable feed valve in mB/t and a one-core buffer. It accumulates feedstock into a core, then stops drawing until the buffer has room. Cores are internal and cannot be exported or recycled.
- The player chooses a load. Each cycle commits one core from each module together. At higher load, shorter cycles increase power and condensate throughput, and raise stabilizer targets. The required average feed of a module is its core volume divided by the cycle duration. Feeding one module faster cannot compensate for a slower one.
- If a module cannot supply its next core, commit none and ramp down. A feedstock shortage alone does not cause a rupture. The star still needs stabilizers until it goes out. Reserve enough output capacity for a full condensate lot before committing the next cycle, or ramp down without venting stored condensate.
- Credit wireless EU continuously while the star is operating. Award a condensate lot only when a complete cycle stays within both stabilizer windows. Recovering a drifting star saves the reactor, but not the contaminated lot. No offline production and no duplicate EU or condensate credits on reloading.

## Confinement and Failure

The other two valves control liquid helium for cooling and DTR for confinement. Each flow has an independent safe window based on actual load, including during ramp-up and ramp-down. Judge the measured injection into the chamber, not the hatch's inventory. Too little or too much of either fluid builds instability; one fluid cannot compensate for the other. The controller displays the target, actual flow, direction of error and projected time to rupture.

| State | Behavior |
| --- | --- |
| Ignition refused | Require all four cores and both flows within their startup windows before lighting the star. |
| Stable | Instability decreases toward zero. At steady load, each clean cycle produces condensate. |
| Drift | Instability rises with the largest deviation from a safe window. Adjust the valves or reduce load to recover. |
| Critical | Visible and redstone alarms warn the player. Emergency shutdown discards the committed cycle and extinguishes the star if triggered before rupture. A normal shutdown keeps stabilization active through cooldown. |
| Rupture | At maximum instability, the star explodes in-game. The chamber and controller are destroyed; the first version does not damage blocks outside the multiblock. |

Initial balancing targets: a window of +/-10% per flow, a critical alarm at 70% instability, and at least 200 loaded ticks to respond once that alarm triggers, even at zero or maximum flow. These are starting points, not final balance values. Persist instability, load, the active cycle and its output status. Reloading or briefly invalidating the structure must not reset an active star to a safe state.

## UXV Progression

1. Build the BEC chamber for accelerated fusion. After the Astral Array milestone, add the four modules and commission the stellar tier with EoH output and `4th material`.
2. Produce Horizon Condensate in clean cycles. Use the Assembly Line to bond it to a Universium support and make a **Collapse Anchor**.
3. Use Collapse Anchors in place of Graviton Shards in the intended Universal Collapser craft. Do not replace Graviton Shards in other recipes or in Forge of Gods upgrades.

A **Horizon Lens** is a second candidate: bond the condensate to an existing pre-Collapser optical blank for a future UXV optics recipe. Keep it out of the first Collapser craft until it has a distinct use.

The checkout's `FoundryFakeModuleCostLoader` lists installation materials for the Universal Collapser module, not a crafting recipe using Graviton Shards. Locate the real craft in the target pack before setting the replacement item count. Do not change the installation cost as a stand-in.

## Acceptance Checks

- In Tier I, compare a supported fusion recipe with the existing machine: same inputs, outputs and startup requirement, shorter processing time, and no energy generation. Test insufficient startup energy, insufficient running power and blocked output.
- Verify that the upgrade does not consume any Horizon Condensate, that no stellar output is available in Tier I, and that mode changes cannot interrupt or duplicate a committed cycle.
- Sustain nominal power and condensate with all four feeds. Starve each module in turn and verify ramp-down without consuming a partial set of cores.
- For both stabilizers, test undersupply, oversupply, recovery, emergency shutdown and uncorrected rupture. Confirm that a full input hatch does not count as oversupply and that a recovered dirty cycle yields no condensate.
- Fill the condensate output, reload mid-cycle and invalidate the structure. Verify no lost stored fluid, duplicated output or bypassed instability.
- Validate the end-to-end Collapser dependency chain and the bill of materials. Measure sustainable EU/t and condensate throughput at each load against upstream production; leave exact rates and recipe quantities open until balanced.

## Repository References

- [BECMetaMaterialRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/BECMetaMaterialRecipes.java): existing Resonance Chamber and Field Manipulator recipes.
- [BECRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/BECRecipes.java): Astral Array Fabricator recipe.
- [FusionReactorRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/FusionReactorRecipes.java): existing fusion recipes and startup thresholds.
- [EyeOfHarmonyRecipe.java](../src/main/java/tectech/recipe/EyeOfHarmonyRecipe.java): molten White Dwarf Matter, Black Dwarf Matter and Universium outputs.
- [FoundryFakeModuleCostLoader.java](../src/main/java/gregtech/loaders/postload/FoundryFakeModuleCostLoader.java): published module installation cost, not the Collapser craft.
