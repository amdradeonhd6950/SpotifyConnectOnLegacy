package com.example.spotifyconnectonlegacy;

import android.os.Process;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Retires Soloist children left alive when Android replaces the app process. */
final class SoloistProcessCleanup {
    private static final int SIGTERM = 15;
    private static final long TERM_WAIT_MS = 2000L;
    private static final long KILL_WAIT_MS = 1000L;
    private static final int MAX_PROC_BYTES = 16 * 1024;

    private SoloistProcessCleanup() {}

    static int stopPreviousReceivers(File filesDir) throws IOException, InterruptedException {
        File proc = new File("/proc");
        String[] entries = proc.list();
        if (entries == null) return 0;
        int uid = Process.myUid();
        int currentPid = Process.myPid();
        String files = filesDir.getAbsolutePath();
        String canonicalFiles = filesDir.getCanonicalPath();
        List<Receiver> previous = new ArrayList<>();

        for (String entry : entries) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
            int pid = parsePid(entry);
            if (pid <= 1 || pid == currentPid) continue;
            File directory = new File(proc, entry);
            String start = receiverStartTime(directory, uid, files, canonicalFiles);
            if (start == null) continue;
            Receiver receiver = new Receiver(pid, directory, start);
            previous.add(receiver);
        }

        for (Receiver receiver : previous) {
            if (receiver.stillMatches(uid, files, canonicalFiles)) Process.sendSignal(receiver.pid, SIGTERM);
        }
        if (receiversRemain(previous, uid, files, canonicalFiles, TERM_WAIT_MS)) {
            for (Receiver receiver : previous) {
                if (receiver.stillMatches(uid, files, canonicalFiles)) Process.killProcess(receiver.pid);
            }
            if (receiversRemain(previous, uid, files, canonicalFiles, KILL_WAIT_MS)) {
                throw new IOException("The previous Soloist receiver did not stop");
            }
        }
        return previous.size();
    }

    private static boolean receiversRemain(List<Receiver> receivers, int uid, String files,
                                           String canonicalFiles, long timeoutMs) throws InterruptedException {
        long deadline = System.nanoTime() + timeoutMs * 1000000L;
        while (true) {
            boolean stillRunning = false;
            for (Receiver receiver : receivers) {
                if (receiver.stillMatches(uid, files, canonicalFiles)) {
                    stillRunning = true;
                    break;
                }
            }
            if (!stillRunning) return false;
            if (System.nanoTime() - deadline >= 0) return true;
            Thread.sleep(50L);
        }
    }

    private static final class Receiver {
        final int pid;
        final File directory;
        final String start;

        Receiver(int pid, File directory, String start) {
            this.pid = pid;
            this.directory = directory;
            this.start = start;
        }

        boolean stillMatches(int uid, String files, String canonicalFiles) {
            // Recheck the start time and command before signaling in case a PID was recycled.
            return start.equals(receiverStartTime(directory, uid, files, canonicalFiles));
        }
    }

    private static String receiverStartTime(File proc, int uid, String files, String canonicalFiles) {
        String status = readProc(new File(proc, "status"));
        if (status == null || !ownedBy(status, uid)) return null;
        String start = startTime(readProc(new File(proc, "stat")));
        if (start == null) return null;
        String command = readProc(new File(proc, "cmdline"));
        return command != null && matchesReceiver(command.split("\\x00", -1), files, canonicalFiles)
                && start.equals(startTime(readProc(new File(proc, "stat")))) ? start : null;
    }

    private static boolean ownedBy(String status, int uid) {
        for (String line : status.split("\\n")) {
            if (!line.startsWith("Uid:")) continue;
            String[] ids = line.substring(4).trim().split("\\s+");
            String expected = Integer.toString(uid);
            return ids.length >= 2 && expected.equals(ids[0]) && expected.equals(ids[1]);
        }
        return false;
    }

    private static String startTime(String stat) {
        if (stat == null) return null;
        int endOfName = stat.lastIndexOf(')');
        if (endOfName < 0) return null;
        // Field 22 is the start time. The executable name can contain spaces or parentheses.
        String[] fields = stat.substring(endOfName + 1).trim().split(" +");
        return fields.length > 19 && !"Z".equals(fields[0]) && !"X".equals(fields[0])
                ? fields[19] : null;
    }

    private static boolean matchesReceiver(String[] args, String files, String canonicalFiles) {
        if (args.length < 3) return false;
        String name = new File(args[0]).getName();
        if ("libproot.so".equals(name) || "libproot_termux.so".equals(name)) {
            return (hasPair(args, "-b", files + ":/host") || hasPair(args, "-b", canonicalFiles + ":/host"))
                    && (hasPair(args, "/host/soloist-arm32", "--device-name")
                        || hasPair(args, "/host/soloist-arm64", "--device-name"))
                    && hasPair(args, "--data-dir", "/host/soloist-data");
        }

        int executableIndex = 0;
        if (("ld-linux-armhf.so.3".equals(name) || "ld-linux-aarch64.so.1".equals(name))
                && args.length > 4 && "--library-path".equals(args[1])) executableIndex = 3;
        if (!"--device-name".equals(args[executableIndex + 1])) return false;
        String executable = args[executableIndex];
        if (soloistIn(executable, files) || soloistIn(executable, canonicalFiles)) {
            return hasPair(args, "--data-dir", files + "/soloist-data")
                    || hasPair(args, "--data-dir", canonicalFiles + "/soloist-data")
                    || hasPair(args, "--data-dir", "/host/soloist-data");
        }
        return soloistIn(executable, "/host") && hasPair(args, "--data-dir", "/host/soloist-data");
    }

    private static boolean soloistIn(String executable, String dir) {
        return (dir + "/soloist-arm32").equals(executable) || (dir + "/soloist-arm64").equals(executable);
    }

    private static boolean hasPair(String[] args, String first, String second) {
        for (int i = 0; i + 1 < args.length; i++) {
            if (first.equals(args[i]) && second.equals(args[i + 1])) return true;
        }
        return false;
    }

    private static int parsePid(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static String readProc(File file) {
        try (FileInputStream input = new FileInputStream(file)) {
            ByteArrayOutputStream output = new ByteArrayOutputStream(512);
            byte[] buffer = new byte[1024];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (output.size() + count > MAX_PROC_BYTES) return null;
                output.write(buffer, 0, count);
            }
            return output.toString("UTF-8");
        } catch (IOException | SecurityException ignored) {
            // A process can disappear or become inaccessible while scanning /proc.
            return null;
        }
    }
}
