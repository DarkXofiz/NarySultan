#version 120
uniform sampler2D blurredTexture;
uniform vec2 resolution, size;
uniform vec4 round;
uniform float alpha;
uniform vec4 color;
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
void main() {
    vec2 rectHalf = size * 0.5;
    vec2 pos = gl_FragCoord.xy;
    vec2 blurredPos = pos / resolution;
    vec3 blurredColor = mix(texture2D(blurredTexture, blurredPos).rgb, color.rgb, color.a);
    float d = sdRoundedBox(rectHalf - (gl_TexCoord[0].st * size), rectHalf - 0.5, round);
    float aa = 1;
    float rr = 1.0 - smoothstep(0.0, aa, d);
    gl_FragColor = vec4(blurredColor, rr * alpha);
}