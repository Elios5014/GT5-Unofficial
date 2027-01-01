Four modules hold a small star and feed it with fusion fuel
Use screwdriver to toggle the animation
{gold:{hr}}
{light_purple:Fusion:} pays the startup EU of a recipe from the energy hatches, then only the difference while the core stays hot
Fusion {red:heats} the core, and molten {blue:SpaceTime} {blue:cools} it. A full core needs about {blue:1,000 to 2,000 L/s}
The core takes {white:everything that reaches its coolant hatches}: set the flow with fluid regulators
{white:Speed =} {green:400% * sqrt(Core Temperature / Recipe Temperature)}, from {green:300%} to {green:800%}
{white:Yield =} {green:120% - 50% * (Core Temperature / Maximum Temperature)^2}. It multiplies the outputs and divides the EU cost
Yields above {white:100%} use the {light_purple:energy} that the star saved from yields under {white:100%}. It is lost after {white:30 s} without a recipe
While it fuses, a full core also sends {green:10^12 EU/t} to the wireless network on the easiest recipes and {green:10^13 EU/t} on the hardest ones, times its yield up to {white:100%}
The maximum temperature is {red:{var:max_temperature} MK}. Above {red:{var:overheating}%} of it the speed falls
At {red:100%} no recipe starts, and the star {red:collapses} after {red:{var:collapse_seconds} s} unless it cools back under {white:{var:overheating}%}
A collapse loses the recipe and its inputs, but damages no block
{gold:{hr}}
{light_purple:Dwarf Star:} needs a {white:White Dwarf}, a {gold:Black Dwarf} and a {blue:Universium} anchor instead of the plain modules
Each anchor adds {green:100 MK} to the maximum temperature, {green:400%} to the maximum speed and {red:50%} to the heating
With all three, light the star from {white:Star Controls} in the GUI. Replace the {blue:SpaceTime} with {blue:Eternity} first
It exports up to {green:10^15 EU/t} to the wireless network, or powers the fusion for free
It burns {white:48 L} of their molten materials every {white:10 s} at full load, each from its own bay in the right wall
The bonus to the speed of crafts grows with the {white:load}, from none at {white:0%} to all of it at {white:100%}
Each core gets its part of the three flows that arrive in their bays, from {white:20%} to {white:60%}. The star takes up to {white:twice} what it needs and stores nothing
{white:White Dwarf} for speed, {gold:Black Dwarf} for yield and output, {blue:Universium} for stability
A yield above {white:100%} makes the crafts up to {green:20%} faster instead of adding outputs
The hologram shows the ideal mix of the running fusion. Its module {white:lags} when the star lacks {white:White Dwarf}, and {white:runs ahead} when it has too much
Molten {blue:Eternity} {blue:cools} the star, and {light_purple:Dimensionally Transcendent Residue (DTR)} {light_purple:confines} it. Keep its temperature and its pressure near their ideal, where the yield is the best
Without enough of a core it {white:shrinks} to what the flows can feed, and a {white:starving} star slowly gets {red:unstable}
Out of the safe window the star gets {red:unstable}: no recipe starts above {red:70%}
At {red:100%} it is lost and cools down for {red:5 minutes}. Breaking the controller also loses it
It waits, with its crafts, while its docks are not in loaded chunks. Load {white:10 by 10 chunks} around the star and everything that supplies it
{gold:{hr}}
{light_purple:Full Star:} needs a {green:Strange Matter} anchor on the fourth dock
Also burns {white:16 L} of {green:Metastable Strange Matter} every {white:10 s} at full load
Exports up to {green:2 * 10^16 EU/t}, or powers fusion up to {green:64x} faster and up to four {white:Stellar Craft Modules}, in the lit recesses on the bows of the docks
The orbit of the {gold:Black Dwarf} module shows in the same way how far the mix is from the craft chosen in {white:Star Controls}
Its safe window is half as wide, and a lost star cools down for {red:15 minutes}
With a {white:Condensation Core} in the controller slot, it can stop any export and craft
to make up to {green:40 L/s} of {gold:Metastable Horizon Matter}. This takes {white:1 L} of extra {green:Metastable Strange Matter} for {white:10 L}, and room in the output hatches
The more {blue:Universium} in the mix, up to {white:50%}, the more {gold:Horizon Matter}
{gold:{hr}}
{white:Heat Sensor Hatches} read the core. {white:Stellar Sensor Hatches} read the star, and {white:Stellar Control Hatches} set it by redstone
The two consoles of each dock take them too, and the one with a panel takes the cores of its module. The panel shows what the module gives to the star
To build an anchor, take the plain module of its dock apart
Then project the structure with {white:2 to 5} hologram projectors in hand
Never overclocks
