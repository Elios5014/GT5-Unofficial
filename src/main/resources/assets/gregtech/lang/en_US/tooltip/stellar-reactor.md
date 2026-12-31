Four modules hold a small star and feed it with fusion fuel
They leave their docks while it works, and land after 30 seconds without a recipe
Use screwdriver to toggle the animation
{gold:{hr}}
Lighting the core uses the startup EU of the recipe, taken from the energy hatches
A hot core only pays the difference when a recipe needs more, and goes cold when the machine stops
{gold:{hr}}
Fusion {red:heats} the core, {blue:{fluid:supercoolant}} {blue:cools} it: set its flow in the controller
{white:Speed =} {green:400% * sqrt(Core Temperature / Recipe Temperature)}, from {green:300%} to {green:800%}
{white:Yield =} {green:120% - 50% * (Core Temperature / Maximum Temperature)^2}
The yield multiplies the {white:outputs} and divides the {white:EU cost}
{gold:{hr}}
The star keeps the outputs and EU lost under {white:100%} yield as {light_purple:energy}
Yields above {white:100%} use this {light_purple:energy}, and get smaller when there is not enough for a full batch
The {light_purple:energy} is lost when the core goes cold
At its maximum temperature the core vents: it loses its {light_purple:energy}, and runs at {red:300% speed and {var:vent_efficiency}% yield for {var:vent_seconds} seconds}
Read the core with a {white:Heat Sensor Hatch} to automate the coolant
{gold:{hr}}
{light_purple:Tier 1.5:} three docks can hold a {white:White Dwarf}, {gold:Black Dwarf} or {blue:Universium} anchor instead of a plain module
Take the plain module apart first, then project the structure with {white:2 to 4} hologram projectors in hand
The core vents at {red:{var:max_temperature} MK}. Each anchor adds {green:100 MK}, {green:400%} to the maximum speed and {red:50%} to the heating
{gold:{hr}}
Never overclocks
