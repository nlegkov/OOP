package ru.nsu.legkov.elements;

import java.util.Objects;

/**
 * Заголовок Markdown с уровнем от одного до шести.
 */
public class Heading extends Element {
    private final int level;
    private final Element content;

    /**
     * Создаёт заголовок заданного уровня.
     */
    public Heading(int level, Element content) {
        this.level = level;
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException("Heading level must be between 1 and 6");
        }
        this.content = Objects.requireNonNull(content);
    }

    @Override
    public String toString() {
        return "#".repeat(level) + " " + content.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Heading heading = (Heading) other;
        return level == heading.level && content.equals(heading.content);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(level, content);
    }


}
