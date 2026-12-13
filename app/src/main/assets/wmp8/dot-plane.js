/* Standalone Dot Plane from wmpui.dll 8.00.00.4487. The engine's Battery
 * CDotPlane shares its 50x50 spectrum history, camera and x87 transforms.
 * GetPresetCount (0x5960b60d), colors (0x596096ef) and the independent
 * non-indexed dot projection (0x59609218) come from the supplied DLL.
 */
(function (root) {
    "use strict";

    var engine = root.Wmp8Engine;
    if (!engine) return;
    var F = Math.fround;
    var SIDE = 50;

    function rgb(bgr) {
        return ((bgr & 255) << 16) | (bgr & 0xff00) | ((bgr >>> 16) & 255);
    }

    function fillRamp(palette, start, end, first, last) {
        for (var i = start; i <= end; i++) {
            var t = (i - start) / (end - start);
            var r = (first & 255) + Math.trunc(((last & 255) - (first & 255)) * t);
            var g = ((first >>> 8) & 255) + Math.trunc((((last >>> 8) & 255) - ((first >>> 8) & 255)) * t);
            var b = (first >>> 16) + Math.trunc(((last >>> 16) - (first >>> 16)) * t);
            palette[i] = rgb((b << 16) | (g << 8) | r);
        }
    }

    function DotPlane(config) {
        this.surface = null;
        this.palette = new Uint32Array(41);
        this.plane = new engine.A.BatteryDraws.CDotPlane();
        this.plane.build = 8;
        this.plane.dbl0 = SIDE;
        this.plane.gravity = F(0.01);
        if (config.preset === 1) {
            this.plane.dbl1 = 1;
            fillRamp(this.palette, 0, 7, 0xf00080, 0xa000a0);
            fillRamp(this.palette, 8, 24, 0xa000a0, 0xa0a000);
            fillRamp(this.palette, 25, 40, 0xa0a000, 0xffffff);
        } else {
            fillRamp(this.palette, 0, 7, 0x0000ff, 0xff00ff);
            fillRamp(this.palette, 8, 17, 0xff00ff, 0xff7070);
            fillRamp(this.palette, 18, 29, 0xff7070, 0xff7000);
            fillRamp(this.palette, 30, 40, 0xff7000, 0xffff00);
        }
        this.resize(config.width, config.height);
    }

    DotPlane.prototype.resize = function (width, height) {
        if (this.surface && this.surface.w === width && this.surface.h === height) return;
        this.surface = { w: width, h: height, px: new Uint32Array(width * height) };
        var p = this.plane;
        // The standalone object keeps its constructor camera on resize.
        p.eye[0] = 64;
        p.eye[1] = 57;
        p.eye[2] = 51.526;
        p.camZ = 0;
        p.translateDirty = true;
        p.matrixDirty = true;
        p.buildCamera(width, height);
    };

    DotPlane.prototype.render = function (level) {
        var s = this.surface;
        s.px.fill(0);
        if (level.state === 0) return s;
        var p = this.plane;
        p.update(level);
        var g = p.grid, m = p.M;
        var side = Math.min(s.w, s.h);
        var offsetX = (s.w - side) >> 1;
        var offsetY = (s.h - side) >> 1;
        for (var i = 0; i < g.length; i += 5) {
            var x = g[i], y = g[i + 1], z = g[i + 2], w = g[i + 3];
            var ow = F(((w * m[15] + x * m[3]) + z * m[11]) + y * m[7]);
            if (ow >= 0) continue;
            var ox = F(((w * m[12] + z * m[8]) + y * m[4]) + x * m[0]);
            var oy = F(((w * m[13] + x * m[1]) + z * m[9]) + y * m[5]);
            var sx = Math.trunc(ox / ow) + offsetX;
            var sy = Math.trunc(oy / ow) + offsetY;
            if (sx >= 0 && sy >= 0 && sx < s.w && sy < s.h) {
                s.px[sy * s.w + sx] = this.palette[Math.max(0, Math.min(40, Math.trunc(y)))];
            }
        }
        return s;
    };

    root.Wmp8DotPlane = DotPlane;
}(window));
