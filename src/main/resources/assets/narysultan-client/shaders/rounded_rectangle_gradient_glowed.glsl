#version 120
uniform vec2 size;
uniform vec3 color0, color1, color2, color3;
uniform vec4 radius;
uniform float alpha, glowRadius;
#define RUNUP 0.7
float softMaxZero(float t, float k) {
    float h = max(k - abs(t), 0.0) / max(k, 1e-6);
    return max(t, 0.0) + 0.25 * k * h * h;
}
float sdRoundedBox(vec2 p, vec2 b, vec4 r) {
    vec2 s = step(vec2(0.0), p);
    float radius = mix(mix(r.w, r.z, s.x), mix(r.y, r.x, s.x), s.y);
    radius = clamp(radius, 0.0, min(b.x, b.y));
    vec2 q = abs(p) - b + radius;
    float kx = min(RUNUP * radius, b.x - radius);
    float ky = min(RUNUP * radius, b.y - radius);
    vec2 m = vec2(softMaxZero(q.x, kx), softMaxZero(q.y, ky));
    return min(max(q.x, q.y), 0.0) + length(m) - radius;
}
vec3 createGradient(vec2 pos) {
    return mix(mix(color0.rgb, color1.rgb, pos.y), mix(color2.rgb, color3.rgb, pos.y), pos.x);
}
float tpdfDither(vec2 pos) {
    float a = fract(52.9829189 * fract(dot(pos, vec2(0.06711056, 0.00583715))));
    float b = fract(52.9829189 * fract(dot(pos + 13.17, vec2(0.06711056, 0.00583715))));
    return (a + b - 1.0) / 255.0;
}
void main() {
    vec2 halfSize = size * 0.5;
    float d = sdRoundedBox(halfSize - gl_TexCoord[0].st * size, halfSize - glowRadius - 0.5, radius);
    float a = (1.0 - smoothstep(-glowRadius, glowRadius, d)) * alpha;
    vec3 color = createGradient(gl_TexCoord[0].st) + vec3(tpdfDither(gl_FragCoord.xy));
    gl_FragColor = vec4(color, a);
}