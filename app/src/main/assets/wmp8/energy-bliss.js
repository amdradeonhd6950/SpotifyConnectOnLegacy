/* Energy Bliss draw order and 640 x 480 placement from MediaPlayer_10.dll. */
(function (root) {
    "use strict";

    var ASSET = "file:///android_asset/energy-bliss/";
    var WIDTH = 640;
    var HEIGHT = 480;
    var BANDS_PER_CHANNEL = 18;
    var ROWS = 7;
    var COLUMN_STEP = 16.12;
    var FLOOR = 350;
    var TILE_SIZE = 10;
    var BAND_EDGES = new Array(BANDS_PER_CHANNEL + 1);
    for (var band = 0; band < BAND_EDGES.length; band++) {
        BAND_EDGES[band] = Math.floor(Math.pow(1.39, band) - 1);
    }

    function load(name) {
        var image = new Image();
        image.src = ASSET + name;
        return image;
    }

    function loaded(image) {
        return image && image.complete && image.width > 0;
    }

    function EnergyBliss(config) {
        this.canvas = config.canvas;
        this.context = config.context;
        this.now = config.tick;
        this.sky = load("sky.png");
        this.clouds = [load("cloud1.png"), load("cloud2.png")];
        this.tiles = load("tiles.png");
        this.fallback = load("cover.png");
        this.shadow = load("shadow.png");
        this.cover = null;
        this.coverUrl = "";
        this.track = [];
        this.levels = [];
        this.peaks = [];
        this.peakUntil = [];
        for (var i = 0; i < BANDS_PER_CHANNEL * 2; i++) {
            this.levels[i] = this.peaks[i] = this.peakUntil[i] = 0;
        }
        this.startTime = this.now();
        this.lastTime = this.startTime;
        this.resize(config.width, config.height);
    }

    EnergyBliss.prototype.resize = function(width, height) {
        if (this.canvas.width !== width) this.canvas.width = width;
        if (this.canvas.height !== height) this.canvas.height = height;
    };

    EnergyBliss.prototype.setTrack = function(title, artist, album, coverUrl) {
        this.track = [title, artist, album];
        if (this.coverUrl === coverUrl) return;
        this.coverUrl = coverUrl;
        this.cover = coverUrl ? new Image() : null;
        if (this.cover) this.cover.src = coverUrl;
    };

    EnergyBliss.prototype.drawCloud = function(image, elapsed, index) {
        if (!loaded(image)) return;
        var context = this.context;
        var drift = (elapsed / (index ? 46 : 38)) % 1;
        var envelope = Math.min(1, Math.max(0, elapsed - 1) / (index ? 6 : 5));
        var x = index ? 108 : 34;
        var y = index ? 67 : -93;
        var width = index ? 480 : 515;
        var height = index ? 270 : 315;
        var phase = drift * 2 * Math.PI + index;
        context.save();
        context.globalAlpha = envelope * (index ? .63 : .47);
        context.transform(1, -.13, .39, 1, x + Math.sin(phase) * 52, y + Math.cos(phase) * 38);
        context.drawImage(image, 0, 0, width, height);
        context.restore();
    };

    EnergyBliss.prototype.drawSpectrum = function(level, now, elapsed, spread) {
        if (!loaded(this.tiles)) return;
        var context = this.context;
        for (var channel = 0; channel < 2; channel++) {
            var spectrum = level.freq[channel];
            var origin = channel ? 338.5 : 16;
            for (var band = 0; band < BANDS_PER_CHANNEL; band++) {
                var index = channel * BANDS_PER_CHANNEL + band;
                var first = BAND_EDGES[band];
                var end = Math.max(first + 1, BAND_EDGES[band + 1]);
                var value = 0;
                for (var bin = first; bin < end; bin++) value += spectrum[bin];
                value /= end - first;
                var target = level.state === 2 ? Math.min(ROWS, value * ROWS / 194) : 0;
                var height = this.levels[index];
                height = target >= height ? target : Math.max(target, height - elapsed * .017);
                this.levels[index] = height;
                if (height >= this.peaks[index]) {
                    this.peaks[index] = height;
                    this.peakUntil[index] = now + 270;
                } else if (now >= this.peakUntil[index]) {
                    this.peaks[index] = Math.max(height, this.peaks[index] - elapsed * .011);
                }

                var x = (origin + band * COLUMN_STEP) * spread;
                var rows = Math.round(height);
                for (var row = 0; row < rows; row++) {
                    var sprite = Math.min(6, row);
                    context.drawImage(this.tiles, sprite * TILE_SIZE, 0, TILE_SIZE, TILE_SIZE,
                        x, FLOOR + 81 - row * 12.7, TILE_SIZE, TILE_SIZE);
                    if (row < 3) {
                        context.drawImage(this.tiles, row * TILE_SIZE, TILE_SIZE, TILE_SIZE, 8,
                            x, Math.min(HEIGHT - 8, FLOOR + 97 + row * 12.7), TILE_SIZE, 8);
                    }
                }
                var top = Math.round(this.peaks[index]);
                if (top > rows) {
                    context.drawImage(this.tiles, 7 * TILE_SIZE, 0, TILE_SIZE, TILE_SIZE,
                        x, FLOOR + 81 - (top - 1) * 12.7, TILE_SIZE, TILE_SIZE);
                }
            }
        }
    };

    EnergyBliss.prototype.drawCover = function(elapsed) {
        var context = this.context;
        var cover = loaded(this.cover) ? this.cover : this.fallback;
        if (!loaded(cover)) return;
        var opacity = Math.min(1, Math.max(0, (elapsed - 2.15) / 2.7));
        if (!opacity) return;
        context.save();
        context.globalAlpha = opacity;
        if (loaded(this.shadow)) {
            context.globalAlpha = opacity * .24;
            context.drawImage(this.shadow, 20, 32, 145, 129);
            context.globalAlpha = opacity;
        }
        var scale = Math.min(140 / cover.width, 124 / cover.height);
        var coverWidth = scale * cover.width, coverHeight = scale * cover.height;
        context.drawImage(cover, 22 + (140 - coverWidth) / 2, 34 + (124 - coverHeight) / 2,
            coverWidth, coverHeight);
        var y = 179;
        for (var i = 0; i < this.track.length; i++) {
            if (!this.track[i]) continue;
            context.font = i === 0 ? "bold 17px sans-serif" : "13px sans-serif";
            context.fillStyle = "#eaf6ff";
            context.shadowColor = "#264779";
            context.shadowBlur = 3;
            context.fillText(this.track[i], 24, y, 260);
            y += 18;
        }
        context.restore();
    };

    EnergyBliss.prototype.draw = function(level) {
        if (!loaded(this.sky)) return false;
        var now = this.now();
        var time = (now - this.startTime) / 1000;
        var delta = Math.max(0, Math.min(100, now - this.lastTime));
        this.lastTime = now;
        var context = this.context;
        var width = this.canvas.width, height = this.canvas.height;
        var scale = Math.min(width / WIDTH, height / HEIGHT);
        var floor = height - (HEIGHT - FLOOR) * scale;
        var skyFloor = this.sky.height * FLOOR / HEIGHT;
        context.drawImage(this.sky, 0, 0, this.sky.width, skyFloor, 0, 0, width, floor);
        context.drawImage(this.sky, 0, skyFloor, this.sky.width, this.sky.height - skyFloor,
            0, floor, width, height - floor);

        context.save();
        context.scale(width / WIDTH, floor / FLOOR);
        this.drawCloud(this.clouds[0], time, 0);
        this.drawCloud(this.clouds[1], time, 1);
        context.restore();

        // Scale the artwork and tiles uniformly. Keep the reflections against the bottom edge.
        context.save();
        context.scale(scale, scale);
        this.drawCover(time);
        context.translate(0, height / scale - HEIGHT);
        this.drawSpectrum(level, now - this.startTime, delta, width / (scale * WIDTH));
        context.restore();
        return true;
    };

    root.EnergyBliss = EnergyBliss;
}(window));
