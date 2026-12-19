package com.example.spotifyconnectonlegacy;

import android.content.res.Resources;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.compress.utils.BoundedInputStream;

import java.io.BufferedInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;

final class SoloistFileImporter {
    private static final long MAX_EXECUTABLE_BYTES = 120L * 1024 * 1024;
    private static final long MAX_ARCHIVE_BYTES = 128L * 1024 * 1024;
    private static final int BUFFER_SIZE = 16 * 1024;

    private SoloistFileImporter() {}

    static void install(InputStream source, File destination, boolean arm64, Resources strings) throws IOException {
        File temporary = null;
        try (BufferedInputStream input = new BufferedInputStream(source, BUFFER_SIZE)) {
            // Some Soloist downloads end in .tar.gz.tar but contain an ordinary gzip member.
            input.mark(2);
            boolean gzip = input.read() == 0x1f && input.read() == 0x8b;
            input.reset();

            temporary = File.createTempFile(destination.getName(), ".importing",
                    destination.getParentFile());
            try (FileOutputStream output = new FileOutputStream(temporary)) {
                if (gzip) extractExecutable(input, output, strings);
                else copyExecutable(input, output, strings);
            }
            validateElf(temporary, arm64, strings);
            if (!LegacyFiles.setExecutable(temporary, true)) {
                throw new IOException(strings.getString(R.string.import_executable_permission));
            }
            // Android renames within the same directory atomically, replacing any previous version.
            if (!temporary.renameTo(destination)) {
                throw new IOException(strings.getString(R.string.import_save_error));
            }
        } finally {
            if (temporary != null) temporary.delete();
        }
    }

    private static void extractExecutable(InputStream input, OutputStream output, Resources strings) throws IOException {
        // Keep gzip member and trailer handling consistent across Android versions.
        try (GzipCompressorInputStream gzip = new GzipCompressorInputStream(input, true);
             InputStream decompressed = new BoundedInputStream(gzip, MAX_ARCHIVE_BYTES);
             TarArchiveInputStream archive = new TarArchiveInputStream(decompressed)) {
            boolean found = false;
            TarArchiveEntry entry;
            while ((entry = archive.getNextTarEntry()) != null) {
                String name = entry.getName();
                if (!"soloist".equals(name) && !"./soloist".equals(name)) continue;
                if (found || !entry.isCheckSumOK() || !entry.isFile() || entry.isLink()
                        || entry.isSymbolicLink() || entry.isSparse()
                        || !archive.canReadEntryData(entry)) {
                    throw new IOException(strings.getString(R.string.import_invalid_entry));
                }
                if (entry.getSize() > MAX_EXECUTABLE_BYTES) {
                    throw new IOException(strings.getString(R.string.import_executable_size));
                }
                copyExecutable(archive, output, strings);
                found = true;
            }
            byte[] padding = new byte[512];
            int count;
            while ((count = decompressed.read(padding)) != -1) {
                for (int i = 0; i < count; i++) {
                    if (padding[i] != 0) {
                        throw new IOException(strings.getString(R.string.import_tar_padding));
                    }
                }
            }
            // The bounded stream can report EOF before the gzip decoder reaches its trailer.
            if (gzip.read() != -1) {
                throw new IOException(strings.getString(R.string.import_archive_size));
            }
            if (!found) throw new IOException(strings.getString(R.string.import_missing_entry));
        } catch (EOFException error) {
            IOException failure = new IOException(strings.getString(R.string.import_archive_truncated));
            failure.initCause(error);
            throw failure;
        }
    }

    private static void copyExecutable(InputStream input, OutputStream output, Resources strings) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];
        long total = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            total += count;
            if (total > MAX_EXECUTABLE_BYTES) {
                throw new IOException(strings.getString(R.string.import_executable_size));
            }
            output.write(buffer, 0, count);
        }
    }

    private static void validateElf(File file, boolean arm64, Resources strings) throws IOException {
        try (RandomAccessFile input = new RandomAccessFile(file, "r")) {
            if (input.length() < 20 || input.readUnsignedByte() != 0x7f
                    || input.readUnsignedByte() != 'E' || input.readUnsignedByte() != 'L'
                    || input.readUnsignedByte() != 'F') {
                throw new IOException(strings.getString(R.string.import_not_elf));
            }
            int elfClass = input.readUnsignedByte();
            if (input.readUnsignedByte() != 1) {
                throw new IOException(strings.getString(R.string.import_byte_order));
            }
            input.seek(18);
            int machine = input.readUnsignedByte() | (input.readUnsignedByte() << 8);
            if (arm64 && (elfClass != 2 || machine != 183)) {
                throw new IOException(strings.getString(R.string.import_wrong_abi, "ARM64"));
            }
            if (!arm64 && (elfClass != 1 || machine != 40)) {
                throw new IOException(strings.getString(R.string.import_wrong_abi, "ARM32"));
            }
        }
    }
}
