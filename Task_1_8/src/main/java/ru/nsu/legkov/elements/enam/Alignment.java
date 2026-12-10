package ru.nsu.legkov.elements.enam;

/**
 * Выравнивание столбца таблицы Markdown.
 */
public enum Alignment {
    LEFT(":---"),
    CENTER(":---:"),
    RIGHT("---:");

    private final String marker;

    Alignment(String marker) {
        this.marker = marker;
    }

    public String getMarker() {
        return marker;
    }
}
