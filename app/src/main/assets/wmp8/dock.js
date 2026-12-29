/* Shared audio and effect logic for WMP 8 in QuickJS and Energy Bliss in WebView. */
(function (root) {
    "use strict";

    var core = root.Wmp8Engine;
    if (!core) return;
    var families = [core.Bars, core.Spikes, root.Wmp8DotPlane, core.Ambience,
        core.Battery, core.Plenoptic, root.EnergyBliss];
    var canvas = root.document && root.document.getElementById("visualizer");
    var context = canvas && (canvas.getContext("2d", { alpha: false }) || canvas.getContext("2d"));
    var requestAnimationFrame = root.requestAnimationFrame || root.webkitRequestAnimationFrame;
    var pcm = new Int16Array(4096);
    var analyzer = new core.WmpAnalyzer(44100, 2, "wmp7");
    // The bundled effects only read the waveform and the ordinary spectrum.
    analyzer.fixedStep = function () {};
    var level = { freq: analyzer.freq, wave: analyzer.wave, state: 0, timeStamp: 0 };
    var engine = null;
    var plenopticMotion = null;
    var selectedFamily = -1;
    var selectedPreset = -1;
    var barsIdlePresented = false;
    var renderWidth = 0;
    var renderHeight = 0;
    var viewportAspect = 1;
    var image = null;
    var packedImage = null;
    var littleEndian = new Uint8Array(new Uint16Array([1]).buffer)[0] === 1;
    var lastAudio = -1;
    var idleUntil = 0;
    var timeOrigin = Date.now();
    var refreshPeriod = 1000 / 60;
    var minimumDivisor = 2;
    var maximumDivisor = 6;
    var divisor = minimumDivisor;
    var slowFrames = 0;
    var headroomFrames = 0;
    var scheduled = false;
    var nextFrame = 0;
    var pendingAudio = null;
    var reportFps = false;
    var reportStart = 0;
    var reportFrames = 0;

    function clock() {
        return root.performance && root.performance.now ? root.performance.now() : Date.now();
    }

    function PlenopticMotion() {
        this.time = 0;
        this.lastFrame = -1;
        this.energy = 0;
        this.pulse = 0;
        this.gain = 1;
        this.waveLevel = {
            freq: level.freq,
            wave: [new Uint8Array(level.wave[0].length), new Uint8Array(level.wave[1].length)],
            state: 2,
            timeStamp: 0
        };
    }

    PlenopticMotion.prototype.processPcm = function(samples) {
        var power = 0, peak = 0;
        for (var i = 0; i < samples.length; i++) {
            var sample = samples[i];
            power += sample * sample;
            peak = Math.max(peak, Math.abs(sample));
        }
        var rms = Math.sqrt(power / samples.length) / 32768;
        var rise = Math.max(0, rms - this.energy);
        this.energy += (rms - this.energy) * (rise > 0 ? .48 : .18);
        this.pulse = Math.max(this.pulse, Math.min(1, rise * 6));

        // Lift quiet input while leaving enough headroom for loud transients.
        var wanted = 1.18 + 4.2 / (1 + 18 * this.energy);
        this.gain += (wanted - this.gain) * (wanted > this.gain ? .35 : .65);
        var gain = Math.min(this.gain, 32767 / Math.max(1, peak));
        if (gain <= 1) return;
        for (var j = 0; j < samples.length; j++) samples[j] *= gain;
    };

    PlenopticMotion.prototype.advance = function(tick, playing, fountain) {
        if (!playing) {
            this.lastFrame = -1;
            this.energy = this.pulse = 0;
            this.gain = 1;
            return;
        }
        var elapsed = this.lastFrame < 0 ? refreshPeriod * divisor : Math.max(0, tick - this.lastFrame);
        this.lastFrame = tick;
        // Keep Fountain's particle trails populated while making bursts travel faster.
        var speed = fountain
            ? 1.25 + Math.min(.55, this.energy * 2.5) + .38 * this.pulse
            : 1.55 + Math.min(.75, this.energy * 3) + .55 * this.pulse;
        // Advance the existing simulation once per render and bound steps after stalls.
        this.time += Math.min(90, elapsed * speed);
        this.pulse *= Math.max(0, 1 - elapsed / 230);
    };

    PlenopticMotion.prototype.scrollWave = function() {
        var left = level.wave[0], right = level.wave[1];
        var output = this.waveLevel.wave;
        var phase = Math.floor(this.time * .32) % left.length;
        for (var i = 0; i < left.length; i++) {
            var index = i + phase;
            if (index >= left.length) index -= left.length;
            output[0][i] = left[index];
            output[1][i] = right[index];
        }
        this.waveLevel.timeStamp = level.timeStamp;
        return this.waveLevel;
    };

    function configure(family, preset, width, height, fps, refresh, showFps, viewWidth, viewHeight) {
        var renderer = families[family];
        if (!renderer) return;
        viewportAspect = viewWidth > 0 && viewHeight > 0 ? viewWidth / viewHeight : width / height;
        // Battery's built-in 3D projection expects a square or landscape surface.
        if (renderer === core.Battery && height > width) height = width;
        var hz = Math.max(24, Math.min(240, Number(refresh) || 60));
        var step = Math.max(1, Math.ceil((hz - .15) / Math.max(1, fps)));
        if (step !== minimumDivisor || Math.abs(1000 / hz - refreshPeriod) > .1
                || family !== selectedFamily || preset !== selectedPreset) {
            refreshPeriod = 1000 / hz;
            minimumDivisor = divisor = step;
            maximumDivisor = Math.max(step, Math.floor(hz / 12));
            slowFrames = headroomFrames = 0;
            nextFrame = 0;
        }
        if (reportFps !== showFps) {
            reportStart = clock();
            reportFrames = 0;
        }
        reportFps = showFps;
        if (family !== selectedFamily || preset !== selectedPreset) {
            core.A.srand(Date.now() | 0);
            var config = { width: width, height: height, preset: preset, channels: 2, version: 8 };
            if (renderer === root.EnergyBliss || families[selectedFamily] === root.EnergyBliss) {
                image = packedImage = null;
            }
            if (renderer === root.EnergyBliss) {
                config.canvas = canvas;
                config.context = context;
                config.tick = clock;
            }
            plenopticMotion = renderer === core.Plenoptic ? new PlenopticMotion() : null;
            if (plenopticMotion) {
                var motion = plenopticMotion;
                config.tick = function () { return motion.time; };
            }
            engine = new renderer(config);
            selectedFamily = family;
            selectedPreset = preset;
        } else if (width !== renderWidth || height !== renderHeight) {
            engine.resize(width, height);
        }
        renderWidth = width;
        renderHeight = height;
        if (!canvas) return;
        layoutCanvas();
        barsIdlePresented = false;
        idleUntil = Date.now() + 800;
        scheduleFrame(0);
    }

    function feed(encoded) {
        pendingAudio = encoded;
        lastAudio = Date.now();
        idleUntil = lastAudio + 800;
        scheduleFrame(0);
    }

    function analyzeAudio() {
        if (pendingAudio === null) return;
        var bytes = canvas ? root.atob(pendingAudio) : pendingAudio;
        pendingAudio = null;
        if (bytes.length !== pcm.length * 2) return;
        level.timeStamp = (lastAudio - timeOrigin + 1) * 10000;
        if (families[selectedFamily] === core.Bars && engine.displayMode >= 3) {
            // Scope and Dots read the waveform only. It is the high PCM byte biased by 128.
            var left = level.wave[0], right = level.wave[1];
            for (var sample = 0; sample < left.length; sample++) {
                left[sample] = (bytes.charCodeAt(sample * 4 + 1) & 255) ^ 128;
                right[sample] = (bytes.charCodeAt(sample * 4 + 3) & 255) ^ 128;
            }
            return;
        }
        // Every feed is one complete FFT window. Populate the analyzer directly:
        // no overlap history, clearing, or partial next window is needed.
        var leftHistory = analyzer.hist[0], rightHistory = analyzer.hist[1];
        var leftWave = analyzer.wb[0], rightWave = analyzer.wb[1];
        var waveLength = level.wave[0].length;
        for (var frame = 0; frame < leftHistory.length; frame++) {
            var p = frame * 4;
            var l = ((bytes.charCodeAt(p) & 255) | (bytes.charCodeAt(p + 1) & 255) << 8) << 16 >> 16;
            var r = ((bytes.charCodeAt(p + 2) & 255) | (bytes.charCodeAt(p + 3) & 255) << 8) << 16 >> 16;
            if (plenopticMotion) {
                pcm[2 * frame] = l;
                pcm[2 * frame + 1] = r;
            }
            leftHistory[frame] = l;
            rightHistory[frame] = r;
            if (frame < waveLength) {
                leftWave[frame] = (l >> 8) + 128;
                rightWave[frame] = (r >> 8) + 128;
            }
        }
        if (plenopticMotion) plenopticMotion.processPcm(pcm);
        analyzer.clock = level.timeStamp;
        analyzer.snapshot();
    }

    function scheduleFrame(delay) {
        if (scheduled) return;
        scheduled = true;
        if (requestAnimationFrame) {
            if (delay <= refreshPeriod) requestVsync();
            else root.setTimeout(requestVsync, delay - refreshPeriod * .65);
        } else {
            root.setTimeout(drawFrame, Math.max(1, Math.ceil(delay)));
        }
    }

    function requestVsync() {
        requestAnimationFrame.call(root, drawFrame);
    }

    function adapt(work, late) {
        var interval = refreshPeriod * divisor;
        if (work > interval * .82 || late > Math.max(refreshPeriod * .75, interval * .35)) {
            slowFrames++;
            headroomFrames = 0;
            if (slowFrames >= 3 && divisor < maximumDivisor) {
                divisor = Math.min(maximumDivisor,
                    Math.max(divisor + 1, Math.ceil(work / (refreshPeriod * .82))));
                slowFrames = 0;
                return true;
            }
        } else {
            slowFrames = Math.max(0, slowFrames - 1);
            var faster = refreshPeriod * (divisor - 1);
            if (divisor > minimumDivisor && late < refreshPeriod * .35 && work < faster * .60) {
                if (++headroomFrames >= 90) {
                    divisor--;
                    slowFrames = headroomFrames = 0;
                    return true;
                }
            } else headroomFrames = 0;
        }
        return false;
    }

    function prepareLevel(tick, playing) {
        level.state = playing ? 2 : 0;
        if (playing) {
            analyzeAudio();
            barsIdlePresented = false;
        }
        var renderLevel = level;
        if (plenopticMotion) {
            var scene = engine.dll || engine.current + 1;
            plenopticMotion.advance(tick, playing, scene === 5);
            // Smokey Circles and Smokey Lines use the waveform to shape their trails.
            if (playing && (scene === 1 || scene === 2)) renderLevel = plenopticMotion.scrollWave();
        }
        return renderLevel;
    }

    function advanceRandom(playing) {
        if (plenopticMotion && playing && selectedPreset === 0) {
            // Random keeps its built-in scene selection and cycles more often at the faster clock.
            engine.countdown = Math.min(engine.countdown, 45);
        }
    }

    function drawFrame(vsyncTime) {
        scheduled = false;
        if (!engine || !context) return;
        var now = clock();
        var hasVsync = typeof vsyncTime === "number" && Math.abs(now - vsyncTime) < 250;
        var tick = hasVsync ? vsyncTime : now;
        var wall = Date.now();
        var playing = lastAudio >= 0 && wall - lastAudio < 210;
        if (playing && nextFrame > tick + 2) {
            scheduleFrame(Math.max(0, nextFrame - now));
            return;
        }

        var due = nextFrame || tick;
        var bars = families[selectedFamily] === core.Bars;
        var renderLevel = prepareLevel(tick, playing);
        // Keep the last Bars texture while waiting for new samples. Clear only once on pause.
        var held = bars && (playing ? engine.lastTimeStamp === level.timeStamp : barsIdlePresented);
        var updated = !held && (families[selectedFamily] === root.EnergyBliss ? engine.draw(renderLevel)
            : present(engine.render(renderLevel), bars || families[selectedFamily] === root.Wmp8DotPlane));
        if (updated) {
            if (reportFps) reportFrames++;
            barsIdlePresented = bars && !playing;
        }
        advanceRandom(playing);
        var finished = clock();
        if (reportFps && finished - reportStart >= 1000) {
            document.title = "wmp-fps:" + Math.round(reportFrames * 1000 / (finished - reportStart))
                + ":" + Math.round(finished);
            reportStart = finished;
            reportFrames = 0;
        }

        if (!playing) {
            nextFrame = 0;
            if (wall < idleUntil) scheduleFrame(105);
            return;
        }
        var changed = !held && adapt(finished - now, Math.max(0, now - due));
        var interval = refreshPeriod * divisor;
        // Anchor to the last display tick to avoid drift from the nominal refresh rate.
        // Without VSYNC timestamps, skip missed timer slots without queueing catch-up work.
        nextFrame = hasVsync || changed ? tick + interval
            : due + interval * (1 + Math.floor(Math.max(0, tick - due) / interval));
        scheduleFrame(Math.max(0, nextFrame - finished));
    }

    function layoutCanvas() {
        var renderer = families[selectedFamily];
        var aspect = canvas.width / canvas.height;
        var preserve = renderer === core.Plenoptic || renderer === core.Battery;
        // Battery adapts to landscape directly; only its square portrait stage needs fitting.
        var width = preserve ? Math.min(100, 100 * aspect / viewportAspect) : 100;
        var height = preserve ? Math.min(100, 100 * viewportAspect / aspect) : 100;
        canvas.style.width = width + "%";
        canvas.style.height = height + "%";
        canvas.style.left = (100 - width) / 2 + "%";
        canvas.style.top = (100 - height) / 2 + "%";
    }

    function present(surface, sparse) {
        if (!surface || surface.w <= 0 || surface.h <= 0) return false;
        var resized = !image || surface.w !== image.width || surface.h !== image.height;
        if (resized) {
            canvas.width = surface.w;
            canvas.height = surface.h;
            layoutCanvas();
            image = context.createImageData(surface.w, surface.h);
            packedImage = littleEndian && image.data.buffer ? new Uint32Array(image.data.buffer) : null;
            if (!packedImage) {
                for (var i = 3; i < image.data.length; i += 4) image.data[i] = 255;
            }
        }
        var pixels = surface.px;
        if (packedImage && sparse && !resized) {
            var first = pixels.length, last = -1;
            for (var i = 0; i < pixels.length; i++) {
                var color = pixels[i];
                var rgba = (0xff000000 | ((color & 255) << 16)
                    | (color & 0xff00) | ((color >>> 16) & 255)) >>> 0;
                if (packedImage[i] !== rgba) {
                    packedImage[i] = rgba;
                    if (i < first) first = i;
                    last = i;
                }
            }
            if (last < 0) return false;
            var top = (first / surface.w) | 0;
            var bottom = (last / surface.w) | 0;
            context.putImageData(image, 0, 0, 0, top, surface.w, bottom - top + 1);
            return true;
        }
        if (packedImage) {
            for (var p = 0; p < pixels.length; p++) {
                var rgb = pixels[p];
                packedImage[p] = 0xff000000 | ((rgb & 255) << 16) | (rgb & 0xff00) | ((rgb >>> 16) & 255);
            }
        } else {
            for (var j = 0; j < pixels.length; j++) {
                var color = pixels[j];
                image.data[j * 4] = (color >>> 16) & 255;
                image.data[j * 4 + 1] = (color >>> 8) & 255;
                image.data[j * 4 + 2] = color & 255;
            }
        }
        context.putImageData(image, 0, 0);
        return true;
    }

    function track(title, artist, album, cover) {
        if (engine && families[selectedFamily] === root.EnergyBliss) {
            engine.setTrack(title, artist, album, cover);
            scheduleFrame(0);
        }
    }

    root.Wmp8Dock = { configure: configure, feed: feed, track: track };

    if (!canvas) {
        // QuickJS Java transports strings. Two 12-bit code units carry every RGB bit
        // without NULs or surrogate pairs. Limit apply() to a small, fixed stack frame.
        var words = new Uint16Array(512);
        root.Wmp8Native = {
            start: function (family, preset, width, height, fps, refresh) {
                configure(family, preset, width, height, fps, refresh, false, width, height);
            },
            frame: function (samples, tick) {
                pendingAudio = samples;
                lastAudio = timeOrigin + tick;
                var playing = samples.length !== 0;
                var surface = engine.render(prepareLevel(tick, playing));
                advanceRandom(playing);
                var result = "";
                var pixels = surface.px;
                // Literal words are in 0x1000..0x1fff. A higher word prefixes a run
                // of identical pixels, so flat backgrounds need only three words.
                var n = 0;
                for (var i = 0; i < pixels.length;) {
                    var rgb = pixels[i++];
                    var start = i;
                    while (i < pixels.length && pixels[i] === rgb && i - start < 4094) i++;
                    if (i > start) words[n++] = 8192 + i - start + 1;
                    words[n++] = 4096 | ((rgb >>> 12) & 4095);
                    words[n++] = 4096 | (rgb & 4095);
                    if (n > 509) {
                        result += String.fromCharCode.apply(null, words.subarray(0, n));
                        n = 0;
                    }
                }
                if (n) result += String.fromCharCode.apply(null, words.subarray(0, n));
                return result;
            }
        };
    }
}(window));
