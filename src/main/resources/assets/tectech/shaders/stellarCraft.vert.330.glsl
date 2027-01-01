#version 330 core

in vec3 a_Position;

uniform mat4 u_MVP;
uniform vec3 u_Camera;

out vec3 v_Position;
out vec4 v_Clip;
out vec4 v_CameraClip;

void main() {
    v_Position = a_Position;
    v_Clip = u_MVP * vec4(a_Position, 1.0);
    v_CameraClip = u_MVP * vec4(u_Camera, 1.0);
    gl_Position = v_Clip;
}
