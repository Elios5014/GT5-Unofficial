Holds a small star between four flying modules and feeds it with fusion fuel
Use screwdriver to toggle the animation
{gold:{hr}}
{light_purple:Fusion Core:} pays the startup EU of a recipe, then only the difference while it stays hot
Fusion {red:heats} the core. Molten {blue:SpaceTime} in the coolant bay {blue:cools} it: about {blue:1,200 L/s} hold a full core at a yield of {white:100%}
{white:Speed =} {green:400% * sqrt(Core Temperature / Recipe Temperature)}, from {green:300%} to {green:800%}
{white:Yield =} {green:120% - 50% * (Core Temperature / Maximum Temperature)^2}. It multiplies the outputs and divides the EU cost
A cold core pays for yields above {white:100%} with the energy that it saved while hot
While it fuses, a full core exports {green:10^12 EU/t} to the wireless network on the easiest recipes, and {green:10^13 EU/t} on the hardest
Above {red:{var:overheating}%} of {red:{var:max_temperature} MK} it slows down. At {red:100%} it stops, and collapses in {red:{var:collapse_seconds} s} unless it gets back under {red:{var:overheating}%}
A collapse loses the recipe, but damages no block
{gold:{hr}}
{light_purple:Dwarf Star:} needs a {white:White Dwarf}, a {gold:Black Dwarf} and a {blue:Universium} module instead of three plain ones. Before the star, each one adds {green:100 MK} and {green:400%} to the limits of the core, and {red:50%} to its heating
Light it from {white:Star Controls} in the GUI. Put molten {blue:Eternity} in the coolant bay instead of {blue:SpaceTime} first
Exports up to {green:10^15 EU/t}, or fuses without other power
Burns {white:4.8 L/s} of the three molten cores in all. What arrives of each one sets the mix. It takes up to {white:10 L/s} of each, and what it does not burn is lost
Use a {white:Fluid Regulator} for each fluid. {white:Star Controls} show what arrives, what the star wants, and its regulator setting
{white:Eternity} and {white:DTR} must follow the star: too much hurts it as well as too little, also while it grows
To automate one, add a {white:Machine Controller} cover to its tank and drive it from a {white:Stellar Sensor Hatch}
{white:White Dwarf} for speed, {gold:Black Dwarf} for yield and output, {blue:Universium} for stability
{blue:Eternity} sets its temperature and {light_purple:Dimensionally Transcendent Residue (DTR)} its pressure. Keep both near their ideal
Far from it the star gets {red:unstable}. At {red:100%} it is lost with its recipes, and cools down for {red:5 minutes}, or {red:15} for a full star
Without enough cores it {white:shrinks}, then slowly gets {red:unstable}
{gold:{hr}}
{light_purple:Full Star:} needs a {green:Strange Matter} module on the fourth dock, and {white:1.6 L/s} of {green:Metastable Strange Matter}
Exports up to {green:2 * 10^16 EU/t}, or powers fusion up to {green:64x} faster and four {white:craft modules}
With a {white:Condensation Core} in the controller slot, it can make up to {green:40 L/s} of {gold:Metastable Horizon Matter} instead. Lock an output hatch to it, or the plasma of the fusion can take its place
{gold:{hr}}
{white:Stellar Sensor Hatches} read the star, and {white:Stellar Control Hatches} set it by redstone
Everything waits while the docks are not loaded. Load {white:10 by 10 chunks} around the star and everything that supplies it
To swap a module, take it apart, then project the structure with {white:2 to 5} hologram projectors in hand, which shows where each one goes
Never overclocks
