#version 330 core

uniform float u_Mode;
uniform float u_Time;
uniform vec4 u_State;
uniform vec3 u_Color;
uniform vec3 u_Edge;
uniform vec4 u_Shape;

in vec2 v_UV;
in vec3 v_Data;

layout(location = 0) out vec4 fragColor;

float hash(vec3 p) {
    p = fract(p * 0.3183099 + 0.1) * 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float noise(vec3 x) {
    vec3 i = floor(x);
    vec3 f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(mix(hash(i), hash(i + vec3(1, 0, 0)), f.x), mix(hash(i + vec3(0, 1, 0)), hash(i + vec3(1, 1, 0)), f.x), f.y),
        mix(mix(hash(i + vec3(0, 0, 1)), hash(i + vec3(1, 0, 1)), f.x), mix(hash(i + vec3(0, 1, 1)), hash(i + vec3(1, 1, 1)), f.x), f.y),
        f.z);
}

// The offset keeps the mirrored copies around the origin out of sight
float fbm(vec3 p) {
    p += vec3(37.3, 51.7, 43.1);
    float amplitude = 0.5;
    float sum = 0.0;
    for (int i = 0; i < 4; i++) {
        sum += amplitude * noise(p);
        p = p * 2.03 + 7.1;
        amplitude *= 0.5;
    }
    return sum;
}

float gridLine(vec2 p, float width) {
    vec2 f = abs(fract(p - 0.5) - 0.5) / fwidth(p);
    return 1.0 - min(min(f.x, f.y) / width, 1.0);
}

// The grid fades near the eye, so that it does not cross out the machines. The distance is in blocks
float away() {
    return smoothstep(8.0, 60.0, 1.0 / gl_FragCoord.w);
}

vec3 ring() {
    float across = abs(v_UV.y - 0.5) * 2.0;
    float flow = fbm(vec3(v_Data.xy * 5.0, v_UV.y * 5.0 - u_Time * 0.3) + u_Time * u_Shape.z * 0.5);
    // Whole number of pulses, so that the ends of the ribbon match
    float pulse = pow(0.5 + 0.5 * sin(v_UV.x * 125.663706 - u_Time * u_Shape.z * 7.0 + flow * 7.0), 5.0);
    float edge = smoothstep(0.82, 0.98, across) * smoothstep(1.0, 0.985, across) * 1.5;
    float glow = (pow(flow, 2.4) * 1.3 + pulse * 0.4) * smoothstep(1.0, 0.25, across) + edge;
    return mix(u_Color, vec3(1.0), pulse * 0.15) * glow * 1.25;
}

vec3 sheet() {
    float r = length(v_Data.xy);
    float line = gridLine(v_Data.xy / 1.5, 1.0) * 0.14 + gridLine(v_Data.xy / 6.0, 1.3) * 0.5;
    float wave = 0.5 + 0.5 * sin(r * 0.9 - u_Time * 2.2);
    vec3 color = mix(vec3(0.07, 0.36, 0.62), vec3(0.45, 0.30, 1.0), smoothstep(3.0, 22.0, r));
    color = mix(color, u_Edge, exp(-r * 0.24) * 0.75);
    return color * line * away() * smoothstep(33.0, 10.0, r) * (0.55 + 0.55 * wave * exp(-r * 0.05) + v_Data.z * 0.05);
}

vec3 lattice() {
    float r = v_Data.x;
    float wave = pow(0.5 + 0.5 * sin(r * 1.1 - u_Time * 1.8), 6.0);
    vec3 color = mix(vec3(0.12, 0.55, 0.85), vec3(0.55, 0.36, 1.0), smoothstep(5.0, 15.0, r));
    return color * away() * smoothstep(16.5, 8.0, r) * smoothstep(1.5, 5.0, r) * (0.06 + 0.3 * wave);
}

vec3 tether() {
    float pulse = pow(0.5 + 0.5 * sin(v_UV.x * 26.0 - u_Time * 10.0), 3.0);
    return mix(u_Color, vec3(1.0), pulse * 0.4) * (0.35 + pulse * 0.9);
}

vec3 arc() {
    float pulse = pow(0.5 + 0.5 * sin(v_UV.x * 22.0 - u_Time * 9.0), 3.0);
    float core = 1.0 - min(v_Data.x, 1.0);
    return mix(u_Color, vec3(max(u_Color.r, max(u_Color.g, u_Color.b))), core * (0.2 + 0.45 * pulse)) * (0.5 + 0.2 * core + 0.5 * pulse);
}

vec3 corona() {
    vec2 q = v_UV * 2.0 - 1.0;
    float r = length(q) * 4.2;
    vec2 direction = q / max(length(q), 0.0001);
    float rays = fbm(vec3(direction * 2.4, r * 0.7 - u_Time * 0.35));
    float glow = exp(-(r - 1.0) * 1.7) * (0.2 + 1.8 * rays * rays) * step(0.9, r) + 0.1 * exp(-r * 0.95);
    // u_Shape: flares, flash of a lost star
    vec3 color = mix(u_Edge, u_Color, 0.12) * glow * (1.0 + u_Shape.x * (0.6 + 0.6 * sin(u_Time * 5.0)));
    if (u_Shape.x > 0.0) {
        // Arcs of plasma that rise from the surface and fade, each time somewhere else
        vec2 point = q * 4.2;
        for (int i = 0; i < 4; i++) {
            float cycle = u_Time * 0.35 + float(i) * 0.27;
            float age = fract(cycle);
            float at = float(i) * 1.7 + floor(cycle) * 2.4;
            float gap = abs(length(point - vec2(cos(at), sin(at))) - (0.25 + age));
            float arc = exp(-gap * 14.0) * sin(age * 3.14159265) * smoothstep(0.9, 1.1, r);
            color += mix(u_Edge, u_Color, 0.35) * arc * u_Shape.x * 1.4;
        }
    }
    color += mix(u_Edge, u_Color, 0.6) * u_Shape.y * exp(-r * 1.2) * 2.0;
    return color * smoothstep(4.2, 2.4, r);
}

void main() {
    vec3 color;
    if (u_Mode < 0.5) {
        color = ring();
    } else if (u_Mode < 1.5) {
        color = sheet();
    } else if (u_Mode < 2.5) {
        color = lattice();
    } else if (u_Mode < 3.5) {
        color = tether();
    } else if (u_Mode > 4.5) {
        color = arc();
    } else {
        color = corona();
    }
    color *= u_State.z;
    // Additive, but hides part of the background so that it stays visible in daylight
    fragColor = vec4(color, min(max(color.r, max(color.g, color.b)), 1.0) * 0.6);
}
