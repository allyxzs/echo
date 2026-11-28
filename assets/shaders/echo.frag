// ECHO 2.1 — echo reveal shader (GLSL 100). Reserved for the post-pass;
// the current renderer implements reveal per-tile on CPU (see EchoVision),
// which keeps pixel-art crispness and runs on integrated GPUs.
precision mediump float;

varying vec4 v_color;
varying vec2 v_texCoords;

uniform sampler2D u_texture;
uniform vec2 u_playerPos;      // virtual-space player pos
uniform float u_echoRadius;    // current strongest pulse radius
uniform float u_memory;        // 0..1 global memory strength
uniform vec2 u_resolution;     // virtual resolution (320x180)

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

void main() {
    vec4 tex = texture2D(u_texture, v_texCoords) * v_color;

    vec2 worldPos = v_texCoords * u_resolution;
    float dist = length(worldPos - u_playerPos);

    float reveal = clamp(1.0 - dist / max(u_echoRadius, 1.0), 0.0, 1.0);
    reveal = pow(reveal, 1.6);

    float memory = clamp(u_memory * (1.0 - dist / (u_echoRadius * 1.4 + 1.0)), 0.0, 1.0);
    float interference = (hash(floor(worldPos * 0.6)) - 0.5) * 0.12 * (1.0 - reveal);

    float lit = max(0.03 + reveal + memory * 0.35 + interference, 0.0);
    vec3 col = mix(vec3(0.02, 0.03, 0.05), tex.rgb, clamp(lit, 0.0, 1.0));

    // cyan tint on the wavefront
    col += vec3(0.39, 0.96, 0.9) * reveal * 0.25;

    gl_FragColor = vec4(col, tex.a);
}
