#version 120

attribute vec3 a_Position;
attribute vec2 a_UV;

uniform mat4 u_ModelMatrix;
uniform float u_Mode;
uniform float u_Time;
uniform vec4 u_State;
uniform vec4 u_Shape;

varying vec2 v_UV;
varying vec3 v_Data;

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

// u_Mode: 0 ring, 1 grid sheet, 2 grid lattice, 3 tether, 4 corona, 5 arc to a craft module
// u_State: pull of the star on the grid, bend of the ring, brightness, radius of the star
// Distances are in units of about 4 blocks
const float PI = 3.14159265;
const float RING_RADIUS = 8.6;

// Ribbons pinned by the four modules and dragged towards the star between them.
// u_Shape: width, offset, speed, unused
vec3 ring() {
    float angle = a_UV.x * 2.0 * PI;
    float side = a_UV.y - 0.5;
    v_Data = vec3(cos(angle), sin(angle), 0.0);

    float quarter = floor(angle / (PI / 2.0));
    float slack = pow(abs(sin(angle * 2.0)), 1.6);
    float twist = angle * 2.0 + u_Shape.y + u_Time * 0.22;
    float radius = RING_RADIUS - (1.5 + 0.55 * sin(quarter * 2.4)) * slack * u_State.y + cos(twist) * u_Shape.y * 0.13;
    float height = sin(quarter * 2.1 + 1.0) * 1.25 * slack * u_State.y + sin(twist) * u_Shape.y * 0.13;

    radius += side * u_Shape.x * cos(twist);
    height += side * u_Shape.x * sin(twist);
    return vec3(cos(angle) * radius, height, sin(angle) * radius);
}

vec3 swirl(vec3 p, float angle) {
    float c = cos(angle);
    float s = sin(angle);
    return vec3(c * p.x - s * p.z, p.y, s * p.x + c * p.z);
}

// Gravity well under the star
vec3 sheet() {
    float r = length(a_Position.xz);
    float depth = 22.0 * u_State.x / sqrt(r * r + 9.0);
    vec3 p = swirl(a_Position, 1.4 / (r * r * 0.12 + 1.6) * u_State.x);
    p.y = -2.4 - depth + sin(r * 1.3 - u_Time * 2.0) * 0.12 * exp(-r * 0.07);
    v_Data = vec3(a_Position.xz, depth);
    return p;
}

// Straight lines bent towards the star. u_Shape is unused
vec3 lattice() {
    float r = length(a_Position);
    float pull = 14.0 * u_State.x;
    v_Data = vec3(r, 0.0, 0.0);
    return swirl(a_Position * max(1.0 - pull / (r * r + pull * 0.55), 0.08), 5.0 / (r * r * 0.3 + 6.0) * u_State.x);
}

// Beam from the nose of a module to the star. u_Shape: start, length, sag, unused
vec3 tether() {
    float t = a_UV.x;
    float angle = a_UV.y * 2.0 * PI;
    float radius = mix(0.13, 0.05, t) * (1.0 + 0.5 * sin(t * 30.0 - u_Time * 9.0)) + 0.02;
    v_Data = vec3(0.0);
    return vec3(cos(angle) * radius, sin(angle) * radius - sin(t * PI) * u_Shape.z, u_Shape.x + t * u_Shape.y);
}

// Plasma that leaves the star downwards and lands on a craft module, under the orbits.
// u_Shape: distance, drop, side, strand (0 is the core, the others wind around it)
vec3 arc() {
    float t = a_UV.x, s = 1.0 - t;
    vec3 end = vec3(u_Shape.z, -u_Shape.y, u_Shape.x);
    vec3 from = vec3(0.0, -0.97, 0.24) * u_State.w * 0.95;
    vec3 a = end * vec3(0.2, 0.55, 0.1), b = end * vec3(1.0, 0.62, 0.85);
    vec3 p = s * s * s * from + 3.0 * s * s * t * a + 3.0 * s * t * t * b + t * t * t * end;
    vec3 along = normalize(s * s * (a - from) + 2.0 * s * t * (b - a) + t * t * (end - b));
    vec3 right = normalize(cross(along, vec3(1.0, 0.0, 0.0))), up = cross(right, along);
    float calm = sin(t * PI);
    p += (right * (noise(vec3(t * 5.0, u_Time * 1.3, 2.0)) - 0.5) + up * (noise(vec3(t * 5.0, u_Time * 1.3, 9.0)) - 0.5)) * 0.5 * calm;
    float radius = 0.038 + 0.024 * pow(0.5 + 0.5 * sin(t * 22.0 - u_Time * 9.0), 3.0);
    if (u_Shape.w > 0.5) {
        float turn = t * 16.0 - u_Time * 4.0 + u_Shape.w * PI + 2.0 * noise(vec3(t * 9.0, u_Time * 2.0, u_Shape.w));
        p += (right * cos(turn) + up * sin(turn)) * 0.2 * sqrt(max(calm, 0.0));
        radius = 0.022;
    }
    float angle = a_UV.y * 2.0 * PI;
    v_Data = vec3(u_Shape.w, 0.0, 0.0);
    return p + (right * cos(angle) + up * sin(angle)) * radius;
}

void main() {
    v_UV = a_UV;
    vec3 p;
    if (u_Mode < 0.5) {
        p = ring();
    } else if (u_Mode < 1.5) {
        p = sheet();
    } else if (u_Mode < 2.5) {
        p = lattice();
    } else if (u_Mode < 3.5) {
        p = tether();
    } else if (u_Mode > 4.5) {
        p = arc();
    } else {
        v_Data = vec3(0.0);
        p = vec3(a_UV * 2.0 - 1.0, 0.0) * u_State.w * 4.2;
    }
    gl_Position = gl_ModelViewProjectionMatrix * u_ModelMatrix * vec4(p, 1.0);
}
