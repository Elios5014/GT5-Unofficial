#version 330 core

// The tool of a craft module, made of light: ray marched in a box of 11 blocks above the plinth. Y is up, -Z faces the star.
uniform vec3 u_Camera;
// How far the tool has turned, in seconds of work
uniform float u_Time;
// 0 bending, 1 wiremill, 2 cutting, 3 lathe, 4 extruding, 5 forging
uniform float u_Process;
// From 0 when it waits to 1 when it works
uniform float u_Work;

in vec3 v_Position;
in vec4 v_Clip;
in vec4 v_CameraClip;

layout(location = 0) out vec4 fragColor;

const float TAU = 6.2831853;
const float TOOL = 1.0, METAL = 2.0, LIGHT = 3.0;

mat2 turn(float a) {
    float c = cos(a), s = sin(a);
    return mat2(c, -s, s, c);
}

float box(vec3 p, vec3 size, float r) {
    vec3 q = abs(p) - size + r;
    return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0) - r;
}

// Along X
float rod(vec3 p, float radius, float half_, float r) {
    vec2 q = vec2(length(p.yz) - radius, abs(p.x) - half_) + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

vec2 near(vec2 a, vec2 b) {
    return a.x < b.x ? a : b;
}

// A roll along X, with a groove that shows how it turns
vec2 roll(vec3 p, float radius, float angle) {
    p.yz = turn(angle) * p.yz;
    float body = rod(p, radius, 3.6, 0.15);
    float groove = abs(fract(atan(p.z, p.y) / TAU * 8.0) - 0.5);
    body += 0.1 * smoothstep(0.12, 0.05, groove) * step(abs(p.x), 3.2);
    vec2 d = vec2(body, TOOL);
    d = near(d, vec2(rod(p, radius * 0.45, 4.3, 0.1), TOOL));
    d = near(d, vec2(rod(vec3(abs(p.x) - 3.65, p.yz), radius * 0.8, 0.08, 0.05), LIGHT));
    return d;
}

vec2 bending(vec3 p) {
    float t = u_Time * 1.4;
    vec2 d = roll(p - vec3(0.0, 2.3, -2.6), 1.5, t / 1.5);
    d = near(d, roll(p - vec3(0.0, 2.3, 2.0), 1.5, t / 1.5));
    d = near(d, roll(p - vec3(0.0, 6.3, -0.3), 1.9, -t / 1.9));
    // The sheet: flat, then around the upper roll
    vec3 q = p - vec3(0.0, 4.1, 0.0);
    float flat_ = box(q - vec3(0.0, 0.0, -2.7), vec3(2.9, 0.16, 2.7), 0.05);
    vec2 c = q.zy - vec2(0.0, 4.3);
    float a = atan(c.x, -c.y);
    float arc = max(abs(length(c) - 4.3) - 0.16, abs(p.x) - 2.9);
    arc = a > 0.0 && a < 1.75 ? arc : 1e3;
    vec2 tip = vec2(sin(1.75), -cos(1.75)) * 4.3;
    arc = min(arc, max(length(c - tip) - 0.16, abs(p.x) - 2.9));
    return near(d, vec2(min(flat_, arc), METAL));
}

vec2 wiremill(vec3 p) {
    float t = u_Time * 1.6;
    // The spool
    vec3 q = p - vec3(0.0, 5.3, 2.0);
    float r = length(q.yz);
    float coil = rod(q, 2.7 + 0.13 * sin(q.x * 11.0 + atan(q.z, q.y)), 2.5, 0.05) * 0.8;
    vec2 d = vec2(coil, METAL);
    vec3 s = q;
    s.yz = turn(-t / 2.7) * s.yz;
    float a = mod(atan(s.z, s.y) + TAU / 12.0, TAU / 6.0) - TAU / 12.0;
    vec2 spoke = vec2(cos(a), sin(a)) * r;
    vec3 f = vec3(abs(q.x) - 2.75, spoke);
    float flange = max(abs(f.x) - 0.18, max(r - 3.7, 0.35 - length(spoke - vec2(2.2, 0.0)) + 0.35));
    d = near(d, vec2(flange, TOOL));
    d = near(d, vec2(length(vec2(r - 3.7, f.x)) - 0.2, LIGHT));
    d = near(d, vec2(rod(q, 0.6, 3.6, 0.1), TOOL));
    // The die, and the rod that it thins
    vec3 e = p - vec3(0.0, 2.6, -2.6);
    float er = length(e.xy);
    float die = max(abs(e.z) - 0.7, max(er - 1.9, 0.75 + 0.5 * -e.z - er));
    d = near(d, vec2(die, TOOL));
    d = near(d, vec2(length(vec2(er - 1.9, e.z)) - 0.14, LIGHT));
    float thin = mix(0.65, 0.2, smoothstep(-0.9, 0.7, e.z));
    float wire = max(er - thin, max(-e.z - 2.9, e.z - 4.6)) * 0.7;
    return near(d, vec2(wire, METAL));
}

vec2 cutting(vec3 p) {
    float t = u_Time;
    // The blade dives into the slab, which slides
    float dive = 0.5 + 0.5 * sin(t * 0.8);
    vec3 q = p - vec3(0.0, 6.3 - 0.9 * dive, 0.0);
    vec3 s = q;
    s.yz = turn(t * 5.0) * s.yz;
    float r = length(s.yz), a = atan(s.z, s.y) / TAU;
    float teeth = 3.9 + 0.5 * fract(a * 20.0);
    float holes = length(vec2(r - 2.5, (fract(a * 5.0) - 0.5) * TAU / 5.0 * r)) - 0.55;
    float blade = max(max(abs(s.x) - 0.11, (r - teeth) * 0.6), -holes);
    vec2 d = vec2(blade, TOOL);
    d = near(d, vec2(max(abs(r - 3.75) - 0.07, abs(s.x) - 0.16), LIGHT));
    d = near(d, vec2(rod(q, 0.9, 0.7, 0.15), TOOL));
    d = near(d, vec2(rod(q, 0.3, 3.0, 0.1), TOOL));
    vec3 k = p - vec3(0.0, 1.9, 0.0);
    float slab = box(k, vec3(4.2, 1.0, 4.4), 0.12);
    float kerf = max(abs(k.x) - 0.28, 1.0 - k.y - 1.7 * dive - 0.3);
    return near(d, vec2(max(slab, -kerf), METAL));
}

vec2 lathe(vec3 p) {
    float t = u_Time;
    vec3 q = p - vec3(0.0, 4.6, 0.0);
    vec3 s = q;
    s.yz = turn(t * 3.0) * s.yz;
    float r = length(q.yz);
    // The tool goes back and forth, and the part is thinner where it went
    float at = 1.6 * sin(t * 0.7) + 0.9;
    float profile = 1.45 + 0.45 * sin(q.x * 1.7 + 0.6) + 0.06 * smoothstep(0.1, 0.5, abs(fract(atan(s.z, s.y) / TAU * 6.0) - 0.5));
    float part = max(r - profile, abs(q.x - 0.7) - 3.1) * 0.55;
    vec2 d = vec2(part, METAL);
    // The chuck and its jaws
    d = near(d, vec2(rod(q + vec3(3.9, 0.0, 0.0), 2.9, 0.8, 0.2), TOOL));
    d = near(d, vec2(length(vec2(r - 2.9, q.x + 3.9)) - 0.17, LIGHT));
    float a = mod(atan(s.z, s.y) + TAU / 6.0, TAU / 3.0) - TAU / 6.0;
    d = near(d, vec2(box(vec3(s.x + 2.7, r * cos(a) - 2.0, r * sin(a)), vec3(0.7, 0.5, 0.4), 0.08), TOOL));
    float cone = max((r - 0.95 + 0.6 * (4.6 - q.x)) * 0.8, max(q.x - 5.2, 3.4 - q.x));
    d = near(d, vec2(max(cone, r - 1.1), TOOL));
    float depth = 1.45 + 0.45 * sin(at * 1.7 + 0.6);
    vec3 c = q - vec3(at, 0.0, -depth - 0.9);
    d = near(d, vec2(box(vec3(c.xy, c.z), vec3(0.3, 0.3, 0.9), 0.05) + 0.25 * max(0.0, c.z) * 0.6, TOOL));
    return near(d, vec2(length(c - vec3(0.0, 0.0, 0.85)) - 0.16, LIGHT));
}

vec2 extruding(vec3 p) {
    float t = u_Time;
    vec3 q = p - vec3(0.0, 4.6, 0.0);
    float r = length(q.xy);
    // A barrel that narrows towards the star, open at its nose
    float outer = mix(1.9, 3.4, smoothstep(-0.8, 1.6, q.z));
    float barrel = max(max(r - outer, abs(q.z - 2.1) - 2.9), 1.25 - r) * 0.75;
    vec2 d = vec2(barrel, TOOL);
    for (int i = 0; i < 3; i++) {
        float z = 1.9 + 1.2 * float(i);
        d = near(d, vec2(length(vec2(r - 3.4, q.z - z)) - 0.17, LIGHT));
    }
    // The screw behind it
    float a = atan(q.y, q.x);
    float thread = 0.25 * sin(a + q.z * 4.0 + t * 3.0);
    // A star shaped bar leaves it
    float lobes = 0.85 + 0.25 * cos(a * 5.0);
    float bar = max(r - lobes, max(q.z - 3.0, -q.z - 5.3)) * 0.55;
    bar += 0.02 * sin((q.z + t) * 9.0);
    d = near(d, vec2(max(max(r - 0.9 - thread, abs(q.z - 4.9) - 0.5) * 0.6, 0.0 - q.z), TOOL));
    return near(d, vec2(bar, METAL));
}

// 1 with the hammer up, 0 when it strikes
float hammer() {
    float beat = fract(u_Time * 0.55);
    return beat < 0.72 ? smoothstep(0.08, 0.72, beat) : 1.0 - pow((beat - 0.72) / 0.28, 3.0);
}

vec2 forging(vec3 p) {
    float up = hammer();
    vec3 q = p - vec3(0.0, 4.35 + 2.9 * up + 1.2, 0.0);
    vec2 d = vec2(box(q, vec3(2.9, 1.2, 2.3), 0.25), TOOL);
    d = near(d, vec2(box(q, vec3(2.95, 0.16, 2.35), 0.1), LIGHT));
    d = near(d, vec2(box(q - vec3(0.0, 2.2, 0.0), vec3(0.9, 1.6, 0.9), 0.15), TOOL));
    // The anvil
    vec3 k = p - vec3(0.0, 1.6, 0.0);
    float waist = mix(1.3, 2.4, smoothstep(0.3, 1.4, abs(k.y)));
    d = near(d, vec2(box(k, vec3(waist + 0.8, 1.6, waist), 0.2) * 0.7, TOOL));
    float flat_ = smoothstep(0.35, 0.0, up);
    vec3 ingot = vec3(1.5 + 0.35 * flat_, 0.6 - 0.05 * flat_, 1.1 + 0.3 * flat_);
    return near(d, vec2(box(p - vec3(0.0, 3.2 + ingot.y, 0.0), ingot, 0.15), METAL));
}

vec2 map(vec3 p) {
    if (u_Process < 0.5) return bending(p);
    if (u_Process < 1.5) return wiremill(p);
    if (u_Process < 2.5) return cutting(p);
    if (u_Process < 3.5) return lathe(p);
    if (u_Process < 4.5) return extruding(p);
    return forging(p);
}

vec3 normal(vec3 p) {
    vec2 e = vec2(0.02, -0.02);
    return normalize(e.xyy * map(p + e.xyy).x + e.yyx * map(p + e.yyx).x + e.yxy * map(p + e.yxy).x + e.xxx * map(p + e.xxx).x);
}

void main() {
    vec3 ray = v_Position - u_Camera;
    float reach = length(ray);
    ray /= reach;
    // Only in the box
    vec3 low = (vec3(-5.5, 0.0, -5.5) - u_Camera) / ray, high = (vec3(5.5, 11.0, 5.5) - u_Camera) / ray;
    vec3 first = min(low, high), last = max(low, high);
    float from = max(max(first.x, max(first.y, first.z)), 0.0), to = min(last.x, min(last.y, last.z));
    if (from >= to) discard;

    vec3 cool = vec3(0.1, 0.72, 1.0), heat = vec3(1.0, 0.42, 0.08);
    float t = from, closest = 1e3, closestAt = from;
    vec2 d = vec2(1e3, 0.0);
    bool hit = false;
    vec3 glow = vec3(0.0);
    for (int i = 0; i < 72; i++) {
        d = map(u_Camera + ray * t);
        if (d.x < 0.008) {
            hit = true;
            break;
        }
        if (d.x < closest) {
            closest = d.x;
            closestAt = t;
        }
        glow += (d.y == METAL ? heat * (0.3 + 0.7 * u_Work) : d.y == LIGHT ? cool : cool * 0.25) * 0.02 / (0.25 + d.x * d.x * 4.0);
        t += max(d.x, 0.02);
        if (t > to) break;
    }

    vec4 color;
    if (hit) {
        vec3 p = u_Camera + ray * t, n = normal(p);
        float rim = pow(1.0 - max(dot(n, -ray), 0.0), 3.0);
        float light = 0.35 + 0.4 * max(dot(n, normalize(vec3(-0.4, 0.8, -0.5))), 0.0) + 0.2 * max(-n.z, 0.0);
        // Thin lines climb along everything that is made of light
        float scan = smoothstep(0.9, 1.0, sin(p.y * 14.0 - u_Time * 2.0));
        vec3 c;
        if (d.y == TOOL) c = vec3(0.16, 0.24, 0.33) * light * 1.5 + cool * (rim * 1.1 + scan * 0.07);
        else if (d.y == LIGHT) c = cool * 1.1 + 0.35;
        else {
            float pulse = 0.5 + 0.5 * sin(p.x * 3.1 + p.y * 2.3 + p.z * 2.7 - u_Time * 3.0);
            c = mix(vec3(0.42, 0.2, 0.1), heat + vec3(0.0, 0.18 * pulse, 0.05 * pulse), 0.45 + 0.55 * u_Work) * (0.55 + 0.65 * light);
            c += vec3(1.0, 0.75, 0.4) * rim * 0.6 * u_Work;
        }
        color = vec4(c + glow * 0.5, mix(0.9, 0.97, u_Work));
        color.rgb *= color.a;
    } else {
        t = closestAt;
        color = vec4(glow, 0.0);
    }
    // Dimmer while it waits
    color.rgb *= 0.7 + 0.3 * u_Work;

    vec4 clip = mix(v_CameraClip, v_Clip, t / reach);
    gl_FragDepth = clamp(0.5 + 0.5 * clip.z / clip.w, 0.0, 1.0);
    fragColor = color;
}
