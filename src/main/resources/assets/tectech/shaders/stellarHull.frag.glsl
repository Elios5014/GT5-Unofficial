#version 120

uniform sampler2D u_Texture;
uniform vec3 u_StarPosition;
uniform vec3 u_Up;
uniform vec4 u_StarLight;
uniform float u_Glow;

varying vec2 v_TexCoord;
varying vec3 v_Position;

void main() {
    vec4 color = texture2D(u_Texture, v_TexCoord);
    if (color.a < 0.1) discard;

    // Every face is flat, so its normal comes from the position alone
    vec3 normal = normalize(cross(dFdx(v_Position), dFdy(v_Position)));
    vec3 toStar = u_StarPosition - v_Position;
    float distance = length(toStar);
    float ambient = 0.62 + 0.22 * dot(normal, u_Up);
    float star = max(dot(normal, toStar / distance), 0.0) * u_StarLight.a / (1.0 + distance * 0.03);
    vec3 light = vec3(ambient) + u_StarLight.rgb * star;

    gl_FragColor = vec4(color.rgb * mix(light, vec3(1.15), u_Glow), 1.0);
}
