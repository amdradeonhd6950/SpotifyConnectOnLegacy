package com.example.spotifyconnectonlegacy;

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

    static void install(InputStream source, File destination, boolean arm64) throws IOException {
        File temporary = null;
        try (BufferedInputStream input = new BufferedInputStream(source, BUFFER_SIZE)) {
            // Some Soloist downloads end in .tar.gz.tar but contain an ordinary gzip member.
            input.mark(2);
            boolean gzip = input.read() == 0x1f && input.read() == 0x8b;
            input.reset();

            temporary = File.createTempFile(destination.getName(), ".importing",
                    destination.getParentFile());
            try (FileOutputStream output = new FileOutputStream(temporary)) {
                if (gzip) extractExecutable(input, output);
                else copyExecutable(input, output);
            }
            validateElf(temporary, arm64);
            if (!temporary.setExecutable(true, true)) {
                throw new IOException("실행 권한을 설정할 수 없습니다.");
            }
            // Android renames within the same directory atomically, replacing any previous version.
            if (!temporary.renameTo(destination)) {
                throw new IOException("가져온 실행 파일을 저장할 수 없습니다.");
            }
        } finally {
            if (temporary != null) temporary.delete();
        }
    }

    private static void extractExecutable(InputStream input, OutputStream output) throws IOException {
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
                    throw new IOException("압축 파일의 soloist 항목이 올바르지 않습니다.");
                }
                if (entry.getSize() > MAX_EXECUTABLE_BYTES) {
                    throw new IOException("Soloist 실행 파일이 120 MB 제한을 넘었습니다.");
                }
                copyExecutable(archive, output);
                found = true;
            }
            byte[] padding = new byte[512];
            int count;
            while ((count = decompressed.read(padding)) != -1) {
                for (int i = 0; i < count; i++) {
                    if (padding[i] != 0) {
                        throw new IOException("TAR 끝에 예상하지 않은 데이터가 있습니다.");
                    }
                }
            }
            // The bounded stream can report EOF before the gzip decoder reaches its trailer.
            if (gzip.read() != -1) {
                throw new IOException("압축을 푼 크기가 128 MB 제한을 넘었습니다.");
            }
            if (!found) throw new IOException("압축 파일 안에 soloist 실행 파일이 없습니다.");
        } catch (EOFException error) {
            throw new IOException("Soloist 압축 파일이 끝까지 읽히지 않았습니다."
                    + " 다운로드가 완료된 .tar.gz 또는 .tar.gz.tar 파일을 선택하세요.", error);
        }
    }

    private static void copyExecutable(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];
        long total = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            total += count;
            if (total > MAX_EXECUTABLE_BYTES) {
                throw new IOException("Soloist 실행 파일이 120 MB 제한을 넘었습니다.");
            }
            output.write(buffer, 0, count);
        }
    }

    private static void validateElf(File file, boolean arm64) throws IOException {
        try (RandomAccessFile input = new RandomAccessFile(file, "r")) {
            if (input.length() < 20 || input.readUnsignedByte() != 0x7f
                    || input.readUnsignedByte() != 'E' || input.readUnsignedByte() != 'L'
                    || input.readUnsignedByte() != 'F') {
                throw new IOException("선택한 파일은 Linux ELF 실행 파일이 아닙니다.");
            }
            int elfClass = input.readUnsignedByte();
            if (input.readUnsignedByte() != 1) {
                throw new IOException("Soloist 실행 파일의 바이트 순서를 지원하지 않습니다.");
            }
            input.seek(18);
            int machine = input.readUnsignedByte() | (input.readUnsignedByte() << 8);
            if (arm64 && (elfClass != 2 || machine != 183)) {
                throw new IOException("ARM64용 Soloist 파일을 선택하세요.");
            }
            if (!arm64 && (elfClass != 1 || machine != 40)) {
                throw new IOException("ARM32용 Soloist 파일을 선택하세요.");
            }
        }
    }
}
