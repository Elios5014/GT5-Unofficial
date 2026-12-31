#version 330 core

uniform float u_Time;
uniform vec3 u_Hot;
uniform vec3 u_Edge;
uniform vec3 u_Camera;
uniform float u_Agitation;
uniform float u_Spots;

in vec3 v_Position;
in vec3 v_World;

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

void main() {
    float t = u_Time * 0.12;
    vec3 p = v_Position * 4.0;
    float warp = fbm(p + vec3(t, -t, t));
    float cells = fbm(p * 2.3 + warp * 3.0 - t * 1.7);
    // A second, much faster layer, so that a restless star churns without the calm one jumping
    float churn = 0.0;
    if (u_Agitation > 0.0) {
        churn = fbm(p * 1.6 + warp * 2.0 + u_Time * vec3(-0.9, 0.7, 1.1));
        cells = mix(cells, churn, u_Agitation * 0.6);
    }

    float hot = smoothstep(0.25, 0.72, cells);
    float rim = 1.0 - max(dot(normalize(v_World), normalize(u_Camera - v_World)), 0.0);
    float cracks = smoothstep(0.06, 0.0, abs(cells - 0.5));

    vec3 color = mix(u_Edge * 0.7, mix(u_Edge, u_Hot, 0.75), hot) * (0.6 + 0.6 * hot);
    color += u_Edge * rim * rim * 0.9 + mix(u_Edge, u_Hot, 0.6) * cracks * 0.35;
    if (u_Spots > 0.0) {
        float spot = smoothstep(0.52, 0.68, fbm(v_Position * 3.0 + vec3(0.0, u_Time * 0.04, 0.0)));
        color *= 1.0 - 0.75 * u_Spots * spot;
    }
    // Uneven brightening
    float flicker = 0.75 + 0.25 * sin(u_Time * 5.0 + warp * 20.0);
    color += u_Hot * u_Agitation * smoothstep(0.5, 0.75, churn) * flicker * 0.8;
    fragColor = vec4(color, 1.0);
}
