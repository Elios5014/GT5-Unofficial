#version 330 core

in vec3 a_Position;

uniform mat4 u_MVP;

out vec3 v_Position;

void main() {
    // A little outside of the sphere, because the mesh has flat faces
    v_Position = a_Position * 4.45;
    gl_Position = u_MVP * vec4(v_Position, 1.0);
}
