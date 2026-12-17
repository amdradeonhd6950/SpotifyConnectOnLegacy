/* Canvas playback for the pre-Chromium WebView. Uses the same EnergyBliss scene. */
(function (root) {
    "use strict";
    var canvas = document.getElementById("visualizer"), scene, timer, period;
    var level = {freq: [[], []], state: 0}, lastAudio = 0;
    var report = false, since = 0, frames = 0;
    var bins = [], coefficients = [], samples = new Array(512);
    for (var band = 0; band < 18; band++) {
        var first = Math.floor(Math.pow(1.39, band) - 1);
        var end = Math.max(first + 1, Math.floor(Math.pow(1.39, band + 1) - 1));
        bins.push([first, end]);
        coefficients.push(2 * Math.cos(Math.PI * (first + end) / 1024));
        for (var i = first; i < end; i++) level.freq[0][i] = level.freq[1][i] = 0;
    }

    function feed(encoded) {
        if (!scene) return;
        var bytes = root.atob(encoded);
        if (bytes.length !== samples.length * 4) return;
        for (var channel = 0; channel < 2; channel++) {
            for (var n = 0; n < samples.length; n++) {
                var offset = n * 4 + channel * 2;
                samples[n] = ((bytes.charCodeAt(offset) | bytes.charCodeAt(offset + 1) << 8) << 16) >> 16;
            }
            for (var b = 0; b < bins.length; b++) {
                var prev = 0, older = 0, c = coefficients[b];
                for (var j = 0; j < samples.length; j++) {
                    var next = samples[j] + c * prev - older;
                    older = prev;
                    prev = next;
                }
                var magnitude = Math.sqrt(Math.max(0, prev * prev + older * older - c * prev * older));
                var strength = Math.min(255, Math.max(0, 35 * Math.log(1 + magnitude / 8192)));
                for (var k = bins[b][0]; k < bins[b][1]; k++) level.freq[channel][k] = strength;
            }
        }
        lastAudio = Date.now();
    }

    function frame() {
        var now = Date.now();
        level.state = lastAudio && now - lastAudio < 800 ? 2 : 0;
        if (scene.draw(level) && report) {
            frames++;
            if (now - since >= 1000) {
                document.title = "wmp-fps:" + Math.round(frames * 1000 / (now - since)) + ":" + now;
                since = now;
                frames = 0;
            }
        }
        timer = root.setTimeout(frame, Math.max(1, period - (Date.now() - now)));
    }

    function configure(family, preset, w, h, fps, refresh, measure) {
        root.clearTimeout(timer);
        if (!scene) scene = new root.EnergyBliss({canvas: canvas, context: canvas.getContext("2d"), tick: Date.now, width: w, height: h});
        else scene.resize(w, h);
        period = 1000 / Math.max(1, fps);
        report = measure;
        since = Date.now();
        frames = 0;
        frame();
    }

    root.LegacyBliss = { configure: configure, feed: feed, track: function (title, artist, album, cover) {
        if (scene) scene.setTrack(title, artist, album, cover);
    } };
}(window));
