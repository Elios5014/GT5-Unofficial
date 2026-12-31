Four modules hold a small star and feed it with fusion fuel
They leave their docks while it works, and land after 30 seconds without a recipe
Use screwdriver to toggle the animation
{gold:{hr}}
Lighting the core uses the startup EU of the recipe, taken from the energy hatches
A hot core only pays the difference when a recipe needs more, and goes cold when the machine stops
{gold:{hr}}
Fusion {red:heats} the core, {blue:{fluid:supercoolant}} {blue:cools} it: set its flow in the controller
{white:Speed =} {green:400% * sqrt(Core Temperature / Recipe Temperature)}, from {green:300%} to {green:800%}
{white:Energy Efficiency =} {green:1 - 0.3 * (Core Temperature / {var:max_temperature} MK)^2}
At {red:{var:max_temperature} MK} the core vents: {red:300% speed and {var:vent_efficiency}% efficiency for {var:vent_seconds} seconds}
Read the core with a {white:Heat Sensor Hatch} to automate the coolant
{gold:{hr}}
Never overclocks
