// ECHO 2.1 — light pass fragment shader (GLSL 100).
precision mediump float;

varying vec4 v_color;
varying vec2 v_texCoords;

uniform sampler2D u_texture;

void main() {
    vec4 c = texture2D(u_texture, v_texCoords) * v_color;
    gl_FragColor = vec4(c.rgb, 1.0);
}
