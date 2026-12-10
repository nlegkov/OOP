package ru.nsu.legkov.elements;

import java.util.Objects;

public class Image extends Element {
    private final String altText;
    private final String url;

    public Image(String altText, String url) {
        this.altText = Objects.requireNonNull(altText);
        this.url = Objects.requireNonNull(url);
    }

    @Override
    public String toString() {
        return "![" + altText + "](" + url + ")";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Image image = (Image) other;
        return altText.equals(image.altText) && url.equals(image.url);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(altText, url);
    }
}
