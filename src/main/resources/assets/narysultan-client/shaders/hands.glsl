#version 120
uniform sampler2D originalTexture;
uniform sampler2D blurredTexture;
uniform vec4 multiplier;
uniform vec2 viewOffset;
uniform vec2 resolution;
uniform float texture_mix;
varying vec3 vNormal;
void main() {
    vec2 pos = gl_FragCoord.xy + viewOffset;
    vec4 srcColor = texture2D(originalTexture, gl_TexCoord[0].xy);
    float gray = dot(srcColor.rgb, vec3(0.299, 0.587, 0.114));
    vec2 blurredPos = pos / resolution;
    pos.y = resolution.y - pos.y;
    gl_FragColor = vec4(mix(texture2D(blurredTexture, blurredPos - vec2(abs(vNormal.x), abs(vNormal.y))).rgb, vec3(gray), texture_mix), srcColor.a) * multiplier;
}