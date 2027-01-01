#version 330 core

// What the mixer does to its two condensates, ray marched in the vessel. The origin is the center of the vessel, in
// blocks. The condensates come from the two ends of the X axis, and Z goes through the glass in front.
uniform vec3 u_Camera;
// How far the condensates have flowed
uniform float u_Flow;
// From 0 when stopped to 1 when running
uniform float u_Level;
// How much of the core has become the product, from 0 to 1
uniform float u_Merge;
// How each condensate looks, see substance()
uniform vec2 u_Kinds;
uniform vec3 u_First;
uniform vec3 u_Second;
// Its last value is 1 for a fluid. An item keeps something of both condensates, because it has no color of its own
uniform vec4 u_Product;

in vec3 v_Position;

layout(location = 0) out vec4 fragColor;

const float PI = 3.1415927;
const float VESSEL = 4.4;
const float CORE = 2.3;
const int STEPS = 56;

float hash(vec3 p) {
    p = fract(p * vec3(0.1031, 0.1030, 0.0973));
    p += dot(p, p.yxz + 33.33);
    return fract((p.x + p.y) * p.z);
}

float noise(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(mix(hash(i), hash(i + vec3(1, 0, 0)), f.x), mix(hash(i + vec3(0, 1, 0)), hash(i + vec3(1, 1, 0)), f.x), f.y),
        mix(mix(hash(i + vec3(0, 0, 1)), hash(i + vec3(1, 0, 1)), f.x),
            mix(hash(i + vec3(0, 1, 1)), hash(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}

float cloud(vec3 p) {
    return 0.57 * noise(p) + 0.29 * noise(p * 2.03 + 7.1) + 0.14 * noise(p * 4.1 + 3.7);
}

vec3 rainbow(float hue) {
    return 0.5 + 0.5 * cos(2.0 * PI * (hue + vec3(0.0, 0.33, 0.67)));
}

// Light and thickness of a condensate. X of the point goes along its flow.
vec4 substance(float kind, vec3 color, vec3 p) {
    if (kind < 0.5) {
        // Molten metal: bright veins in a smooth flow
        float n = cloud(p * vec3(0.9, 1.5, 1.5));
        return vec4(color * (0.3 + 1.5 * pow(1.0 - abs(2.0 * n - 1.0), 5.0)), 0.3 + 0.9 * n);
    }
    if (kind < 1.5) {
        // Plasma: it boils, and quarks of three colors flash
        float n = noise(p * 3.2 + vec3(0.0, u_Flow * 1.3, 0.0)), spark = noise(p * 6.5 - vec3(0.0, 0.0, u_Flow * 2.0));
        vec3 quark = rainbow(floor(noise(p * 1.7 + 9.0) * 6.0) / 3.0);
        return vec4(color * (0.25 + 1.5 * pow(1.0 - abs(2.0 * n - 1.0), 4.0)) + quark * 3.0 * smoothstep(0.72, 0.9, spark),
            0.35 + 0.8 * n);
    }
    if (kind < 2.5) {
        // Neutron matter: dark and heavy, with the regular flashes of a pulsar
        float pulse = pow(0.5 + 0.5 * sin(p.x * 4.5), 14.0);
        float n = cloud(p * 1.4);
        return vec4(color * (0.08 + 0.3 * n) + vec3(0.55, 0.78, 1.0) * pulse * 1.8, 1.0);
    }
    if (kind < 3.5) {
        // Cosmic matter: a nebula with its stars
        float n = cloud(p * 0.9);
        vec3 cell = floor(p * 3.6), at = fract(p * 3.6) - 0.5;
        float h = hash(cell);
        float star = step(0.8, h) * smoothstep(0.4, 0.0, length(at)) * (0.6 + 0.4 * sin(u_Flow * 3.0 + h * 90.0));
        return vec4(mix(vec3(0.03, 0.02, 0.12), color * 1.5, smoothstep(0.35, 0.75, n)) + vec3(0.9, 0.95, 1.0) * star * 5.0,
            0.35 + 0.8 * n);
    }
    if (kind < 4.5) {
        // Time and space: ripples that follow each other
        float ripple = pow(0.5 + 0.5 * sin(p.x * 7.0 + 5.0 * noise(p * 0.7)), 5.0);
        return vec4(color * (0.2 + 1.7 * ripple), 0.25 + 0.6 * ripple);
    }
    if (kind < 5.5) {
        // Event horizon: it swallows the light, only what falls in glows
        float n = cloud(p * vec3(0.5, 2.6, 2.6));
        return vec4(color * 3.2 * smoothstep(0.52, 0.78, n), 1.3);
    }
    // Chromatic glass: facets that split the light
    vec3 q = p * 1.5 + 0.6 * noise(p * 0.6);
    vec3 f = abs(fract(q) - 0.5);
    float facet = smoothstep(0.42, 0.5, max(f.x, max(f.y, f.z)));
    return vec4(rainbow(hash(floor(q)) * 0.5 + p.x * 0.12) * 0.75 + facet * 0.9, 0.3 + 0.4 * facet);
}

// Angle of the first arm: it leaves the conduit straight, then winds around the core
float winding(float r) {
    float s = 1.0 - r / VESSEL;
    return 7.5 * s * s + 0.5 * s;
}

vec4 arms(vec3 p) {
    float r = length(p.xy);
    float s = clamp((VESSEL - r) / (VESSEL - CORE), 0.0, 1.0);
    // The condensates come in from the outside when the mixer starts
    if (s > u_Level * 1.5) return vec4(0.0);
    float angle = atan(p.y, -p.x) - winding(r);
    float height = mix(0.6, 2.5, s);
    float width = mix(0.65, 3.4, s);
    vec4 sum = vec4(0.0);
    for (int i = 0; i < 2; i++) {
        float away = mod(angle + PI + float(i) * PI, 2.0 * PI) - PI;
        float across = away * r;
        float ragged = noise(vec3(r * 1.5 + u_Flow, across * 1.5, p.z * 1.5 + float(i) * 9.0)) - 0.5;
        float d = across * across / (width * width) + p.z * p.z / (height * height) + 1.5 * ragged;
        float mask = smoothstep(1.0, 0.15, d);
        if (mask <= 0.0) continue;
        vec4 m = substance(i == 0 ? u_Kinds.x : u_Kinds.y, i == 0 ? u_First : u_Second, vec3(r + u_Flow * 0.7, across, p.z));
        m.a *= mask;
        sum += vec4(m.rgb * m.a, m.a);
    }
    return sum;
}

vec3 core(vec3 n, vec3 ray) {
    float turn = u_Flow * 0.35;
    float c = cos(turn), s = sin(turn);
    vec3 p = vec3(mat2(c, -s, s, c) * n.xy, n.z) * CORE;
    // Both condensates fold into each other, finer and finer
    float fold = cloud(p * (0.7 + 1.6 * u_Merge) + 0.15 * u_Flow);
    float side = smoothstep(-0.12, 0.12, sin(atan(p.y, -p.x) - 2.6 * length(p.xy) / CORE) * length(p.xy) / CORE
        + (fold - 0.5) * (1.5 + 2.5 * u_Merge));
    vec3 q = p + vec3(u_Flow * 0.3, 0.0, 0.0);
    vec3 first = substance(u_Kinds.x, u_First, q).rgb, second = substance(u_Kinds.y, u_Second, q).rgb;
    vec3 color = mix(second, first, side);
    color += (u_First + u_Second) * 0.9 * side * (1.0 - side) * 4.0;
    // Then the product spreads
    float spread = u_Merge * 1.25 - 0.22 - cloud(p * 1.6 + 20.0);
    float done = smoothstep(0.0, 0.12, spread);
    vec3 product = u_Product.rgb * (0.4 + 1.7 * pow(1.0 - abs(2.0 * cloud(p * 1.3 - 0.2 * u_Flow) - 1.0), 4.0));
    product = mix(0.7 * product + 0.45 * (first + second), product, u_Product.a);
    color = mix(color, product, done) + (u_Product.rgb + 0.4) * 1.5 * exp(-spread * spread * 400.0);
    float rim = 1.0 + dot(n, ray);
    return color * (0.55 + 0.45 * (1.0 - rim)) + mix(0.5 * (u_First + u_Second), u_Product.rgb, u_Merge) * pow(rim, 3.0) * 1.3;
}

void main() {
    vec3 ray = normalize(v_Position - u_Camera);
    float b = dot(u_Camera, ray), c = dot(u_Camera, u_Camera);
    // Only once, whichever way the structure is flipped: the near side, or the far side from inside the vessel
    if ((dot(v_Position, ray) > 0.0) != (c < 21.0)) discard;
    float root = b * b - c + VESSEL * VESSEL;
    if (root <= 0.0) discard;
    root = sqrt(root);
    float from = max(0.0, -b - root), to = -b + root;
    float radius = CORE * (0.5 + 0.5 * u_Level) * (1.0 + 0.02 * sin(u_Flow * 1.5));
    float hit = b * b - c + radius * radius;
    // Neither behind the camera nor around it
    bool solid = hit > 0.0 && -b > sqrt(hit);
    float closest = sqrt(max(0.0, b < 0.0 ? c - b * b : c));
    if (solid) to = -b - sqrt(hit);

    vec4 sum = vec4(0.0);
    float stride = (to - from) / float(STEPS);
    float t = from + stride * hash(vec3(gl_FragCoord.xy, 1.0));
    for (int i = 0; i < STEPS; i++) {
        vec4 m = arms(u_Camera + ray * t) * vec4(vec3(1.9), 1.5) * stride;
        sum += m * (1.0 - sum.a);
        sum.a = min(sum.a, 1.0);
        if (sum.a > 0.97) break;
        t += stride;
    }
    float left = (1.0 - sum.a) * u_Level;
    if (solid) {
        sum += vec4(core((u_Camera + ray * to) / radius, ray), 1.0) * left;
    } else {
        // Glow around the core
        float glow = exp(-max(0.0, closest - radius) * 1.7) * 0.6 * max(0.0, 1.0 - closest / VESSEL);
        sum += vec4(mix(0.5 * (u_First + u_Second), u_Product.rgb, u_Merge) * glow, glow * 0.3) * left;
    }
    // What is left writes its depth, which hides the dark glass behind it: this stands in for it
    sum *= smoothstep(0.03, 0.1, sum.a);
    if (sum.a <= 0.0) discard;
    sum.a = mix(0.6, 1.0, sum.a);
    // The dark glass in front takes half of the light
    float exposure = c < 21.0 ? 1.4 : 2.8;
    fragColor = vec4(1.0 - exp(-exposure * sum.rgb), sum.a);
}
