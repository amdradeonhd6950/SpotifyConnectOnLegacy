'use strict';

const slider = document.getElementById('volume');
const level = document.getElementById('level');
const status = document.getElementById('status');
const key = location.hash.slice(1);
let pending = false;
let adjusting = false;
let queuedLevel;

function showStatus(message) {
    if (status.textContent !== message) status.textContent = message;
}

function showLevel() {
    level.textContent = slider.value + ' / ' + slider.max;
}

async function update(value) {
    if (pending) {
        if (value !== undefined) queuedLevel = value;
        return;
    }
    pending = true;
    const writing = value !== undefined;
    if (writing) slider.disabled = true;
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 5000);

    try {
        const response = await fetch('/api/volume' + (writing ? '/' + value : ''), {
            method: writing ? 'POST' : 'GET',
            headers: { Authorization: 'Bearer ' + key },
            cache: 'no-store',
            signal: controller.signal
        });
        if (!response.ok) {
            slider.disabled = true;
            level.textContent = '—';
            if (response.status === 409) showStatus('Start playing music on the receiver.');
            else if (response.status === 403) showStatus('Open the current link shown by the receiver.');
            else showStatus('Volume is unavailable.');
            return;
        }
        const state = await response.json();
        if (!adjusting && queuedLevel === undefined) {
            slider.min = state.min;
            slider.max = state.max;
            slider.value = state.level;
            showLevel();
        }
        slider.disabled = state.fixed || state.min === state.max;
        showStatus(slider.disabled ? 'This audio output has fixed volume.' : '');
    } catch (error) {
        slider.disabled = true;
        level.textContent = '—';
        showStatus('Receiver unavailable. Check that remote volume is on and both devices are on the same network.');
    } finally {
        clearTimeout(timeout);
        pending = false;
        if (queuedLevel !== undefined) {
            const nextLevel = queuedLevel;
            queuedLevel = undefined;
            update(nextLevel);
        }
    }
}

if (/^[a-f0-9]{32}$/.test(key)) {
    slider.addEventListener('input', () => {
        adjusting = true;
        showLevel();
    });
    slider.addEventListener('change', () => {
        adjusting = false;
        update(slider.value);
    });
    update();
    setInterval(() => {
        if (!document.hidden && !adjusting) update();
    }, 3000);
} else {
    showStatus('Scan the QR code or open the full link shown by the receiver.');
}
