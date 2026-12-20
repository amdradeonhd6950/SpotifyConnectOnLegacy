package com.example.spotifyconnectonlegacy;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.UUID;

final class RemoteVolumeServer {
    interface VolumeControl {
        // A null level reads the current volume. A null response means playback is inactive.
        String volumeState(Integer level);
    }

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final int REQUEST_TIMEOUT_MS = 2500;
    private static final int MAX_REQUEST_BYTES = 8192;
    private final ServerSocket listener;
    private final String authority;
    private final String origin;
    private final String token = UUID.randomUUID().toString().replace("-", "");
    private final byte[] authorization = ("Bearer " + token).getBytes(UTF8);
    private final byte[] page;
    private final byte[] script;
    private final VolumeControl control;
    private Socket activeClient;

    RemoteVolumeServer(InetAddress address, int port, byte[] page, byte[] script,
                       VolumeControl control) throws IOException {
        if (!(address instanceof Inet4Address) || !address.isSiteLocalAddress()) {
            throw new IOException("A private IPv4 address is required");
        }
        this.page = page;
        this.script = script;
        this.control = control;
        listener = new ServerSocket();
        try {
            listener.bind(new InetSocketAddress(address, port), 8);
        } catch (IOException | RuntimeException error) {
            close();
            throw error;
        }
        authority = address.getHostAddress() + ":" + listener.getLocalPort();
        origin = "http://" + authority;
    }

    String url() {
        return origin + "/#" + token;
    }

    boolean matches(InetAddress address, int port) {
        return isOpen() && address.equals(listener.getInetAddress())
                && (port == 0 || listener.getLocalPort() == port);
    }

    boolean isOpen() {
        return !listener.isClosed();
    }

    void start() {
        Thread worker = new Thread(this::serve, "RemoteVolume");
        worker.setDaemon(true);
        worker.start();
    }

    synchronized void close() {
        try { listener.close(); } catch (IOException ignored) { }
        if (activeClient != null) closeClient(activeClient);
    }

    private void serve() {
        try {
            while (isOpen()) {
                Socket client = listener.accept();
                try {
                    synchronized (this) {
                        if (!isOpen()) return;
                        activeClient = client;
                    }
                    if (client.getInetAddress().isSiteLocalAddress()) respond(client);
                } catch (IOException ignored) {
                    // A browser can cancel a request without affecting other connections.
                } finally {
                    closeClient(client);
                    synchronized (this) { activeClient = null; }
                }
            }
        } catch (IOException ignored) {
            // Closing the listener also wakes an idle accept().
        } finally {
            close();
        }
    }

    private static void closeClient(Socket client) {
        try { client.close(); } catch (IOException ignored) { }
    }

    private void respond(Socket client) throws IOException {
        client.setSoTimeout(REQUEST_TIMEOUT_MS);
        RequestReader reader = new RequestReader(new BufferedInputStream(client.getInputStream()));
        String[] request = reader.line().split(" ", -1);
        if (request.length != 3 || !"HTTP/1.1".equals(request[2])) return;

        String host = null;
        String suppliedAuth = null;
        String suppliedOrigin = null;
        String line;
        while (!(line = reader.line()).isEmpty()) {
            int colon = line.indexOf(':');
            if (colon < 1) return;
            String name = line.substring(0, colon);
            String value = line.substring(colon + 1).trim();
            if ("Host".equalsIgnoreCase(name)) {
                if (host != null) return;
                host = value;
            } else if ("Authorization".equalsIgnoreCase(name)) {
                if (suppliedAuth != null) return;
                suppliedAuth = value;
            } else if ("Origin".equalsIgnoreCase(name)) {
                if (suppliedOrigin != null) return;
                suppliedOrigin = value;
            }
        }

        OutputStream out = client.getOutputStream();
        if (!authority.equals(host) || (suppliedOrigin != null && !origin.equals(suppliedOrigin))) {
            send(out, "403 Forbidden", "", null);
            return;
        }
        String path = request[1];
        boolean get = "GET".equals(request[0]);
        if (get && "/".equals(path)) {
            send(out, "200 OK", "text/html; charset=utf-8", page);
        } else if (get && "/volume.js".equals(path)) {
            send(out, "200 OK", "text/javascript; charset=utf-8", script);
        } else if (get && "/api/volume".equals(path)) {
            sendVolume(out, suppliedAuth, null);
        } else if ("POST".equals(request[0]) && path.startsWith("/api/volume/")) {
            String value = path.substring("/api/volume/".length());
            if (!value.matches("[0-9]{1,3}")) {
                send(out, "400 Bad Request", "", null);
                return;
            }
            sendVolume(out, suppliedAuth, Integer.valueOf(value));
        } else {
            send(out, "404 Not Found", "", null);
        }
    }

    private void sendVolume(OutputStream out, String suppliedAuth, Integer level) throws IOException {
        if (suppliedAuth == null || !MessageDigest.isEqual(authorization, suppliedAuth.getBytes(UTF8))) {
            send(out, "403 Forbidden", "", null);
            return;
        }
        String state;
        try {
            synchronized (this) {
                if (!isOpen()) return;
                state = control.volumeState(level);
            }
        } catch (IllegalArgumentException error) {
            send(out, "400 Bad Request", "", null);
            return;
        } catch (RuntimeException error) {
            send(out, "503 Service Unavailable", "", null);
            return;
        }
        if (state == null) {
            send(out, "409 Conflict", "", null);
        } else {
            send(out, "200 OK", "application/json; charset=utf-8", state.getBytes(UTF8));
        }
    }

    private static void send(OutputStream out, String status, String type, byte[] body)
            throws IOException {
        String headers = "HTTP/1.1 " + status + "\r\nConnection: close\r\nCache-Control: no-store\r\n"
                + "Referrer-Policy: no-referrer\r\nX-Content-Type-Options: nosniff\r\n"
                + "Content-Security-Policy: default-src 'none'; script-src 'self'; style-src 'unsafe-inline';"
                + " connect-src 'self'; frame-ancestors 'none'; base-uri 'none'\r\n"
                + (type.isEmpty() ? "" : "Content-Type: " + type + "\r\n")
                + "Content-Length: " + (body == null ? 0 : body.length) + "\r\n\r\n";
        out.write(headers.getBytes(UTF8));
        if (body != null) out.write(body);
        out.flush();
    }

    private static final class RequestReader {
        private final InputStream input;
        private final long deadline = System.nanoTime() + REQUEST_TIMEOUT_MS * 1000000L;
        private int remaining = MAX_REQUEST_BYTES;

        RequestReader(InputStream input) {
            this.input = input;
        }

        String line() throws IOException {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(128);
            while (remaining-- > 0) {
                if (System.nanoTime() - deadline >= 0) throw new SocketTimeoutException();
                int next = input.read();
                if (next < 0) break;
                if (next == '\n') {
                    String line = new String(bytes.toByteArray(), UTF8);
                    if (line.endsWith("\r")) return line.substring(0, line.length() - 1);
                    break;
                }
                bytes.write(next);
            }
            throw new IOException("Incomplete or oversized HTTP header");
        }
    }
}
