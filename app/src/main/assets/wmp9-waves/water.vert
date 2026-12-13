attribute vec2 aGrid;
uniform float uAspect;
uniform float uTime;
uniform mediump float uEnergy;
varying mediump vec3 vReflection;
varying mediump vec2 vCaustic;
varying mediump vec2 vWater;

void main() {
    float depth = 1.0 / (0.042 + aGrid.y * 1.92);
    float x = aGrid.x * uAspect * (1.40 + 0.29 * depth);
    float distance = 3.5 * log2(1.0 + 1.9 * depth);
    float phase = 2.6 * distance + 3.95 * x - uTime * 2.4;
    float crossing = 3.42 * distance - 4.23 * x - uTime * 1.76;
    float ripple = 6.05 * distance + 5.08 * x - uTime * 3.25;
    float gain = uEnergy * smoothstep(0.0, 0.15, aGrid.y);
    vec3 amplitude = vec3(0.073, 0.031, 0.011) * gain;
    float height = dot(sin(vec3(phase, crossing, ripple)), amplitude);
    vec3 slope = cos(vec3(phase, crossing, ripple)) * amplitude;
    float dx = dot(slope, vec3(3.95, -4.23, 5.08));
    float dz = dot(slope, vec3(2.6, 3.42, 6.05));
    vec3 normal = normalize(vec3(-dx, 1.0, -dz));
    vec3 view = normalize(vec3(-x, 1.18 - height, -depth));
    vec3 reflection = reflect(-view, normal);
    float glaze = pow(max(0.0, dot(reflection, vec3(-0.38, 0.58, 0.72))), 11.0);
    float caustic = 0.5 + 0.5 * cos(phase + 1.6 * sin(crossing));
    vReflection = vec3(glaze, caustic, dz);
    vCaustic = vec2(x * 0.81 + dx * 0.7, distance * 0.82 + dz * 0.69);
    vWater = vec2(aGrid.x * 0.5 + 0.5, aGrid.y);

    float screenY = 0.655 + 0.416 * aGrid.y;
    float projectedHeight = 0.18 * height * (0.23 + 0.77 * aGrid.y);
    // Clip-space Z retains the depth order where two displaced wave crests overlap.
    gl_Position = vec4(aGrid.x * depth, (1.0 - 2.0 * screenY + projectedHeight) * depth,
        1.0236 * depth - 0.6071, depth);
}
