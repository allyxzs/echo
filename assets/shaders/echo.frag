#version 150

in vec4 v_color;
in vec2 v_texCoords;

uniform sampler2D u_texture;
uniform vec2 u_playerPos;
uniform float u_ambient;
uniform vec4 u_echoColor;
uniform float u_echoRadius;
uniform float u_memory;
uniform vec2 u_resolution;

out vec4 fragColor;

// Simple value noise for visual interference
float hash(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }

void main() {
    vec4 tex = texture(u_texture, v_texCoords) * v_color;

    // World-space distance from player to fragment (pixel-art virtual space).
    vec2 worldPos = v_texCoords * u_resolution;
    float dist = length(worldPos - u_playerPos);

    // Ambient very low visibility, reveal grows with pulse radius, then decays
    // into a dimmer, noisier "memory" band.
    float reveal = clamp(1.0 - dist / max(u_echoRadius, 1.0), 0.0, 1.0);
    reveal = pow(reveal, 1.6);

    float memory = clamp(u_memory * (1.0 - dist / (u_echoRadius * 1.4 + 1.0)), 0.0, 1.0);
    float interference = (hash(floor(worldPos * 0.6)) - 0.5) * 0.12 * (1.0 - reveal);

    float lit = max(u_ambient + reveal + memory * 0.35 + interference, 0.0);
    vec3 col = mix(vec3(0.02, 0.03, 0.05), tex.rgb, clamp(lit, 0.0, 1.0));

    // Tint revealed surfaces with the pulse color.
    col += u_echoColor.rgb * reveal * 0.35 * u_echoColor.a;

    fragColor = vec4(col, tex.a);
}
