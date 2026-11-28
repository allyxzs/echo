#version 150

// Simple masked multiply overlay for the light framebuffer. Kept as a separate
// pass so the renderer can swap it for a more advanced light accumulation
// shader (additive, per-light) without touching the game render code.
in vec4 v_color;
in vec2 v_texCoords;

uniform sampler2D u_texture;
out vec4 fragColor;

void main() {
    vec4 c = texture(u_texture, v_texCoords) * v_color;
    fragColor = vec4(c.rgb, 1.0);
}
