package ru.nsu.legkov;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.LinkedList;

public final class Find {

    private static class Pair {
        long first;
        int second;

        Pair(long first, int second) {
            this.first = first;
            this.second = second;
        }
    }

    private Find() {}

    public static List<Long> find(String fileName, String substring) {
        Objects.requireNonNull(fileName, "fileName не должен быть null");
        Objects.requireNonNull(substring, "substring не должен быть null");

        if (substring.isEmpty()) {
            throw new IllegalArgumentException("substring не должен быть пустым");
        }

        long position = 0;

        ArrayList<Long> positions = new ArrayList<>();

        LinkedList<Pair> substringPositions = new LinkedList<>();

        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(fileName), StandardCharsets.UTF_8)) {

            char[] buffer = new char[4096];
            int charsRead;

            while ((charsRead = reader.read(buffer)) != -1) {
                for (int i = 0; i < charsRead; i++) {

                    Iterator<Pair> iterator = substringPositions.iterator();

                    while (iterator.hasNext()) {
                        Pair pair = iterator.next();

                        if (buffer[i] == substring.charAt(pair.second)) {
                            pair.second++;

                            if (pair.second == substring.length()) {
                                positions.add(pair.first);
                                iterator.remove();
                            }
                        } else {
                            iterator.remove();
                        }
                    }

                    if (buffer[i] == substring.charAt(0)) {
                            Pair pair = new Pair(position, 1);

                            if (substring.length() == 1) {
                                positions.add(pair.first);
                            } else {
                                substringPositions.add(pair);
                            }
                    }

                    position++;
                }

            }

        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения файла: " + e.getMessage(), e);
        }

        return positions;
    }


}
