#version 120
uniform sampler2D image;
uniform float offset;
uniform vec2 resolution;
void main() {
    vec2 uv = gl_TexCoord[0].xy;
    vec2 off = resolution * offset;
    vec3 sum = vec3(0.0);
    sum += texture2D(image, uv + off).rgb;
    sum += texture2D(image, uv - off).rgb;
    sum += texture2D(image, uv + vec2(off.x, -off.y)).rgb;
    sum += texture2D(image, uv + vec2(-off.x, off.y)).rgb;
    sum += texture2D(image, uv + vec2(0, off.y * 3)).rgb;
    sum += texture2D(image, uv + vec2(0, -off.y * 3)).rgb;
    sum += texture2D(image, uv + vec2(-off.x * 3, 0)).rgb;
    sum += texture2D(image, uv + vec2(off.x * 3, 0)).rgb;
    gl_FragColor = vec4(sum / 8.0, 1.0);
}