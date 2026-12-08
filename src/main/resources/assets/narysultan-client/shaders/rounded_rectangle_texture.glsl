#version 120
uniform sampler2D texture;
uniform vec2 size;
uniform float radius;
uniform float alpha;
uniform vec4 uvRect;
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
void main() {
    vec2 tex = gl_TexCoord[0].st;
    vec4 smpl = texture2D(texture, tex);
    vec2 localUV = vec2((tex.x - uvRect.x) / (uvRect.z - uvRect.x), (tex.y - uvRect.y) / (uvRect.w - uvRect.y));
    vec2 pixel = localUV * size;
    vec2 centre = size * 0.5;
    float d = sdRoundedBox(centre - pixel, centre - 0.5, radius);
    float aa = 1;
    float rr = 1.0 - smoothstep(0.0, aa, d);
    gl_FragColor = vec4(smpl.rgb, smpl.a * rr * alpha);
}