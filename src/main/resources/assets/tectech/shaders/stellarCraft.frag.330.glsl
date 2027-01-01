#version 330 core

// The tool inside a craft module, ray marched and shaded in pixels of 1/16 block like the blocks around it. The origin is
// in the middle of the lowest layer of the module. Y is up, X goes from left to right for who faces its front, -Z.
uniform vec3 u_Camera;
// How far the tool has turned, in seconds of work
uniform float u_Time;
// 0 bending, 1 wiremill, 2 cutting, 3 lathe, 4 extruding, 5 forging
uniform float u_Process;
// From 0 when it waits to 1 when it works
uniform float u_Work;
// Of the world around it
uniform float u_Light;

in vec3 v_Position;
in vec4 v_Clip;
in vec4 v_CameraClip;

layout(location = 0) out vec4 fragColor;

const float TAU = 6.2831853;
const float STEEL = 1.0, DARK = 2.0, HOT = 3.0, LAMP = 4.0;

// The closest thing so far: its distance, its material, and where its texture is
float best;
float material;
vec3 skin;
// Bands and lines of the texture, for the last thing that was added
float tone;

mat2 turn(float a) {
    float c = cos(a), s = sin(a);
    return mat2(c, -s, s, c);
}

void add(float d, float kind, vec3 at) {
    if (d < best) {
        best = d;
        material = kind;
        skin = at;
        tone = 1.0;
    }
}

float box(vec3 p, vec3 size) {
    vec3 q = abs(p) - size;
    return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0);
}

// A disc or a rod: how far from its axis, and along it
float rod(float r, float along, float radius, float halfLength) {
    vec2 q = vec2(r - radius, abs(along) - halfLength);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0);
}

// A roll along X, with grooves that show how it turns
void roll(vec3 p, float radius, float angle) {
    vec3 s = p;
    s.yz = turn(angle) * s.yz;
    float r = length(s.yz), groove = abs(fract(atan(s.z, s.y) / TAU * 6.0) - 0.5);
    float body = rod(r, p.x, radius - 0.07 * step(groove, 0.1), 3.0);
    add(body, STEEL, s);
    if (best == body) tone = groove < 0.12 ? 0.6 : fract(p.x * 1.0 + 0.5) < 0.1 ? 0.8 : 1.05;
    add(rod(r, abs(p.x) - 2.95, radius + 0.06, 0.12), DARK, s);
    add(rod(r, p.x, radius * 0.4, 3.6), DARK, s);
}

void bending(vec3 p) {
    float t = u_Time * 1.2;
    roll(p - vec3(0.0, 2.75, -1.25), 0.85, t / 0.85);
    roll(p - vec3(0.0, 2.75, 1.25), 0.85, t / 0.85);
    roll(p - vec3(0.0, 4.85, 0.0), 1.05, -t / 1.05);
    // The sheet: flat, then around the upper roll
    vec3 q = p - vec3(0.0, 3.7, 0.0);
    add(box(q - vec3(0.0, 0.0, -1.2), vec3(2.6, 0.09, 1.2)), HOT, q + vec3(0.0, 0.0, -t));
    vec2 c = q.zy - vec2(0.0, 1.15 + 0.35);
    float a = atan(c.x, -c.y), r = length(c);
    float on = clamp(a, 0.0, 2.0);
    add(max(length(c - 1.5 * vec2(sin(on), -cos(on))) - 0.09, abs(p.x) - 2.6), HOT, vec3(p.x, r, a * 1.5 - t));
}

void wiremill(vec3 p) {
    float t = u_Time * 1.3;
    // The spool, which faces the star
    vec3 q = p - vec3(2.3, 4.25, 0.0);
    vec3 s = q;
    s.xy = turn(t / 1.3) * s.xy;
    float r = length(q.xy);
    add(rod(r, q.z, 1.25 + 0.05 * step(0.5, fract(q.z * 4.0)), 1.0), HOT, vec3(s.xy, q.z * 2.0));
    float a = abs(mod(atan(s.y, s.x), TAU / 5.0) - TAU / 10.0) * r;
    float window = max(max(r - 1.65, 0.75 - r), a - 0.45 * r);
    add(max(rod(r, abs(q.z) - 1.1, 2.0, 0.13), -window), STEEL, s);
    add(rod(r, abs(q.z) - 1.1, 0.5, 0.2), DARK, s);
    add(rod(r, q.z, 0.25, 2.4), DARK, s);
    // The wire, thinner after each die
    vec3 w = p - vec3(0.0, 2.95, 0.0);
    float pull = w.x - t, wr = length(w.yz);
    float stage = step(-2.4, w.x) + step(-1.1, w.x) + step(0.2, w.x);
    add(rod(wr, w.x + 1.35, 0.52 - 0.14 * stage, 3.65) * 0.8, HOT, vec3(pull, w.yz));
    vec3 d = vec3(mod(w.x + 2.4 + 0.65, 1.3) - 0.65, w.yz);
    if (w.x > -3.05 && w.x < 0.85) {
        add(max(box(d, vec3(0.22, 0.95, 0.95)), 0.3 - wr), STEEL, w);
        add(max(box(d, vec3(0.3, 0.6, 0.6)), 0.3 - wr), DARK, w);
    }
}

void cutting(vec3 p) {
    float t = u_Time;
    vec3 q = p - vec3(0.5, 3.95, 0.0);
    vec3 s = q;
    s.xy = turn(t * 7.0) * s.xy;
    float r = length(s.xy), a = atan(s.y, s.x) / TAU;
    float teeth = 1.6 + 0.35 * fract(a * 14.0);
    add(max(abs(q.z) - 0.07, (r - teeth) * 0.7), STEEL, s);
    if (best == max(abs(q.z) - 0.07, (r - teeth) * 0.7)) tone = r > 1.5 ? 0.6 : 0.85 + 0.25 * mod(floor(r * 4.0), 2.0);
    add(rod(r, q.z, 0.55, 0.22), DARK, s);
    add(rod(r, q.z, 0.22, 1.5), DARK, s);
    // The arm that holds it
    add(box(vec3(q.x, q.y - 0.85, abs(q.z) - 1.3), vec3(0.35, 1.2, 0.18)), DARK, q);
    // Planks go by, and leave in two halves
    float x = mod(p.x - t * 0.9, 5.0) - 2.5;
    float plank = box(vec3(x, p.y - 2.45, p.z), vec3(2.2, 0.42, 1.7));
    float kerf = max(abs(p.z) - 0.13, 0.5 - p.x);
    add(max(plank, -kerf), HOT, vec3(x, p.yz));
}

float turned(float x) {
    return x < -1.2 ? 0.95 : x < -0.6 ? 0.6 : x < 0.7 ? 0.8 + 0.2 * cos((x - 0.05) * 3.5) : x < 1.3 ? 0.55 : 0.75;
}

void lathe(vec3 p) {
    float t = u_Time;
    vec3 q = p - vec3(0.0, 3.5, 0.0);
    vec3 s = q;
    s.yz = turn(t * 5.0) * s.yz;
    float r = length(q.yz);
    // The cutter goes along the part, and the rough metal is still on the other side of it
    float at = 2.6 - 4.6 * abs(fract(t * 0.06) * 2.0 - 1.0);
    float flat_ = max(abs(s.y), abs(s.z));
    float rough = flat_ - 0.95;
    float smooth_ = r - turned(q.x);
    add(max(q.x < at ? rough : smooth_, abs(q.x - 0.35) - 2.55) * 0.6, HOT, s);
    // The chuck and its jaws
    add(rod(r, q.x + 2.35, 1.4, 0.3), STEEL, s);
    add(rod(r, q.x + 2.0, 1.1, 0.12), DARK, s);
    float a = mod(atan(s.z, s.y) + TAU / 6.0, TAU / 3.0) - TAU / 6.0;
    add(box(vec3(q.x + 1.75, r * cos(a) - 1.15, r * sin(a)), vec3(0.3, 0.2, 0.25)), STEEL, s);
    // The tailstock
    add(max((r - 0.55 + 0.7 * (3.6 - q.x)) * 0.8, abs(q.x - 3.3) - 0.5), STEEL, q);
    add(rod(r, q.x - 4.0, 0.6, 0.5), DARK, q);
    // The cutter, on its rail
    vec3 c = q - vec3(at, 1.75, 0.0);
    add(box(c, vec3(0.16, 0.7, 0.16)), DARK, c);
    add(box(c - vec3(0.0, 0.55, 0.0), vec3(0.45, 0.25, 0.6)), STEEL, c);
}

void extruding(vec3 p) {
    float t = u_Time;
    vec3 q = p - vec3(0.0, 3.1, 0.0);
    float r = length(q.yz), edge = max(abs(q.y), abs(q.z));
    // The barrel in heat rings, then the square head with its die
    add(rod(r, q.x + 2.2, 1.3, 0.9), STEEL, q);
    add(max(rod(r, mod(q.x + 2.6, 0.8) - 0.4, 1.42, 0.14), abs(q.x + 2.2) - 0.8), u_Work > 0.5 ? LAMP : DARK, q);
    add(max(max(edge - 1.55, abs(q.x + 0.95) - 0.35), 0.6 - edge), DARK, q);
    add(max(max(edge - 1.05, abs(q.x + 0.45) - 0.2), 0.6 - edge), STEEL, q);
    // A cross shaped bar on rollers
    float cross_ = min(max(abs(q.y) - 0.55, abs(q.z) - 0.2), max(abs(q.y) - 0.2, abs(q.z) - 0.55));
    add(max(cross_, abs(q.x - 2.3) - 3.2), HOT, vec3(q.x - t * 0.8, q.yz));
    vec3 w = vec3(mod(q.x - 0.4, 1.2) - 0.6, q.y + 0.95, q.z);
    if (q.x > 0.4 && q.x < 5.2) {
        vec3 v = w;
        v.xy = turn(t * 2.0) * v.xy;
        add(rod(length(v.xy), v.z, 0.38, 1.3), STEEL, v);
    }
}

void forging(vec3 p) {
    // The hammer rises slowly and falls at once
    float beat = fract(u_Time * 0.7);
    float up = beat < 0.75 ? smoothstep(0.1, 0.75, beat) : 1.0 - pow((beat - 0.75) / 0.25, 3.0);
    vec3 q = p - vec3(0.0, 4.15 + 2.1 * up, 0.0);
    add(box(q - vec3(0.0, 0.85, 0.0), vec3(1.7, 0.7, 1.35)), STEEL, q);
    add(box(q - vec3(0.0, 0.15, 0.0), vec3(1.4, 0.15, 1.1)), DARK, q);
    add(box(q - vec3(0.0, 3.6, 0.0), vec3(0.6, 2.1, 0.6)), DARK, q);
    add(box(vec3(abs(p.x) - 2.6, p.y - 5.0, p.z), vec3(0.2, 3.2, 0.3)), DARK, p);
    add(box(vec3(abs(q.x) - 2.0, q.y - 0.85, q.z), vec3(0.45, 0.3, 0.45)), DARK, q);
    // The anvil and the ingot
    add(box(p - vec3(0.0, 1.5, 0.0), vec3(1.7, 0.55, 1.2)), DARK, p);
    add(box(p - vec3(0.0, 2.3, 0.0), vec3(1.0, 0.4, 0.8)), DARK, p);
    add(box(p - vec3(0.0, 3.0, 0.0), vec3(2.1, 0.4, 1.3)), STEEL, p);
    float flat_ = smoothstep(0.3, 0.0, up);
    add(box(p - vec3(0.0, 3.75 - 0.05 * flat_, 0.0), vec3(1.0 + 0.3 * flat_, 0.35 - 0.05 * flat_, 0.7 + 0.2 * flat_)), HOT, p);
}

float map(vec3 p) {
    best = 1e3;
    if (u_Process < 0.5) bending(p);
    else if (u_Process < 1.5) wiremill(p);
    else if (u_Process < 2.5) cutting(p);
    else if (u_Process < 3.5) lathe(p);
    else if (u_Process < 4.5) extruding(p);
    else forging(p);
    return best;
}

vec3 normal(vec3 p) {
    vec2 e = vec2(0.01, -0.01);
    return normalize(e.xyy * map(p + e.xyy) + e.yyx * map(p + e.yyx) + e.yxy * map(p + e.yxy) + e.xxx * map(p + e.xxx));
}

float hash(vec3 p) {
    p = fract(p * 0.3183099 + 0.1) * 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

void main() {
    // X is the other way around in the world
    const vec3 MIRROR = vec3(-1.0, 1.0, 1.0);
    vec3 eye = u_Camera * MIRROR, ray = v_Position * MIRROR - eye;
    float reach = length(ray);
    ray /= reach;
    // Only in the box
    vec3 low = (vec3(-5.5, 1.0, -2.5) - eye) / ray, high = (vec3(5.5, 10.0, 2.5) - eye) / ray;
    vec3 first = min(low, high), last = max(low, high);
    float t = max(max(first.x, max(first.y, first.z)), 0.0), to = min(last.x, min(last.y, last.z));
    bool hit = false;
    for (int i = 0; i < 90; i++) {
        if (t > to) break;
        float d = map(eye + ray * t);
        if (d < 0.004) {
            hit = true;
            break;
        }
        t += max(d * 0.95, 0.004);
    }
    if (!hit) discard;

    vec3 p = eye + ray * t;
    map(p - ray * 0.002);
    float kind = material;
    vec3 pixel = floor(skin * 16.0 + 0.01);
    // Pixels in space for the light, so that round things look like blocks too
    vec3 n = normal((floor(p * 16.0) + 0.5) / 16.0 * 0.7 + p * 0.3);
    // The same light on each side as on the blocks
    vec3 w = n * n;
    float light = w.x * 0.6 + w.y * (n.y > 0.0 ? 1.0 : 0.5) + w.z * 0.8;
    light = floor(light * 10.0 + 0.5) / 10.0;
    float grain = floor(hash(pixel) * 4.0) / 4.0;

    vec3 color;
    float glow = 0.0;
    if (kind == STEEL) color = vec3(0.8, 0.83, 0.88) * (0.95 + 0.13 * grain) * tone;
    else if (kind == DARK) color = vec3(0.36, 0.37, 0.43) * (0.8 + 0.35 * grain);
    else if (kind == LAMP) {
        color = vec3(1.0, 0.5, 0.15) * (0.85 + 0.2 * grain);
        glow = 0.9;
    } else {
        // Metal that glows while it is worked on
        float heat = floor(hash(pixel + floor(u_Time * 2.0)) * 3.0) / 3.0;
        vec3 cold = vec3(0.66, 0.5, 0.4) * (0.85 + 0.25 * grain);
        vec3 warm = mix(vec3(0.9, 0.36, 0.08), vec3(1.0, 0.62, 0.2), 0.6 * grain + 0.3 * heat);
        color = mix(cold, warm, u_Work);
        glow = 0.75 * u_Work;
    }
    // The metal lights the rest up a little, and the glass takes some light away
    color *= mix(light * mix(u_Light, 1.0, 0.7 * u_Work) * 1.3, 0.55 + 0.45 * light, glow);

    vec4 clip = mix(v_CameraClip, v_Clip, t / reach);
    gl_FragDepth = clamp(0.5 + 0.5 * clip.z / clip.w, 0.0, 1.0);
    fragColor = vec4(color, 1.0);
}
