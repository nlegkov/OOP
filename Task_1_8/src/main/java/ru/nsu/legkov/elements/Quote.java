package ru.nsu.legkov.elements;

import java.util.Objects;

/**
 * Цитата Markdown, которая может занимать несколько строк.
 */
public class Quote extends Element {
    private final Element content;

    public Quote(Element content) {
        this.content = Objects.requireNonNull(content);
    }

    @Override
    public String toString() {
        return "> " + content.toString().replace("\n", "\n> ");
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Quote quote = (Quote) other;
        return content.equals(quote.content);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(content);
    }
}
