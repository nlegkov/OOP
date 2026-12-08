package ru.nsu.legkov;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Проверяет некорректные аргументы и ошибки чтения входных данных. */
class FindValidationTest {
    @TempDir
    Path directory;

    @Test
    void rejectsEmptyPattern() {
        assertThrows(IllegalArgumentException.class,
                () -> Find.find(directory.resolve("unused").toString(), ""));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> Find.find(null, "a"));
        assertThrows(NullPointerException.class, () -> Find.find("unused", null));
    }

    @Test
    void reportsMissingFile() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> Find.find(directory.resolve("missing").toString(), "a"));
        assertInstanceOf(IOException.class, exception.getCause());
    }

    @Test
    void reportsMalformedUtf8() throws IOException {
        Path file = directory.resolve("invalid.txt");
        Files.write(file, new byte[]{(byte) 0xc3, 0x28});
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> Find.find(file.toString(), "a"));
        assertInstanceOf(IOException.class, exception.getCause());
    }
}
