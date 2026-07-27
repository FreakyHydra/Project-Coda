package com.freakyhydra.coda.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class AtomicFileHelper {

    private AtomicFileHelper() {}

    public static void writeAtomically(Path targetPath, String content) throws IOException {
        Path parent = targetPath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }

        Path tempFile = parent.resolve(targetPath.getFileName() + ".tmp");
        try {
            Files.writeString(tempFile, content, StandardCharsets.UTF_8);
            Files.move(tempFile, targetPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            if (Files.exists(tempFile)) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {}
            }
            throw new IOException("Failed to write atomically: " + targetPath, e);
        }
    }

    public static String readSafely(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("File does not exist: " + path);
        }
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    public static boolean exists(Path path) {
        return Files.exists(path) && Files.isRegularFile(path);
    }
}
