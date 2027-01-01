#version 120

attribute vec3 a_Position;

uniform mat4 u_ModelMatrix;
uniform vec3 u_Camera;

varying vec3 v_Position;
varying vec4 v_Clip;
varying vec4 v_CameraClip;

void main() {
    v_Position = a_Position;
    v_Clip = gl_ModelViewProjectionMatrix * u_ModelMatrix * vec4(a_Position, 1.0);
    v_CameraClip = gl_ModelViewProjectionMatrix * u_ModelMatrix * vec4(u_Camera, 1.0);
    gl_Position = v_Clip;
}
