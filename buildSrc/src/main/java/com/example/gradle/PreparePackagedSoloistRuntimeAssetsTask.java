package com.example.gradle;

import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ar.ArArchiveInputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.compress.compressors.lzma.LZMACompressorInputStream;
import org.apache.commons.compress.compressors.xz.XZCompressorInputStream;
import org.apache.commons.compress.compressors.zstandard.ZstdCompressorInputStream;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.GZIPOutputStream;

public abstract class PreparePackagedSoloistRuntimeAssetsTask extends DefaultTask {
    private static final Field LINK_FLAG_FIELD = findLinkFlagField();

    @InputDirectory
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract DirectoryProperty getSourceDirectory();

    @Optional
    @InputDirectory
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract DirectoryProperty getLocalSoloistDirectory();

    @OutputDirectory
    public abstract DirectoryProperty getOutputDirectory();

    @TaskAction
    public void prepareRuntimeLayers() throws IOException {
        Path source = getSourceDirectory().get().getAsFile().toPath();
        Path output = getOutputDirectory().get().getAsFile().toPath();
        deleteTree(output);
        copyTree(source, output);
        if (getLocalSoloistDirectory().isPresent()) {
            Path input = getLocalSoloistDirectory().get().getAsFile().toPath();
            Path destination = output.resolve("soloist");
            Files.createDirectories(destination);
            for (String name : List.of("soloist-arm32", "soloist-arm64",
                    "THIRD_PARTY_LICENSES_ARM32.txt", "THIRD_PARTY_LICENSES_ARM64.txt")) {
                Path localFile = input.resolve(name);
                if (Files.isRegularFile(localFile)) {
                    Files.copy(localFile, destination.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            if (!Files.isRegularFile(destination.resolve("soloist-arm32"))
                    && !Files.isRegularFile(destination.resolve("soloist-arm64"))) {
                throw new GradleException("Place soloist-arm32 or soloist-arm64 in local-soloist before enabling includeLocalSoloist.");
            }
        }

        Path runtimeRoot = output.resolve("soloist-runtime");
        for (String architecture : Arrays.asList("arm64", "armhf")) {
            Path ubuntuDirectory = runtimeRoot.resolve("ubuntu").resolve(architecture);
            Path ubuntuPackages = ubuntuDirectory.resolve("packages");
            List<File> debFiles = packageFiles(ubuntuPackages, ".deb",
                    "Ubuntu " + architecture + " 패키지 목록을 읽을 수 없습니다.");
            if (debFiles.isEmpty()) {
                throw new GradleException("Ubuntu " + architecture + " 런타임 패키지가 없습니다.");
            }
            createRuntimeLayer(debFiles, ubuntuDirectory.resolve("runtime-layer.tar").toFile(), false);
            deleteTree(ubuntuPackages);

            Path alpineDirectory = runtimeRoot.resolve("alpine").resolve(architecture);
            List<File> apkFiles = new ArrayList<>();
            for (String repository : Arrays.asList("main", "community")) {
                Path repositoryDirectory = alpineDirectory.resolve(repository);
                apkFiles.addAll(packageFiles(repositoryDirectory, ".apk",
                        "Alpine " + architecture + "/" + repository + " 패키지 목록을 읽을 수 없습니다."));
            }
            if (apkFiles.isEmpty()) {
                throw new GradleException("Alpine " + architecture + " 런타임 패키지가 없습니다.");
            }
            apkFiles.sort(Comparator.comparing(File::getName));
            createRuntimeLayer(apkFiles, alpineDirectory.resolve("pulseaudio-layer.tar").toFile(), true);
            deleteTree(alpineDirectory.resolve("main"));
            deleteTree(alpineDirectory.resolve("community"));
        }

        Path manifest = runtimeRoot.resolve("OFFLINE_RUNTIME_MANIFEST.txt");
        Files.write(manifest,
                "\nUbuntu and Alpine package payloads are pre-extracted into per-ABI runtime layers.\n"
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8),
                StandardOpenOption.APPEND);
    }

    private static List<File> packageFiles(Path directory, String suffix, String errorMessage) {
        File[] files = directory.toFile().listFiles((parent, name) -> name.endsWith(suffix));
        if (files == null) {
            throw new GradleException(errorMessage + ": " + directory);
        }
        List<File> result = new ArrayList<>(Arrays.asList(files));
        result.sort(Comparator.comparing(File::getName));
        return result;
    }

    private static void createRuntimeLayer(List<File> packages, File output, boolean alpineApk)
            throws IOException {
        File parent = output.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("런타임 레이어 출력 폴더를 만들 수 없습니다: " + parent);
        }
        try (TarArchiveOutputStream destination = new TarArchiveOutputStream(
                new GZIPOutputStream(new FileOutputStream(output)))) {
            destination.setLongFileMode(TarArchiveOutputStream.LONGFILE_POSIX);
            destination.setBigNumberMode(TarArchiveOutputStream.BIGNUMBER_POSIX);
            if (alpineApk) {
                Set<String> includedFiles = new HashSet<>();
                for (File packageFile : packages) {
                    appendAlpinePayload(packageFile, destination, includedFiles);
                }
                for (String library : List.of("liborc-0.4.so.0", "libX11-xcb.so.1", "libX11.so.6",
                        "libxcb.so.1", "libXau.so.6", "libXdmcp.so.6")) {
                    if (!includedFiles.contains("usr/lib/" + library)) {
                        throw new GradleException("PulseAudio 런타임 라이브러리가 없습니다: "
                                + library + " (" + output + ")");
                    }
                }
            } else {
                for (File packageFile : packages) {
                    appendDebPayload(packageFile, destination);
                }
            }
            destination.finish();
        }
    }

    private static void appendDebPayload(File packageFile, TarArchiveOutputStream destination)
            throws IOException {
        try (ArArchiveInputStream archive = new ArArchiveInputStream(
                new BufferedInputStream(new FileInputStream(packageFile)))) {
            ArchiveEntry member;
            while ((member = archive.getNextEntry()) != null) {
                String memberName = member.getName();
                if (!memberName.startsWith("data.tar")) {
                    continue;
                }
                InputStream payload;
                if (memberName.endsWith(".zst")) {
                    payload = new ZstdCompressorInputStream(archive);
                } else if (memberName.endsWith(".xz")) {
                    payload = new XZCompressorInputStream(archive);
                } else if (memberName.endsWith(".bz2")) {
                    payload = new BZip2CompressorInputStream(archive);
                } else if (memberName.endsWith(".lzma")) {
                    payload = new LZMACompressorInputStream(archive);
                } else if (memberName.endsWith(".gz")) {
                    payload = new GzipCompressorInputStream(archive);
                } else if (memberName.equals("data.tar")) {
                    payload = archive;
                } else {
                    throw new GradleException("지원하지 않는 Ubuntu 패키지 압축 형식: " + memberName);
                }
                try (TarArchiveInputStream tar = new TarArchiveInputStream(payload)) {
                    appendRuntimeTarEntries(tar, destination, null);
                }
                return;
            }
        }
        throw new GradleException("Ubuntu 패키지에서 data.tar를 찾을 수 없습니다: " + packageFile.getName());
    }

    private static void appendAlpinePayload(File packageFile, TarArchiveOutputStream destination,
                                             Set<String> includedFiles) throws IOException {
        try (GzipCompressorInputStream compressed = new GzipCompressorInputStream(
                new BufferedInputStream(new FileInputStream(packageFile)), true);
             TarArchiveInputStream tar = new TarArchiveInputStream(compressed)) {
            appendRuntimeTarEntries(tar, destination, includedFiles);
        }
    }

    private static void appendRuntimeTarEntries(TarArchiveInputStream source,
                                                TarArchiveOutputStream destination,
                                                Set<String> alpineFiles) throws IOException {
        boolean alpineApk = alpineFiles != null;
        byte[] buffer = new byte[16 * 1024];
        TarArchiveEntry entry;
        while ((entry = source.getNextEntry()) != null) {
            String normalizedName = normalizeEntryName(entry.getName());
            if (normalizedName.isEmpty()) {
                continue;
            }
            String firstSegment = normalizedName.split("/", 2)[0];
            if (alpineApk && (firstSegment.startsWith("SIGN.") || firstSegment.startsWith("."))) {
                continue;
            }
            if (alpineApk && !keepInMinimalPulseRuntime(normalizedName)) {
                continue;
            }
            if (!entry.isFile() && !entry.isDirectory() && !entry.isSymbolicLink() && !entry.isLink()) {
                throw new GradleException("지원하지 않는 런타임 패키지 파일 형식: " + normalizedName);
            }

            String outputName = entry.isDirectory() && !normalizedName.endsWith("/")
                    ? normalizedName + "/" : normalizedName;
            TarArchiveEntry output = new TarArchiveEntry(outputName);
            output.setMode(entry.getMode());
            output.setModTime(entry.getModTime());
            output.setSize(entry.isFile() ? entry.getSize() : 0L);
            if (entry.isSymbolicLink() || entry.isLink()) {
                try {
                    LINK_FLAG_FIELD.setByte(output, entry.getLinkFlag());
                } catch (IllegalAccessException error) {
                    throw new IOException("런타임 레이어 링크 형식을 복사할 수 없습니다.", error);
                }
                String linkName = entry.getLinkName();
                output.setLinkName(entry.isSymbolicLink() ? linkName : normalizeEntryName(linkName));
            }

            destination.putArchiveEntry(output);
            if (entry.isFile()) {
                int count;
                while ((count = source.read(buffer)) >= 0) {
                    if (count == 0) {
                        continue;
                    }
                    destination.write(buffer, 0, count);
                }
            }
            destination.closeArchiveEntry();
            if (alpineApk && !entry.isDirectory()) alpineFiles.add(normalizedName);
        }
    }

    /**
     * The receiver starts PulseAudio with -n and explicitly loads only the native Unix
     * protocol and pipe sink modules.  Alpine's general-purpose pulseaudio package also
     * pulls in every optional GStreamer, OpenGL, Mesa, Wayland, X11 and font stack for
     * modules which are never loaded by this app. The core itself links against ORC,
     * X11 and XCB even when every X11 module is disabled.
     */
    private static boolean keepInMinimalPulseRuntime(String name) {
        if (name.equals("usr/bin/pulseaudio")
                || name.equals("etc/pulse/daemon.conf")
                || name.equals("usr/lib/pulseaudio/libpulsecommon-17.0.so")
                || name.equals("usr/lib/pulseaudio/libpulsecore-17.0.so")
                || name.equals("usr/lib/pulseaudio/libpulsedsp.so")
                || name.equals("usr/lib/pulseaudio/modules/libprotocol-native.so")
                || name.equals("usr/lib/pulseaudio/modules/module-native-protocol-unix.so")
                || name.equals("usr/lib/pulseaudio/modules/module-pipe-sink.so")
                || name.equals("usr/lib/pulseaudio/modules/module-suspend-on-idle.so")) {
            return true;
        }
        if (name.startsWith("usr/lib/pulseaudio/modules/")) {
            return false;
        }
        if (name.startsWith("usr/share/") || name.startsWith("usr/include/")
                || name.startsWith("usr/lib/gstreamer-1.0/")
                || name.startsWith("usr/bin/") || name.startsWith("usr/sbin/")) {
            return false;
        }
        String baseName = name.substring(name.lastIndexOf('/') + 1);
        return !(baseName.startsWith("libEGL")
                || baseName.startsWith("libGL")
                || baseName.startsWith("libGLES")
                || baseName.startsWith("libdrm")
                || baseName.startsWith("libgbm")
                || baseName.startsWith("libgallium")
                || baseName.startsWith("libLLVM")
                || baseName.startsWith("libwayland")
                || baseName.startsWith("libcairo")
                || baseName.startsWith("libpango")
                || baseName.startsWith("libfontconfig")
                || baseName.startsWith("libfreetype")
                || baseName.startsWith("libharfbuzz")
                || baseName.startsWith("libgraphite")
                || baseName.startsWith("libfribidi")
                || baseName.startsWith("libpixman")
                || baseName.startsWith("libpng")
                || baseName.startsWith("libjpeg")
                || baseName.startsWith("libbrotli")
                || baseName.startsWith("libgst"));
    }

    private static String normalizeEntryName(String rawName) {
        String name = rawName;
        while (name.startsWith("./")) {
            name = name.substring(2);
        }
        if (name.isEmpty() || name.equals(".")) {
            return "";
        }
        if (name.startsWith("/") || Arrays.asList(name.split("/")).contains("..")) {
            throw new GradleException("런타임 패키지에 잘못된 경로가 있습니다: " + rawName);
        }
        return name;
    }

    private static Field findLinkFlagField() {
        try {
            Field field = TarArchiveEntry.class.getDeclaredField("linkFlag");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException error) {
            throw new ExceptionInInitializerError(error);
        }
    }

    private static void copyTree(Path source, Path destination) throws IOException {
        Files.walkFileTree(source, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes)
                    throws IOException {
                Files.createDirectories(destination.resolve(source.relativize(directory)));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                Path target = destination.resolve(source.relativize(file));
                Files.createDirectories(target.getParent());
                Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path directory, IOException error) throws IOException {
                if (error != null) {
                    throw error;
                }
                Files.delete(directory);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
