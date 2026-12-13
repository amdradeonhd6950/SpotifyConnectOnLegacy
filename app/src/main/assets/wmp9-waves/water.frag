precision mediump float;
uniform sampler2D uTexture;
uniform mediump float uEnergy;
varying vec3 vReflection;
varying vec2 vCaustic;
varying vec2 vWater;

void main() {
    float x = vWater.x;
    float y = clamp(vWater.y * 1.21, 0.0, 1.0);
    vec3 farWater = mix(vec3(65.0, 121.0, 202.0), vec3(17.0, 74.0, 153.0), x);
    vec3 middleWater = mix(vec3(71.0, 199.0, 244.0), vec3(10.0, 157.0, 204.0), x);
    vec3 closeWater = mix(vec3(73.0, 255.0, 255.0), vec3(20.0, 218.0, 246.0), x);
    vec3 foam = mix(vec3(116.0, 217.0, 236.0), vec3(81.0, 223.0, 244.0), x);
    vec3 floorColor = mix(farWater, middleWater, smoothstep(0.0, 0.53, y));
    floorColor = mix(floorColor, closeWater, smoothstep(0.24, 0.77, y));
    floorColor = mix(floorColor, foam, smoothstep(0.72, 1.0, y));
    float strength = uEnergy * (0.38 + 0.62 * (1.0 - smoothstep(0.64, 1.0, y)));
    float caustic = texture2D(uTexture, fract(vCaustic)).g;
    float crest = vReflection.y * vReflection.y;
    float light = (0.58 * crest + 1.20 * vReflection.x + caustic * 0.55);
    vec3 reflection = (light - 0.40 + vReflection.z * 0.61) * vec3(53.0, 117.0, 171.0);
    gl_FragColor = vec4((floorColor + strength * reflection) / 255.0, 1.0);
}
