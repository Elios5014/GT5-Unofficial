# Stellar Reactor: DevEnv Implementation Proposal

> The [spec](EndgameMultiblockSpec.md) was rewritten on 2026-12-31. Where this older plan differs from it, for example on the 30-second collapse or energy-costed modules, the spec wins.

This is the prototype route for the [Stellar Confinement Reactor](EndgameMultiblockSpec.md), not a change to the progression spec. Start with one playable failure-and-recovery loop. Do not start by implementing every processing module, final recipes, or destructive world edits.

The [Tidal Fault DevEnv slice](EndgameMultiblockSpec.md#first-devenv-slice-tidal-fault) is implemented as a local Creative demo. The steps below also describe the broader implementation route, which is not yet complete.

## First Playable Build

| Step | Implementation | What to verify |
| --- | --- | --- |
| 1. Chamber | Add one controller using existing multiblock and hatch conventions. Use a fixed test chamber: a reinforced ring, four radial feed sockets, an observation window, and a visible central star. Keep the final structure and registry IDs separate from test values until agreed. | Form the structure, start with a single load setting, and inspect the six actual flow readings. |
| 2. Live star | Run the flows and instability on the server. Keep operating state (off, running, holding, cooling, collapsed) separate from the drift and critical warnings, which can occur while running, holding, or cooling. Persist measured progress and ensure a cycle reserves output space before taking four cores. Start without wireless credits or release recipes. | Run with no power demand, induce drift with too much or too little of either stabilizer, recover, and complete a deliberate cooldown. Reload while unstable: it should still be unstable. |
| 3. Collapse | Spawn a persistent chamber-center tile at the point of no return. Give that tile ownership of the collapse before it can destroy the controller. First render the pull and absorption with particles and marked test targets only, without modifying terrain, containers, or other players. | Induce collapse, watch the star turn into a black hole, and reload after removing the controller. The collapse must survive independently. |
| 4. Real outputs | Add condensate and one processing module using existing recipe maps and the wireless energy manager. Test energy conservation before adding the other modules. | Compare one identical internal and external batch, make sure confinement gets priority and confirm that module energy is not exported too. |
| 5. Destruction and progression | Enable bounded, protection-aware absorption only after the non-destructive loop works. Add final recipes, all modules, and the Collapser link after the fourth feedstock has a non-circular source. | Test only in disposable saves first. Verify protected blocks survive, no chunks are force-loaded, inventory handling is intentional, and the cost progression makes sense. |

The live controller owns flows, cores and warnings. The chamber-center tile owns collapse progress and the render snapshot. Client packets carry only display data: state, load, instability, collapse progress, and radius. Rendering never drives simulation. Synchronize on state changes and periodically while tracking the chamber; interpolate on the client. Before enabling real destruction, verify the existing Forge break-event helper against the target protection mods using the stored reactor owner, and fail closed if the permission check is unavailable. Skip disabled or unloaded targets before reading them, cap work per tick, and persist the growth cursor across reloads. Full inventories and other tile entities need an explicit policy before they can be consumed.

## Visual Direction: The Inward Crown

The chamber should read as four machines keeping one impossible object alive. In normal operation it is a white-gold photosphere with a thin blue limb and a rolling granular surface. Four cyan feed streams converge on the equator. With rising instability, the streams bend into a spiral and the corona grows uneven. The warning has a distinct silhouette as well as color, so the player need not identify a hue to read it. At collapse, the bright core contracts and goes dark; a copper-white tilted disk wraps the new silhouette, with a bright forward arc and a fainter counter-arc suggesting gravitational lensing.

- Start with `RenderForgeOfGods` for the star mesh, `ShaderRecipe` for shader loading, and `BlackholeRenderer` for the model and disk pass. Add a dedicated reactor render path, not changes to the existing machines' visuals.
- Draw opaque core depth first, then the transparent corona and disk with depth testing and no depth writes. Build apparent lensing from geometry and shader shading, not a framebuffer copy or full-screen post-process. The chamber must occlude the effect.
- Supply `u_Time`, `u_Instability`, and `u_Collapse` to the shader. Have the renderer scale the geometry from the synchronized radius. Support the repository's GLSL 120 and 330 profiles, release resources on reload, and fall back to a textured sphere and disk on shader failure. Use a static distant fallback and avoid high-frequency flashes.

### Draft Disk Fragment

This GLSL 120 fragment is for a dedicated planar disk mesh with center UV `(0.5, 0.5)`. Tilt the mesh in the renderer; use separate, curved arc geometry for apparent lensing. This fragment does not sample the scene or implement physical lensing.

```glsl
#version 120

varying vec2 v_TexCoord;
uniform float u_Time;         // Seconds, wrapped by the renderer.
uniform float u_Instability;  // 0..1
uniform float u_Collapse;     // 0..1

void main() {
    vec2 p = v_TexCoord * 2.0 - 1.0;
    float r = length(p);
    float a = atan(p.y, p.x + 0.00001);
    float inner = mix(0.43, 0.29, u_Collapse);
    float disk = smoothstep(inner, inner + 0.025, r)
               * (1.0 - smoothstep(0.76, 0.98, r));
    float t = u_Time;
    float spiral = 0.5 + 0.5 * sin(5.0 * a + 28.0 * r - 2.0 * t);
    float filaments = 0.5 + 0.5 * sin(54.0 * r - 3.0 * t + 2.0 * spiral);
    float front = 0.65 + 0.35 * cos(a - 0.55);
    float heat = 1.0 - smoothstep(inner + 0.02, 0.88, r);
    vec3 cool = mix(vec3(0.24, 0.06, 0.38), vec3(0.71, 0.15, 0.045), u_Instability);
    vec3 color = mix(cool, vec3(1.0, 0.82, 0.56), heat);
    float alpha = u_Collapse * disk * front * (0.25 + 0.75 * filaments * spiral);
    gl_FragColor = vec4(color, alpha);
}
```

For GLSL 330, use a matching `in` varying and explicit fragment output. Test the transition at several viewing angles before tuning color or adding particles; the disk must not read as a flat overlay through the chamber.

## DevEnv Check

### Play the Demo

Open a disposable Creative world with cheats enabled. On clear ground, face an empty area and run `/stellardemo spawn`. The command builds a chamber with dedicated stellar casings and a controller nine blocks ahead at your current height, then lights the star. It refuses to place anything if the 9 x 7 x 9 area is obstructed or unloaded. The shell and four emitters must match the demo layout for ignition; breaking a required part while running starts cooldown.

For the full-size demo, use `/stellardemo spawn tidal` in a clear, loaded **49 x 35 x 26** area. The controller coordinates appear in chat; fly to its control deck. Right-click the controller for the Low/High mass and Power/Condensate controls. The Diagnostics Hatch is two blocks east of the controller. Right-click it for current flow, safe range, destination target, and instability trend. Sneak-right-click to cycle the comparator channel (instability, coolant deficit, DTR deficit); put a vanilla comparator against the hatch.

**Integration log:** added the four tinted anchor casings, two glass accents, a validated layout, smooth mass and priority transitions, and a warped grid that does not move blocks. The collapse remains visual only. Corrected structure validation so all three hatch channel settings are accepted. Six targeted tests passed for layout bounds and clearance, target arithmetic, instability, and comparator scaling. These tests do not exercise actual redstone propagation or rendering in a loaded world.

The LM Studio log confirms a Qwen 3.8 27B diagnostic review request, but the delegate returned no usable findings or edits. The structure, hatch and renderer patches were checked through compilation and the targeted tests; do not treat the Qwen response as a sign-off.

- `/stellardemo collapse`: trigger the nearest lit prototype within 24 blocks. The collapse plays a sound and an expanding ring, then the dark core and accretion disk grow. It never deals damage or destroys blocks.
- `/stellardemo reset`: relight the nearest prototype with nominal flows, without rebuilding the chamber.
- Right-click the controller in the center of the floor to open the control panel. It shows formation, state, instability, and both simulated flow rates. Adjust the flows or use Ignite, Shutdown, Demo Collapse, and Reset. Close the panel to watch the full animation, or use `/stellardemo collapse` from outside the chamber.
- This prototype checks the fixed chamber layout. It does not implement survival recipes, actual fluid handling, power output, or destructive absorption.

From the repository on Windows:

```powershell
.\gradlew.bat help --task runClient --no-configuration-cache
.\gradlew.bat runClient --no-configuration-cache
```

The task is available. The configuration cache fails on this checkout's `git describe` lookup because no usable tag is present, and Gradle falls back to a hardcoded NBT version. Use a fresh Creative test world, not a valued save. A successful `help` task does not verify game startup or shaders.

Add focused `src/test` cases for recovery, cooldown failure, the irreversible transition, and one energy-accounting batch. In the client, check four cases from the same observation point: stable at zero demand, deliberate oversupply and recovery, failed cooldown to collapse, and shader reload while the black hole is visible. Test the no-shader fallback and confirm no gameplay state depends on OpenGL.

## Code References

- [RenderForgeOfGods.java](../src/main/java/tectech/thing/block/RenderForgeOfGods.java): star mesh, shader setup and GL state handling.
- [BlackholeRenderer.java](../src/main/java/gregtech/common/render/BlackholeRenderer.java): existing black-hole model, shader loader and reload path.
- [GTUtility.java](../src/main/java/gregtech/api/util/GTUtility.java): Forge break-event helper for owner-attributed block removal.
- [WirelessNetworkManager.java](../src/main/java/gregtech/common/misc/WirelessNetworkManager.java): existing wireless energy accounting API.
