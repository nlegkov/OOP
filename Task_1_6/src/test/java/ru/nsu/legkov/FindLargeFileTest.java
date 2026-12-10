package ru.nsu.legkov;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Проверяет поиск в файле, сгенерированном во время теста. */
class FindLargeFileTest {
    @TempDir
    Path directory;

    @Test
    void findsMatchesInGeneratedFile() throws IOException {
        Path file = directory.resolve("large.txt");
        int repetitions = 100_000;
        String block = "x".repeat(255) + "😀аб";
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (int i = 0; i < repetitions; i++) {
                writer.write(block);
            }
        }
        List<Long> expected = new ArrayList<>();
        for (int i = 0; i < repetitions; i++) {
            expected.add((long) i * block.length() + 255);
        }
        assertEquals(expected, Find.find(file.toString(), "😀аб"));
    }
}
