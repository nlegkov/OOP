package ru.nsu.legkov.elements;

/**
 * Зачёркнутый текст.
 */
public class Strikethrough extends Text {
    public Strikethrough(String content) {
        super(content);
    }

    @Override
    public String toString() {
        return "~~" + super.toString() + "~~";
    }
}
