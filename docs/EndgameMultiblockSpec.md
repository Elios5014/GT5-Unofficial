# Stellar Confinement Reactor

**Status:** Design proposal, not implemented. **Progression:** UXV, with a fusion-processing first tier and a stellar upgrade after the Eye of Harmony (EoH) and Astral Array Fabricator, before the Universal Collapser.

## At a Glance

| Stage | What the player builds | What it does |
| --- | --- | --- |
| Tier I: Fusion Crafting | BEC-built chamber | Uses external EU to run existing fusion recipes faster. Generates no power. |
| Tier II: Stellar Confinement | Stellar chamber and four core-forming modules | Maintains a live star, generates power and produces Horizon Condensate in clean cycles. |
| Tier II: Optional Processing | Dedicated crafting modules | Runs recipes alongside the star, faster and with less energy than ordinary machines. |

Do not add Eternity, SpaceTime, MagMatter or Eternal Singularities as new reactor recipe inputs. Existing progression hardware can have upstream costs; the reactor must not turn those costs into a tax on each cycle or each liter of condensate.

## Tier I: Fusion Crafting

- The BEC builds the base chamber. In this tier, the chamber requires fusion input and output hatches and an external power supply, but no stellar modules, stabilizer feeds or `4th material`. Its exact unlock within UXV is open; it does not depend on the stellar upgrade.
- Run existing fusion crafting recipes. Keep their ingredients, outputs, startup threshold and minimum voltage. Check that the chamber can meet the startup threshold and supply the accelerated run before consuming inputs. Do not copy or rebalance the recipes themselves.
- Start balancing at up to **4x processing speed** compared with recipe base duration, with a proportional increase in running EU/t to keep the energy cost per operation unchanged. Apply the acceleration once, not on top of existing fusion overclocks. The startup charge is separate and unchanged. Benchmark sustained throughput against the best existing fusion machine available at the same progression point before fixing a speed bonus.
- This tier is a power consumer only. It cannot export EU, ignite a star, produce Horizon Condensate or enter the stellar instability system. Its base fusion setup uses the central chamber. After upgrading, stellar operation occupies that chamber; fit a separate Fusion Crafting module to run fusion without extinguishing the star.

## Tier II: Stellar Modules and BEC Hardware

Place one of each module around the central chamber. The BEC builds the module hardware once; the reactor forms and consumes the cores on site. Existing BEC parts below are proposed construction ingredients, not new recipes for those parts.

| Module | Continuous feedstock | Proposed permanent hardware | Core function |
| --- | --- | --- | --- |
| White Dwarf | Molten White Dwarf Matter | Tier II Resonance Chamber, whose existing recipe uses White Dwarf Matter | Drives the reaction. |
| Black Dwarf | Molten Black Dwarf Matter | Tier III Field Manipulator, whose existing recipe uses Black Dwarf Matter | Counterbalances the reaction. |
| Universium | Molten Universium | Universium structural frame incorporated in a BEC-built module | Anchors the confinement field. |
| Fourth module | `4th material` (new material; form and source TBD) | BEC-built module; construction ingredients TBD | Forms the fourth core needed for power extraction and condensate production. |

The EoH supplies the first three feeds. `4th material` is a placeholder for a new material. Prefer the selected BEC parts over their highest-tier variants to avoid unnecessary upstream costs. Use the existing Astral Array milestone, not a second disposable Fabricator. No required hardware may depend on the Universal Collapser.

## Optional Processing Modules

Optional modules mount outside the central chamber and do not replace any of the four core-forming modules. Each has separate recipe I/O, runs one job at a time and uses the existing GTNH recipe map for its operation.

| Module | Operations |
| --- | --- |
| Fusion Crafting | Existing fusion crafting recipes. Keep startup and voltage eligibility; use the Tier II processing budget below. |
| Bending | Existing metal bender recipes. |
| Wire Processing | Existing wiremill recipes for drawing wire and the applicable cutter recipes for cutting it. Select the operation while the module is idle. |
| Cutting | Existing cutter recipes for general cutting, with their normal fluid inputs and outputs. |

## Internal Power Bus

In stellar mode, the star feeds a private power bus shared by the processing modules. The bus is not a hatch or a second wireless network: external machines cannot draw from it, and imported EU cannot refill it. The standalone Tier I fusion chamber still draws external EU and does not get the stellar efficiency bonus.

- **Crafting is faster and more energy-efficient inside the reactor.** For the same recipe and output quantity, a batch costing **1.5 million EU externally** should cost **1 million EU-equivalent internally** and finish sooner. Use two-thirds of the ordinary machine's total energy per batch, including applicable startup costs, as the provisional target. Keep the existing recipe and startup eligibility checks. A faster module can still draw more power per tick despite spending less energy overall. Benchmark both speed and total energy against an ordinary machine available at the same progression point.
- **Confinement gets priority.** Reserve its power first, then service admitted module jobs and replenish a bounded internal reserve for startup charges. Only the remaining generation is credited to the wireless network. At the same star load, internal crafting reduces exportable EU by its full internal charge. There is no separate bonus energy pool.
- Modules can run concurrently within the available budget. A job waits without taking inputs if startup energy, running power or output space are unavailable. If generation falls during an admitted job, pause it and preserve its inputs and progress; resume only as the budget allows. No job can force the star to raise load or draw from the confinement allocation.
- Show generation, confinement draw, internal reserve, module draw and wireless export separately. Internal modules reward the investment in the reactor with faster, cheaper crafting. External machines remain useful when the reactor has no spare processing capacity or does not support a recipe.

## Operating the Star

- Each of the four modules has a dedicated adjustable feed valve in mB/t and a one-core buffer. It accumulates feedstock into a core, then stops drawing until the buffer has room. Cores are internal and cannot be exported or recycled.
- The player chooses a load. Each cycle commits one core from each module together. At higher load, shorter cycles increase power and condensate throughput, and raise stabilizer targets. The required average feed of a module is its core volume divided by the cycle duration. Feeding one module faster cannot compensate for a slower one.
- **The star stays lit until deliberately shut down or lost to collapse.** With zero power demand, it keeps running at the selected load. It still consumes cores and stabilizers and produces condensate from clean cycles. Surplus power is exported when accepted and discarded otherwise. Power demand and export availability are not safety signals.
- If a core is missing or the condensate output cannot reserve space for a full lot, commit no new set and ramp down to **holding**. The star stays lit at minimum confinement with nonzero stabilizer consumption, but produces neither EU nor condensate in holding. Resume production when all four cores and output space are available. An empty module or full output alone does not cause collapse.
- Award a condensate lot only when a complete cycle stays within both stabilizer windows. Recovering a drifting star saves the reactor, but not the contaminated lot. No offline production and no duplicate EU or condensate credits on reloading.

## Confinement and Failure

The other two valves control liquid helium for cooling and DTR for confinement. Each flow has an independent safe window based on actual load, including during ramp-up and ramp-down. Judge the measured injection into the chamber, not the hatch's inventory. Too little or too much of either fluid builds instability; one fluid cannot compensate for the other. The controller displays the target, actual flow, direction of error and projected time to collapse.

| State | Behavior |
| --- | --- |
| Ignition refused | Require all four cores and both flows within their startup windows before lighting the star. |
| Stable | Instability decreases toward zero. At steady load, each clean cycle produces condensate. |
| Holding | The star remains lit and monitored at minimum confinement. Holding has its own safe flow windows; bad stabilizer flow can still cause collapse. |
| Drift | Instability rises with the largest deviation from a safe window. Adjust the valves or reduce load to recover. |
| Critical | Visible and redstone alarms warn the player. Correct the flows or request shutdown. An emergency stop aborts the committed cycle but cannot bypass cooldown. |
| Shutdown | A deliberate stop blocks new core cycles and ramps the star down. Keep both stabilizer flows inside the changing safe windows until the controller confirms extinction. Cutting the feeds early can still cause collapse. |
| Singularity | At maximum instability the star collapses into an irreversible singularity. Internal power, wireless generation and condensate production stop immediately. The singularity starts pulling nearby entities and absorbing the reactor from the chamber outward. Restoring flow no longer saves it. |
| Black hole | As the singularity absorbs matter, its pull strengthens and its reach grows. After absorbing enough matter it becomes a black hole and can consume nearby terrain and machines within a capped radius. This is gradual, not an instant explosion. |

Initial balancing targets: a window of +/-10% per flow, a critical alarm at 70% instability, and at least 200 loaded ticks to respond once that alarm triggers, even at zero or maximum flow. These are starting points, not final balance values. Persist instability, load, the active cycle and its output status. Reloading or briefly invalidating the structure must not reset an active star to a safe state.

Persist the collapse at the chamber center, independently of the controller it can destroy. Consume blocks in bounded steps, respect server block protections, and do not load chunks to continue absorption. The growth rate, maximum radius and final cleanup are open balancing decisions. Absorbed matter does not produce items, fluid or energy.

## UXV Progression

1. Build the BEC chamber for accelerated fusion. After the Astral Array milestone, add the four modules and commission the stellar tier with EoH output and `4th material`.
2. Produce Horizon Condensate in clean cycles. Use the Assembly Line to bond it to a Universium support and make a **Collapse Anchor**.
3. Use Collapse Anchors in place of Graviton Shards in the intended Universal Collapser craft. Do not replace Graviton Shards in other recipes or in Forge of Gods upgrades.

A **Horizon Lens** is a second candidate: bond the condensate to an existing pre-Collapser optical blank for a future UXV optics recipe. Keep it out of the first Collapser craft until it has a distinct use.

The checkout's `FoundryFakeModuleCostLoader` lists installation materials for the Universal Collapser module, not a crafting recipe using Graviton Shards. Locate the real craft in the target pack before setting the replacement item count. Do not change the installation cost as a stand-in.

## Open Decisions

- **Source of `4th material`:** Tier II Fusion Crafting is a candidate. If selected, the first batch must be craftable before stellar ignition, using a defined pre-ignition power source rather than the star's internal bus. The recipe and material form remain open. No route may require Horizon Condensate or the Universal Collapser for the first supply.
- **Internal crafting speed:** Internal batches must finish faster than equivalent batches on ordinary machines. Leave the multiplier open until measured. The provisional energy target remains 1 million EU-equivalent inside for a batch costing 1.5 million EU outside.

## Acceptance Checks

- In Tier I, compare a supported fusion recipe with the existing machine: same inputs, outputs and startup requirement, shorter processing time, and no energy generation. Test insufficient startup energy, insufficient running power and blocked output.
- Verify that the upgrade does not consume any Horizon Condensate and that no stellar output is available in Tier I. Run fusion and a physical processing job concurrently while the star is lit; verify correct recipe I/O, confinement priority and no double-counted EU.
- Run the same batch internally and externally. Verify that internal processing finishes sooner and spends less energy per output, that its full cost reduces wireless export once reserve changes are accounted for, and that falling generation pauses jobs rather than starving confinement.
- Sustain nominal power and condensate with all four feeds and no power users. Block wireless export and verify that the star stays lit. Starve each core module in turn and verify holding and automatic recovery without consuming a partial set of cores.
- For both stabilizers, test undersupply, oversupply, recovery and uncorrected collapse. Test a controlled shutdown with both flows maintained, then repeat with a flow cut early to verify that cooldown does not grant immunity. Confirm that a full input hatch does not count as oversupply and that a recovered dirty cycle yields no condensate.
- Force a collapse and verify that outputs stop immediately, absorption spreads gradually from the chamber, and controller loss or reload does not reset the singularity. Verify that growth stops at the configured radius and cannot consume protected blocks.
- Fill the condensate output, reload mid-cycle and invalidate the structure. Verify no lost stored fluid, duplicated output or bypassed instability.
- Validate the end-to-end Collapser dependency chain and the bill of materials. Measure sustainable EU/t and condensate throughput at each load against upstream production; leave exact rates and recipe quantities open until balanced.

## Repository References

- [BECMetaMaterialRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/BECMetaMaterialRecipes.java): existing Resonance Chamber and Field Manipulator recipes.
- [BECRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/BECRecipes.java): Astral Array Fabricator recipe.
- [FusionReactorRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/FusionReactorRecipes.java): existing fusion recipes and startup thresholds.
- [RecipeMaps.java](../src/main/java/gregtech/api/recipe/RecipeMaps.java): fusion, metal bender, wiremill and cutter recipe maps.
- [EyeOfHarmonyRecipe.java](../src/main/java/tectech/recipe/EyeOfHarmonyRecipe.java): molten White Dwarf Matter, Black Dwarf Matter and Universium outputs.
- [FoundryFakeModuleCostLoader.java](../src/main/java/gregtech/loaders/postload/FoundryFakeModuleCostLoader.java): published module installation cost, not the Collapser craft.
