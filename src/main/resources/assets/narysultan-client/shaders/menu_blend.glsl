#version 120
uniform sampler2D menuTexture;
uniform sampler2D mainTexture;
uniform float blend;
void main(void) {
    vec4 mainColor = texture2D(mainTexture, gl_TexCoord[0].xy);
    vec4 menuColor = texture2D(menuTexture, gl_TexCoord[0].xy);
    gl_FragColor = mix(mainColor, menuColor, blend);
}