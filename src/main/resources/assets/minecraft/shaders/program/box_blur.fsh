#version 120

uniform sampler2D DiffuseSampler;

varying vec2 texCoord;
varying vec2 oneTexel;

uniform vec2 BlurDir;
uniform float Radius;

// post/box_blur of 26.4. The targets of 1.7.10 are not smoothed, so every pixel is read instead of every second one.
void main() {
    vec4 blurred = vec4(0.0);
    for (float a = -Radius; a <= Radius; a += 1.0) {
        blurred += texture2D(DiffuseSampler, texCoord + oneTexel * BlurDir * a);
    }
    gl_FragColor = blurred / (Radius * 2.0 + 1.0);
}
