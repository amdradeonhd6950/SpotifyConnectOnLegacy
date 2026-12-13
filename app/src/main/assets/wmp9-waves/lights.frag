precision mediump float;
uniform sampler2D uTexture;
varying vec2 vScreen;

// Positions and colors measured from the original Direct3D 8 preset.
void main() {
    float x = vScreen.x;
    float y = vScreen.y;
    float upper = mix(0.270, 0.338, min(x / 0.35, 1.0))
        - 0.081 * max((x - 0.35) / 0.65, 0.0);
    float lower = mix(0.425, 0.500, min(x / 0.53, 1.0))
        - 0.068 * max((x - 0.53) / 0.47, 0.0);
    vec3 sky = vec3(130.0, 176.0, 230.0) - min(y, upper) * vec3(130.0, 103.0, 83.0);
    vec3 farBank = vec3(74.0, 136.0, 193.0)
        + max(y - upper, 0.0) * vec3(88.0, 56.0, 35.0);
    vec3 nearBank = vec3(74.0, 136.0, 193.0)
        + max(y - lower, 0.0) * vec3(104.0, 65.0, 38.0);
    vec3 color = mix(sky, farBank, smoothstep(upper - 0.001, upper + 0.001, y));
    color = mix(color, nearBank, smoothstep(lower - 0.001, lower + 0.001, y));
    vec3 horizon = mix(vec3(64.0, 107.0, 180.0), vec3(18.0, 75.0, 153.0), x);
    color = mix(color, horizon, smoothstep(0.616, 0.670, y));

    if (x >= 0.489 && x < 0.974 && y >= 0.464 && y < 0.625) {
        float px = (x - 0.489) * 29.0 / 0.485;
        float py = (0.617 - y) * 59.0;
        float slot = floor(px);
        float row = floor(py);
        float level = texture2D(uTexture, vec2((slot + 0.5) / 32.0, 0.5)).r * 9.0;
        float column = min(fract(px), 1.0 - fract(px));
        float division = abs(fract((x - 0.516) * 17.0 + 0.5) - 0.5);
        if (x > 0.507 && x < 0.938 && division < 0.024) color += vec3(7.0, 9.0, 10.0);
        if (py >= 0.0 && column > 0.19 && fract(py) < 0.72 && row < ceil(level)) {
            float brightness = clamp(level - row, 0.0, 1.0);
            vec3 cell = mix(vec3(134.0, 196.0, 232.0), vec3(255.0, 255.0, 0.0),
                (1.0 - smoothstep(0.0, 2.0, row)));
            color = mix(color, cell, brightness);
        }
    }
    gl_FragColor = vec4(color / 255.0, 1.0);
}
