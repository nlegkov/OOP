package ru.nsu.legkov.elements;

/**
 * Текст, выделенный курсивом.
 */
public class Italic extends Text {
    public Italic(String content) {
        super(content);
    }

    @Override
    public String toString() {
        return "*" + super.toString() + "*";
    }
}
