#version 120
uniform vec2 u_size;
uniform float u_radius;
uniform float u_border_size;
uniform float u_alpha;
uniform vec3 u_color_1, u_color_2, u_color_3, u_color_4;
#define RUNUP 0.7
float softMaxZero(float t, float k) {
    float h = max(k - abs(t), 0.0) / max(k, 1e-6);
    return max(t, 0.0) + 0.25 * k * h * h;
}
float sdRoundedBox(vec2 p, vec2 b, float r) {
    float rad = clamp(r, 0.0, min(b.x, b.y));
    vec2 q = abs(p) - b + rad;
    float kx = min(RUNUP * rad, b.x - rad);
    float ky = min(RUNUP * rad, b.y - rad);
    vec2 m = vec2(softMaxZero(q.x, kx), softMaxZero(q.y, ky));
    return min(max(q.x, q.y), 0.0) + length(m) - rad;
}
float tpdfDither(vec2 pos) {
    float a = fract(52.9829189 * fract(dot(pos, vec2(0.06711056, 0.00583715))));
    float b = fract(52.9829189 * fract(dot(pos + 13.17, vec2(0.06711056, 0.00583715))));
    return (a + b - 1.0) / 255.0;
}
void main(void) {
    vec2 tex = gl_TexCoord[0].st;
    vec3 color = mix(mix(u_color_1.rgb, u_color_2.rgb, tex.y), mix(u_color_3.rgb, u_color_4.rgb, tex.y), tex.x);
    color += vec3(tpdfDither(gl_FragCoord.xy));
    vec2 halfSize = u_size * 0.5;
    float d = sdRoundedBox(halfSize - tex * u_size, halfSize - 0.5, u_radius);
    float aa = 1;
    float outer = 1.0 - smoothstep(0.0, aa, d);
    float inner = 1.0 - smoothstep(0.0, aa, d + u_border_size);
    gl_FragColor = vec4(color.rgb, u_alpha * (outer - inner));
}