#version 120
varying vec3 vNormal;
void main() {
    gl_TexCoord[0] = gl_MultiTexCoord0;
    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;
    vNormal = normalize(gl_NormalMatrix * gl_Normal);
}