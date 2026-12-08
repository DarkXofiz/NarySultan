#version 120
uniform sampler2D blurredTexture;
uniform vec2 resolution, size;
uniform vec4 round;
uniform float alpha;
uniform vec4 color;
uniform vec4 borderColor;
uniform float border;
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
    vec3 baseColor = mix(texture2D(blurredTexture, blurredPos).rgb, color.rgb, color.a);
    float d = sdRoundedBox(rectHalf - gl_TexCoord[0].st * size, rectHalf - 0.5, round);
    float aa = 1;
    float fillAlpha = 1.0 - smoothstep(0.0, aa, d);
    float borderAlpha = smoothstep(0, aa, d + border);
    vec4 fillColor = vec4(baseColor.rgb, alpha);
    vec4 strokeColor = vec4(borderColor.rgb, borderColor.a * borderAlpha);
    fillColor.rgb *= fillColor.a;
    strokeColor.rgb *= strokeColor.a;
    vec4 c = strokeColor + fillColor * (1 - strokeColor.a);
    c.rgb /= c.a;
    c.a *= fillAlpha;
    gl_FragColor = c;
}