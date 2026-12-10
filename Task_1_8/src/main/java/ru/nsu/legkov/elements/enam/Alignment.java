package ru.nsu.legkov.elements.enam;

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
