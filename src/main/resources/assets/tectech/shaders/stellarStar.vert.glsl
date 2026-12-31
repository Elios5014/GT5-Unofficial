#version 120

attribute vec3 a_Position;

uniform mat4 u_ModelMatrix;
uniform float u_Time;
uniform float u_Agitation;

varying vec3 v_Position;
varying vec3 v_World;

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

void main() {
    float swell = fbm(a_Position * 3.0 + u_Time * 0.25) - 0.5;
    if (u_Agitation > 0.0) {
        swell += (fbm(a_Position * 5.0 - u_Time * 1.3) - 0.5) * u_Agitation * 1.5;
    }
    v_Position = a_Position;
    v_World = a_Position * (1.0 + swell * 0.05);
    gl_Position = gl_ModelViewProjectionMatrix * u_ModelMatrix * vec4(v_World, 1.0);
}
