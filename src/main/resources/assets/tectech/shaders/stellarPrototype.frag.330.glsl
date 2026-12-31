#version 330 core

in vec2 v_TexCoord;
out vec4 fragColor;
uniform float u_Time;
uniform float u_Instability;
uniform vec4 u_Phase; // core radius, darkness, accretion growth, collapse progress

// Compose in premultiplied space, then return straight alpha for the world blend.
void layer(inout vec4 scene, vec3 color, float opacity) {
    float alpha = clamp(opacity, 0.0, 1.0);
    scene = vec4(color * alpha, alpha) + scene * (1.0 - alpha);
}

void main() {
    vec2 p = v_TexCoord * 2.0 - 1.0;
    float r = length(p);
    float a = atan(p.y, p.x + 0.00001);
    float t = u_Time;
    float radius = u_Phase.x;
    float dark = u_Phase.y;
    float live = 1.0 - dark;
    float collapse = u_Phase.w;
    vec4 scene = vec4(0.0);

    float ripple = sin(7.0 * a - 3.0 * t + sin(3.0 * a + 2.0 * t));
    float edge = radius * (1.0 + live * (0.035 + 0.045 * u_Instability) * ripple);
    vec3 streamColor = mix(vec3(0.22, 0.80, 1.0), vec3(1.0, 0.40, 0.12), u_Instability);
    float halo = exp(-12.0 * abs(r - edge)) * (0.44 + 0.14 * ripple);
    layer(scene, streamColor, live * halo * (1.0 - smoothstep(0.69, 0.95, r)));

    float reach = mix(0.95, 0.50, smoothstep(0.0, 0.22, collapse));
    float along = (r - radius) / (reach - radius);
    float twist = a - t - (3.0 + 2.0 * u_Instability) * along - 0.18 * sin(9.0 * along + 2.0 * t);
    float arm = 0.5 + 0.5 * cos(4.0 * twist);
    float knots = pow(0.5 + 0.5 * sin(25.0 * along + 7.0 * t), 3.0);
    float feed = smoothstep(-0.09, 0.04, along) * (1.0 - smoothstep(0.66, 1.0, along));
    layer(scene, streamColor, live * feed * pow(arm, 13.0) * (0.46 + 0.38 * knots));
    layer(scene, mix(streamColor, vec3(0.96, 0.99, 1.0), 0.80), live * feed * pow(arm, 44.0) * knots);

    vec2 diskPos = vec2(0.943 * p.x + 0.333 * p.y, -0.333 * p.x + 0.943 * p.y) * vec2(1.0, 2.94);
    float orbit = length(diskPos);
    float angle = atan(diskPos.y, diskPos.x + 0.00001);
    float inner = radius + 0.035;
    float outer = mix(0.34, 0.94, u_Phase.z);
    float disk = smoothstep(inner, inner + 0.04, orbit) * (1.0 - smoothstep(outer - 0.08, outer, orbit));
    float bands = 0.5 + 0.5 * sin(71.0 * orbit + sin(4.0 * angle - 2.0 * t));
    float sparks = 0.5 + 0.5 * sin(7.0 * angle - 5.0 * t + 23.0 * orbit);
    float heat = bands * (0.45 + 0.55 * sparks);
    layer(scene, mix(vec3(1.0, 0.19, 0.025), vec3(1.0, 0.93, 0.72), heat),
          dark * disk * (0.32 + 0.68 * heat));
    float rim = exp(-97.0 * abs(r - radius - 0.014));
    layer(scene, vec3(1.0, 0.66 + 0.24 * sin(a - t), 0.33), dark * rim);

    float flash = smoothstep(0.10, 0.17, collapse) * (1.0 - smoothstep(0.19, 0.35, collapse));
    float front = mix(0.12, 0.91, smoothstep(0.10, 0.35, collapse));
    layer(scene, vec3(1.0, 0.79, 0.48), flash * exp(-48.0 * abs(r - front)));

    vec2 surface = p / radius;
    float cells = sin(11.0 * surface.x + 3.0 * sin(9.0 * surface.y - 2.0 * t) + 2.0 * t);
    cells *= sin(12.0 * surface.y - 3.0 * sin(8.0 * surface.x + t) - 3.0 * t);
    float plasma = smoothstep(-0.65, 0.65, cells);
    float shade = 0.66 + 0.34 * sqrt(max(0.0, 1.0 - dot(surface, surface)));
    vec3 star = mix(vec3(1.0, 0.33, 0.06), vec3(1.0, 0.98, 0.77), plasma) * shade;
    float core = 1.0 - smoothstep(edge - 0.009, edge + 0.002, r);
    layer(scene, mix(star, vec3(0.014, 0.009, 0.025), dark), core);

    if (scene.a < 0.008) discard;
    fragColor = vec4(scene.rgb / scene.a, scene.a);
}
