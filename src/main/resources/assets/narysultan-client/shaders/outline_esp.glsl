#version 120
uniform sampler2D texture;
uniform vec2 texelSize;
uniform vec4 color;
void main() {
    vec4 center = texture2D(texture, gl_TexCoord[0].xy);
    if (center.a != 0) discard;
    float alpha = 0;
    for (float x = -1; x <= 1; x++) {
        for (float y = -1; y <= 1; y++) {
            vec4 curColor = texture2D(texture, gl_TexCoord[0].xy + vec2(texelSize.x * x, texelSize.y * y));
            if (curColor.a != 0) {
                alpha += max(0, (x * x + y * y) / 3);
            }
        }
    }
    gl_FragColor = vec4(color.rgb, color.a * alpha);
}