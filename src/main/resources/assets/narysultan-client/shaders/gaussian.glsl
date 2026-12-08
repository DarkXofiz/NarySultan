#version 120
uniform sampler2D image;
uniform vec2 texel_size;
#define radius 10
uniform float weights[30];
uniform vec2 direction;
uniform int final_pass;
vec3 toLinear(vec3 c) {
    return c * c;
}
vec3 toSrgb(vec3 c) {
    return sqrt(c);
}
vec3 saturate(vec3 c, float amount) {
    float luma = dot(c, vec3(0.2126, 0.7152, 0.0722));
    return mix(vec3(luma), c, amount);
}
vec3 toneCurve(vec3 c) {
    return mix(c, smoothstep(vec3(0.0), vec3(1.0), c), 0.15);
}
void main() {
    vec2 uv = gl_TexCoord[0].xy;
    vec2 offset = texel_size * direction;
    vec3 color = toLinear(texture2D(image, uv).rgb) * weights[0];
    for (int r = 1; r <= radius; r++) {
        float w = weights[r];
        vec2 o = offset * float(r);
        color += toLinear(texture2D(image, uv + o).rgb) * w;
        color += toLinear(texture2D(image, uv - o).rgb) * w;
    }
    if (final_pass == 1) {
        color = saturate(color, 1.20);
        color = toneCurve(color);
    }
    gl_FragColor = vec4(toSrgb(color), 1.0);
}