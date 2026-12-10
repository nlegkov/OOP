package ru.nsu.legkov.elements;

import java.util.Objects;

/**
 * Обычный текст Markdown.
 */
public class Text extends Element {
    private final String content;

    public Text(String content) {
        this.content = Objects.requireNonNull(content);
    }

    @Override
    public String toString() {
        return content;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Text text = (Text) other;
        return content.equals(text.content);
    }

    @Override
    public int hashCode() {
        return content.hashCode();
    }

    /**
     * Жирный текст.
     */
    public static class Bold extends ru.nsu.legkov.elements.Bold {
        public Bold(String content) {
            super(content);
        }
    }

    /**
     * Текст, выделенный курсивом.
     */
    public static class Italic extends ru.nsu.legkov.elements.Italic {
        public Italic(String content) {
            super(content);
        }
    }

    /**
     * Зачёркнутый текст.
     */
    public static class Strikethrough extends ru.nsu.legkov.elements.Strikethrough {
        public Strikethrough(String content) {
            super(content);
        }
    }
}
