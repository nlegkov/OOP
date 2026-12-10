package ru.nsu.legkov.elements;

import java.util.Objects;

/**
 * Ссылка с подписью и адресом.
 */
public class Link extends Element {
    private final String content;
    private final String url;

    /**
     * Создаёт ссылку с подписью и адресом.
     */
    public Link(String content, String url) {
        this.content = Objects.requireNonNull(content);
        this.url = Objects.requireNonNull(url);
    }

    @Override
    public String toString() {
        return "[" + content + "](" + url + ")";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Link link = (Link) other;
        return content.equals(link.content) && url.equals(link.url);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(content, url);
    }
}
