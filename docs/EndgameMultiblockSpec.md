# Stellar Confinement Reactor

**Status:** Design proposal, not implemented. **Progression:** UXV, with a fusion-processing first tier and a stellar upgrade after the Eye of Harmony (EoH) and Astral Array Fabricator, before the Universal Collapser.

## At a Glance

| Stage | What the player builds | What it does |
| --- | --- | --- |
| Tier I: Fusion Crafting | BEC-built chamber | Uses external EU to run existing fusion recipes faster. Generates no power. |
| Tier II: Stellar Confinement | Existing Tier I ring upgraded with a Perfected component and four stabilizer modules | Maintains a live star, generates power and produces Horizon Condensate in clean cycles. |
| Tier II: Optional Processing | Dedicated crafting modules | Runs recipes alongside the star, faster and with less energy than ordinary machines. |

Do not add Eternity, SpaceTime, MagMatter or Eternal Singularities as permanent reactor recipe inputs. Existing progression hardware can have upstream costs; the reactor must not turn those costs into a tax on each cycle or each liter of condensate.

## First DevEnv Slice: Tidal Fault

**Goal:** test whether players can read the star from the control deck, anticipate a flow change, and intervene before collapse. The DevEnv prototype reuses the controller, UI, and collapse renderer. See the [demo instructions](StellarReactorImplementationPlan.md#play-the-demo) for what is implemented and verified.

### Build

- Use a **49 x 35 block footprint, 26 blocks tall**, based on the [Tidal Fault concept](AsterionTidalFault.svg). Four stepped anchors at different heights point inward across an open gap. The controller and viewing deck sit outside the gap. No complete circular ring in this slice.
- Use `/stellardemo spawn tidal` for the test layout and `/stellardemo spawn` for the baseline. Placement must refuse occupied or unloaded space. Use `/stellardemo collapse` and `/stellardemo reset` for repeatable visual tests.
- Keep all blocks and collisions fixed. In the renderer, draw a warped reference grid and luminous extensions at the tips of the four anchors. Their apparent inward bend is smooth and increases with mass. Instability instead makes the lines oscillate or pulls them off-axis. The player should be able to tell a massive stable star from an unstable one without reading color.

### Controls and Test Values

| Player control | First-slice behavior |
| --- | --- |
| Mass: Low / High | Interpolate visual mass over roughly 10 seconds at 20 TPS. At high mass, add 30 mB/t to the coolant target. Mass does not set the production priority. |
| Priority: Power / Condensate | Switch while the star is lit. Interpolate targets and mock production over roughly 5 seconds at 20 TPS, starting from the current state if the player changes their mind mid-transition. |
| Coolant and DTR | Adjust measured flow manually in the panel. Keep flows simulated; no inventories, real fluid drain, or automatic valve correction in this slice. |
| Collapse / Reset | Force a visual-only collapse to inspect the sequence. Reset restores low mass, Power priority, and nominal flows. Normal flow failures must also be able to cause collapse. |

Initial targets at low mass: **Power = 100 coolant / 80 DTR**, **Condensate = 130 coolant / 60 DTR**, all in simulated mB/t. Both fluids have a +/-10% safe window around their **current** target. If either is out of range, instability rises; if both return to range, it falls. Reuse the existing instability logic where possible. A sustained extreme mismatch should take about 30 seconds from stable to collapse, with at least 10 seconds of critical warning at 20 TPS. These numbers are for a short test, not progression balance.

### Instrumentation

Place one read-only **Stellar Diagnostics Hatch** on the control deck. It reads the same authoritative measurements as the controller; it cannot change the valves. The animation helps locate a fault, but the hatch must let the player diagnose it without seeing the star or relying on color.

| Reading | What the hatch reports |
| --- | --- |
| Per stabilizer | Actual injection, current target, destination target, and safe minimum and maximum, all in simulated mB/t. Label the actual flow as `LOW`, `IN RANGE`, or `HIGH` against the current safe window, not the destination. |
| Reactor | Selected priority, transition progress, instability from 0 to 100%, whether it is rising or falling, and which circuit is outside its window. Report both circuits if both are out of range. |
| Automation | A vanilla comparator reads the selected channel: instability, coolant deficit, or DTR deficit. Levels 1 to 15 represent increasing severity on a live channel; 0 means no active reading. A deficit channel stays at 1 for nominal flow or oversupply; the diagnostic readout still identifies oversupply as `HIGH`. |

A future hatch could encode stable output as a diagnostic fluid rate. Defer that option until direct readings are tested. Do not mix telemetry with Horizon Condensate: diagnostics must still work when production is blocked or the star is unstable. Power and condensate remain preview rates in this slice. Defer the four core feed simulations and an internal crafting job until this loop is readable and fun.

### Pass Criteria

1. Spawn the layout in a disposable Creative world. From the control deck, see all four anchors and the star. Raise mass at nominal flow and account for the rising coolant target. The visual spans bend further without moving any blocks.
2. Switch from Power to Condensate without extinguishing the star. From the hatch alone, use the destination targets to anticipate the change. In Condensate mode, keeping the old Power flows must report **coolant LOW and DTR HIGH**. Correct both and verify that the trend reverses and the comparator signal drops.
3. Leave an extreme flow mismatch uncorrected. Verify measurable warning, contraction into a dark core, and accretion growth. Neither normal nor forced collapse may damage blocks or entities in DevEnv. Reset must allow an immediate repeat. The intended production failure is destructive and can consume the surrounding base, not just the reactor.

**Out of scope:** production recipes, the Perfected unlock, the `4th material` recipe, real coolant and DTR handling, real outputs, destructive absorption, and the full-size structure. Keep the existing cooldown behavior rather than redesigning it for this build.

## Tier I: Fusion Crafting

- The BEC builds the base chamber. In this tier, the chamber requires fusion input and output hatches and an external power supply, but no stellar modules, stabilizer feeds or `4th material`. Its exact unlock within UXV is open; it does not depend on the stellar upgrade.
- Run existing fusion crafting recipes. Keep their ingredients, outputs, startup threshold and minimum voltage. Check that the chamber can meet the startup threshold and supply the accelerated run before consuming inputs. Do not copy or rebalance the recipes themselves.
- Start balancing at up to **4x processing speed** compared with recipe base duration, with a proportional increase in running EU/t to keep the energy cost per operation unchanged. Apply the acceleration once, not on top of existing fusion overclocks. The startup charge is separate and unchanged. Benchmark sustained throughput against the best existing fusion machine available at the same progression point before fixing a speed bonus.
- This tier is a power consumer only. It cannot export EU, ignite a star, produce Horizon Condensate or enter the stellar instability system. Its base fusion setup uses the central chamber. After upgrading, stellar operation occupies that chamber; fit a separate Fusion Crafting module to run fusion without extinguishing the star.

## Tier II: Stellar Modules and BEC Hardware

Upgrade the existing Tier I ring in place. Mount four stabilizer modules around the ring containing the star, one for each core feed. The upgrade requires a Perfected BEC component as permanent hardware. The **Perfected Electrogravitic Valve** is the proposed candidate because it fits the flow-control mechanic; verify its prerequisites before locking it in. The modules form and consume cores on site. Their four material feeds are distinct from the coolant and DTR circuits that stabilize the chamber.

| Module | Continuous feedstock | Proposed permanent hardware | Core function |
| --- | --- | --- | --- |
| White Dwarf | Molten White Dwarf Matter | Tier II Resonance Chamber, whose existing recipe uses White Dwarf Matter | Drives the reaction. |
| Black Dwarf | Molten Black Dwarf Matter | Tier III Field Manipulator, whose existing recipe uses Black Dwarf Matter | Counterbalances the reaction. |
| Universium | Molten Universium | Universium structural frame incorporated in a BEC-built module | Anchors the confinement field. |
| Fourth module | `4th material` (new material; form and source TBD) | BEC-built module; construction ingredients TBD | Enables the stellar power-generation route. Its sustained supply is required for power extraction and clean condensate cycles. |

The EoH supplies the first three feeds. `4th material` is a placeholder for a new material. Prefer the selected BEC parts over their highest-tier variants to avoid unnecessary upstream costs. Use the existing Astral Array milestone, not a second disposable Fabricator. No required hardware may depend on the Universal Collapser.

**Power benchmark:** make the fourth core a reason to build this reactor rather than scale up the MHDCSM-based antimatter route. Compare sustainable net EU/t and supply-chain cost against the Antimatter Forge and Shielded Lagrangian Annihilation Matrix at comparable progression. Count confinement and upstream feedstock costs; compare gross generation and net export separately from energy assigned to crafting. Adjustable load and internal crafting provide advantages of their own. Do not set a flat output multiplier until the comparison is measured.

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

The other two valves control coolant for cooling and DTR for confinement. Use the upcoming GTNH coolant in the final design. Until it is available, molten SpaceTime is a test-only substitute; its test rates do not set the final coolant cost. Coolant is consumed on injection, with no heated fluid returned.

Each flow has an independent safe window that changes with actual star load, cooldown, and active processing modules. Starting or finishing a job can change the targets without changing the selected load. The controller does not adjust the valves for the player. Too little or too much of either fluid builds instability; one fluid cannot compensate for the other.

Cooling also depends on stellar mass. A more massive star consumes more coolant even in holding. The player can reduce its mass without extinguishing it to save coolant, but rebuilding mass takes time. Cooling cannot be turned off while the star is lit.

**Detection and regulation:** expose each fluid's requirement and measured injection through hatches or other sensors, including numeric targets or low/normal/high signals for automation. Show coolant reserve separately from delivery: a low stock warning means resupply soon; insufficient actual flow means correct the valve or supply line now, even with a full hatch. The controller displays warnings and projected time to collapse. Changes must leave time for manual or automated correction. Exact sensor types, accuracy and transition timing are open.

| State | Behavior |
| --- | --- |
| Ignition refused | Require all four cores and both flows within their startup windows before lighting the star. |
| Stable | Instability decreases toward zero. At steady load, each clean cycle produces condensate. |
| Holding | The star remains lit and monitored at minimum confinement. Holding has its own safe flow windows; bad stabilizer flow can still cause collapse. |
| Drift | Instability rises with the largest deviation from a safe window. Adjust the valves or reduce load to recover. |
| Critical | Visible and redstone alarms warn the player. Correct the flows or request shutdown. An emergency stop aborts the committed cycle but cannot bypass cooldown. |
| Shutdown | The player starts a controlled procedure that blocks new core cycles and ramps the star down. Keep both stabilizer flows inside the changing safe windows until the controller confirms extinction. Cutting the feeds early can still cause collapse. There is no instant safe off switch. |
| Singularity | At maximum instability the star collapses into an irreversible singularity. Internal power, wireless generation and condensate production stop immediately. The singularity starts pulling nearby entities and absorbing the reactor from the chamber outward. Restoring flow no longer saves it. |
| Black hole | As the singularity absorbs matter, its pull strengthens and its reach grows. After absorbing enough matter it becomes a black hole that can consume terrain and machines beyond the chamber, potentially destroying the player's base. This is gradual, not an instant explosion. |

Initial balancing targets: a window of +/-10% per flow, a critical alarm at 70% instability, and at least 200 loaded ticks to respond once that alarm triggers, even at zero or maximum flow. These are starting points, not final balance values. Persist instability, load, the active cycle and its output status. Reloading or briefly invalidating the structure must not reset an active star to a safe state.

An ignited star is the player's responsibility: maintain it, shut it down correctly, or risk losing the reactor and nearby infrastructure. Persist the collapse at the chamber center, independently of the controller it can destroy. Consume blocks in bounded steps, respect server block protections, and do not load chunks to continue absorption. The maximum reach must allow a base-scale accident without unbounded world damage. Growth rate, exact reach and final cleanup remain open. Absorbed matter does not produce items, fluid or energy.

## UXV Progression

1. Build the BEC ring for accelerated fusion. After the Astral Array milestone, upgrade that ring with the Perfected component and four stabilizer modules, then commission it with EoH output and `4th material`.
2. Produce Horizon Condensate in clean cycles. Use the Assembly Line to bond it to a Universium support and make a **Collapse Anchor**.
3. Use Collapse Anchors in place of Graviton Shards in the intended Universal Collapser craft. Do not replace Graviton Shards in other recipes or in Forge of Gods upgrades.

A **Horizon Lens** is a second candidate: bond the condensate to an existing pre-Collapser optical blank for a future UXV optics recipe. Keep it out of the first Collapser craft until it has a distinct use.

The checkout's `FoundryFakeModuleCostLoader` lists installation materials for the Universal Collapser module, not a crafting recipe using Graviton Shards. Locate the real craft in the target pack before setting the replacement item count. Do not change the installation cost as a stand-in.

## Open Decisions

- **Source of `4th material`:** Tier II Fusion Crafting is a candidate. If selected, the first batch must be craftable before stellar ignition, using a defined pre-ignition power source rather than the star's internal bus. The recipe and material form remain open. No route may require Horizon Condensate or the Universal Collapser for the first supply.
- **Internal crafting speed:** Internal batches must finish faster than equivalent batches on ordinary machines. Leave the multiplier open until measured. The provisional energy target remains 1 million EU-equivalent inside for a batch costing 1.5 million EU outside.
- **Progression and controls:** Confirm the exact Perfected component, sustainable output against the MHDCSM antimatter route, the hatch and sensor interfaces, and the maximum destructive reach in the target pack.

## Acceptance Checks

- In Tier I, compare a supported fusion recipe with the existing machine: same inputs, outputs and startup requirement, shorter processing time, and no energy generation. Test insufficient startup energy, insufficient running power and blocked output.
- Verify that the upgrade does not consume any Horizon Condensate and that no stellar output is available in Tier I. Run fusion and a physical processing job concurrently while the star is lit; verify correct recipe I/O, confinement priority and no double-counted EU.
- Run the same batch internally and externally. Verify that internal processing finishes sooner and spends less energy per output, that its full cost reduces wireless export once reserve changes are accounted for, and that falling generation pauses jobs rather than starving confinement.
- Sustain nominal power and condensate with all four feeds and no power users. Block wireless export and verify that the star stays lit. Starve each core module in turn and verify holding and automatic recovery without consuming a partial set of cores.
- Compare two stellar masses in holding: the heavier star must consume more coolant. Verify that reducing mass lowers consumption without extinguishing the star, and that low coolant stock and inadequate injection produce distinct warnings.
- Start and finish processing jobs at a fixed star load. Verify that sensors report the changed requirements and an automated loop can restore both stabilizer flows. Test undersupply, oversupply, recovery and uncorrected collapse. Test controlled shutdown with both flows maintained, then repeat with a flow cut early.
- In a disposable world, verify that collapse stops outputs immediately and can consume nearby unprotected base infrastructure after destroying the controller. Check that reload does not reset the collapse, growth stops at its limit and protected blocks are not consumed.
- Fill the condensate output, reload mid-cycle and invalidate the structure. Verify no lost stored fluid, duplicated output or bypassed instability.
- Validate the end-to-end Collapser dependency chain and the bill of materials. Measure sustainable EU/t and condensate throughput at each load against upstream production; leave exact rates and recipe quantities open until balanced.

## Repository References

- [BECMetaMaterialRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/BECMetaMaterialRecipes.java): existing Resonance Chamber and Field Manipulator recipes.
- [BECRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/BECRecipes.java): Astral Array Fabricator recipe.
- [FusionReactorRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/FusionReactorRecipes.java): existing fusion recipes and startup thresholds.
- [RecipeMaps.java](../src/main/java/gregtech/api/recipe/RecipeMaps.java): fusion, metal bender, wiremill and cutter recipe maps.
- [EyeOfHarmonyRecipe.java](../src/main/java/tectech/recipe/EyeOfHarmonyRecipe.java): molten White Dwarf Matter, Black Dwarf Matter and Universium outputs.
- [AntimatterForge.java](../src/main/java/goodgenerator/blocks/tileEntity/AntimatterForge.java) and [AntimatterGenerator.java](../src/main/java/goodgenerator/blocks/tileEntity/AntimatterGenerator.java): MHDCSM input and the existing antimatter power benchmark.
- [FoundryFakeModuleCostLoader.java](../src/main/java/gregtech/loaders/postload/FoundryFakeModuleCostLoader.java): published module installation cost, not the Collapser craft.
