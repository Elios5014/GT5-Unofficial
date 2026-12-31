#version 330 core

in vec3 a_Position;
in vec2 a_UV;

uniform mat4 u_MVP;

out vec2 v_TexCoord;
out vec3 v_Position;

void main() {
    v_TexCoord = a_UV;
    v_Position = a_Position;
    gl_Position = u_MVP * vec4(a_Position, 1.0);
}
