#version 120
uniform sampler2D textureIn;
uniform float brightness;
void main() {
    vec4 tex = texture2D(textureIn, gl_TexCoord[0].st);
    vec4 base = tex * gl_Color;
    vec3 rgb = base.rgb * brightness * base.a;
    gl_FragColor = vec4(rgb, base.a);
}
