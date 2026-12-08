#version 120
attribute vec3 a_position;
attribute vec3 a_offset;
attribute vec4 a_color;
uniform mat4 u_matrix;
varying vec4 v_color;
void main() {
    vec3 position = a_position + a_offset;
    gl_Position = u_matrix * vec4(position, 1.0);
    v_color = a_color;
}