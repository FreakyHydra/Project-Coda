package com.freakyhydra.coda.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class AtomicFileHelperTest {

    @TempDir
    Path tempDir;

    @Test
    void writeAndRead() throws IOException {
        Path file = tempDir.resolve("test.json");
        AtomicFileHelper.writeAtomically(file, "{\"key\": \"value\"}");
        assertTrue(AtomicFileHelper.exists(file));
        assertEquals("{\"key\": \"value\"}", AtomicFileHelper.readSafely(file));
    }

    @Test
    void atomicWriteCreatesDirectory() throws IOException {
        Path file = tempDir.resolve("subdir").resolve("nested").resolve("test.json");
        AtomicFileHelper.writeAtomically(file, "content");
        assertTrue(AtomicFileHelper.exists(file));
    }

    @Test
    void overwriteExisting() throws IOException {
        Path file = tempDir.resolve("test.txt");
        AtomicFileHelper.writeAtomically(file, "first");
        AtomicFileHelper.writeAtomically(file, "second");
        assertEquals("second", AtomicFileHelper.readSafely(file));
    }

    @Test
    void readNonExistentThrows() {
        Path file = tempDir.resolve("missing.txt");
        assertThrows(IOException.class, () -> AtomicFileHelper.readSafely(file));
    }

    @Test
    void existsReturnsFalseForNonExistent() {
        assertFalse(AtomicFileHelper.exists(tempDir.resolve("missing.txt")));
    }

    @Test
    void existsReturnsFalseForDirectory() {
        assertFalse(AtomicFileHelper.exists(tempDir));
    }

    @Test
    void existsReturnsTrueForFile() throws IOException {
        Path file = tempDir.resolve("exists.txt");
        Files.writeString(file, "content");
        assertTrue(AtomicFileHelper.exists(file));
    }

    @Test
    void noTempFilesLeft() throws IOException {
        Path file = tempDir.resolve("test.json");
        AtomicFileHelper.writeAtomically(file, "content");
        try (var stream = Files.list(tempDir)) {
            assertEquals(1, stream.count());
        }
    }
}