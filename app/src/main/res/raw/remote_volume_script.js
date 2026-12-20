'use strict';

const slider = document.getElementById('volume');
const level = document.getElementById('level');
const status = document.getElementById('status');
const connect = document.getElementById('connect');
const storageKey = 'spotify-legacy-remote-volume';
let key = savedKey();
let pairingKey;
let pairingDeadline = 0;
let pairingInProgress = false;
let pending = false;
let adjusting = false;
let queuedLevel;

function savedKey() {
    try {
        const saved = localStorage.getItem(storageKey);
        if (/^[a-f0-9]{32}$/.test(saved)) return saved;
    } catch (error) {
        // Pairing still works while this page stays open when storage is unavailable.
    }
    return null;
}

function rememberKey() {
    try {
        if (key) localStorage.setItem(storageKey, key);
        else localStorage.removeItem(storageKey);
    } catch (error) {
        // The current page can keep using its key in memory.
    }
}

function showStatus(message) {
    if (status.textContent !== message) status.textContent = message;
}

function showLevel() {
    level.textContent = slider.value + ' / ' + slider.max;
}

async function request(path, credential, method) {
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 5000);
    try {
        const response = await fetch(path, {
            method: method,
            headers: { Authorization: 'Bearer ' + credential },
            cache: 'no-store',
            signal: controller.signal
        });
        const type = response.headers.get('Content-Type');
        const data = type && type.startsWith('application/json') ? await response.json() : null;
        return { status: response.status, data: data };
    } finally {
        clearTimeout(timeout);
    }
}

function showConnect(message) {
    slider.disabled = true;
    level.textContent = '—';
    connect.hidden = false;
    showStatus(message);
}

async function pair(start) {
    if (pairingInProgress) return;
    pairingInProgress = true;
    connect.disabled = true;
    try {
        if (start && !pairingKey) {
            const bytes = crypto.getRandomValues(new Uint8Array(16));
            pairingKey = Array.from(bytes, byte => byte.toString(16).padStart(2, '0')).join('');
            pairingDeadline = Date.now() + 65000;
        }
        const response = await request('/api/pair', pairingKey, start ? 'POST' : 'GET');
        if (response.status === 202) {
            connect.hidden = true;
            showStatus('Approve the request on the receiver. Confirm code: ' + response.data.code);
            return;
        }
        if (response.status === 200) {
            key = pairingKey;
            rememberKey();
            connect.hidden = true;
            update();
        } else if (response.status === 409) {
            showConnect('The receiver is reviewing another request. Try again shortly.');
        } else {
            showConnect('The request expired or was declined. Select Connect to try again.');
        }
        pairingKey = null;
    } catch (error) {
        if (Date.now() >= pairingDeadline) pairingKey = null;
        showConnect('Could not connect. Check that remote volume is on and both devices are on the same network.');
    } finally {
        pairingInProgress = false;
        connect.disabled = false;
    }
}

async function update(value) {
    if (!key) return;
    if (pending) {
        if (value !== undefined) queuedLevel = value;
        return;
    }
    pending = true;
    const writing = value !== undefined;
    if (writing) slider.disabled = true;

    try {
        const response = await request('/api/volume' + (writing ? '/' + value : ''),
            key, writing ? 'POST' : 'GET');
        if (response.status !== 200) {
            slider.disabled = true;
            level.textContent = '—';
            if (response.status === 409) showStatus('Start playing music on the receiver.');
            else if (response.status === 403) {
                key = null;
                rememberKey();
                showConnect('Select Connect and approve this browser on the receiver.');
            } else showStatus('Volume is unavailable.');
            return;
        }
        const state = response.data;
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
        pending = false;
        if (queuedLevel !== undefined) {
            const nextLevel = queuedLevel;
            queuedLevel = undefined;
            update(nextLevel);
        }
    }
}

connect.addEventListener('click', () => pair(true));
slider.addEventListener('input', () => {
    adjusting = true;
    showLevel();
});
slider.addEventListener('change', () => {
    adjusting = false;
    update(slider.value);
});
if (key) update();
else showConnect('Select Connect and approve this browser on the receiver.');

setInterval(() => {
    if (document.hidden) return;
    if (pairingKey) pair(false);
    else if (key && !adjusting) update();
}, 2000);
