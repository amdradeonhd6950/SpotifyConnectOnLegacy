attribute vec2 aGrid;
varying mediump vec2 vScreen;

void main() {
    vScreen = vec2(aGrid.x * 0.5 + 0.5, aGrid.y);
    gl_Position = vec4(aGrid.x, 1.0 - 2.0 * aGrid.y, 0.0, 1.0);
}
