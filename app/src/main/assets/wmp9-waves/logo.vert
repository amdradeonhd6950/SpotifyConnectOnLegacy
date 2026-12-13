attribute vec2 aGrid;
uniform vec4 uBounds;
varying mediump vec2 vUv;

void main() {
    vUv = vec2(aGrid.x * 0.5 + 0.5, aGrid.y);
    vec2 screen = uBounds.xy + vUv * uBounds.zw;
    gl_Position = vec4(2.0 * screen.x - 1.0, 1.0 - 2.0 * screen.y, 0.0, 1.0);
}
