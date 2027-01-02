# Stellar Confinement Reactor

**Status:** design agreed in outline. Tier I runs in game: structure, fusion recipes, take-off and landing, star, ring and grid (`tectech/thing/metaTileEntity/multi/stellar`). Tier 1.5 and the full star of Tier II run in game too, with the metalworking module, but without the destructive collapse, which is an option kept for later. Tier I numbers in the code (4096 parallel, 4x speed, same EU per operation, startup EU paid once while the core is hot) are **(P)**. A Creative [visual demo](#first-devenv-slice-tidal-fault) exists.
**Destination:** GTNH upstream.
**Progression:** UXV. The first tier processes fusion recipes, an intermediate tier follows during Eye of Harmony (EoH) progression, and the full stellar tier comes after the EoH and the Astral Array Fabricator, and before the Universal Collapser.

Values marked **(P)** are proposals or starting points. They need balancing in game. Everything else is a design rule.

## At a Glance

| Stage | What the player builds | What it does |
| --- | --- | --- |
| Tier I: Fusion | A shader ring, slightly distorted, around a fusion core, with four plain flying modules | Uses external EU to run existing fusion recipes faster. Exports up to 10^13 EU/t while it fuses. |
| Tier 1.5: Dwarf Star | The same ring with the first three anchors: White Dwarf, Black Dwarf and Universium | Lights a small star that powers fusion inside the reactor or exports a modest amount of EU. |
| Tier II: Star | The same ring, bent much further, with four anchors holding a live star | Does one job at a time: exports EU, crafts in modules, or makes Horizon Condensate. |

The reactor's main purpose is power. At full load it must beat all the antimatter machines a player runs once MHDCSM-stabilized SSASS are available. Keeping the star stable is the player's work, and losing it can destroy the base.

**Decided:** molten SpaceTime cools Tier I and molten Eternity cools the Dwarf Star. The coolant of Tier II is open. Do not add MagMatter or Eternal Singularities as permanent reactor inputs, and do not turn the cost of progression hardware into a tax on each cycle or each liter of condensate.

## Shape

**Decided:** a modern, futuristic look that stands up to the BEC, SLAM, SSASS, EoH and Forge of the Gods. The first block-built ring was rejected. The ring can be a shader, the modules fly around the star, and a shader-drawn spacetime grid bends all around it. The machine can be very large.

**Proposed (P):**

- **Shader preview:** R accepted its direction on 2026-12-31 and asked for a version in game-style blocks. The block design below is awaiting validation.
- **Ring:** ribbons of light drawn by a shader, about 70 blocks wide. The modules pin it in place and the star drags it inward between them. The bend is mild in Tier I and strong in Tier II.
- **Modules:** four sleek craft, about 26 blocks long, that orbit slowly with their noses toward the star, each on a tilted orbit of its own. The White and Black Dwarf modules lag or run ahead when the mix is off **(decided)**. Each has its own silhouette and color once awake. In Tier I all four are plain. In Tier 1.5 the first three wake up, and the fourth wakes in Tier II.
- **Spacetime grid:** a gravity sheet below and a 3D lattice around the star. Both bend with star mass and shake with instability. The lines stay faint and fade near the eye, so that the machines stand out.
- **Energy arcs:** thin plasma from the star to each craft module that works, in the star's color and brighter with its speed.
- **Built blocks:** four docks, 54 blocks from the star along the axes and 34 blocks below it, so that the modules orbit above them, and a control deck on one diagonal. About 145 blocks across and about 18,000 blocks at Tier II, against 127 across for the Forge of the Gods. All parts sit on the block grid, and each module fits its dock without overlap.
- **Module sizes (blocks):** plain 11x11x25, White Dwarf 21x13x30, Black Dwarf 15x15x27, Universium 11x11x29 plus a 23-wide spinning ring, Strange Matter: three white pods around a spine with a small green core.
- **Take-off:** as the Forge of the Gods does with its rings, the controller swaps a docked module's blocks for air and renders the same layout as a moving model (`StructureVBO`). On shutdown the module lands and the blocks come back. Hatches stay in the control room and on the console beside each dock, never on a flying module. Losing the chunk, the controller or the server while modules fly must not lose or duplicate blocks.
- **New blocks:** stellar hull plating (white, black, universium, strange), a trim casing, light panels and vents (five colors each). **Existing blocks reused:** BEC casing and secondary coil, Fine-structure Constant Manipulator, Nanochip glass, Space Elevator support structure. Their progression must be checked against Tier I.
- **Lighting:** the existing `fadebypass` shader draws models at full brightness. The modules need their own shader for face shading and starlight.
- **Reading the star:** mass shows as deeper bending, and instability as shaking and torn ribbons, not only as color.
- **Collapse:** a small, very dark singularity. The ring fades and the grid falls toward it.
- Provide GLSL 120 and 330 versions, a fallback without shaders, and a setting to turn the grid down or off.

## Tier I: Fusion

- **Decided:** unlocked between the BEC and the EoH.
- The Condensate Assembler makes the controller and the new casings, with the condensates of the BEC casings and parts up to UMV. Exact costs are **(P)**. Space Time Bending Cores were dropped: they need UXV power. It needs fusion input and output hatches and an external power supply. It does not need anchors, stabilizer fluids or Strange Matter.
- Run existing fusion recipes without changing them. Check the startup threshold, the running power and the output space before consuming inputs.
- **Built (P):** 3x to 8x the recipe's base speed with the temperature of the core, with the same EU per operation **(P)**. Do not stack this on existing fusion overclocks. Measure it against the best fusion machine at the same progression point first.
- **Decided:** it exports about 10^13 EU/t, and only while it fuses. **(P):** a full core gives 10^12 EU/t on the easiest recipes and 10^13 EU/t on the hardest ones, in proportion to the temperature that the recipe needs and to its parallels, times the yield up to 100%.
- This tier cannot light a star, make Horizon Condensate or become unstable.

## Tier 1.5: Dwarf Star

**Decided:** an intermediate step during EoH progression, built around White Dwarf Matter, Black Dwarf Matter and Universium. It can export power, about 10^14 EU/t at first and up to 10^15 EU/t, never 10^16. **The rest of this section is proposed (P).**

- **Upgrade:** turn three of the four plain modules into the White Dwarf, Black Dwarf and Universium anchors. The fourth module stays plain. The ring bends a little more than in Tier I. The hardware uses the Pristine Electrogravitic Valve, one tier below the Tier II candidate.
- **One anchor at a time:** the EoH gives White Dwarf Matter at recipe tiers 0 to 2, Black Dwarf Matter at tiers 3 to 5 and Universium at tiers 6 to 9. Each anchor can therefore be added as soon as its material is available. Until the star is lit, all of them work on external EU: each one adds 100 MK to the maximum temperature, 1x to the maximum speed bonus and 50% to the heating. The third one makes it possible to light the star. **Built in game.**
- **Feeds:** the same three molten feeds as in Tier II, in smaller amounts: 16 L of each per cycle, every 10 seconds at full load **(P for the amount; 144 L was too much to maintain)**. **Decided:** every fluid has its own hatches, so each one can be automated alone. All of them sit in the control room, waist high: coolant and DTR on the left wall, one column for each core on the right wall. Each bay has a sign that shows what it receives. No hatch is left on the docks **(P)**. The other input hatches only feed the crafts. Without them the star shrinks to its lowest mass and produces nothing, still needs both flows, and slowly gets unstable: 10 minutes at its lowest mass lose it **(P)**. In all, a full Dwarf Star gets critical 5 minutes after a cut, and a Full Star 11 minutes after.
- **Reward:** the star does one of two jobs at a time. It either powers the reactor's own fusion, which then needs no external EU and gets up to **8x** speed from heat tuning, or it exports EU. It has no module slots and makes no condensate.
- **Power:** the player sets the load, as in Tier II. Output is about 1.2 x 10^14 EU/t at 50% load and 1 x 10^15 EU/t at 100%, which is close to two of the best SSASS. The fourth core is what makes 10^16 possible.
- **Learning step:** coolant (molten Eternity) and DTR, moving targets, sensors and shutdown work as in Tier II, with wider safe windows of +/-20%. **Decided:** both flows are target flows, and the player sets them outside of the reactor, by what reaches the hatches.
- **Failure:** the star is too light to become a singularity. At maximum instability, 80 seconds with a very wrong flow **(P)**, it goes out. The cores inside, the running recipe and its inputs are lost, and it must cool down for 5 minutes before it can be lit again. Instability also slows the crafts, down to a quarter of their speed. It never damages blocks.
- **Look:** the color of the star follows its mix, blue-white, amber or violet. An unstable star flares and shakes the ring, and a lost one implodes. **Built in game.**
- **Shutdown:** the player switches the star off. It shrinks back to one solar mass, and goes out when it is stable and the recipe is done.
- **Sensor:** a Stellar Sensor Hatch reads all 61 quantities of the machine in real units: alerts, star, flows and stocks, mix, output and craft modules **(decided)**. Scanners and computers get all of them from any hatch. Redstone gets 12 of them, each with defaults that work. Players pick a matter, the star or its safety first, then one of two buttons **(decided)**. The signal is on or off around a limit, or 0 to 15 between two values. The coolant is read by the temperature of the star, the DTR by its pressure, both as a part of their ideal value, and the three cores by their flow, as a part of the flow that suits the job of the star **(decided)**. 100% is the right flow. A lit star gets hotter than its ideal temperature when it lacks coolant, up to twice. One regulator and one sensor for each fluid are enough to hold a star, with a yield of 70% to 100%. The star swallows up to 20 times its need, so that no excess waits in the hatches: an oversized supply is wasted.
- **Control:** a Stellar Control Hatch sets the load, the ignition or the condensing from a redstone signal, like the I/O Node Controller Hatch of the BEC. It wins over the GUI. Its screen shows the signal, what it does now, and only the setting of the chosen control. The mix and the flows stay set by the fluids that arrive.
- **Regulators:** the GUI of the star shows what arrives of each fluid next to what it wants, and the setting of a Fluid Regulator that gives it. Before the star is lit, it gives the first flow of coolant and DTR and the flow at the full mass. **Decided:** an excess hurts the star, also while it grows, so that the player has to adapt the flows all the time, by hand or with sensors. A default regulator sends at least 20 L/s, over the cap of 10 L/s for each core, so all the cores arrive at the cap and the mix stays at a third each: it has to run every 100 ticks. For automation, the coolant and DTR regulators are set about 50% above the flow of the full mass, with "Use Machine Processing State", and a Stellar Sensor Hatch switches each one through a Machine Controller cover on its tank. Fixed regulators are enough for the cores. **Tried in game.**
- The three anchors stay in place for Tier II, so nothing built here is wasted.

### Composition of the Star

**Decided:** the mix of the three cores sets the properties of the star, each recipe has an ideal mix, and the heat setting of the controller goes away. **The rest is proposed (P). Built in game.**

| Core | Property | More of it | Its price |
| --- | --- | --- | --- |
| White Dwarf | Heat | Reaches the ideal heat of harder fusion recipes | More coolant |
| Black Dwarf | Density | Better yield, and more export | More DTR |
| Universium | Calm | Wider safe window | None, but it takes the place of the two others |

- **Mix:** a cycle burns 48 L in all at full load, instead of 16 L of each. The part of each core is the part of its flow in the three that arrive **(decided)**, between 20% and 60%. The star takes all that arrives and stores nothing **(decided)**. Its mass follows what its flows can feed, and the scarcest core sets it. 90% of the need is enough, so that a supply every 10 seconds holds a full star.
- **Inertia:** each cycle renews 5% of the star, so half of a change takes a little over two minutes at full load. The player prepares the star for the next recipe instead of flipping a switch.
- **Ideal heat:** from 25% White Dwarf for a fusion recipe with 40 million EU of startup to 55% for one with 6 billion EU, on a logarithmic scale. The speed bonus is 8x on the ideal, 1x at 20 points from it, and in between 8^(1 - distance / 20). Too hot is as bad as too cold.
- **Density:** the yield goes from 70% at 20% Black Dwarf to 120% at 50%. Export goes from 60% to 100% of its value, and never above 10^15 EU/t.
- **Calm:** the safe window goes from +/-10% at 20% Universium to +/-30% at 60%.
- **The choice:** no mix gives everything. A hard recipe at full speed leaves 45% to share between yield and safety. A calm star suits an automation that has just been built, and a dense one rewards a good one.
- **Tier II (P):** the full star follows the same mix of three cores. Strange Matter is a fixed fuel on top of it, 16 L per cycle, so that the choice between speed, yield and safety stays readable.

### Control Room Displays

**Decided:** the constants of the star are visible in the control room without opening the controller, on a central hologram and on two panes beside it. **The rest is proposed (P). Built.**

- **Hologram:** a small copy of the star floats in the middle of the room, with its real color and relative size. Three rings around it are gauges: coolant, DTR and instability. A mark on each ring shows the target and the safe window. The ring of a wrong flow turns orange, then red. The mix is shown as three arcs under the star.
- **Alarm:** when the core overheats or the star becomes unstable, the hologram pulses red with the seconds left before the loss.
- **Panes:** two large panes of glass float on both sides of the hologram, turned towards the controller. Each row shows one constant: its value, and its curve over the last five minutes with its target. They need no block and no setting.
- **Tier I:** the same displays show the temperature, the coolant flow, the stored energy and the yield.
- They only show, and never control. Automation keeps using the sensor hatches.

## Tier II: Anchors and Core Feeds

**Built in game (P):** the Strange Matter anchor on the fourth dock, and the full star. It is the Dwarf Star with higher limits: 27 solar masses, up to 2 x 10^16 EU/t (**decided:** kept, because the pack will have to grow in energy), up to 64x fusion speed, a safe window of +/-5% to +/-15% set by Universium, and 15 minutes of cooldown when it is lost. It still uses molten Eternity and DTR. A heavy star reacts more slowly to its flows, so one regulator and one sensor for each fluid are still enough. **Not built yet:** the collapse that pulls in the base, and the interference between reactors. The sections below describe the goal.

The upgrade needs a Perfected BEC component as permanent hardware. The candidate is the **Perfected Electrogravitic Valve (P)**, which has a UXV recipe and fits the flow-control theme. No required hardware may depend on Horizon Condensate or the Universal Collapser.

| Anchor | Continuous feed | Proposed hardware (P) | Function |
| --- | --- | --- | --- |
| White Dwarf | Molten White Dwarf Matter | Tier II Resonance Chamber | Drives the reaction. |
| Black Dwarf | Molten Black Dwarf Matter | Tier III Field Manipulator | Counterbalances the reaction. |
| Universium | Molten Universium | Universium frame in a BEC-built module | Anchors the confinement field. |
| Fourth | Metastable Strange Matter | BEC-built module | Makes full power possible, and Horizon Condensate once unlocked. |

- The EoH supplies the first three feeds.
- **Decided:** each core arrives in its own hatches, and its flow sets its part of the mix. The star stores nothing: it takes up to twice what it needs. Cores cannot be exported.
- Each cycle uses one core from each anchor together. A higher load shortens the cycle. Feeding one anchor faster cannot make up for a slower one.

### Strange Matter

- A new exotic material: the dense quark matter thought to exist in strange stars. It is not made by Tier II fusion and must be available before the first ignition.
- **Source:** the BEC, from condensate and a solid reactant. 
- **Condensate mixer:** the only source. This BEC multiblock mixes two condensates with a solid reactant and outputs Metastable Strange Matter. **Decided:** it needs a Maxwell Gate on each side, one for each condensate. Each gate must be set to a single condensate, and the two must differ. **Built in game.** Its own cost, made in the BEC Assembler at UXV, is a proposal **(P)**.
- **Second use:** the mixer also makes Collapse Anchors, so it needs both a fluid and an item output. Horizon Condensate must be added to the BEC's condensate types.
- **Strange Matter recipe (P):** 1 Black Dwarf Matter dust, 1,000 L of Quark Gluon Plasma condensate and 576 L of Cosmic Neutronium condensate give 144 L in 60 seconds at UXV, up to 256 at once. An EoH rework could add a resource for it.

## The Star's Quantities

All tiers follow the same laws, and only the limits change. The code is `StellarTier`, and every number here is **(P)**. Tier I and Tier 1.5 use it in game.

| Quantity | Tier I: Fusion | Tier 1.5: Dwarf Star | Tier II: Star |
| --- | --- | --- | --- |
| Maximum mass | 1 solar mass | 10 | 27 |
| What sets the mass | Parallels in use | Load | Load |
| Time to reach the maximum | 1 min | 2 min | 5 min |
| Maximum core temperature | 200 MK, then it collapses | 600 MK | 3,500 MK |
| Maximum core pressure | 25 PPa | 25 PPa | 2,500 PPa |
| Export at the maximum mass | 1 x 10^13 EU/t, while it fuses | 1 x 10^15 EU/t | 1.97 x 10^16 EU/t |
| Craft speed bonus from tuning | Up to 2x | Up to 8x, heat only | Up to 64x, heat or pressure |
| Safe window | No instability | +/-10% to +/-30%, with Universium | +/-5% to +/-15%, with Universium |
| Radius | 4 blocks | 11 blocks | 16 blocks |

- **Output:** 10^12 EU/t x mass^3. Real stars follow nearly the same law. It gives the load table of Tier II and the limit of Tier 1.5 with one formula.
- **Failure:** real stars above about 25 solar masses can leave a black hole. At 27 the full star does, and at 10 the Dwarf Star cannot.
- **Startup:** paying the startup EU of a recipe heats the core to the temperature of that recipe, from 15 MK for 40 million EU to 150 MK for 6 billion EU.
- **Coolant, Tier 1.5 and II:** 200 L/s per solar mass, x (1 + 0.4 x unused output + 0.5 x fusion use) x (1 + heat + 0.5 x pressure).
- **DTR, Tier 1.5 and II:** 600 L/s per solar mass, x (1 + 0.4 x used output + 0.5 x metalworking use) x (1 + 0.5 x heat + pressure).
- **Pattern:** three slow waves of 57 to 305 seconds, with a start point unique to each star and each flow. They move a target by up to 10%, or 20% when fully tuned.
- **Instability:** it rises at full speed once a flow is 30 points outside its window, and more slowly below that.

### Speed and Efficiency

**Decided:** the speed and the efficiency of crafting depend on the state of the star. The formulas are **(P)**.

| | Speed | Efficiency |
| --- | --- | --- |
| Tier I | 4x x sqrt(core temperature / temperature of the recipe), from 3x to 8x. Above 80% of the maximum temperature it falls, down to a quarter | 120% for a cold core, 100% at 63% of the maximum temperature and 70% at the maximum |
| Tier 1.5 | 4x x heat bonus, up to 8x. The bonus grows with the mass: none at 0% load, its square root at 50%, all of it at 100% **(P)**. No bonus outside of the safe window, and down to a quarter with instability | From 120% with both flows on their targets to 70% at the edge of the window. Export never gets more than 100% |
| Metalworking, Tier II | 10x x mix bonus, up to 64x when the Black Dwarf share suits the process (25% for cutting to 55% for forging), none 20 points away | The yield of the star, limited to 100% for the outputs. The rest is speed |

- **Decided:** the efficiency applies to everything, so it multiplies the outputs and divides the EU cost. The reactor holds an internal equivalent energy that pays for it.
- **Conservation (P):** a craft worth W EU changes the energy of the star by W x (1 / efficiency - efficiency). A hot core puts its lost outputs and EU into the star. A cold one takes them back as extra outputs and cheaper crafts. A craft adds its energy when it ends, and never takes more than the star has: with too little for a full batch, the efficiency falls towards 100%.
- W is the EU of the recipe. Tier I holds up to 2.5 x 10^13 EU, about three minutes of hot Metastable Oganesson. The star loses it when it collapses or goes out.
- **Nothing crafted with a lit star gives more than 100%**, fusion included. Approved. Bending costs almost no EU, so extra plates would be free material once recycled. A yield above 100% makes the module faster instead, and a yield under 100% loses outputs.

### Running Tier I

**Decided:** Tier I has light, forgiving controls, to teach the mechanics. The coolant needs a dynamic part. The rest is **(P)**.

- The core temperature is alive. Fuel heats it, by 3 MK/s at full mass, and only molten SpaceTime cools it: each 20 L/s removes 0.04% per second. It settles within a minute.
- **Decided:** the reactor takes all the coolant that reaches its hatches, up to 5,000 L/s. There is no valve in the controller: the player sets the flow with fluid regulators.
- The player picks a trade-off: a hot core is fast and fills the star with energy, a cooler one is slower and spends that energy on better yields. A full core needs 1,000 L/s to stay at 150 MK and 2,000 L/s to stay at 75 MK. A smaller one needs less, in proportion, but no core can do without coolant.
- The heating also follows the pseudo-random pattern, by up to 20%, so a fixed flow makes the temperature wander.
- **Decided:** overheating slows the crafts down, and a core without coolant collapses. At 200 MK no recipe starts until coolant brings the core back under 160 MK, and a dwarf star starts none above 70% instability **(P for the thresholds)**. The speed falls above 160 MK **(P)**. After a minute of overheating the star collapses: the running recipe, its inputs and the stored energy are lost, and the machine stops. No block is damaged, and it can be lit again at once. Any coolant before the end of that minute saves it.
- A **Heat Sensor Hatch** gives a redstone signal above a chosen temperature, so the coolant supply can be automated outside the reactor.
- The color of the star shows its temperature: orange, then blue, then violet.

## The Star's Three Jobs

The star keeps running until it is shut down correctly or lost. Its output after confinement goes to one job at a time. Switching is gradual, so the stabilizer targets have time to move.

| Job | Where the output goes |
| --- | --- |
| **Export** | The wireless network, at the level the player sets. The rest is discarded. |
| **Craft** | The modules. Nothing is exported while a batch runs. |
| **Condense** | Turning extra Strange Matter into Metastable Horizon Matter, from 50% of the flow at 20% Universium to all of it at 50% **(decided)**. Nothing is exported and the modules wait. |

In Export, a module batch that is ready to start switches the star to Craft. Export returns when the last batch ends. Condense is always chosen by the player.

### Load and Power

The player sets the load. It sets the star's target mass, which changes slowly. A heavier star needs more coolant.

| Load | Net output (P) | Same as | Core use |
| --- | --- | --- | --- |
| Holding | 0 | - | None, but stabilizers are still used |
| 25% | 3 x 10^14 EU/t | Half an SSASS | 25% |
| 50% | 2.5 x 10^15 EU/t | 4 SSASS | 50% |
| 75% | 8.4 x 10^15 EU/t | 15 SSASS | 75% |
| 100% | 1.97 x 10^16 EU/t | 35 SSASS | 100% |

Output follows the cube of the load. Below about 37% load, the full star makes less than a Dwarf Star at its maximum. A new reactor is weaker than one good SSASS, and only a well-run one beats a full antimatter setup.

**Holding:** if a core is missing, the star takes no new cores and ramps down to minimum confinement. The same happens in Condense when the output is full. It produces nothing but stays lit, and bad stabilizer flow can still make it collapse. It resumes when the missing core or space is back.

### Horizon Condensate

- The Strange Matter core has priority. Only extra feed becomes condensate.
- Condensate follows the load in the same way as power, so each liter costs a fixed amount of lost EU **(P)**.
- It needs a Condensation Core in the controller slot. It is never consumed, so it is paid once. This unlock falls **after the player mass-produces Astral Array Fabricators and before they craft the Stargate**.
- To place it there, the upgrade permanently uses 24 Astral Array Fabricators (decided) and 64 UXV Field Generators **(P)**. Field Generators alone come too early. This is a single cost, never repeated per cycle or per liter.
- Neither the upgrade, the Astral Array Fabricator nor the Collapse Anchor may need a Universal Collapser or a Stargate part. The upgrade must not need Horizon Condensate either. The Stargate recipes are not in this repository, so check the window in the full pack.
- Without room in the output hatches, nothing is made or lost, and nothing is exported either.

**Rule (decided):** a condensate is never solidified and exists only in the BEC's storage. There is no ingot or other solid form, and recipes give amounts in liters. **Transfers (decided):** outside the BEC, Strange Matter and Horizon Matter are ordinary fluids in a metastable form, which does not decay. The star sends Metastable Horizon Matter to its output hatches, and the BEC Generator turns it into Horizon Condensate. The BEC and the reactor need no connection. **Built.**

**Uses (decided):** Horizon Condensate gates endgame recipes, in a contained quantity of about a million liters. Because of the rule, they can only be BEC recipes. The Collapse Anchor takes none (decided): it must be cheaper and reachable at the end of Tier 1.5. **Built.**

| Recipe | Amount | Needed for the Stargate |
| --- | --- | --- |
| Exquisite Amalgatite, only in the BEC Mixer (decided) | 50 L each, 998,400 L for the 19,968 of one Stargate with its controller | Yes, 312 chevrons of 64 gems |

- **Recipe, for 1 gem:** 3 Flawless Amalgatite, 64 each of Chipped Olenite, Salt, Diamond and Vanadio-Oxy-Dravite, a MagMatter nanite that is not consumed, 50 L of Horizon Condensate and 9,216 L of Chromatic Glass condensate. 100 seconds at MAX, as today. The Chromatic Glass condensate replaces the 1,000,000 L of plasma.
- The mixer runs 256 at a time, so one Stargate takes 78 batches, or 2 h 10 min.
- The mixer's recipe map has 6 item inputs instead of 4. **Decided:** the mixer is the only way to make it. The Autoclave recipe is removed, or it would bypass the gate. Amalgatite has no automatic gem recipe. The Stargate Chevron recipe does not change.
- **Rate (P):** 40 L/s at full load, so 998,400 L take 6 h 56 min and give up about 10^22 EU. At half load the rate is 8 times lower. 1 L of Metastable Strange Matter gives 10 L.
- **Never in:** MagMatter nanites, UXV components, Eye of Harmony or Forge of the Gods parts. The Astral Array Fabricator needs a MagMatter nanite in the BEC, so gating that nanite would lock the player out of the condensate.

## Crafting Modules

- **Decided:** each craft has its own module, with its own controller and its own shape: Bending, Wiremill, Cutting, Lathe, Extruder and Forge. Each runs the existing recipes of its machine. Each is an open machine on a base of 11x11, with a shape of its own around its tool, which a shader draws. Its casing is that of the machine that does the same job earlier in the pack, clad in White and Black Dwarf Matter: six new casings. **Built.**
- **(P)** There is no separate Fusion Module: the reactor itself already runs the fusion recipes, at the same time as the modules.
- One lit recess on the bow of each dock, flush with its deck and between two consoles, so four modules at a time out of six, in any combination, duplicates included **(decided)**. They are optional and Tier II only.
- Each module costs half of what the single Metalworking Module did, plus the UXV part of its machine: pistons, motors, emitters, robot arms, pumps or field generators **(P)**.
- Each module has its own item and fluid hatches.

| | Best existing machine | Module, before the star bonus (P) |
| --- | --- | --- |
| Bending | 6x speed, 78 parallel at UXV | 10x speed, 1,024 parallel |
| Wire | 0.5x speed per pipe casing tier, 52 parallel at UXV | 10x speed, 1,024 parallel |
| Cutting | 4.5x speed, 78 parallel at UXV, best sawblade | 10x speed, 1,024 parallel |
| Lathe, extruder, forge hammer | Not compared yet | 10x speed, 1,024 parallel |

- Modules have no EU cost of their own. The price of crafting is the export lost during the batch.
- Recipe voltage and fusion startup limits still apply, checked against the star's output.
- Export only stops on the ticks where something is crafted, so a tiny craft costs almost nothing and no minimum batch size is needed **(P)**.
- A batch starts only if its inputs and output space are available. If not, it takes nothing and does not interrupt export.
- In Holding, batches pause and keep their progress and inputs. In a collapse, everything in the modules is lost.

### Tuning the Star for Crafting

The player tunes the star to make crafts up to **64x** faster.

- The mix of the three cores sets heat, density and calm. There is no target to set in the controller.
- Heat speeds up fusion and pressure speeds up metalworking. The bonus is 1x at 0%, 8x at 50% and 64x at 100% **(P for the curve)**.
- The bonus shortens the batch first. Once a batch takes one tick, the rest becomes extra parallels.
- The price is stability. The safe window shrinks from +/-10% to +/-3%, the drift gets stronger and both stabilizers cost more **(P)**.
- Both can be high together, which is the hardest way to run the star.
- Outside the safe windows, the bonus falls to 1x until the star is stable again.

## Confinement

The flows of **coolant** and **DTR** that reach their hatches confine the star, and the player sets them outside of the reactor. **Decided:** the coolant is molten SpaceTime in Tier I and molten Eternity for a lit star. Coolant is consumed, with nothing returned.

Each flow has its own safe window, +/-10% around its current target **(P)**. Judge the flow measured into the chamber, not the hatch contents. Too little or too much of either builds instability, and one cannot make up for the other. The controller never adjusts the valves for the player.

### What Moves the Targets

| Cause | Coolant | DTR |
| --- | --- | --- |
| Heavier star | Rises | - |
| Higher export level, or full output going to a job | Falls | Rises |
| Fusion crafts | Rises | Small change |
| Bending, wire and cutting crafts | Small change | Rises |
| Pseudo-random pattern | Drifts | Drifts |

- A lightly used star therefore heats up and needs more coolant.
- A module's push depends on how close it is to its own maximum power, not on the number of crafts. It builds up and fades over a few seconds, so automation can react.
- Each star saves its own pattern. Reloading or copying another star's timings gives no advantage.

### Sensors

Automation must be able to run the star from hatches alone.

- For each stabilizer: measured flow, current target, coming target, safe range and a `LOW`, `IN RANGE` or `HIGH` signal.
- For the reactor: job, load, heat, pressure, instability and whether it is rising, and which stabilizer is wrong. Report both if both are wrong.
- Show low stock separately from low flow. The first means resupply soon, the second means act now.
- Redstone output follows the demo's Diagnostics Hatch. It must also separate too much from too little, which the demo's comparator does not do.

### Several Reactors

Several reactors are allowed but hard to run. Every active star feeding the same team's wireless network makes all of that team's stars less stable, at any distance and in any dimension. The strength of this effect is open.

## States and Failure

| State | Behavior |
| --- | --- |
| Ignition refused | All four cores and both flows must be ready before the star lights. |
| Stable | Instability falls toward zero. |
| Holding | Lit at minimum confinement, with no production. Can still collapse. |
| Drift | Instability rises with the largest error. Correct the valves or lower the load. |
| Critical | Visible and redstone alarms. Correct the flows or start a shutdown. |
| Shutdown | No new cores or batches. Both flows must follow their moving targets until the star is out. Cutting them early can still cause collapse. There is no instant safe off switch. |
| Singularity | At maximum instability the star is lost for good. All production stops, and the singularity starts pulling in entities and the reactor. |
| Black hole | It strengthens as it absorbs matter and spreads through the base. |

| Timing | Value (P) |
| --- | --- |
| Stable to collapse, worst case | 1,600 ticks (80 s) **(P)** |
| Critical alarm | 70% instability, which leaves 240 ticks (12 s) |
| Minimum time to react after the alarm | 200 ticks |
| Recovery with both flows correct | 1.5x as fast as the worst-case rise |
| Shutdown | At least 160 ticks, ending only at zero instability |

### Collapse

**Decided:** the collapse that destroys the base is an option, kept for later. It is not built: today a lost star destroys no block. The points below describe that future option.

- It pulls in the whole base, not only the reactor. It grows slowly to a radius of about 128 blocks. Absorbed blocks are visibly pulled in and lost for good, and give no items, fluid or energy.
- A server config sets the radius and can turn destruction off. It is indispensable, because every player who finishes the pack must run this reactor.
- Absorb blocks in bounded steps. A 128-block sphere holds about 8.8 million positions, so 500 per tick take about 15 minutes **(P)**. Measure the server cost before fixing the rate.
- Respect block protections, and stop if the permission check is unavailable. Do not load chunks to continue.
- The collapse belongs to a persistent object at the center of the chamber, because it can destroy the controller.
- Save instability, load, job, cycle and output state. Reloading or briefly breaking the structure must not make an active star safe.

## Progression

1. Build the BEC ring for faster fusion.
2. During EoH progression, use its White Dwarf Matter, Black Dwarf Matter and Universium to build three anchors and light the Dwarf Star.
3. After the Astral Array Fabricator, make Strange Matter, add the fourth anchor, and light the full star.
4. Once Astral Array Fabricators are mass-produced, build the Condensation Core and produce Horizon Condensate. This comes before the Stargate.
5. **Collapse Anchor, at the end of Tier 1.5 (decided: cheap, made in the BEC's condensate mixer):** 4 Universium Vent Casings + 16 Black Dwarf Matter plates + 9,216 L of Universium condensate + 2,304 L of Eternity condensate, 10 minutes at UXV. **Built**. It must need neither the END upgrade of the Forge of the Gods nor an Astral Array Fabricator, because its purpose is to skip them for the Universal Collapser. MagMatter (EE upgrade) and the EoH remain needed for that module.
6. **Decided:** the Universal Collapser takes 1 Collapse Anchor in place of its Graviton Shard, with no second recipe beside it. Together with Exquisite Amalgatite, this makes two locks on the Stargate, and both stay. The Stargate base needs 4 Collapsers and its controller 1, so it needs 5 Collapse Anchors, and the reactor is required to finish the pack. The recipe is in NewHorizonsCoreMod (`ScriptFoundryRecipes`), so this change is not made in this repository. Do not replace Graviton Shards anywhere else. Other recipes may use Collapse Anchors in their own right.

`FoundryFakeModuleCostLoader` lists only what installing the Universal Collapser module costs. Find the real craft in the target pack before setting amounts. A **Horizon Lens** for a later UXV optics recipe is a second candidate. Keep it out until it has its own use.

## Building It with Existing Tools

Use GTNH's existing tools instead of custom systems.

| Need | Existing tool |
| --- | --- |
| Shape | Build it in Creative, then export it with `MTEDebugStructureWriter`. |
| Structure check, hologram and auto-build | StructureLib through `ISurvivalConstructable` |
| Controller base | `MTEExtendedPowerMultiBlockBase` |
| Hatches | `HatchElementBuilder` |
| Linked modules | The `MTEBaseModule` pattern from the Forge of the Gods |
| Recipes in modules | `ProcessingLogic` with the existing recipe maps |
| EU export | `WirelessNetworkManager` |
| Singularity visuals | `BlackholeRenderer` as a starting point |

## Open Decisions

- Whether an EoH rework provides an ingredient of Strange Matter.
- Core feed amounts, coolant and DTR amounts, and the Strange Matter to condensate ratio.
- The exact cost of the Condensation Core, and the Perfected component for the Tier II upgrade.
- The exact Tier I and Tier 1.5 unlocks. Tier I must come before the EoH outputs it is upgraded with.
- Other uses of Collapse Anchors, beside the Universal Collapser. They are a new item that exists only in this spec.
- Whether the Universal Collapser is then reached too late. It gives the Exo-Foundry 4x speed, and condensate now comes after mass-produced Astral Array Fabricators.
- How strongly several stars disturb each other, and the size of each target change.
- The real Universal Collapser craft.
- Final values for everything marked **(P)**.

## Acceptance Checks

- **Tier I:** the same fusion recipe has the same inputs and startup requirement as in an existing machine, and finishes sooner. Over a full cycle of the stored energy, the EU paid plus the lost outputs equal the EU saved plus the extra outputs. Test missing startup energy, missing running power and full output.
- **Dwarf Star:** it runs fusion with no external EU, never exports more than 10^15 EU/t, and goes out without damaging any block.
- **Upgrades:** the docks stay in place, and each module is upgraded on its own. No condensate is needed.
- **Jobs:** in Craft and Condense, nothing reaches the network. Export returns after the last batch. A batch below the minimum size never interrupts export.
- **Power:** measure net EU/t at each load, including the cost of the feeds, and compare it with 32 SSASS.
- **Tuning:** the same batch at 0%, 50% and 100% shows 1x, 8x and 64x throughput, including when it reaches one tick.
- **Feeds:** starve each anchor in turn. The star goes to Holding and recovers without using a partial set of cores.
- **Mass:** in Holding, a heavier star uses more coolant.
- **Sensors:** automation restores both flows after each cause of drift, using hatch signals only.
- **Several stars:** two stars on one network disturb each other from different dimensions. Stars on different networks do not.
- **Failure:** test too little and too much of each stabilizer, recovery, collapse, a correct shutdown and a shutdown with one flow cut early.
- **Collapse:** in a disposable world, it survives a reload and the loss of the controller, stops at its limit, spares protected blocks and obeys the server config.
- **Storage:** full outputs, reloading mid-cycle and breaking the structure never lose, duplicate or skip anything.
- **Progression:** nothing needed to reach the star or the condensate depends on the condensate or the Universal Collapser.

## Antimatter Baseline

One SSASS peaks near **5.7 x 10^14 EU/t net**, so 32 make about **1.8 x 10^16 EU/t net**. This is calculated from the code, not measured in game.

- Stabilizers: MagMatter, Eternity, MHDCSM and depleted naquadah fuel Mk VI. Catalyst: molten UMV superconductor base.
- Stored antimatter at the peak: about 6.8 x 10^7 L. Production is about 1.06 x 10^15 EU/t before the machine's own costs.
- Assumes perfectly balanced hatches and ignores the cost of the fluids.

## First DevEnv Slice: Tidal Fault

**The demo was removed on 2026-12-31 (decided).** It remains on the branch `stellar/local-prototype`, and the rest of this section only applies there.

This section describes the existing demo, which was made before the design above was settled. The demo has no complete ring, uses Power and Condensate priorities instead of the three jobs, and collapses from stable in 30 seconds.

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

## Repository References

- [BECMetaMaterialRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/BECMetaMaterialRecipes.java): existing Resonance Chamber and Field Manipulator recipes.
- [BECRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/BECRecipes.java): Astral Array Fabricator recipe.
- [FusionReactorRecipes.java](../src/main/java/gregtech/loaders/postload/recipes/FusionReactorRecipes.java): existing fusion recipes and startup thresholds.
- [RecipeMaps.java](../src/main/java/gregtech/api/recipe/RecipeMaps.java): fusion, metal bender, wiremill and cutter recipe maps.
- [EyeOfHarmonyRecipe.java](../src/main/java/tectech/recipe/EyeOfHarmonyRecipe.java): molten White Dwarf Matter, Black Dwarf Matter and Universium outputs.
- [AntimatterForge.java](../src/main/java/goodgenerator/blocks/tileEntity/AntimatterForge.java) and [AntimatterGenerator.java](../src/main/java/goodgenerator/blocks/tileEntity/AntimatterGenerator.java): MHDCSM input and the existing antimatter power benchmark.
- [FoundryFakeModuleCostLoader.java](../src/main/java/gregtech/loaders/postload/FoundryFakeModuleCostLoader.java): published module installation cost, not the Collapser craft.
