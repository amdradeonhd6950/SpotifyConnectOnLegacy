package com.example.spotifyconnectonlegacy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Ubuntu armhf glibc 2.39, direct execution on kernels predating AT_EMPTY_PATH. */
final class Arm32StatCompat {
    private Arm32StatCompat() {}

    static boolean needed(boolean arm64) {
        return !arm64 && System.getProperty("os.version", "").startsWith("2.6.");
    }

    static void prepare(File sourceDir, File targetDir, byte[] libc) throws IOException {
        patch(libc, false);
        File source = new File(sourceDir, "ld-linux-armhf.so.3");
        byte[] loader = new byte[(int) source.length()];
        try (java.io.DataInputStream in = new java.io.DataInputStream(new FileInputStream(source))) {
            in.readFully(loader);
        }
        patch(loader, true);
        File temp = File.createTempFile("ld-", ".tmp", targetDir);
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(loader);
            }
            if (!LegacyFiles.setExecutable(temp, true)
                    || !temp.renameTo(new File(targetDir, source.getName()))) {
                throw new IOException("Cannot install ARM32 compatibility loader");
            }
        } finally {
            temp.delete();
        }
    }

    static void patch(byte[] elf, boolean loader) throws IOException {
        String digest = loader
                ? "327cbe6e63e72e92b28653cd3fc86fc8235d5d24506e64804c961bd58c72e0f2"
                : "5a1ca96fce92b126d6ca712648a67f455bda342ce454d17a3afe2ec34d2c149e";
        try {
            if (!MessageDigest.isEqual(hex(digest), MessageDigest.getInstance("SHA-256").digest(elf))) {
                throw new IOException("Unexpected ARM32 glibc " + (loader ? "loader" : "libc"));
            }
        } catch (NoSuchAlgorithmException e) {
            throw new IOException(e.toString());
        }

        // See tools/arm32-stat.S. Replace movw ip,#327 immediately before the syscall
        // helper BL. Its caller has saved LR. Extend only the RX segment into zero
        // padding before the next segment, preserving every existing address.
        int site = loader ? 80106 : 666548;
        int end = loader ? 0x1b2ec : 0x10c908;
        int ph = 52 + (loader ? 1 : 3) * 32;
        byte[] branch = hex(loader ? "07f0fffc" : "69f0a8fe");
        byte[] code = hex("40f2471cb3f5805f0bd1002809db91f800c0bcf1000f40f2471c02d1114640f2c50c7047");
        System.arraycopy(branch, 0, elf, site, branch.length);
        System.arraycopy(code, 0, elf, end, code.length);
        for (int i = 0; i < 4; i++) {
            elf[ph + 16 + i] = elf[ph + 20 + i] = (byte) ((end + code.length) >>> (8 * i));
        }
    }

    private static byte[] hex(String value) {
        byte[] bytes = new byte[value.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(value.substring(i * 2, i * 2 + 2), 16);
        }
        return bytes;
    }
}
