#version 120

attribute vec3 a_Position;

uniform mat4 u_ModelMatrix;

varying vec3 v_Position;

void main() {
    // A little outside of the sphere, because the mesh has flat faces
    v_Position = a_Position * 4.45;
    gl_Position = gl_ModelViewProjectionMatrix * u_ModelMatrix * vec4(v_Position, 1.0);
}
